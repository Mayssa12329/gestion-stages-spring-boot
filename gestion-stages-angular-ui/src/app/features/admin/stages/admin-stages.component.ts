import { Component } from '@angular/core';
import { Stage } from '../../../core/models/stage.models';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-admin-stages',
  template: `
    <app-page-header
      kicker="Administration"
      title="Stages"
      subtitle="Les stages sont générés automatiquement dès qu'une candidature est acceptée dans « Offres & Candidatures ».">
      <a routerLink="/admin/offres" class="btn-primary-sp">
        <i class="bi bi-megaphone"></i> Offres &amp; Candidatures
      </a>
    </app-page-header>

    <div class="kpi-grid-3">
      <app-kpi-card layout="horizontal" icon="bi-briefcase" color="blue" label="Stages en cours" [value]="countByStatut('En cours')"></app-kpi-card>
      <app-kpi-card layout="horizontal" icon="bi-clock" color="amber" label="Stages à affecter" [value]="countByStatut('À affecter')"></app-kpi-card>
      <app-kpi-card layout="horizontal" icon="bi-check2" color="green" label="Stages terminés" [value]="countByStatut('Terminé')"></app-kpi-card>
    </div>

    <div class="card-sp">
      <app-data-toolbar
        title="Registre des stages"
        [count]="filtered.length"
        searchPlaceholder="Rechercher un stage ou un étudiant..."
        [(searchTerm)]="search"
        [filterOptions]="['Tous les statuts', 'En cours', 'À affecter', 'Terminé', 'Annulé']"
        [(selectedFilter)]="filter">
      </app-data-toolbar>

      <table class="table-sp">
        <thead>
          <tr>
            <th>Stage</th>
            <th>Étudiant</th>
            <th>Entreprise</th>
            <th>Encadrant</th>
            <th>Statut</th>
            <th style="text-align: right;">Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let s of filtered">
            <td>
              <div style="display: flex; align-items: center; gap: 10px;">
                <div class="avatar-soft"><i class="bi bi-briefcase"></i></div>
                <div>
                  <strong>{{ s.titre }}</strong>
                  <div style="font-size: 12px; color: #667085;">
                    {{ s.periode }}
                    <span *ngIf="s.candidatureId"> · Candidature #{{ s.candidatureId }}</span>
                    <span *ngIf="s.offreTitre"> ({{ s.offreTitre }})</span>
                  </div>
                </div>
              </div>
            </td>
            <td [style.color]="s.etudiant ? 'inherit' : '#667085'">{{ s.etudiant || 'Non affecté' }}</td>
            <td>{{ s.entreprise }}</td>
            <td [style.color]="s.encadrant ? 'inherit' : '#667085'">{{ s.encadrant || 'Non affecté' }}</td>
            <td><app-status-badge [label]="s.statut"></app-status-badge></td>
            <td style="text-align: right;">
              <div style="display: inline-flex; gap: 6px;">
                <a [routerLink]="['/admin/stages', s.id, 'modifier']" class="btn-icon" title="Modifier">
                  <i class="bi bi-pencil"></i>
                </a>
                <button type="button" class="btn-icon btn-icon-danger" title="Supprimer" (click)="toDelete = s">
                  <i class="bi bi-trash3"></i>
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <app-confirm-dialog
      [open]="!!toDelete"
      title="Supprimer le stage"
      [message]="'Voulez-vous vraiment supprimer le stage ' + (toDelete?.titre || '') + ' ?'"
      (confirm)="confirmDelete()"
      (cancel)="toDelete = null">
    </app-confirm-dialog>
  `
})
export class AdminStagesComponent {
  search = '';
  filter = 'Tous les statuts';
  toDelete: Stage | null = null;

  constructor(public data: StageDataService) {}

  get filtered(): Stage[] {
    return this.data.stages.filter(s => {
      const matchSearch = s.titre.toLowerCase().includes(this.search.toLowerCase()) ||
                          (s.etudiant || '').toLowerCase().includes(this.search.toLowerCase()) ||
                          s.entreprise.toLowerCase().includes(this.search.toLowerCase());
      const matchFilter = this.filter === 'Tous les statuts' || s.statut === this.filter;
      return matchSearch && matchFilter;
    });
  }

  countByStatut(statut: Stage['statut']): number {
    return this.data.stages.filter(s => s.statut === statut).length;
  }

  confirmDelete(): void {
    if (this.toDelete) {
      this.data.deleteStage(this.toDelete.id);
      this.toDelete = null;
    }
  }
}
