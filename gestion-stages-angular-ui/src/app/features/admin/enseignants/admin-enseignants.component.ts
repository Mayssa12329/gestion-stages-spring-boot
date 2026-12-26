import { Component } from '@angular/core';
import { Enseignant } from '../../../core/models/stage.models';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-admin-enseignants',
  template: `
    <app-page-header
      kicker="Administration"
      title="Enseignants"
      subtitle="Gérez les encadrants pédagogiques et consultez leurs stages en cours.">
      <a routerLink="/admin/enseignants/nouveau" class="btn-primary-sp">
        <i class="bi bi-plus-lg"></i> Ajouter un enseignant
      </a>
    </app-page-header>

    <div class="kpi-grid-3">
      <app-kpi-card layout="horizontal" icon="bi-mortarboard" color="purple" label="Enseignants inscrits" [value]="data.enseignants.length"></app-kpi-card>
      <app-kpi-card layout="horizontal" icon="bi-person" color="blue" label="Stages encadrés en cours" [value]="totalStages"></app-kpi-card>
      <app-kpi-card layout="horizontal" icon="bi-tags" color="green" label="Spécialités" [value]="specialiteOptions.length - 1"></app-kpi-card>
    </div>

    <div class="card-sp">
      <app-data-toolbar
        title="Annuaire des enseignants"
        [count]="filtered.length"
        searchPlaceholder="Rechercher un enseignant..."
        [(searchTerm)]="search"
        [filterOptions]="specialiteOptions"
        [(selectedFilter)]="filter">
      </app-data-toolbar>

      <table class="table-sp">
        <thead>
          <tr>
            <th>Enseignant</th>
            <th>E-mail</th>
            <th>Spécialité</th>
            <th>Stages en cours</th>
            <th style="text-align: right;">Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let e of filtered">
            <td>
              <div style="display: flex; align-items: center; gap: 10px;">
                <div class="avatar-soft"><i class="bi bi-mortarboard"></i></div>
                <strong>{{ e.nom }}</strong>
              </div>
            </td>
            <td>{{ e.email }}</td>
            <td>{{ e.specialite }}</td>
            <td>{{ e.stagesEnCours }} stage{{ e.stagesEnCours > 1 ? 's' : '' }}</td>
            <td style="text-align: right;">
              <div style="display: inline-flex; gap: 6px;">
                <a [routerLink]="['/admin/enseignants', e.id, 'modifier']" class="btn-icon" title="Modifier">
                  <i class="bi bi-pencil"></i>
                </a>
                <button type="button" class="btn-icon btn-icon-danger" title="Supprimer" (click)="toDelete = e">
                  <i class="bi bi-trash3"></i>
                </button>
              </div>
            </td>
          </tr>
          <tr *ngIf="!filtered.length">
            <td colspan="5" style="color: #667085;">Aucun enseignant trouvé.</td>
          </tr>
        </tbody>
      </table>
    </div>

    <app-confirm-dialog
      [open]="!!toDelete"
      title="Supprimer l'enseignant"
      [message]="'Voulez-vous vraiment supprimer ' + (toDelete?.nom || '') + ' ?'"
      (confirm)="confirmDelete()"
      (cancel)="toDelete = null">
    </app-confirm-dialog>
  `
})
export class AdminEnseignantsComponent {
  search = '';
  filter = 'Toutes les spécialités';
  toDelete: Enseignant | null = null;

  constructor(public data: StageDataService) {}

  get specialiteOptions(): string[] {
    const specs = Array.from(new Set(this.data.enseignants.map(e => e.specialite).filter(Boolean)));
    return ['Toutes les spécialités', ...specs];
  }

  get filtered(): Enseignant[] {
    return this.data.enseignants.filter(e => {
      const matchSearch = e.nom.toLowerCase().includes(this.search.toLowerCase()) ||
                          e.email.toLowerCase().includes(this.search.toLowerCase()) ||
                          e.specialite.toLowerCase().includes(this.search.toLowerCase());
      const matchFilter = this.filter === 'Toutes les spécialités' || e.specialite === this.filter;
      return matchSearch && matchFilter;
    });
  }

  get totalStages(): number {
    return this.data.enseignants.reduce((sum, e) => sum + e.stagesEnCours, 0);
  }

  confirmDelete(): void {
    if (this.toDelete) {
      this.data.deleteEnseignant(this.toDelete.id);
      this.toDelete = null;
    }
  }
}
