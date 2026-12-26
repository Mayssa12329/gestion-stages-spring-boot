import { Component } from '@angular/core';
import { Stage } from '../../../core/models/stage.models';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-etudiant-dashboard',
  template: `
    <app-page-header
      kicker="Portail des stages"
      title="Mon tableau de bord"
      subtitle="Suivez vos étapes, partagez vos livrables et consultez les retours de votre encadrant.">
      <a routerLink="/etudiant/avancement" class="btn-primary-sp">
        <i class="bi bi-plus-lg"></i> Déclarer mon avancement
      </a>
    </app-page-header>

    <app-hero-banner
      kicker="MON STAGE"
      [title]="stage ? (stage.titre + ' chez ' + stage.entreprise) : 'Aucun stage actif'"
      [description]="stage ? ('Encadrant : ' + (stage.encadrant || 'Non affecté') + ' · ' + stage.periode) : 'Votre dossier de stage apparaîtra ici dès sa création.'"
      ctaLabel="Voir les informations du stage"
      ctaLink="/etudiant/stage">
    </app-hero-banner>

    <div class="kpi-grid-4">
      <app-kpi-card icon="bi-check2" color="green" label="Étapes validées" [value]="valideesCount + ' / ' + data.validations.length" hint="Progression validée"></app-kpi-card>
      <app-kpi-card icon="bi-clock" color="amber" label="Étapes en attente" [value]="enAttenteCount" hint="En attente de validation"></app-kpi-card>
      <app-kpi-card icon="bi-file-earmark-text" color="purple" label="Livrables partagés" [value]="data.livrables.length" hint="Liens déposés"></app-kpi-card>
      <app-kpi-card icon="bi-calendar-event" color="blue" label="Prochaine réunion" [value]="nextReunionDate" [hint]="nextReunionHint"></app-kpi-card>
    </div>

    <div style="display: grid; grid-template-columns: 2fr 1fr; gap: 20px;">
      <div class="card-sp">
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px;">
          <div>
            <h3 style="font-size: 16px; font-weight: 700;">Mon avancement</h3>
            <p class="kpi-label" style="font-size: 12px;">Statut des étapes de votre stage</p>
          </div>
          <a routerLink="/etudiant/livrables" class="btn-outline-sp" style="padding: 7px 12px; font-size: 13px;">
            Mes livrables <i class="bi bi-arrow-right"></i>
          </a>
        </div>
        <table class="table-sp">
          <thead>
            <tr>
              <th>Étape</th>
              <th>Date</th>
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
              <td colspan="3" style="color: #667085;">Aucune étape définie pour votre stage.</td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="card-sp" style="display: flex; flex-direction: column; justify-content: space-between;">
        <div>
          <h3 style="font-size: 16px; font-weight: 700;">Observations</h3>
          <p class="kpi-label" style="font-size: 12px; margin-bottom: 16px;">Retours de votre encadrant</p>

          <div style="display: flex; flex-direction: column; gap: 12px;">
            <a *ngFor="let o of data.observations.slice(0, 3); let last = last"
               routerLink="/etudiant/observations"
               [style.border-bottom]="last ? 'none' : '1px solid #EAECF0'"
               style="display: flex; align-items: center; justify-content: space-between; text-decoration: none; color: inherit; padding: 10px 0;">
              <div style="display: flex; align-items: center; gap: 10px;">
                <div class="avatar-soft"><i class="bi bi-chat-left-text"></i></div>
                <div>
                  <div style="font-size: 14px; font-weight: 600;">{{ o.titre }}</div>
                  <div style="font-size: 12px; color: #667085;">{{ o.date }} · {{ o.auteur }}</div>
                </div>
              </div>
              <i class="bi bi-chevron-right" style="color: #98A2B3;"></i>
            </a>
            <div *ngIf="!data.observations.length" style="font-size: 13px; color: #667085;">
              Aucune observation publiée.
            </div>
          </div>
        </div>

        <a routerLink="/etudiant/observations"
           style="margin-top: 16px; color: #5B46E5; font-size: 13px; font-weight: 600; text-decoration: none;">
          Toutes les observations <i class="bi bi-arrow-right"></i>
        </a>
      </div>
    </div>
  `
})
export class EtudiantDashboardComponent {
  constructor(public data: StageDataService) {}

  get stage(): Stage | undefined {
    return this.data.activeStage;
  }

  get valideesCount(): number {
    return this.data.validations.filter(v => v.statut === 'Validée').length;
  }

  get enAttenteCount(): number {
    return this.data.validations.filter(v => v.statut === 'À valider').length;
  }

  get nextReunionDate(): string {
    const next = this.data.reunions.find(r => r.statut === 'Prévue');
    return next ? next.dateHeure : 'Aucune';
  }

  get nextReunionHint(): string {
    const next = this.data.reunions.find(r => r.statut === 'Prévue');
    return next ? next.objet : 'Aucune réunion planifiée';
  }
}
