import { Component } from '@angular/core';
import { Livrable } from '../../../core/models/stage.models';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-etudiant-livrables',
  template: `
    <app-page-header
      kicker="Mon stage"
      title="Mes livrables"
      subtitle="Déposez vos fichiers (PDF, DOCX, PPTX, ZIP) ou liens externes et associez-les à un avancement.">
    </app-page-header>

    <div style="display: grid; grid-template-columns: 1.5fr 1fr; gap: 20px; align-items: start;">
      <div class="card-sp">
        <h3 style="font-size: 16px; font-weight: 700;">Livrables déposés</h3>
        <p class="kpi-label" style="font-size: 12px; margin-bottom: 12px;">{{ data.livrables.length }} livrable(s) partagé(s)</p>

        <table class="table-sp">
          <thead>
            <tr>
              <th>Titre</th>
              <th>Avancement lié</th>
              <th>Fichier / Lien</th>
              <th>Date</th>
              <th style="text-align: right;">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let l of data.livrables">
              <td><strong>{{ l.titre }}</strong></td>
              <td style="font-size: 12px; color: #475467;">{{ l.avancementDescription || '—' }}</td>
              <td>
                <button *ngIf="l.nomFichier" type="button" class="btn-outline-sp"
                        style="padding: 4px 10px; font-size: 12px;" (click)="data.downloadLivrable(l)">
                  <i class="bi bi-download"></i> {{ l.nomFichier }}
                </button>
                <a *ngIf="!l.nomFichier && l.lien" [href]="l.lien" target="_blank" rel="noopener noreferrer"
                   style="color: #5B46E5; text-decoration: none; font-weight: 500; font-size: 13px;">
                  <i class="bi bi-link-45deg"></i> Ouvrir le lien
                </a>
              </td>
              <td>{{ l.date }}</td>
              <td style="text-align: right;">
                <button type="button" class="btn-icon btn-icon-danger" title="Supprimer" (click)="toDelete = l">
                  <i class="bi bi-trash3"></i>
                </button>
              </td>
            </tr>
            <tr *ngIf="!data.livrables.length">
              <td colspan="5" style="color: #667085;">Aucun livrable déposé pour le moment.</td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="card-sp">
        <h3 style="font-size: 16px; font-weight: 700;">Déposer un livrable</h3>
        <p class="kpi-label" style="font-size: 12px; margin-bottom: 14px; padding-bottom: 12px; border-bottom: 1px solid #EAECF0;">
          Importer un document ou partager un lien
        </p>

        <div class="role-tabs" style="margin-bottom: 16px;">
          <button type="button" class="role-tab" [class.active]="mode === 'file'" (click)="mode = 'file'">
            <i class="bi bi-file-earmark-arrow-up"></i> Fichier (PDF/DOCX)
          </button>
          <button type="button" class="role-tab" [class.active]="mode === 'link'" (click)="mode = 'link'">
            <i class="bi bi-link-45deg"></i> Lien URL
          </button>
        </div>

        <div *ngIf="error" style="background: #FEF3F2; color: #B42318; border: 1px solid #FECDCA; border-radius: 8px; padding: 10px 12px; font-size: 13px; margin-bottom: 14px;">
          <i class="bi bi-exclamation-circle"></i> {{ error }}
        </div>

        <form (ngSubmit)="add()">
          <div class="form-group">
            <label class="form-label">Titre du livrable *</label>
            <input type="text" class="form-control-sp" [(ngModel)]="titre" name="titre" required placeholder="Ex. Rapport Sprint 1">
          </div>

          <div class="form-group">
            <label class="form-label">Avancement associé</label>
            <select class="form-control-sp" [(ngModel)]="avancementId" name="avancementId">
              <option [ngValue]="null">Aucun avancement spécifique</option>
              <option *ngFor="let a of data.avancements" [ngValue]="a.id">{{ a.description }} ({{ a.pourcentage }}%)</option>
            </select>
          </div>

          <div *ngIf="mode === 'file'" class="form-group">
            <label class="form-label">Fichier (PDF, DOCX, DOC, PPTX, ZIP · max 10 Mo) *</label>
            <input type="file" class="form-control-sp" accept=".pdf,.docx,.doc,.pptx,.zip" (change)="onFileSelected($event)">
          </div>

          <div *ngIf="mode === 'link'" class="form-group">
            <label class="form-label">Lien URL *</label>
            <input type="url" class="form-control-sp" [(ngModel)]="lien" name="lien" placeholder="https://github.com/...">
          </div>

          <button type="submit" class="btn-primary-sp" [disabled]="uploading" style="width: 100%; justify-content: center;">
            <i class="bi bi-upload"></i> {{ uploading ? 'Envoi...' : 'Enregistrer le livrable' }}
          </button>
        </form>
      </div>
    </div>

    <app-confirm-dialog
      [open]="!!toDelete"
      title="Supprimer le livrable"
      [message]="'Voulez-vous vraiment supprimer ' + (toDelete?.titre || '') + ' ?'"
      (confirm)="confirmDelete()"
      (cancel)="toDelete = null">
    </app-confirm-dialog>
  `
})
export class EtudiantLivrablesComponent {
  mode: 'file' | 'link' = 'file';
  titre = '';
  lien = '';
  avancementId: number | null = null;
  selectedFile: File | null = null;
  uploading = false;
  error = '';
  toDelete: Livrable | null = null;

  constructor(public data: StageDataService) {}

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.selectedFile = input.files?.[0] || null;
  }

  add(): void {
    this.error = '';
    if (!this.titre.trim()) {
      this.error = 'Veuillez saisir un titre.';
      return;
    }
    if (this.mode === 'file') {
      if (!this.selectedFile) {
        this.error = 'Veuillez sélectionner un fichier PDF ou DOCX.';
        return;
      }
      this.uploading = true;
      this.data.uploadLivrableFile(this.titre.trim(), this.selectedFile, this.avancementId).subscribe({
        next: () => {
          this.uploading = false;
          this.titre = '';
          this.selectedFile = null;
          this.avancementId = null;
        },
        error: (err) => {
          this.uploading = false;
          this.error = err?.error?.detail || err?.error?.erreur || 'Envoi du fichier impossible.';
        }
      });
    } else {
      if (!this.lien.trim()) {
        this.error = 'Veuillez saisir un lien valide.';
        return;
      }
      this.uploading = true;
      this.data.addLivrable({
        titre: this.titre.trim(),
        lien: this.lien.trim(),
        avancementId: this.avancementId
      }).subscribe({
        next: () => {
          this.uploading = false;
          this.titre = '';
          this.lien = '';
          this.avancementId = null;
        },
        error: (err) => {
          this.uploading = false;
          this.error = err?.error?.detail || err?.error?.erreur || 'Dépôt impossible.';
        }
      });
    }
  }

  confirmDelete(): void {
    if (this.toDelete) {
      this.data.deleteLivrable(this.toDelete.id);
      this.toDelete = null;
    }
  }
}
