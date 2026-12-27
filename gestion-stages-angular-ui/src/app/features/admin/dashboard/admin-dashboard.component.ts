import { Component } from '@angular/core';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-admin-dashboard',
  template: `
    <app-page-header
      kicker="Portail des stages"
      title="Pilotez les stages"
      subtitle="Suivez les dossiers, les affectations et les entreprises d'accueil.">
      <a routerLink="/admin/offres" class="btn-primary-sp">
        <i class="bi bi-megaphone"></i> Offres &amp; Candidatures
      </a>
    </app-page-header>

    <app-hero-banner
      kicker="VUE D'ENSEMBLE"
      title="Les stages en un coup d'œil"
      description="Retrouvez les dossiers actifs et repérez les stages qui n'ont pas encore d'encadrant."
      ctaLabel="Voir les statistiques"
      ctaLink="/admin/statistiques">
    </app-hero-banner>

    <div class="kpi-grid-4">
      <app-kpi-card icon="bi-briefcase" color="purple" label="Stages enregistrés" [value]="total" hint="Tous statuts confondus"></app-kpi-card>
      <app-kpi-card icon="bi-clock" color="blue" label="Stages en cours" [value]="enCours" [hint]="'Sur ' + total + ' stages enregistrés'"></app-kpi-card>
      <app-kpi-card icon="bi-person" color="amber" label="Sans encadrant" [value]="sansEncadrantCount" hint="Affectations à compléter"></app-kpi-card>
      <app-kpi-card icon="bi-check2" color="green" label="Stages terminés" [value]="termines" hint="Dossiers clôturés"></app-kpi-card>
    </div>

    <div style="display: grid; grid-template-columns: 2fr 1fr; gap: 20px;">
      <div class="card-sp">
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px;">
          <div>
            <h3 style="font-size: 16px; font-weight: 700;">Stages récents</h3>
            <p class="kpi-label" style="font-size: 12px;">Derniers dossiers mis à jour</p>
          </div>
          <a routerLink="/admin/stages" class="btn-outline-sp" style="padding: 7px 12px; font-size: 13px;">
            Tous les stages <i class="bi bi-arrow-right"></i>
          </a>
        </div>
        <table class="table-sp">
          <thead>
            <tr>
              <th>Étudiant</th>
              <th>Entreprise</th>
              <th>Encadrant</th>
              <th>Statut</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let s of data.stages.slice(0, 4)">
              <td><strong>{{ s.etudiant || 'Non affecté' }}</strong></td>
              <td>{{ s.entreprise }}</td>
              <td [style.color]="s.encadrant ? 'inherit' : '#667085'">{{ s.encadrant || 'Non affecté' }}</td>
              <td><app-status-badge [label]="s.statut"></app-status-badge></td>
            </tr>
            <tr *ngIf="!data.stages.length">
              <td colspan="4" style="color: #667085;">Aucun stage enregistré pour le moment.</td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="card-sp" style="display: flex; flex-direction: column; justify-content: space-between;">
        <div>
          <h3 style="font-size: 16px; font-weight: 700;">Affectations à faire</h3>
          <p class="kpi-label" style="font-size: 12px; margin-bottom: 16px;">Stages sans encadrant</p>

          <div style="display: flex; flex-direction: column; gap: 12px;">
            <a *ngFor="let s of stagesSansEncadrant; let last = last"
               [routerLink]="['/admin/stages', s.id, 'modifier']"
               [style.border-bottom]="last ? 'none' : '1px solid #EAECF0'"
               style="display: flex; align-items: center; justify-content: space-between; text-decoration: none; color: inherit; padding: 10px 0;">
              <div style="display: flex; align-items: center; gap: 10px;">
                <div class="avatar-soft"><i class="bi bi-person"></i></div>
                <div>
                  <div style="font-size: 14px; font-weight: 600;">{{ s.etudiant || s.titre }}</div>
                  <div style="font-size: 12px; color: #667085;">{{ s.entreprise }}</div>
                </div>
              </div>
              <i class="bi bi-chevron-right" style="color: #98A2B3;"></i>
            </a>
            <div *ngIf="!stagesSansEncadrant.length" style="font-size: 13px; color: #667085;">
              Tous les stages ouverts ont un encadrant.
            </div>
          </div>
        </div>

        <a routerLink="/admin/stages"
           style="margin-top: 16px; color: #5B46E5; font-size: 13px; font-weight: 600; text-decoration: none;">
          Gérer les stages <i class="bi bi-arrow-right"></i>
        </a>
      </div>
    </div>
  `
})
export class AdminDashboardComponent {
  constructor(public data: StageDataService) {}

  get total(): number {
    return this.data.statistiques?.total ?? this.data.stages.length;
  }

  get enCours(): number {
    return this.data.statistiques?.enCours ?? this.data.stages.filter(s => s.statut === 'En cours').length;
  }

  get termines(): number {
    return this.data.statistiques?.termines ?? this.data.stages.filter(s => s.statut === 'Terminé').length;
  }

  get sansEncadrantCount(): number {
    return this.data.statistiques?.sansEncadrant ?? this.stagesSansEncadrant.length;
  }

  get stagesSansEncadrant() {
    return this.data.stages.filter(s => !s.encadrant && s.statut !== 'Terminé' && s.statut !== 'Annulé').slice(0, 3);
  }
}
