import { Component } from '@angular/core';
import { EtapeValidation } from '../../../core/models/stage.models';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-enseignant-validations',
  template: `
    <app-page-header
      kicker="Encadrement"
      title="Gestion & validation des étapes"
      subtitle="Créez les étapes de progression pour vos stagiaires et validez-les après vérification.">
    </app-page-header>

    <div class="kpi-grid-3">
      <app-kpi-card layout="horizontal" icon="bi-clock" color="amber" label="Étapes en attente" [value]="enAttente"></app-kpi-card>
      <app-kpi-card layout="horizontal" icon="bi-check2" color="green" label="Étapes validées" [value]="validees"></app-kpi-card>
      <app-kpi-card layout="horizontal" icon="bi-file-earmark-check" color="purple" label="Total des étapes" [value]="data.validations.length"></app-kpi-card>
    </div>

    <div style="display: grid; grid-template-columns: 1.5fr 1fr; gap: 20px; align-items: start;">
      <div class="card-sp">
        <h3 style="font-size: 16px; font-weight: 700;">Étapes des stagiaires</h3>
        <p class="kpi-label" style="font-size: 12px; margin-bottom: 12px;">Cliquez sur Valider après vérification</p>

        <table class="table-sp">
          <thead>
            <tr>
              <th>Étudiant</th>
              <th>Étape</th>
              <th>Date</th>
              <th>Statut</th>
              <th style="text-align: right;">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let v of data.validations">
              <td><strong>{{ v.etudiant }}</strong></td>
              <td>{{ v.etape }}</td>
              <td>{{ v.dateDeclaration }}</td>
              <td><app-status-badge [label]="v.statut"></app-status-badge></td>
              <td style="text-align: right;">
                <div style="display: inline-flex; align-items: center; gap: 6px;">
                  <button *ngIf="v.statut === 'À valider'" type="button" class="btn-primary-sp"
                          style="padding: 6px 12px; font-size: 12px;" (click)="data.validerEtape(v.id)">
                    <i class="bi bi-check2"></i> Valider
                  </button>
                  <span *ngIf="v.statut === 'Validée'" style="font-size: 12px; color: #667085;">
                    Validée {{ v.valideeLe || '' }}
                  </span>
                  <button type="button" class="btn-icon btn-icon-danger" title="Supprimer" (click)="toDelete = v">
                    <i class="bi bi-trash3"></i>
                  </button>
                </div>
              </td>
            </tr>
            <tr *ngIf="!data.validations.length">
              <td colspan="5" style="color: #667085;">Aucune étape enregistrée. Ajoutez une étape à droite.</td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="card-sp">
        <h3 style="font-size: 16px; font-weight: 700;">Ajouter une étape</h3>
        <p class="kpi-label" style="font-size: 12px; margin-bottom: 18px; padding-bottom: 12px; border-bottom: 1px solid #EAECF0;">
          Définir un jalon de progression pour un stagiaire
        </p>

        <div *ngIf="error" style="background: #FEF3F2; color: #B42318; border: 1px solid #FECDCA; border-radius: 8px; padding: 10px 12px; font-size: 13px; margin-bottom: 14px;">
          <i class="bi bi-exclamation-circle"></i> {{ error }}
        </div>

        <form (ngSubmit)="add()">
          <div class="form-group">
            <label class="form-label">Étudiant *</label>
            <select class="form-control-sp" [(ngModel)]="etudiant" name="etudiant" required>
              <option value="" disabled>Sélectionner un étudiant</option>
              <option *ngFor="let e of data.etudiants" [value]="e.nom">{{ e.nom }}</option>
            </select>
          </div>

          <div class="form-group">
            <label class="form-label">Libellé de l'étape *</label>
            <input type="text" class="form-control-sp" [(ngModel)]="libelle" name="libelle" required
                   placeholder="Ex. Cahier des charges, Développement, Tests...">
          </div>

          <button type="submit" class="btn-primary-sp" style="width: 100%; justify-content: center;">
            <i class="bi bi-plus-lg"></i> Ajouter l'étape
          </button>
        </form>
      </div>
    </div>

    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-top: 20px; align-items: start;">
      <div class="card-sp">
        <h3 style="font-size: 16px; font-weight: 700; margin-bottom: 12px;">Livrables déposés par mes stagiaires</h3>
        <table class="table-sp">
          <thead>
            <tr>
              <th>Étudiant</th>
              <th>Livrable &amp; Avancement</th>
              <th>Accès / Téléchargement</th>
              <th>Date</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let l of data.livrables">
              <td><strong>{{ l.etudiant }}</strong></td>
              <td>
                <strong>{{ l.titre }}</strong>
                <div *ngIf="l.avancementDescription" style="font-size: 11px; color: #667085;">
                  Avancement : {{ l.avancementDescription }}
                </div>
              </td>
              <td>
                <button *ngIf="l.nomFichier" type="button" class="btn-outline-sp"
                        style="padding: 4px 10px; font-size: 12px;" (click)="data.downloadLivrable(l)">
                  <i class="bi bi-download"></i> {{ l.nomFichier }}
                </button>
                <a *ngIf="!l.nomFichier && l.lien" [href]="l.lien" target="_blank" rel="noopener noreferrer"
                   style="color: #5B46E5; text-decoration: none; font-weight: 500; font-size: 12px;">
                  <i class="bi bi-link-45deg"></i> Ouvrir le lien
                </a>
              </td>
              <td>{{ l.date }}</td>
            </tr>
            <tr *ngIf="!data.livrables.length">
              <td colspan="4" style="color: #667085;">Aucun livrable déposé pour le moment.</td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="card-sp">
        <h3 style="font-size: 16px; font-weight: 700; margin-bottom: 12px;">Avancements déclarés</h3>
        <table class="table-sp">
          <thead>
            <tr>
              <th>Étudiant</th>
              <th>Description</th>
              <th>%</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let a of data.avancements">
              <td><strong>{{ a.etudiant }}</strong></td>
              <td>{{ a.description }}</td>
              <td><strong>{{ a.pourcentage }} %</strong></td>
            </tr>
            <tr *ngIf="!data.avancements.length">
              <td colspan="3" style="color: #667085;">Aucun avancement déclaré pour le moment.</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <app-confirm-dialog
      [open]="!!toDelete"
      title="Supprimer l'étape"
      [message]="'Voulez-vous vraiment supprimer l\\'étape ' + (toDelete?.etape || '') + ' ?'"
      (confirm)="confirmDelete()"
      (cancel)="toDelete = null">
    </app-confirm-dialog>
  `
})
export class EnseignantValidationsComponent {
  etudiant = '';
  libelle = '';
  error = '';
  toDelete: EtapeValidation | null = null;

  constructor(public data: StageDataService) {}

  get enAttente(): number {
    return this.data.validations.filter(v => v.statut === 'À valider').length;
  }

  get validees(): number {
    return this.data.validations.filter(v => v.statut === 'Validée').length;
  }

  add(): void {
    this.error = '';
    const target = this.etudiant || this.data.etudiants[0]?.nom || '';
    if (!target || !this.libelle.trim()) {
      this.error = 'Veuillez sélectionner un étudiant et saisir un libellé.';
      return;
    }
    this.data.addEtape(target, this.libelle.trim()).subscribe({
      next: () => { this.libelle = ''; },
      error: (err) => { this.error = err?.error?.detail || err?.error?.erreur || 'Impossible d’ajouter l’étape.'; }
    });
  }

  confirmDelete(): void {
    if (this.toDelete) {
      this.data.deleteEtape(this.toDelete.id);
      this.toDelete = null;
    }
  }
}
