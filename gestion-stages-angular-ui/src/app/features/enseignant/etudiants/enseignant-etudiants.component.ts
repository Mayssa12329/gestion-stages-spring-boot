import { Component } from '@angular/core';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-enseignant-etudiants',
  template: `
    <app-page-header
      kicker="Encadrement"
      title="Mes étudiants"
      subtitle="Consultez les stagiaires qui vous sont affectés et suivez l'avancement de leur stage.">
      <a routerLink="/enseignant/reunions" class="btn-primary-sp">
        <i class="bi bi-calendar-plus"></i> Planifier une réunion
      </a>
    </app-page-header>

    <div class="kpi-grid-3">
      <app-kpi-card layout="horizontal" icon="bi-people" color="purple" label="Étudiants affectés" [value]="data.etudiants.length"></app-kpi-card>
      <app-kpi-card layout="horizontal" icon="bi-clock" color="amber" label="Étapes à valider" [value]="aValiderCount"></app-kpi-card>
      <app-kpi-card layout="horizontal" icon="bi-check2" color="green" label="Étapes validées" [value]="valideesCount"></app-kpi-card>
    </div>

    <div class="card-sp">
      <app-data-toolbar
        title="Liste de mes stagiaires"
        [count]="filtered.length"
        searchPlaceholder="Rechercher un stagiaire..."
        [(searchTerm)]="search">
      </app-data-toolbar>

      <table class="table-sp">
        <thead>
          <tr>
            <th>Étudiant</th>
            <th>Entreprise</th>
            <th>Sujet de stage</th>
            <th>E-mail</th>
            <th>Statut</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let e of filtered">
            <td>
              <div style="display: flex; align-items: center; gap: 10px;">
                <div class="avatar-soft"><i class="bi bi-person"></i></div>
                <div>
                  <strong>{{ e.nom }}</strong>
                  <div style="font-size: 12px; color: #667085;">{{ e.niveau }} · {{ e.filiere }}</div>
                </div>
              </div>
            </td>
            <td>{{ e.entreprise }}</td>
            <td>{{ e.sujet || '—' }}</td>
            <td>{{ e.email }}</td>
            <td><app-status-badge [label]="e.statut"></app-status-badge></td>
          </tr>
          <tr *ngIf="!filtered.length">
            <td colspan="5" style="color: #667085;">Aucun stagiaire affecté pour le moment.</td>
          </tr>
        </tbody>
      </table>
    </div>
  `
})
export class EnseignantEtudiantsComponent {
  search = '';

  constructor(public data: StageDataService) {}

  get aValiderCount(): number {
    return this.data.validations.filter(v => v.statut === 'À valider').length;
  }

  get valideesCount(): number {
    return this.data.validations.filter(v => v.statut === 'Validée').length;
  }

  get filtered() {
    return this.data.etudiants.filter(e =>
      e.nom.toLowerCase().includes(this.search.toLowerCase()) ||
      e.entreprise.toLowerCase().includes(this.search.toLowerCase())
    );
  }
}
