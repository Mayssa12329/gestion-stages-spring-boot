import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ApiService } from '../../../core/services/api.service';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-admin-enseignant-form',
  template: `
    <app-page-header
      kicker="Administration / Enseignants"
      [title]="isEdit ? 'Modifier un enseignant' : 'Ajouter un enseignant'"
      subtitle="Renseignez les informations de l'encadrant pédagogique.">
    </app-page-header>

    <div class="card-sp" style="max-width: 720px;">
      <div *ngIf="error" style="background: #FEF3F2; color: #B42318; border: 1px solid #FECDCA; border-radius: 8px; padding: 10px 12px; font-size: 13px; margin-bottom: 14px;">
        <i class="bi bi-exclamation-circle"></i> {{ error }}
      </div>

      <form (ngSubmit)="save()">
        <div class="form-grid-2">
          <div class="form-group">
            <label class="form-label">Nom *</label>
            <input type="text" class="form-control-sp" [(ngModel)]="nom" name="nom" required placeholder="Ex. Trabelsi">
          </div>
          <div class="form-group">
            <label class="form-label">Prénom *</label>
            <input type="text" class="form-control-sp" [(ngModel)]="prenom" name="prenom" required placeholder="Ex. Sami">
          </div>
        </div>

        <div class="form-grid-2">
          <div class="form-group">
            <label class="form-label">Adresse e-mail *</label>
            <input type="email" class="form-control-sp" [(ngModel)]="email" name="email" required placeholder="sami@iit.tn">
          </div>
          <div class="form-group">
            <label class="form-label">Mot de passe {{ isEdit ? '(laisser vide pour conserver)' : '*' }}</label>
            <input type="password" class="form-control-sp" [(ngModel)]="motDePasse" name="motDePasse" [required]="!isEdit" placeholder="••••••••">
          </div>
        </div>

        <div class="form-group">
          <label class="form-label">Spécialité *</label>
          <select class="form-control-sp" [(ngModel)]="specialite" name="specialite" required>
            <option *ngFor="let s of specialiteOptions" [value]="s">{{ s }}</option>
          </select>
        </div>

        <div class="form-actions">
          <a routerLink="/admin/enseignants" class="btn-outline-sp">Annuler</a>
          <button type="submit" class="btn-primary-sp" [disabled]="saving">
            <i class="bi bi-check2"></i> {{ saving ? 'Enregistrement...' : (isEdit ? 'Enregistrer' : 'Ajouter l’enseignant') }}
          </button>
        </div>
      </form>
    </div>
  `
})
export class AdminEnseignantFormComponent implements OnInit {
  isEdit = false;
  editId?: number;
  saving = false;
  error = '';

  nom = '';
  prenom = '';
  email = '';
  motDePasse = '';
  specialite = 'Informatique';

  private readonly baseSpecialites = ['Informatique', 'Java', 'Génie logiciel', 'Réseaux', 'Multimédia', 'IA & Data'];

  constructor(
    public data: StageDataService,
    private readonly api: ApiService,
    private readonly route: ActivatedRoute,
    private readonly router: Router
  ) {}

  get specialiteOptions(): string[] {
    return this.specialite && !this.baseSpecialites.includes(this.specialite)
      ? [this.specialite, ...this.baseSpecialites]
      : this.baseSpecialites;
  }

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.isEdit = true;
      this.editId = Number(idParam);
      this.api.get<any>('enseignants', this.editId).subscribe({
        next: e => {
          this.nom = e.nom || '';
          this.prenom = e.prenom || '';
          this.email = e.email || '';
          this.specialite = e.specialite || 'Informatique';
        },
        error: () => {
          this.error = 'Impossible de charger les informations de l’enseignant.';
        }
      });
    }
  }

  save(): void {
    this.error = '';
    if (!this.nom.trim() || !this.prenom.trim() || !this.email.trim() || !this.specialite) {
      this.error = 'Veuillez remplir tous les champs obligatoires.';
      return;
    }
    if (!this.isEdit && !this.motDePasse.trim()) {
      this.error = 'Le mot de passe est obligatoire à la création.';
      return;
    }
    this.saving = true;
    this.data.saveEnseignant({
      nom: this.nom.trim(),
      prenom: this.prenom.trim(),
      email: this.email.trim(),
      motDePasse: this.motDePasse.trim() || null,
      specialite: this.specialite
    }, this.editId).subscribe({
      next: () => {
        this.saving = false;
        this.router.navigate(['/admin/enseignants']);
      },
      error: (err) => {
        this.saving = false;
        this.error = err?.error?.detail || err?.error?.erreur || 'Enregistrement impossible.';
      }
    });
  }
}
