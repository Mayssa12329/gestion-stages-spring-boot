import { Component } from '@angular/core';
import { OffreStage } from '../../../core/models/stage.models';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-admin-offres',
  template: `
    <app-page-header
      kicker="Administration"
      title="Offres de stage & Candidatures"
      subtitle="Les offres publiées ici permettent aux étudiants de postuler. Valider une candidature crée automatiquement un dossier dans « Stages ».">
    </app-page-header>

    <div class="kpi-grid-3">
      <app-kpi-card layout="horizontal" icon="bi-megaphone" color="purple" label="Offres publiées" [value]="data.offres.length"></app-kpi-card>
      <app-kpi-card layout="horizontal" icon="bi-inbox" color="amber" label="Candidatures en attente" [value]="enAttenteCount"></app-kpi-card>
      <app-kpi-card layout="horizontal" icon="bi-check2-circle" color="green" label="Candidatures validées" [value]="valideesCount"></app-kpi-card>
    </div>

    <div *ngIf="error" style="background: #FEF3F2; color: #B42318; border: 1px solid #FECDCA; border-radius: 8px; padding: 10px 12px; font-size: 13px; margin-bottom: 16px;">
      <i class="bi bi-exclamation-circle"></i> {{ error }}
    </div>
    <div *ngIf="success" class="info-banner" style="margin-bottom: 16px; display: flex; justify-content: space-between; align-items: center;">
      <span><i class="bi bi-check2-circle"></i> {{ success }}</span>
      <a routerLink="/admin/stages" style="color: #5B46E5; font-weight: 600; text-decoration: none;">Voir dans Stages →</a>
    </div>

    <div style="display: grid; grid-template-columns: 1.5fr 1fr; gap: 20px; align-items: start; margin-bottom: 24px;">
      <div class="card-sp">
        <h3 style="font-size: 16px; font-weight: 700; margin-bottom: 12px;">Catalogue des offres</h3>
        <table class="table-sp">
          <thead>
            <tr>
              <th>Offre</th>
              <th>Entreprise</th>
              <th>Date limite</th>
              <th>Statut</th>
              <th style="text-align: right;">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let o of data.offres">
              <td>
                <strong>{{ o.titre }}</strong>
                <div style="font-size: 12px; color: #667085;">{{ o.description }}</div>
              </td>
              <td>{{ o.entreprise }}</td>
              <td>{{ o.dateLimite }}</td>
              <td><app-status-badge [label]="o.statut === 'OUVERTE' ? 'En cours' : 'Terminé'"></app-status-badge></td>
              <td style="text-align: right;">
                <div style="display: inline-flex; gap: 6px;">
                  <button *ngIf="o.statut === 'OUVERTE'" type="button" class="btn-outline-sp"
                          style="padding: 4px 10px; font-size: 12px;" (click)="fermer(o.id)">
                    Fermer
                  </button>
                  <button type="button" class="btn-icon btn-icon-danger" title="Supprimer" (click)="toDelete = o">
                    <i class="bi bi-trash3"></i>
                  </button>
                </div>
              </td>
            </tr>
            <tr *ngIf="!data.offres.length">
              <td colspan="5" style="color: #667085;">Aucune offre publiée.</td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="card-sp">
        <h3 style="font-size: 16px; font-weight: 700;">Publier une offre</h3>
        <p class="kpi-label" style="font-size: 12px; margin-bottom: 16px; padding-bottom: 12px; border-bottom: 1px solid #EAECF0;">
          Nouvelle offre de stage
        </p>

        <form (ngSubmit)="addOffre()">
          <div class="form-group">
            <label class="form-label">Titre *</label>
            <input type="text" class="form-control-sp" [(ngModel)]="titre" name="titre" required placeholder="Ex. Stage Spring Boot / Angular">
          </div>

          <div class="form-group">
            <label class="form-label">Entreprise *</label>
            <select class="form-control-sp" [(ngModel)]="entrepriseId" name="entrepriseId" required>
              <option [ngValue]="null" disabled>Sélectionner une entreprise</option>
              <option *ngFor="let ent of data.entreprises" [ngValue]="ent.id">{{ ent.nom }}</option>
            </select>
          </div>

          <div class="form-group">
            <label class="form-label">Date limite *</label>
            <input type="date" class="form-control-sp" [(ngModel)]="dateLimite" name="dateLimite" required>
          </div>

          <div class="form-group">
            <label class="form-label">Description</label>
            <textarea rows="3" class="form-control-sp" [(ngModel)]="description" name="description" placeholder="Détails de la mission..."></textarea>
          </div>

          <button type="submit" class="btn-primary-sp" style="width: 100%; justify-content: center;">
            <i class="bi bi-plus-lg"></i> Publier l'offre
          </button>
        </form>
      </div>
    </div>

    <div class="card-sp">
      <h3 style="font-size: 16px; font-weight: 700; margin-bottom: 12px;">Candidatures reçues</h3>
      <table class="table-sp">
        <thead>
          <tr>
            <th>Étudiant</th>
            <th>Offre</th>
            <th>CV</th>
            <th>Date</th>
            <th>Statut</th>
            <th style="text-align: right;">Décision</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let c of data.candidatures">
            <td><strong>{{ c.etudiant }}</strong></td>
            <td>{{ c.offre }}</td>
            <td>
              <a [href]="c.lienCV" target="_blank" rel="noopener noreferrer" style="color: #5B46E5; text-decoration: none;">
                <i class="bi bi-file-earmark-person"></i> Voir CV
              </a>
            </td>
            <td>{{ c.dateCandidature }}</td>
            <td><app-status-badge [label]="c.statut === 'ACCEPTEE' ? 'Validée' : c.statut === 'REFUSEE' ? 'Annulé' : 'À valider'"></app-status-badge></td>
            <td style="text-align: right;">
              <div *ngIf="c.statut === 'EN_ATTENTE'" style="display: inline-flex; gap: 6px;">
                <button type="button" class="btn-primary-sp" style="padding: 5px 10px; font-size: 12px;" (click)="valider(c.id)">
                  <i class="bi bi-check2"></i> Valider (créer stage)
                </button>
                <button type="button" class="btn-outline-sp" style="padding: 5px 10px; font-size: 12px;" (click)="refuser(c.id)">
                  Refuser
                </button>
              </div>
              <span *ngIf="c.statut !== 'EN_ATTENTE'" style="font-size: 12px; color: #667085;">Traitée</span>
            </td>
          </tr>
          <tr *ngIf="!data.candidatures.length">
            <td colspan="6" style="color: #667085;">Aucune candidature reçue.</td>
          </tr>
        </tbody>
      </table>
    </div>

    <app-confirm-dialog
      [open]="!!toDelete"
      title="Supprimer l'offre"
      [message]="'Voulez-vous vraiment supprimer l\\'offre ' + (toDelete?.titre || '') + ' ?'"
      (confirm)="confirmDelete()"
      (cancel)="toDelete = null">
    </app-confirm-dialog>
  `
})
export class AdminOffresComponent {
  titre = '';
  description = '';
  dateLimite = '';
  entrepriseId: number | null = null;
  error = '';
  success = '';
  toDelete: OffreStage | null = null;

  constructor(public data: StageDataService) {}

  get enAttenteCount(): number {
    return this.data.candidatures.filter(c => c.statut === 'EN_ATTENTE').length;
  }

  get valideesCount(): number {
    return this.data.candidatures.filter(c => c.statut === 'ACCEPTEE').length;
  }

  addOffre(): void {
    this.error = '';
    if (!this.titre.trim() || !this.entrepriseId || !this.dateLimite) {
      this.error = 'Veuillez renseigner le titre, l’entreprise et la date limite.';
      return;
    }
    this.data.addOffre({
      titre: this.titre.trim(),
      description: this.description.trim(),
      dateLimite: this.dateLimite,
      entrepriseId: this.entrepriseId
    }).subscribe({
      next: () => {
        this.titre = '';
        this.description = '';
        this.dateLimite = '';
      },
      error: (err) => { this.error = err?.error?.detail || err?.error?.erreur || 'Publication impossible.'; }
    });
  }

  fermer(id: number): void {
    this.error = '';
    this.data.fermerOffre(id).subscribe({
      error: (err) => { this.error = err?.error?.detail || err?.error?.erreur || 'Action impossible.'; }
    });
  }

  valider(id: number): void {
    this.error = '';
    this.success = '';
    this.data.validerCandidature(id).subscribe({
      next: () => { this.success = 'Candidature validée ! Un nouveau stage a été créé et est prêt à recevoir un encadrant.'; },
      error: (err) => { this.error = err?.error?.detail || err?.error?.erreur || 'Validation impossible.'; }
    });
  }

  refuser(id: number): void {
    this.error = '';
    this.data.refuserCandidature(id).subscribe({
      error: (err) => { this.error = err?.error?.detail || err?.error?.erreur || 'Refus impossible.'; }
    });
  }

  confirmDelete(): void {
    if (this.toDelete) {
      this.data.deleteOffre(this.toDelete.id);
      this.toDelete = null;
    }
  }
}
