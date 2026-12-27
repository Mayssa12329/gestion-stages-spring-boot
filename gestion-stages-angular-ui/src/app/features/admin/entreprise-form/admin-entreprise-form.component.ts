import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ApiService } from '../../../core/services/api.service';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-admin-entreprise-form',
  template: `
    <app-page-header
      kicker="Administration / Entreprises"
      [title]="isEdit ? 'Modifier une entreprise' : 'Ajouter une entreprise'"
      subtitle="Renseignez les coordonnées de l'entreprise d'accueil.">
    </app-page-header>

    <div class="card-sp" style="max-width: 720px;">
      <div *ngIf="error" style="background: #FEF3F2; color: #B42318; border: 1px solid #FECDCA; border-radius: 8px; padding: 10px 12px; font-size: 13px; margin-bottom: 14px;">
        <i class="bi bi-exclamation-circle"></i> {{ error }}
      </div>

      <form (ngSubmit)="save()">
        <div class="form-grid-2">
          <div class="form-group">
            <label class="form-label">Nom de l'entreprise *</label>
            <input type="text" class="form-control-sp" [(ngModel)]="nom" name="nom" required placeholder="Ex. TechSfax">
          </div>
          <div class="form-group">
            <label class="form-label">Contact / E-mail *</label>
            <input type="text" class="form-control-sp" [(ngModel)]="contact" name="contact" required placeholder="rh@entreprise.tn">
          </div>
        </div>

        <div class="form-grid-2">
          <div class="form-group">
            <label class="form-label">Secteur *</label>
            <select class="form-control-sp" [(ngModel)]="secteur" name="secteur" required>
              <option *ngFor="let s of secteurOptions" [value]="s">{{ s }}</option>
            </select>
          </div>
          <div class="form-group">
            <label class="form-label">Adresse / Ville *</label>
            <input type="text" class="form-control-sp" [(ngModel)]="adresse" name="adresse" required placeholder="Ex. Sfax">
          </div>
        </div>

        <div class="form-actions">
          <a routerLink="/admin/entreprises" class="btn-outline-sp">Annuler</a>
          <button type="submit" class="btn-primary-sp" [disabled]="saving">
            <i class="bi bi-check2"></i> {{ saving ? 'Enregistrement...' : (isEdit ? 'Enregistrer' : 'Ajouter l’entreprise') }}
          </button>
        </div>
      </form>
    </div>
  `
})
export class AdminEntrepriseFormComponent implements OnInit {
  isEdit = false;
  editId?: number;
  saving = false;
  error = '';

  nom = '';
  contact = '';
  secteur = 'IT';
  adresse = '';

  private readonly baseSecteurs = ['IT', 'Développement logiciel', 'Données et logiciel', 'Services numériques', 'Design et multimédia', 'Industrie'];

  constructor(
    public data: StageDataService,
    private readonly api: ApiService,
    private readonly route: ActivatedRoute,
    private readonly router: Router
  ) {}

  get secteurOptions(): string[] {
    return this.secteur && !this.baseSecteurs.includes(this.secteur)
      ? [this.secteur, ...this.baseSecteurs]
      : this.baseSecteurs;
  }

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.isEdit = true;
      this.editId = Number(idParam);
      this.api.get<any>('entreprises', this.editId).subscribe({
        next: e => {
          this.nom = e.nom || '';
          this.contact = e.contact || '';
          this.secteur = e.secteur || 'IT';
          this.adresse = e.adresse || '';
        },
        error: () => {
          this.error = 'Impossible de charger les informations de l’entreprise.';
        }
      });
    }
  }

  save(): void {
    this.error = '';
    if (!this.nom.trim()) {
      this.error = 'Le nom de l’entreprise est obligatoire.';
      return;
    }
    this.saving = true;
    this.data.saveEntreprise({
      nom: this.nom.trim(),
      adresse: this.adresse.trim(),
      secteur: this.secteur,
      contact: this.contact.trim()
    }, this.editId).subscribe({
      next: () => {
        this.saving = false;
        this.router.navigate(['/admin/entreprises']);
      },
      error: (err) => {
        this.saving = false;
        this.error = err?.error?.detail || err?.error?.erreur || 'Enregistrement impossible.';
      }
    });
  }
}
