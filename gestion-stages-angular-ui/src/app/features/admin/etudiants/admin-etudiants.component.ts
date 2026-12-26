import { Component } from '@angular/core';
import { Etudiant } from '../../../core/models/stage.models';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-admin-etudiants',
  template: `
    <app-page-header
      kicker="Administration"
      title="Étudiants"
      subtitle="Consultez les dossiers étudiants et gérez les affectations aux encadrants.">
      <a routerLink="/admin/etudiants/nouveau" class="btn-primary-sp">
        <i class="bi bi-plus-lg"></i> Ajouter un étudiant
      </a>
    </app-page-header>

    <div class="kpi-grid-3">
      <app-kpi-card layout="horizontal" icon="bi-person" color="purple" label="Étudiants inscrits" [value]="data.etudiants.length"></app-kpi-card>
      <app-kpi-card layout="horizontal" icon="bi-check2" color="green" label="Avec encadrant" [value]="countAffectes"></app-kpi-card>
      <app-kpi-card layout="horizontal" icon="bi-clock" color="amber" label="Sans encadrant" [value]="countSansEncadrant"></app-kpi-card>
    </div>

    <div class="card-sp">
      <app-data-toolbar
        title="Dossiers étudiants"
        [count]="filtered.length"
        searchPlaceholder="Rechercher un étudiant..."
        [(searchTerm)]="search"
        [filterOptions]="['Toutes les affectations', 'Affecté', 'À affecter']"
        [(selectedFilter)]="filter">
      </app-data-toolbar>

      <table class="table-sp">
        <thead>
          <tr>
            <th>Étudiant</th>
            <th>Filière &amp; Niveau</th>
            <th>Entreprise</th>
            <th>Encadrant</th>
            <th>Statut</th>
            <th style="text-align: right;">Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let e of filtered">
            <td>
              <div style="display: flex; align-items: center; gap: 10px;">
                <div class="avatar-soft"><i class="bi bi-person"></i></div>
                <div>
                  <strong>{{ e.nom }}</strong>
                  <div style="font-size: 12px; color: #667085;">{{ e.email }}</div>
                </div>
              </div>
            </td>
            <td>{{ e.filiere }} · {{ e.niveau }}</td>
            <td>{{ e.entreprise }}</td>
            <td [style.color]="e.encadrant ? 'inherit' : '#667085'">{{ e.encadrant || 'Non affecté' }}</td>
            <td><app-status-badge [label]="e.statut"></app-status-badge></td>
            <td style="text-align: right;">
              <div style="display: inline-flex; gap: 6px;">
                <a [routerLink]="['/admin/etudiants', e.id, 'modifier']" class="btn-icon" title="Modifier">
                  <i class="bi bi-pencil"></i>
                </a>
                <button type="button" class="btn-icon btn-icon-danger" title="Supprimer" (click)="askDelete(e)">
                  <i class="bi bi-trash3"></i>
                </button>
              </div>
            </td>
          </tr>
          <tr *ngIf="!filtered.length">
            <td colspan="6" style="color: #667085;">Aucun étudiant trouvé.</td>
          </tr>
        </tbody>
      </table>
    </div>

    <app-confirm-dialog
      [open]="!!toDelete"
      title="Supprimer l'étudiant"
      [message]="'Voulez-vous vraiment supprimer ' + (toDelete?.nom || '') + ' ?'"
      (confirm)="confirmDelete()"
      (cancel)="toDelete = null">
    </app-confirm-dialog>
  `
})
export class AdminEtudiantsComponent {
  search = '';
  filter = 'Toutes les affectations';
  toDelete: Etudiant | null = null;

  constructor(public data: StageDataService) {}

  get filtered(): Etudiant[] {
    return this.data.etudiants.filter(e => {
      const matchSearch = e.nom.toLowerCase().includes(this.search.toLowerCase()) ||
                          e.email.toLowerCase().includes(this.search.toLowerCase()) ||
                          e.filiere.toLowerCase().includes(this.search.toLowerCase()) ||
                          e.entreprise.toLowerCase().includes(this.search.toLowerCase());
      const matchFilter = this.filter === 'Toutes les affectations' || e.statut === this.filter;
      return matchSearch && matchFilter;
    });
  }

  get countAffectes(): number {
    return this.data.etudiants.filter(e => e.statut === 'Affecté').length;
  }

  get countSansEncadrant(): number {
    return this.data.etudiants.filter(e => e.statut === 'À affecter').length;
  }

  askDelete(e: Etudiant): void {
    this.toDelete = e;
  }

  confirmDelete(): void {
    if (this.toDelete) {
      this.data.deleteEtudiant(this.toDelete.id);
      this.toDelete = null;
    }
  }
}
