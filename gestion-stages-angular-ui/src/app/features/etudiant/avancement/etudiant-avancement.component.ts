import { Component } from '@angular/core';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-etudiant-avancement',
  template: `
    <app-page-header
      kicker="Mon stage"
      title="Mon avancement"
      subtitle="Suivez la progression globale de votre stage et déclarez vos nouvelles avancées.">
    </app-page-header>

    <div class="card-sp" style="margin-bottom: 20px;">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px;">
        <strong>Progression globale</strong>
        <strong style="color: #5B46E5;">{{ globalPct }} %</strong>
      </div>
      <div class="progress-track" style="height: 10px;">
        <div class="progress-fill" [style.width.%]="globalPct" style="background: #5B46E5;"></div>
      </div>
    </div>

    <div style="display: grid; grid-template-columns: 1.4fr 1fr; gap: 20px; align-items: start;">
      <div style="display: flex; flex-direction: column; gap: 20px;">
        <div class="card-sp">
          <h3 style="font-size: 16px; font-weight: 700; margin-bottom: 12px;">Étapes du stage</h3>
          <table class="table-sp">
            <thead>
              <tr>
                <th>Étape</th>
                <th>Date de validation</th>
                <th>Statut</th>
              </tr>
            </thead>
            <tbody>
              <tr *ngFor="let e of data.validations">
                <td><strong>{{ e.etape }}</strong></td>
                <td>{{ e.dateDeclaration }}</td>
                <td><app-status-badge [label]="e.statut"></app-status-badge></td>
              </tr>
              <tr *ngIf="!data.validations.length">
                <td colspan="3" style="color: #667085;">Aucune étape définie par votre encadrant pour le moment.</td>
              </tr>
            </tbody>
          </table>
        </div>

        <div class="card-sp">
          <h3 style="font-size: 16px; font-weight: 700; margin-bottom: 12px;">Historique des avancées</h3>
          <table class="table-sp">
            <thead>
              <tr>
                <th>Description</th>
                <th>Progression</th>
                <th>Date</th>
                <th style="text-align: right;">Action</th>
              </tr>
            </thead>
            <tbody>
              <tr *ngFor="let a of data.avancements">
                <td><strong>{{ a.description }}</strong></td>
                <td>{{ a.pourcentage }} %</td>
                <td>{{ a.date }}</td>
                <td style="text-align: right;">
                  <button type="button" class="btn-icon btn-icon-danger" title="Supprimer" (click)="data.deleteAvancement(a.id)">
                    <i class="bi bi-trash3"></i>
                  </button>
                </td>
              </tr>
              <tr *ngIf="!data.avancements.length">
                <td colspan="4" style="color: #667085;">Aucune avancée déclarée pour le moment.</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <div class="card-sp">
        <h3 style="font-size: 16px; font-weight: 700;">Déclarer une avancée</h3>
        <p class="kpi-label" style="font-size: 12px; margin-bottom: 18px; padding-bottom: 12px; border-bottom: 1px solid #EAECF0;">
          Enregistrer votre progression pour votre encadrant
        </p>

        <div *ngIf="error" style="background: #FEF3F2; color: #B42318; border: 1px solid #FECDCA; border-radius: 8px; padding: 10px 12px; font-size: 13px; margin-bottom: 14px;">
          <i class="bi bi-exclamation-circle"></i> {{ error }}
        </div>

        <form (ngSubmit)="submit()">
          <div class="form-group">
            <label class="form-label">Pourcentage d'avancement (0 - 100) *</label>
            <input type="number" min="0" max="100" class="form-control-sp" [(ngModel)]="pourcentage" name="pourcentage" required>
          </div>
          <div class="form-group">
            <label class="form-label">Résumé des travaux *</label>
            <textarea rows="4" class="form-control-sp" [(ngModel)]="description" name="description" required
                      placeholder="Décrivez ce que vous avez accompli..."></textarea>
          </div>
          <button type="submit" class="btn-primary-sp" style="width: 100%; justify-content: center;">
            <i class="bi bi-check2-circle"></i> Enregistrer l'avancée
          </button>
        </form>

        <div *ngIf="saved" class="info-banner" style="margin-top: 14px; margin-bottom: 0;">
          <i class="bi bi-check2"></i> Votre avancée a été enregistrée.
        </div>
      </div>
    </div>
  `
})
export class EtudiantAvancementComponent {
  description = '';
  pourcentage = 50;
  saved = false;
  error = '';

  constructor(public data: StageDataService) {}

  get globalPct(): number {
    if (!this.data.avancements.length) return 0;
    return Math.max(...this.data.avancements.map(a => a.pourcentage));
  }

  submit(): void {
    this.error = '';
    this.saved = false;
    if (!this.description.trim()) {
      this.error = 'Veuillez décrire votre avancée.';
      return;
    }
    this.data.addAvancement(this.description.trim(), Number(this.pourcentage)).subscribe({
      next: () => {
        this.description = '';
        this.saved = true;
      },
      error: (err) => {
        this.error = err?.error?.detail || err?.error?.erreur || 'Enregistrement impossible.';
      }
    });
  }
}
