import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ApiService } from '../../../core/services/api.service';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-admin-stage-form',
  template: `
    <app-page-header
      kicker="Administration / Stages"
      title="Configurer le stage"
      subtitle="Modifiez le sujet, la période, l'encadrant ou le statut du stage généré depuis la candidature acceptée.">
    </app-page-header>

    <div class="card-sp" style="max-width: 720px;">
      <div *ngIf="error" style="background: #FEF3F2; color: #B42318; border: 1px solid #FECDCA; border-radius: 8px; padding: 10px 12px; font-size: 13px; margin-bottom: 14px;">
        <i class="bi bi-exclamation-circle"></i> {{ error }}
      </div>

      <!-- Origine immuable (Candidature / Offre / Étudiant / Entreprise) -->
      <div style="background: #F9FAFB; border: 1px solid #EAECF0; border-radius: 10px; padding: 14px; margin-bottom: 18px;">
        <div style="font-size: 12px; font-weight: 700; color: #5B46E5; margin-bottom: 8px;">
          <i class="bi bi-link-45deg"></i> Origine du stage (verrouillée)
        </div>
        <div class="form-grid-2" style="font-size: 13px; row-gap: 8px;">
          <div><span style="color: #667085;">Étudiant :</span> <strong>{{ etudiantNom || '—' }}</strong></div>
          <div><span style="color: #667085;">Entreprise :</span> <strong>{{ entrepriseNom || '—' }}</strong></div>
          <div *ngIf="candidatureId"><span style="color: #667085;">Candidature :</span> <strong>#{{ candidatureId }}</strong></div>
          <div *ngIf="offreTitre"><span style="color: #667085;">Offre :</span> <strong>{{ offreTitre }}</strong></div>
        </div>
      </div>

      <form (ngSubmit)="save()">
        <div class="form-group">
          <label class="form-label">Sujet / Titre *</label>
          <input type="text" class="form-control-sp" [(ngModel)]="sujet" name="sujet" required placeholder="Ex. Développement web">
        </div>

        <div class="form-grid-2">
          <div class="form-group">
            <label class="form-label">Date de début</label>
            <input type="date" class="form-control-sp" [(ngModel)]="dateDebut" name="dateDebut">
          </div>
          <div class="form-group">
            <label class="form-label">Date de fin</label>
            <input type="date" class="form-control-sp" [(ngModel)]="dateFin" name="dateFin">
          </div>
        </div>

        <div class="form-grid-2">
          <div class="form-group">
            <label class="form-label">Encadrant pédagogique</label>
            <select class="form-control-sp" [(ngModel)]="encadrantId" name="encadrantId">
              <option [ngValue]="null">Non affecté</option>
              <option *ngFor="let ens of data.enseignants" [ngValue]="ens.id">{{ ens.nom }} ({{ ens.specialite }})</option>
            </select>
          </div>
          <div class="form-group">
            <label class="form-label">Statut</label>
            <select class="form-control-sp" [(ngModel)]="statut" name="statut">
              <option value="EN_ATTENTE_AFFECTATION">À affecter</option>
              <option value="EN_COURS">En cours</option>
              <option value="TERMINE">Terminé</option>
              <option value="ANNULE">Annulé</option>
            </select>
            <div class="form-hint">Affecter un encadrant passe automatiquement le stage « En cours ».</div>
          </div>
        </div>

        <div class="form-actions">
          <a routerLink="/admin/stages" class="btn-outline-sp">Annuler</a>
          <button type="submit" class="btn-primary-sp" [disabled]="saving">
            <i class="bi bi-check2"></i> {{ saving ? 'Enregistrement...' : 'Enregistrer' }}
          </button>
        </div>
      </form>
    </div>
  `
})
export class AdminStageFormComponent implements OnInit {
  editId?: number;
  saving = false;
  error = '';

  sujet = '';
  dateDebut = '';
  dateFin = '';
  etudiantId: number | null = null;
  etudiantNom = '';
  entrepriseId: number | null = null;
  entrepriseNom = '';
  candidatureId: number | null = null;
  offreTitre = '';
  encadrantId: number | null = null;
  previousEncadrantId: number | null = null;
  statut: 'EN_ATTENTE_AFFECTATION' | 'EN_COURS' | 'TERMINE' | 'ANNULE' = 'EN_ATTENTE_AFFECTATION';
  previousStatut?: string;

  constructor(
    public data: StageDataService,
    private readonly api: ApiService,
    private readonly route: ActivatedRoute,
    private readonly router: Router
  ) {}

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (!idParam) {
      this.router.navigate(['/admin/stages']);
      return;
    }
    this.editId = Number(idParam);
    this.api.get<any>('stages', this.editId).subscribe({
      next: s => {
        this.sujet = s.sujet || '';
        this.dateDebut = s.dateDebut || '';
        this.dateFin = s.dateFin || '';
        this.etudiantId = s.etudiantId ?? null;
        this.etudiantNom = s.etudiant || '';
        this.entrepriseId = s.entrepriseId ?? null;
        this.entrepriseNom = s.entreprise || '';
        this.candidatureId = s.candidatureId ?? null;
        this.offreTitre = s.offreTitre || '';
        this.encadrantId = s.encadrantId ?? null;
        this.previousEncadrantId = s.encadrantId ?? null;
        this.statut = s.statut || 'EN_ATTENTE_AFFECTATION';
        this.previousStatut = s.statut;
      },
      error: () => {
        this.error = 'Impossible de charger les informations du stage.';
      }
    });
  }

  save(): void {
    this.error = '';
    if (!this.sujet.trim() || !this.entrepriseId) {
      this.error = 'Veuillez renseigner le sujet du stage.';
      return;
    }
    if ((this.dateDebut && !this.dateFin) || (!this.dateDebut && this.dateFin)) {
      this.error = 'Veuillez renseigner à la fois la date de début et la date de fin.';
      return;
    }
    this.saving = true;
    this.data.saveStageFull({
      id: this.editId,
      sujet: this.sujet.trim(),
      etudiantId: this.etudiantId,
      entrepriseId: this.entrepriseId,
      dateDebut: this.dateDebut || null,
      dateFin: this.dateFin || null,
      encadrantId: this.encadrantId,
      previousEncadrantId: this.previousEncadrantId,
      statut: this.statut,
      previousStatut: this.previousStatut
    }).subscribe({
      next: () => {
        this.saving = false;
        this.router.navigate(['/admin/stages']);
      },
      error: (err) => {
        this.saving = false;
        this.error = err?.error?.detail || err?.error?.erreur || 'Enregistrement impossible. Vérifiez les données saisies.';
      }
    });
  }
}
