import { Component } from '@angular/core';
import { Entreprise } from '../../../core/models/stage.models';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-admin-entreprises',
  template: `
    <app-page-header
      kicker="Administration"
      title="Entreprises"
      subtitle="Gérez les entreprises d'accueil et retrouvez leurs coordonnées.">
      <a routerLink="/admin/entreprises/nouvelle" class="btn-primary-sp">
        <i class="bi bi-plus-lg"></i> Ajouter une entreprise
      </a>
    </app-page-header>

    <div class="kpi-grid-3">
      <app-kpi-card layout="horizontal" icon="bi-building" color="purple" label="Entreprises partenaires" [value]="data.entreprises.length"></app-kpi-card>
      <app-kpi-card layout="horizontal" icon="bi-briefcase" color="blue" label="Entreprises avec stage actif" [value]="countActives"></app-kpi-card>
      <app-kpi-card layout="horizontal" icon="bi-bar-chart" color="green" label="Stages en cours" [value]="totalStages"></app-kpi-card>
    </div>

    <div class="card-sp">
      <app-data-toolbar
        title="Entreprises d'accueil"
        [count]="filtered.length"
        searchPlaceholder="Rechercher une entreprise..."
        [(searchTerm)]="search"
        [filterOptions]="sectorOptions"
        [(selectedFilter)]="filter">
      </app-data-toolbar>

      <table class="table-sp">
        <thead>
          <tr>
            <th>Entreprise</th>
            <th>Secteur</th>
            <th>Adresse</th>
            <th>Stages en cours</th>
            <th style="text-align: right;">Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let e of filtered">
            <td>
              <div style="display: flex; align-items: center; gap: 10px;">
                <div class="avatar-soft"><i class="bi bi-building"></i></div>
                <div>
                  <strong>{{ e.nom }}</strong>
                  <div style="font-size: 12px; color: #667085;">{{ e.contact }}</div>
                </div>
              </div>
            </td>
            <td>{{ e.secteur }}</td>
            <td>{{ e.adresse }}</td>
            <td>{{ e.stagesEnCours }} stage{{ e.stagesEnCours > 1 ? 's' : '' }}</td>
            <td style="text-align: right;">
              <div style="display: inline-flex; gap: 6px;">
                <a [routerLink]="['/admin/entreprises', e.id, 'modifier']" class="btn-icon" title="Modifier">
                  <i class="bi bi-pencil"></i>
                </a>
                <button type="button" class="btn-icon btn-icon-danger" title="Supprimer" (click)="toDelete = e">
                  <i class="bi bi-trash3"></i>
                </button>
              </div>
            </td>
          </tr>
          <tr *ngIf="!filtered.length">
            <td colspan="5" style="color: #667085;">Aucune entreprise trouvée.</td>
          </tr>
        </tbody>
      </table>
    </div>

    <app-confirm-dialog
      [open]="!!toDelete"
      title="Supprimer l'entreprise"
      [message]="'Voulez-vous vraiment supprimer ' + (toDelete?.nom || '') + ' ?'"
      (confirm)="confirmDelete()"
      (cancel)="toDelete = null">
    </app-confirm-dialog>
  `
})
export class AdminEntreprisesComponent {
  search = '';
  filter = 'Tous les secteurs';
  toDelete: Entreprise | null = null;

  constructor(public data: StageDataService) {}

  get sectorOptions(): string[] {
    const sectors = Array.from(new Set(this.data.entreprises.map(e => e.secteur).filter(s => !!s && s !== '—')));
    return ['Tous les secteurs', ...sectors];
  }

  get filtered(): Entreprise[] {
    return this.data.entreprises.filter(e => {
      const matchSearch = e.nom.toLowerCase().includes(this.search.toLowerCase()) ||
                          e.adresse.toLowerCase().includes(this.search.toLowerCase()) ||
                          e.secteur.toLowerCase().includes(this.search.toLowerCase());
      const matchFilter = this.filter === 'Tous les secteurs' || e.secteur === this.filter;
      return matchSearch && matchFilter;
    });
  }

  get countActives(): number {
    return this.data.entreprises.filter(e => e.stagesEnCours > 0).length;
  }

  get totalStages(): number {
    return this.data.entreprises.reduce((sum, e) => sum + e.stagesEnCours, 0);
  }

  confirmDelete(): void {
    if (this.toDelete) {
      this.data.deleteEntreprise(this.toDelete.id);
      this.toDelete = null;
    }
  }
}
