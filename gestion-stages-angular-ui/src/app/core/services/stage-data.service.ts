import { Injectable } from '@angular/core';
import { Observable, of, switchMap, tap } from 'rxjs';
import { ApiService } from './api.service';
import { AuthService } from './auth.service';
import {
  Avancement,
  Candidature,
  Enseignant,
  Entreprise,
  EtapeValidation,
  Etudiant,
  Livrable,
  Observation,
  OffreStage,
  Reunion,
  Stage,
  UserSession
} from '../models/stage.models';

/**
 * DRY application data service wired 100% to the Spring Boot REST API.
 * Mirrors all backend entities (Referentiel, Stages, Suivi, Offres & Candidatures).
 */
@Injectable({
  providedIn: 'root'
})
export class StageDataService {
  etudiants: Etudiant[] = [];
  enseignants: Enseignant[] = [];
  entreprises: Entreprise[] = [];
  stages: Stage[] = [];
  reunions: Reunion[] = [];
  observations: Observation[] = [];
  validations: EtapeValidation[] = [];
  avancements: Avancement[] = [];
  livrables: Livrable[] = [];
  offres: OffreStage[] = [];
  candidatures: Candidature[] = [];
  statistiques: { total: number; enCours: number; termines: number; sansEncadrant: number } | null = null;

  private stageMap = new Map<string, number>();

  constructor(private readonly api: ApiService, private readonly auth: AuthService) {
    this.auth.currentUser$.subscribe(session => {
      if (!session) {
        this.clearAll();
      } else {
        this.refreshForSession(session);
      }
    });
  }

  refresh(): void {
    const session = this.auth.currentUser;
    if (session) this.refreshForSession(session);
  }

  private clearAll(): void {
    this.etudiants = [];
    this.enseignants = [];
    this.entreprises = [];
    this.stages = [];
    this.reunions = [];
    this.observations = [];
    this.validations = [];
    this.avancements = [];
    this.livrables = [];
    this.offres = [];
    this.candidatures = [];
    this.statistiques = null;
    this.stageMap.clear();
  }

  private refreshForSession(session: UserSession): void {
    if (session.role === 'admin') {
      this.api.list<any>('etudiants').subscribe({
        next: rows => {
          this.etudiants = rows.map(e => this.mapEtudiant(e));
          this.enrichDerivedFields();
        }
      });
      this.api.list<any>('enseignants').subscribe({
        next: rows => {
          this.enseignants = rows.map(e => this.mapEnseignant(e));
          this.enrichDerivedFields();
        }
      });
      this.api.list<any>('entreprises').subscribe({
        next: rows => {
          this.entreprises = rows.map(e => this.mapEntreprise(e));
          this.enrichDerivedFields();
        }
      });
      this.api.list<any>('stages').subscribe({
        next: rows => {
          this.applyStages(rows);
          this.enrichDerivedFields();
        }
      });
      this.api.get<any>('stages/statistiques').subscribe({
        next: stats => this.statistiques = stats
      });
      this.api.list<any>('offres').subscribe({
        next: rows => this.offres = rows.map(o => this.mapOffre(o))
      });
      this.api.list<any>('candidatures').subscribe({
        next: rows => this.candidatures = rows.map(c => this.mapCandidature(c))
      });
    } else if (session.role === 'enseignant' && session.id) {
      this.api.list<any>(`enseignants/${session.id}/etudiants`).subscribe({
        next: rows => {
          this.etudiants = rows.map(e => this.mapEtudiant(e));
          this.enrichDerivedFields();
        }
      });
      this.api.list<any>('stages', { enseignantId: session.id }).subscribe({
        next: rows => {
          this.applyStages(rows);
          this.enrichDerivedFields();
          this.loadSuiviForStages(rows);
        }
      });
    } else if (session.role === 'etudiant' && session.id) {
      this.api.list<any>('stages', { etudiantId: session.id }).subscribe({
        next: rows => {
          this.applyStages(rows);
          this.loadSuiviForStages(rows);
        }
      });
      this.api.list<any>('offres').subscribe({
        next: rows => this.offres = rows.map(o => this.mapOffre(o))
      });
      this.api.list<any>('candidatures', { etudiantId: session.id }).subscribe({
        next: rows => this.candidatures = rows.map(c => this.mapCandidature(c))
      });
    }
  }

  /** Returns the active stage (En cours > À affecter > most recent by id). */
  get activeStage(): Stage | undefined {
    return this.pickPrimaryStage(this.stages);
  }

  private pickPrimaryStage(list: Stage[]): Stage | undefined {
    if (!list.length) return undefined;
    const rank = (s: Stage) =>
      s.statut === 'En cours' ? 0 : s.statut === 'À affecter' ? 1 : s.statut === 'Terminé' ? 2 : 3;
    return [...list].sort((a, b) => rank(a) - rank(b) || b.id - a.id)[0];
  }

  private applyStages(rows: any[]): void {
    this.stageMap.clear();
    const mapped = rows.map(s => this.mapStage(s));
    const rank = (s: Stage) =>
      s.statut === 'En cours' ? 0 : s.statut === 'À affecter' ? 1 : s.statut === 'Terminé' ? 2 : 3;
    this.stages = mapped.sort((a, b) => rank(a) - rank(b) || b.id - a.id);
    for (const s of this.stages) {
      if (s.etudiant && !this.stageMap.has(s.etudiant)) {
        this.stageMap.set(s.etudiant, s.id);
      }
    }
  }

  private enrichDerivedFields(): void {
    if (!this.stages.length) return;
    this.etudiants = this.etudiants.map(etu => {
      const studentStages = this.stages.filter(s => s.etudiantId === etu.id || s.etudiant === etu.nom);
      const stage = this.pickPrimaryStage(studentStages);
      if (!stage) return etu;
      return {
        ...etu,
        entreprise: stage.entreprise || etu.entreprise,
        sujet: stage.titre,
        encadrant: stage.encadrant,
        statut: stage.encadrant ? 'Affecté' : 'À affecter'
      };
    });
    this.enseignants = this.enseignants.map(ens => ({
      ...ens,
      stagesEnCours: this.stages.filter(s => s.encadrantId === ens.id && s.statut === 'En cours').length
    }));
    this.entreprises = this.entreprises.map(ent => ({
      ...ent,
      stagesEnCours: this.stages.filter(s => s.entrepriseId === ent.id && s.statut === 'En cours').length
    }));
  }

  private loadSuiviForStages(stageRows: any[]): void {
    this.reunions = [];
    this.observations = [];
    this.validations = [];
    this.avancements = [];
    this.livrables = [];
    for (const s of stageRows) {
      this.api.list<any>(`stages/${s.id}/reunions`).subscribe({
        next: list => {
          const mapped: Reunion[] = list.map(r => ({
            id: r.id,
            stagiaire: s.etudiant || '—',
            dateIso: r.date,
            dateHeure: r.date ? String(r.date).replace('T', ' · ').slice(0, 18) : '—',
            lieu: r.lieu || '—',
            objet: r.compteRendu || r.lieu || 'Réunion de suivi',
            statut: r.date && new Date(r.date) < new Date() ? 'Terminée' : 'Prévue'
          }));
          this.reunions = [...this.reunions.filter(x => !mapped.some(m => m.id === x.id)), ...mapped];
        }
      });
      this.api.list<any>(`stages/${s.id}/observations`).subscribe({
        next: list => {
          const mapped: Observation[] = list.map(o => ({
            id: o.id,
            auteur: s.encadrant || 'Encadrant',
            etudiant: s.etudiant || '—',
            titre: o.recommandations?.length ? `Observation (${o.recommandations.length} rec.)` : 'Observation',
            date: o.date || '—',
            reunionId: o.reunionId ?? null,
            type: o.recommandations?.length ? 'Recommandation' : 'Observation',
            message: o.texte,
            recommandations: (o.recommandations || []).map((rec: any) => ({
              id: rec.id,
              texte: rec.texte,
              date: rec.date || '—'
            }))
          }));
          this.observations = [...this.observations.filter(x => !mapped.some(m => m.id === x.id)), ...mapped];
        }
      });
      this.api.list<any>(`stages/${s.id}/etapes`).subscribe({
        next: list => {
          const mapped: EtapeValidation[] = list.map(e => ({
            id: e.id,
            etudiant: s.etudiant || '—',
            etape: e.libelle,
            dateDeclaration: e.dateValidation || '—',
            statut: e.validee ? 'Validée' : 'À valider',
            valideeLe: e.dateValidation || undefined
          }));
          this.validations = [...this.validations.filter(x => !mapped.some(m => m.id === x.id)), ...mapped];
        }
      });
      this.api.list<any>(`stages/${s.id}/avancements`).subscribe({
        next: list => {
          const mapped: Avancement[] = list.map(a => ({
            id: a.id,
            etudiant: s.etudiant || '—',
            description: a.description,
            pourcentage: a.pourcentage,
            date: a.date || '—'
          }));
          this.avancements = [...this.avancements.filter(x => !mapped.some(m => m.id === x.id)), ...mapped];
        }
      });
      this.api.list<any>(`stages/${s.id}/livrables`).subscribe({
        next: list => {
          const mapped: Livrable[] = list.map(l => ({
            id: l.id,
            etudiant: s.etudiant || '—',
            titre: l.titre,
            lien: l.lien ? this.api.sanitizeExternalUrl(l.lien) : null,
            nomFichier: l.nomFichier ?? null,
            typeContenu: l.typeContenu ?? null,
            avancementId: l.avancementId ?? null,
            avancementDescription: l.avancementDescription ?? null,
            date: l.dateDepot || '—'
          }));
          this.livrables = [...this.livrables.filter(x => !mapped.some(m => m.id === x.id)), ...mapped];
        }
      });
    }
  }

  mapStage(s: any): Stage {
    const statutMap: Record<string, Stage['statut']> = {
      EN_ATTENTE_AFFECTATION: 'À affecter',
      EN_COURS: 'En cours',
      TERMINE: 'Terminé',
      ANNULE: 'Annulé'
    };
    return {
      id: s.id,
      titre: s.sujet,
      periode: s.dateDebut || s.dateFin ? `${s.dateDebut || '—'} → ${s.dateFin || '—'}` : 'Non définie',
      dateDebut: s.dateDebut || null,
      dateFin: s.dateFin || null,
      etudiantId: s.etudiantId ?? null,
      etudiant: s.etudiant ?? null,
      entrepriseId: s.entrepriseId,
      entreprise: s.entreprise,
      encadrantId: s.encadrantId ?? null,
      encadrant: s.encadrant ?? null,
      candidatureId: s.candidatureId ?? null,
      offreId: s.offreId ?? null,
      offreTitre: s.offreTitre ?? null,
      backendStatut: s.statut,
      statut: statutMap[s.statut] || 'En cours'
    };
  }

  private mapEtudiant(e: any): Etudiant {
    return {
      id: e.id,
      nom: `${e.nom} ${e.prenom}`.trim(),
      nomFamille: e.nom,
      prenom: e.prenom,
      email: e.email,
      filiere: e.filiere,
      niveau: e.niveau,
      entreprise: '—',
      encadrant: null,
      statut: 'À affecter'
    };
  }

  private mapEnseignant(e: any): Enseignant {
    return {
      id: e.id,
      nom: `${e.nom} ${e.prenom}`.trim(),
      nomFamille: e.nom,
      prenom: e.prenom,
      email: e.email,
      specialite: e.specialite,
      stagesEnCours: 0
    };
  }

  private mapEntreprise(e: any): Entreprise {
    return {
      id: e.id,
      nom: e.nom,
      contact: e.contact || '',
      secteur: e.secteur || '—',
      adresse: e.adresse || '—',
      stagesEnCours: 0
    };
  }

  private mapOffre(o: any): OffreStage {
    return {
      id: o.id,
      titre: o.titre,
      description: o.description || '',
      dateLimite: o.dateLimite || '—',
      statut: o.statut === 'FERMEE' ? 'FERMEE' : 'OUVERTE',
      entrepriseId: o.entrepriseId,
      entreprise: o.entreprise
    };
  }

  private mapCandidature(c: any): Candidature {
    return {
      id: c.id,
      dateCandidature: c.dateCandidature || '—',
      statut: c.statut,
      lienCV: this.api.sanitizeExternalUrl(c.lienCV),
      etudiantId: c.etudiantId,
      etudiant: c.etudiant,
      offreId: c.offreId,
      offre: c.offre
    };
  }

  private resolveStageId(etudiantNom?: string): number | undefined {
    if (etudiantNom && this.stageMap.has(etudiantNom)) {
      return this.stageMap.get(etudiantNom);
    }
    return this.activeStage?.id;
  }

  // --- CRUD Étudiants ---
  saveEtudiant(payload: { nom: string; prenom: string; email: string; motDePasse: string | null; filiere: string; niveau: string }, id?: number): Observable<any> {
    const req$ = id !== undefined
      ? this.api.update('etudiants', id, payload)
      : this.api.create('etudiants', payload);
    return req$.pipe(tap(() => this.refresh()));
  }
  deleteEtudiant(id: number): void {
    this.etudiants = this.etudiants.filter(e => e.id !== id);
    this.api.delete('etudiants', id).subscribe({ error: () => this.refresh() });
  }

  // --- CRUD Enseignants ---
  saveEnseignant(payload: { nom: string; prenom: string; email: string; motDePasse: string | null; specialite: string }, id?: number): Observable<any> {
    const req$ = id !== undefined
      ? this.api.update('enseignants', id, payload)
      : this.api.create('enseignants', payload);
    return req$.pipe(tap(() => this.refresh()));
  }
  deleteEnseignant(id: number): void {
    this.enseignants = this.enseignants.filter(e => e.id !== id);
    this.api.delete('enseignants', id).subscribe({ error: () => this.refresh() });
  }

  // --- CRUD Entreprises ---
  saveEntreprise(payload: { nom: string; adresse: string; secteur: string; contact: string }, id?: number): Observable<any> {
    const req$ = id !== undefined
      ? this.api.update('entreprises', id, payload)
      : this.api.create('entreprises', payload);
    return req$.pipe(tap(() => this.refresh()));
  }
  deleteEntreprise(id: number): void {
    this.entreprises = this.entreprises.filter(e => e.id !== id);
    this.api.delete('entreprises', id).subscribe({ error: () => this.refresh() });
  }

  // --- CRUD Stages ---
  saveStageFull(input: {
    id?: number;
    sujet: string;
    etudiantId: number | null;
    entrepriseId: number;
    dateDebut: string | null;
    dateFin: string | null;
    encadrantId?: number | null;
    previousEncadrantId?: number | null;
    statut?: 'EN_ATTENTE_AFFECTATION' | 'EN_COURS' | 'TERMINE' | 'ANNULE';
    previousStatut?: string;
  }): Observable<any> {
    const body = {
      sujet: input.sujet,
      etudiantId: input.etudiantId,
      entrepriseId: input.entrepriseId,
      dateDebut: input.dateDebut || null,
      dateFin: input.dateFin || null
    };
    const base$ = input.id !== undefined
      ? this.api.update<any>('stages', input.id, body)
      : this.api.create<any>('stages', body);

    return base$.pipe(
      switchMap(saved => {
        const stageId = saved.id;
        const needsEncadrant = input.encadrantId != null && input.encadrantId !== input.previousEncadrantId;
        return needsEncadrant
          ? this.api.put<any>(`stages/${stageId}/encadrant`, { enseignantId: input.encadrantId })
          : of(saved);
      }),
      switchMap(saved => {
        const stageId = saved.id;
        const target = input.statut;
        const needsStatut = (target === 'TERMINE' || target === 'ANNULE') && target !== input.previousStatut;
        return needsStatut
          ? this.api.patch<any>(`stages/${stageId}/statut`, { statut: target })
          : of(saved);
      }),
      tap(() => this.refresh())
    );
  }
  deleteStage(id: number): void {
    this.stages = this.stages.filter(s => s.id !== id);
    this.api.delete('stages', id).subscribe({ error: () => this.refresh() });
  }

  // --- Affectation ---
  affecterStageEncadrant(stageId: number, enseignantId: number): Observable<any> {
    return this.api.put(`stages/${stageId}/encadrant`, { enseignantId }).pipe(tap(() => this.refresh()));
  }

  // --- Réunions ---
  addReunion(item: { stagiaire: string; dateIso: string; lieu?: string; objet: string }): Observable<any> {
    const stageId = this.resolveStageId(item.stagiaire);
    if (!stageId) return of(null);
    return this.api.create(`stages/${stageId}/reunions`, {
      date: item.dateIso,
      lieu: item.lieu || 'Salle IIT / Visio',
      compteRendu: item.objet
    }).pipe(tap(() => this.refresh()));
  }
  deleteReunion(id: number): void {
    this.reunions = this.reunions.filter(r => r.id !== id);
    this.api.delete('reunions', id).subscribe({ error: () => this.refresh() });
  }

  // --- Observations & Recommandations ---
  addObservation(item: { etudiant: string; message: string; reunionId?: number | null }): Observable<any> {
    const stageId = this.resolveStageId(item.etudiant);
    if (!stageId) return of(null);
    return this.api.create(`stages/${stageId}/observations`, {
      texte: item.message,
      reunionId: item.reunionId ?? null
    }).pipe(tap(() => this.refresh()));
  }
  deleteObservation(id: number): void {
    this.observations = this.observations.filter(o => o.id !== id);
    this.api.delete('observations', id).subscribe({ error: () => this.refresh() });
  }
  addRecommandation(observationId: number, texte: string): Observable<any> {
    return this.api.create(`observations/${observationId}/recommandations`, { texte }).pipe(tap(() => this.refresh()));
  }
  deleteRecommandation(observationId: number, recommandationId: number): void {
    this.api.delete(`observations/${observationId}/recommandations`, recommandationId).subscribe({
      next: () => this.refresh(),
      error: () => this.refresh()
    });
  }

  // --- Étapes & Validations ---
  addEtape(etudiantNom: string, libelle: string): Observable<any> {
    const stageId = this.resolveStageId(etudiantNom);
    if (!stageId) return of(null);
    return this.api.create(`stages/${stageId}/etapes`, { libelle }).pipe(tap(() => this.refresh()));
  }
  validerEtape(id: number): void {
    this.api.patch(`etapes/${id}/validation`, {}).subscribe({
      next: () => this.refresh()
    });
  }
  deleteEtape(id: number): void {
    this.validations = this.validations.filter(v => v.id !== id);
    this.api.delete('etapes', id).subscribe({ error: () => this.refresh() });
  }

  // --- Avancements ---
  addAvancement(description: string, pourcentage: number): Observable<any> {
    const stageId = this.resolveStageId();
    if (!stageId) return of(null);
    return this.api.create(`stages/${stageId}/avancements`, {
      description,
      pourcentage
    }).pipe(tap(() => this.refresh()));
  }
  deleteAvancement(id: number): void {
    this.avancements = this.avancements.filter(a => a.id !== id);
    this.api.delete('avancements', id).subscribe({ error: () => this.refresh() });
  }

  // --- Livrables ---
  addLivrable(item: { titre: string; lien: string; avancementId?: number | null }): Observable<any> {
    const stageId = this.resolveStageId();
    if (!stageId) return of(null);
    return this.api.create(`stages/${stageId}/livrables`, {
      titre: item.titre,
      lien: this.api.sanitizeExternalUrl(item.lien),
      avancementId: item.avancementId ?? null
    }).pipe(tap(() => this.refresh()));
  }
  uploadLivrableFile(titre: string, file: File, avancementId?: number | null): Observable<any> {
    const stageId = this.resolveStageId();
    if (!stageId) return of(null);
    const fd = new FormData();
    fd.append('titre', titre);
    if (avancementId != null) fd.append('avancementId', String(avancementId));
    fd.append('fichier', file);
    return this.api.upload(`stages/${stageId}/livrables/fichier`, fd).pipe(tap(() => this.refresh()));
  }
  downloadLivrable(livrable: Livrable): void {
    this.api.download(`livrables/${livrable.id}/telecharger`).subscribe({
      next: blob => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = livrable.nomFichier || `${livrable.titre}.bin`;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        URL.revokeObjectURL(url);
      }
    });
  }
  deleteLivrable(id: number): void {
    this.livrables = this.livrables.filter(l => l.id !== id);
    this.api.delete('livrables', id).subscribe({ error: () => this.refresh() });
  }

  // --- Offres & Candidatures ---
  addOffre(payload: { titre: string; description: string; dateLimite: string; entrepriseId: number }): Observable<any> {
    return this.api.create('offres', payload).pipe(tap(() => this.refresh()));
  }
  fermerOffre(id: number): Observable<any> {
    return this.api.patch(`offres/${id}/fermeture`, {}).pipe(tap(() => this.refresh()));
  }
  deleteOffre(id: number): void {
    this.offres = this.offres.filter(o => o.id !== id);
    this.api.delete('offres', id).subscribe({ error: () => this.refresh() });
  }
  postulerOffre(offreId: number, lienCV: string): Observable<any> {
    const etudiantId = this.auth.currentUser?.id;
    if (!etudiantId) return of(null);
    return this.api.create('candidatures', {
      etudiantId,
      offreId,
      lienCV: this.api.sanitizeExternalUrl(lienCV)
    }).pipe(tap(() => this.refresh()));
  }
  validerCandidature(id: number): Observable<any> {
    return this.api.patch(`candidatures/${id}/validation`, {}).pipe(tap(() => this.refresh()));
  }
  refuserCandidature(id: number): Observable<any> {
    return this.api.patch(`candidatures/${id}/refus`, {}).pipe(tap(() => this.refresh()));
  }
}
