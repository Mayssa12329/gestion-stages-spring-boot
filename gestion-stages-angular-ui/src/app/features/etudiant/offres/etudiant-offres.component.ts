import { Component } from '@angular/core';
import { OffreStage } from '../../../core/models/stage.models';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-etudiant-offres',
  template: `
    <app-page-header
      kicker="Mon stage"
      title="Offres de stage & Candidatures"
      subtitle="Consultez les offres ouvertes, postulez avec votre lien CV et suivez le statut de vos candidatures.">
    </app-page-header>

    <div *ngIf="error" style="background: #FEF3F2; color: #B42318; border: 1px solid #FECDCA; border-radius: 8px; padding: 10px 12px; font-size: 13px; margin-bottom: 16px;">
      <i class="bi bi-exclamation-circle"></i> {{ error }}
    </div>
    <div *ngIf="success" class="info-banner" style="margin-bottom: 16px;">
      <i class="bi bi-check2"></i> {{ success }}
    </div>

    <div style="display: grid; grid-template-columns: 1.5fr 1fr; gap: 20px; align-items: start; margin-bottom: 24px;">
      <div class="card-sp">
        <h3 style="font-size: 16px; font-weight: 700; margin-bottom: 12px;">Offres disponibles</h3>
        <div style="display: flex; flex-direction: column; gap: 12px;">
          <div *ngFor="let o of offresOuvertes" style="border: 1px solid #EAECF0; border-radius: 12px; padding: 14px;">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px;">
              <strong>{{ o.titre }}</strong>
              <span style="font-size: 12px; color: #667085;">Limite : {{ o.dateLimite }}</span>
            </div>
            <div style="font-size: 12px; color: #5B46E5; font-weight: 600; margin-bottom: 6px;">
              <i class="bi bi-building"></i> {{ o.entreprise }}
            </div>
            <p style="font-size: 13px; color: #475467; margin-bottom: 10px;">{{ o.description || 'Aucune description complémentaire.' }}</p>
            <button type="button" class="btn-outline-sp" style="padding: 5px 12px; font-size: 12px;"
                    (click)="selectedOffreId = o.id">
              <i class="bi bi-send"></i> Choisir cette offre
            </button>
          </div>
          <div *ngIf="!offresOuvertes.length" style="font-size: 13px; color: #667085;">
            Aucune offre ouverte pour le moment.
          </div>
        </div>
      </div>

      <div class="card-sp">
        <h3 style="font-size: 16px; font-weight: 700;">Postuler à une offre</h3>
        <p class="kpi-label" style="font-size: 12px; margin-bottom: 16px; padding-bottom: 12px; border-bottom: 1px solid #EAECF0;">
          Déposez votre candidature
        </p>

        <form (ngSubmit)="postuler()">
          <div class="form-group">
            <label class="form-label">Offre *</label>
            <select class="form-control-sp" [(ngModel)]="selectedOffreId" name="offreId" required>
              <option [ngValue]="null" disabled>Sélectionner une offre</option>
              <option *ngFor="let o of offresOuvertes" [ngValue]="o.id">{{ o.titre }} ({{ o.entreprise }})</option>
            </select>
          </div>

          <div class="form-group">
            <label class="form-label">Lien vers votre CV *</label>
            <input type="url" class="form-control-sp" [(ngModel)]="lienCV" name="lienCV" required
                   placeholder="https://drive.google.com/mon-cv.pdf">
          </div>

          <button type="submit" class="btn-primary-sp" style="width: 100%; justify-content: center;">
            <i class="bi bi-send"></i> Envoyer ma candidature
          </button>
        </form>
      </div>
    </div>

    <div class="card-sp">
      <h3 style="font-size: 16px; font-weight: 700; margin-bottom: 12px;">Mes candidatures</h3>
      <table class="table-sp">
        <thead>
          <tr>
            <th>Offre</th>
            <th>Date</th>
            <th>CV</th>
            <th>Statut</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let c of data.candidatures">
            <td><strong>{{ c.offre }}</strong></td>
            <td>{{ c.dateCandidature }}</td>
            <td>
              <a [href]="c.lienCV" target="_blank" rel="noopener noreferrer" style="color: #5B46E5; text-decoration: none;">
                <i class="bi bi-link-45deg"></i> {{ c.lienCV }}
              </a>
            </td>
            <td><app-status-badge [label]="c.statut === 'ACCEPTEE' ? 'Validée' : c.statut === 'REFUSEE' ? 'Annulé' : 'À valider'"></app-status-badge></td>
          </tr>
          <tr *ngIf="!data.candidatures.length">
            <td colspan="4" style="color: #667085;">Vous n'avez encore envoyé aucune candidature.</td>
          </tr>
        </tbody>
      </table>
    </div>
  `
})
export class EtudiantOffresComponent {
  selectedOffreId: number | null = null;
  lienCV = '';
  error = '';
  success = '';

  constructor(public data: StageDataService) {}

  get offresOuvertes(): OffreStage[] {
    return this.data.offres.filter(o => o.statut === 'OUVERTE');
  }

  postuler(): void {
    this.error = '';
    this.success = '';
    if (!this.selectedOffreId || !this.lienCV.trim()) {
      this.error = 'Veuillez sélectionner une offre et indiquer le lien de votre CV.';
      return;
    }
    this.data.postulerOffre(this.selectedOffreId, this.lienCV.trim()).subscribe({
      next: () => {
        this.lienCV = '';
        this.success = 'Votre candidature a été enregistrée.';
      },
      error: (err) => {
        this.error = err?.error?.detail || err?.error?.erreur || 'Candidature impossible.';
      }
    });
  }
}
