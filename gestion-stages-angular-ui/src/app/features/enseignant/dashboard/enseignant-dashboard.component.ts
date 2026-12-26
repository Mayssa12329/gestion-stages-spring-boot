import { Component } from '@angular/core';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-enseignant-dashboard',
  template: `
    <app-page-header
      kicker="Portail des stages"
      title="Suivi des étudiants"
      subtitle="Retrouvez vos stagiaires, leurs avancées et vos rendez-vous à venir.">
      <a routerLink="/enseignant/reunions" class="btn-primary-sp">
        <i class="bi bi-calendar-plus"></i> Planifier une réunion
      </a>
    </app-page-header>

    <app-hero-banner
      kicker="VUE D'ENSEMBLE"
      title="Les étapes à valider"
      description="Consultez les avancées déclarées par vos stagiaires avant de valider leurs étapes."
      ctaLabel="Examiner les étapes"
      ctaLink="/enseignant/validations">
    </app-hero-banner>

    <div class="kpi-grid-4">
      <app-kpi-card icon="bi-people" color="purple" label="Étudiants suivis" [value]="data.etudiants.length" hint="Stagiaires qui vous sont affectés"></app-kpi-card>
      <app-kpi-card icon="bi-calendar-event" color="blue" label="Réunions prévues" [value]="prevues.length" hint="À venir"></app-kpi-card>
      <app-kpi-card icon="bi-clock" color="amber" label="Étapes à valider" [value]="aValiderCount" hint="Déclarations en attente"></app-kpi-card>
      <app-kpi-card icon="bi-check2" color="green" label="Étapes validées" [value]="valideesCount" hint="Depuis le début du semestre"></app-kpi-card>
    </div>

    <div style="display: grid; grid-template-columns: 2fr 1fr; gap: 20px;">
      <div class="card-sp">
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px;">
          <div>
            <h3 style="font-size: 16px; font-weight: 700;">Mes stagiaires</h3>
            <p class="kpi-label" style="font-size: 12px;">Dernières étapes déclarées</p>
          </div>
          <a routerLink="/enseignant/etudiants" class="btn-outline-sp" style="padding: 7px 12px; font-size: 13px;">
            Tous mes étudiants <i class="bi bi-arrow-right"></i>
          </a>
        </div>
        <table class="table-sp">
          <thead>
            <tr>
              <th>Étudiant</th>
              <th>Étape</th>
              <th>Date</th>
              <th>Statut</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let v of data.validations.slice(0, 4)">
              <td><strong>{{ v.etudiant }}</strong></td>
              <td>{{ v.etape }}</td>
              <td>{{ v.dateDeclaration }}</td>
              <td><app-status-badge [label]="v.statut"></app-status-badge></td>
            </tr>
            <tr *ngIf="!data.validations.length">
              <td colspan="4" style="color: #667085;">Aucune étape enregistrée pour le moment.</td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="card-sp" style="display: flex; flex-direction: column; justify-content: space-between;">
        <div>
          <h3 style="font-size: 16px; font-weight: 700;">Réunions à venir</h3>
          <p class="kpi-label" style="font-size: 12px; margin-bottom: 16px;">Votre agenda de suivi</p>

          <div style="display: flex; flex-direction: column; gap: 12px;">
            <a *ngFor="let r of prevues.slice(0, 3); let last = last"
               routerLink="/enseignant/reunions"
               [style.border-bottom]="last ? 'none' : '1px solid #EAECF0'"
               style="display: flex; align-items: center; justify-content: space-between; text-decoration: none; color: inherit; padding: 10px 0;">
              <div style="display: flex; align-items: center; gap: 10px;">
                <div class="avatar-soft"><i class="bi bi-calendar-event"></i></div>
                <div>
                  <div style="font-size: 14px; font-weight: 600;">Point avec {{ r.stagiaire }}</div>
                  <div style="font-size: 12px; color: #667085;">{{ r.dateHeure }}</div>
                </div>
              </div>
              <i class="bi bi-chevron-right" style="color: #98A2B3;"></i>
            </a>
            <div *ngIf="!prevues.length" style="font-size: 13px; color: #667085;">
              Aucune réunion prévue.
            </div>
          </div>
        </div>

        <a routerLink="/enseignant/reunions"
           style="margin-top: 16px; color: #5B46E5; font-size: 13px; font-weight: 600; text-decoration: none;">
          Voir les réunions <i class="bi bi-arrow-right"></i>
        </a>
      </div>
    </div>
  `
})
export class EnseignantDashboardComponent {
  constructor(public data: StageDataService) {}

  get prevues() {
    return this.data.reunions.filter(r => r.statut === 'Prévue');
  }
  get aValiderCount(): number {
    return this.data.validations.filter(v => v.statut === 'À valider').length;
  }
  get valideesCount(): number {
    return this.data.validations.filter(v => v.statut === 'Validée').length;
  }
}
