import { Component } from '@angular/core';
import { Observation } from '../../../core/models/stage.models';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-enseignant-observations',
  template: `
    <app-page-header
      kicker="Encadrement"
      title="Observations & recommandations"
      subtitle="Publiez vos observations pédagogiques et associez-y des recommandations concrètes pour vos stagiaires.">
    </app-page-header>

    <div style="display: grid; grid-template-columns: 1.5fr 1fr; gap: 20px; align-items: start;">
      <div class="card-sp">
        <h3 style="font-size: 16px; font-weight: 700;">Observations récentes</h3>
        <p class="kpi-label" style="font-size: 12px; margin-bottom: 16px;">Visibles par l'étudiant avec leurs recommandations associées</p>

        <div style="display: flex; flex-direction: column; gap: 16px;">
          <div *ngFor="let o of data.observations" style="border: 1px solid #EAECF0; border-radius: 12px; padding: 16px;">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px;">
              <div>
                <strong>{{ o.etudiant }}</strong>
                <span style="font-size: 12px; color: #667085; margin-left: 8px;">{{ o.date }}</span>
              </div>
              <button type="button" class="btn-icon btn-icon-danger" style="width: 26px; height: 26px;" title="Supprimer l'observation" (click)="toDelete = o">
                <i class="bi bi-trash3" style="font-size: 12px;"></i>
              </button>
            </div>
            <p style="font-size: 13px; color: #344054; line-height: 1.5; margin-bottom: 12px;">{{ o.message }}</p>

            <!-- Recommandations associées -->
            <div style="background: #F9FAFB; border-radius: 8px; padding: 10px 12px; border: 1px solid #EAECF0;">
              <div style="font-size: 12px; font-weight: 600; color: #5B46E5; margin-bottom: 8px;">
                <i class="bi bi-lightbulb"></i> Recommandations ({{ o.recommandations.length }})
              </div>

              <div *ngFor="let rec of o.recommandations"
                   style="display: flex; justify-content: space-between; align-items: center; gap: 8px; font-size: 12px; padding: 6px 0; border-bottom: 1px solid #EAECF0;">
                <div>
                  <span style="color: #1D2939;">{{ rec.texte }}</span>
                  <span style="color: #98A2B3; margin-left: 6px;">({{ rec.date }})</span>
                </div>
                <button type="button" class="btn-icon btn-icon-danger" style="width: 22px; height: 22px;" title="Supprimer la recommandation"
                        (click)="data.deleteRecommandation(o.id, rec.id)">
                  <i class="bi bi-x" style="font-size: 12px;"></i>
                </button>
              </div>

              <div style="display: flex; gap: 8px; margin-top: 8px;">
                <input type="text" class="form-control-sp" style="padding: 6px 10px; font-size: 12px;"
                       [(ngModel)]="recDrafts[o.id]" [name]="'rec_' + o.id"
                       placeholder="Ajouter une recommandation à cette observation..."
                       (keyup.enter)="addRec(o.id)">
                <button type="button" class="btn-outline-sp" style="padding: 6px 12px; font-size: 12px; white-space: nowrap;"
                        (click)="addRec(o.id)">
                  <i class="bi bi-plus-lg"></i> Ajouter
                </button>
              </div>
            </div>
          </div>

          <div *ngIf="!data.observations.length" style="font-size: 13px; color: #667085;">
            Aucune observation enregistrée pour le moment.
          </div>
        </div>
      </div>

      <div class="card-sp">
        <h3 style="font-size: 16px; font-weight: 700;">Nouvelle observation</h3>
        <p class="kpi-label" style="font-size: 12px; margin-bottom: 18px; padding-bottom: 12px; border-bottom: 1px solid #EAECF0;">
          Envoyer un retour à un stagiaire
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
            <label class="form-label">Réunion associée (optionnel)</label>
            <select class="form-control-sp" [(ngModel)]="reunionId" name="reunionId">
              <option [ngValue]="null">Aucune réunion</option>
              <option *ngFor="let r of data.reunions" [ngValue]="r.id">{{ r.stagiaire }} · {{ r.dateHeure }}</option>
            </select>
          </div>

          <div class="form-group">
            <label class="form-label">Observation *</label>
            <textarea rows="4" class="form-control-sp" [(ngModel)]="message" name="message" required
                      placeholder="Rédigez votre observation pédagogique..."></textarea>
          </div>

          <button type="submit" class="btn-primary-sp" style="width: 100%; justify-content: center;">
            <i class="bi bi-send"></i> Publier l'observation
          </button>
        </form>
      </div>
    </div>

    <app-confirm-dialog
      [open]="!!toDelete"
      title="Supprimer l'observation"
      message="Voulez-vous vraiment supprimer cette observation et ses recommandations ?"
      (confirm)="confirmDelete()"
      (cancel)="toDelete = null">
    </app-confirm-dialog>
  `
})
export class EnseignantObservationsComponent {
  etudiant = '';
  reunionId: number | null = null;
  message = '';
  error = '';
  recDrafts: Record<number, string> = {};
  toDelete: Observation | null = null;

  constructor(public data: StageDataService) {}

  add(): void {
    this.error = '';
    const target = this.etudiant || this.data.etudiants[0]?.nom || '';
    if (!target || !this.message.trim()) {
      this.error = 'Veuillez sélectionner un étudiant et saisir un message.';
      return;
    }
    this.data.addObservation({
      etudiant: target,
      message: this.message.trim(),
      reunionId: this.reunionId
    }).subscribe({
      next: () => {
        this.message = '';
        this.reunionId = null;
      },
      error: (err) => { this.error = err?.error?.detail || err?.error?.erreur || 'Impossible de publier l’observation.'; }
    });
  }

  addRec(observationId: number): void {
    const texte = (this.recDrafts[observationId] || '').trim();
    if (!texte) return;
    this.error = '';
    this.data.addRecommandation(observationId, texte).subscribe({
      next: () => { this.recDrafts[observationId] = ''; },
      error: (err) => { this.error = err?.error?.detail || err?.error?.erreur || 'Impossible d’ajouter la recommandation.'; }
    });
  }

  confirmDelete(): void {
    if (this.toDelete) {
      this.data.deleteObservation(this.toDelete.id);
      this.toDelete = null;
    }
  }
}
