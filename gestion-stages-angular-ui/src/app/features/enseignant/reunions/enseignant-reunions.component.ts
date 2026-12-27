import { Component } from '@angular/core';
import { Reunion } from '../../../core/models/stage.models';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-enseignant-reunions',
  template: `
    <app-page-header
      kicker="Encadrement"
      title="Réunions de suivi"
      subtitle="Planifiez vos points d'avancement avec vos stagiaires et consultez l'historique.">
    </app-page-header>

    <div style="display: grid; grid-template-columns: 1.5fr 1fr; gap: 20px; align-items: start;">
      <div class="card-sp">
        <h3 style="font-size: 16px; font-weight: 700;">Agenda des réunions</h3>
        <p class="kpi-label" style="font-size: 12px; margin-bottom: 12px;">{{ prevuesCount }} réunion(s) prévue(s)</p>

        <table class="table-sp">
          <thead>
            <tr>
              <th>Stagiaire</th>
              <th>Date &amp; Heure</th>
              <th>Objet</th>
              <th>Statut</th>
              <th style="text-align: right;">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let r of data.reunions">
              <td><strong>{{ r.stagiaire }}</strong></td>
              <td>{{ r.dateHeure }}</td>
              <td>{{ r.objet }}</td>
              <td><app-status-badge [label]="r.statut"></app-status-badge></td>
              <td style="text-align: right;">
                <button type="button" class="btn-icon btn-icon-danger" title="Supprimer" (click)="toDelete = r">
                  <i class="bi bi-trash3"></i>
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="card-sp">
        <h3 style="font-size: 16px; font-weight: 700;">Planifier une réunion</h3>
        <p class="kpi-label" style="font-size: 12px; margin-bottom: 18px; padding-bottom: 12px; border-bottom: 1px solid #EAECF0;">
          Nouveau rendez-vous de suivi
        </p>

        <div *ngIf="error" style="background: #FEF3F2; color: #B42318; border: 1px solid #FECDCA; border-radius: 8px; padding: 10px 12px; font-size: 13px; margin-bottom: 14px;">
          <i class="bi bi-exclamation-circle"></i> {{ error }}
        </div>

        <form (ngSubmit)="add()">
          <div class="form-group">
            <label class="form-label">Étudiant *</label>
            <select class="form-control-sp" [(ngModel)]="stagiaire" name="stagiaire" required>
              <option value="" disabled>Sélectionner un étudiant</option>
              <option *ngFor="let e of data.etudiants" [value]="e.nom">{{ e.nom }}</option>
            </select>
          </div>

          <div class="form-grid-2">
            <div class="form-group">
              <label class="form-label">Date *</label>
              <input type="date" class="form-control-sp" [(ngModel)]="date" name="date" required>
            </div>
            <div class="form-group">
              <label class="form-label">Heure *</label>
              <input type="time" class="form-control-sp" [(ngModel)]="heure" name="heure" required>
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">Lieu *</label>
            <input type="text" class="form-control-sp" [(ngModel)]="lieu" name="lieu" required placeholder="Salle IIT / Visio">
          </div>

          <div class="form-group">
            <label class="form-label">Objet de la réunion *</label>
            <input type="text" class="form-control-sp" [(ngModel)]="objet" name="objet" required placeholder="Ex. Point d'avancement sprint 2">
          </div>

          <button type="submit" class="btn-primary-sp" style="width: 100%; justify-content: center;">
            <i class="bi bi-calendar-check"></i> Enregistrer la réunion
          </button>
        </form>
      </div>
    </div>

    <app-confirm-dialog
      [open]="!!toDelete"
      title="Supprimer la réunion"
      [message]="'Voulez-vous vraiment supprimer la réunion avec ' + (toDelete?.stagiaire || '') + ' ?'"
      (confirm)="confirmDelete()"
      (cancel)="toDelete = null">
    </app-confirm-dialog>
  `
})
export class EnseignantReunionsComponent {
  stagiaire = '';
  date = new Date(Date.now() + 86400000).toISOString().slice(0, 10);
  heure = '10:00';
  lieu = 'Salle IIT / Visio';
  objet = '';
  error = '';
  toDelete: Reunion | null = null;

  constructor(public data: StageDataService) {}

  get prevuesCount(): number {
    return this.data.reunions.filter(r => r.statut === 'Prévue').length;
  }

  add(): void {
    this.error = '';
    const target = this.stagiaire || this.data.etudiants[0]?.nom || '';
    if (!target || !this.date || !this.heure || !this.objet.trim()) {
      this.error = 'Veuillez renseigner tous les champs obligatoires.';
      return;
    }
    this.data.addReunion({
      stagiaire: target,
      dateIso: `${this.date}T${this.heure}:00`,
      lieu: this.lieu.trim() || 'Salle IIT / Visio',
      objet: this.objet.trim()
    }).subscribe({
      next: () => { this.objet = ''; },
      error: (err) => { this.error = err?.error?.detail || err?.error?.erreur || 'Impossible de planifier la réunion.'; }
    });
  }

  confirmDelete(): void {
    if (this.toDelete) {
      this.data.deleteReunion(this.toDelete.id);
      this.toDelete = null;
    }
  }
}
