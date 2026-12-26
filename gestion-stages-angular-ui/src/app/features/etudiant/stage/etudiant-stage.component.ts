import { Component } from '@angular/core';
import { Stage } from '../../../core/models/stage.models';
import { AuthService } from '../../../core/services/auth.service';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-etudiant-stage',
  template: `
    <app-page-header
      kicker="Mon stage"
      title="Informations du stage"
      subtitle="Consultez les détails de votre stage, votre entreprise d'accueil et votre encadrant pédagogique.">
      <a routerLink="/etudiant/avancement" class="btn-primary-sp">
        <i class="bi bi-bar-chart-line"></i> Mon avancement
      </a>
    </app-page-header>

    <div *ngIf="stage as s; else noStage" style="display: grid; grid-template-columns: 2fr 1fr; gap: 20px; align-items: start;">
      <div class="card-sp">
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;">
          <div>
            <h3 style="font-size: 18px; font-weight: 700;">{{ s.titre }}</h3>
            <p class="kpi-label" style="font-size: 13px;">Portail de suivi des stages · IIT</p>
          </div>
          <app-status-badge [label]="s.statut"></app-status-badge>
        </div>

        <div class="form-grid-2" style="padding-top: 16px; border-top: 1px solid #EAECF0;">
          <div>
            <div class="kpi-label" style="font-size: 12px;">Date de début</div>
            <strong>{{ s.dateDebut || 'Non définie' }}</strong>
          </div>
          <div>
            <div class="kpi-label" style="font-size: 12px;">Date de fin prévue</div>
            <strong>{{ s.dateFin || 'Non définie' }}</strong>
          </div>
          <div>
            <div class="kpi-label" style="font-size: 12px;">Stagiaire</div>
            <strong>{{ s.etudiant }}</strong>
          </div>
          <div>
            <div class="kpi-label" style="font-size: 12px;">E-mail</div>
            <strong>{{ auth.currentUser?.email || '—' }}</strong>
          </div>
        </div>
      </div>

      <div style="display: flex; flex-direction: column; gap: 16px;">
        <div class="card-sp">
          <div style="display: flex; align-items: center; gap: 10px; margin-bottom: 8px;">
            <div class="icon-box icon-purple"><i class="bi bi-building"></i></div>
            <div>
              <strong>{{ s.entreprise }}</strong>
              <div style="font-size: 12px; color: #667085;">Entreprise d'accueil</div>
            </div>
          </div>
        </div>

        <div class="card-sp">
          <div style="display: flex; align-items: center; gap: 10px; margin-bottom: 8px;">
            <div class="icon-box icon-blue"><i class="bi bi-mortarboard"></i></div>
            <div>
              <strong>{{ s.encadrant || 'Non affecté' }}</strong>
              <div style="font-size: 12px; color: #667085;">Encadrant pédagogique</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div *ngIf="previousStages.length" class="card-sp" style="margin-top: 20px;">
      <h3 style="font-size: 16px; font-weight: 700; margin-bottom: 12px;">Historique de mes stages</h3>
      <table class="table-sp">
        <thead>
          <tr>
            <th>Sujet</th>
            <th>Entreprise</th>
            <th>Encadrant</th>
            <th>Période</th>
            <th>Statut</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let old of previousStages">
            <td><strong>{{ old.titre }}</strong></td>
            <td>{{ old.entreprise }}</td>
            <td>{{ old.encadrant || 'Non affecté' }}</td>
            <td>{{ old.periode }}</td>
            <td><app-status-badge [label]="old.statut"></app-status-badge></td>
          </tr>
        </tbody>
      </table>
    </div>

    <ng-template #noStage>
      <div class="card-sp">
        <p style="font-size: 14px; color: #667085; margin: 0;">
          Aucun stage n'est encore enregistré pour votre compte. Contactez l'administration dès que votre convention est validée.
        </p>
      </div>
    </ng-template>
  `
})
export class EtudiantStageComponent {
  constructor(public data: StageDataService, public auth: AuthService) {}

  get stage(): Stage | undefined {
    return this.data.activeStage;
  }

  get previousStages(): Stage[] {
    const activeId = this.stage?.id;
    return this.data.stages.filter(s => s.id !== activeId);
  }
}
