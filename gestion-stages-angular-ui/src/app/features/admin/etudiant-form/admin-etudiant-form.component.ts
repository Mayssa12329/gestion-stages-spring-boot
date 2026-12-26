import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ApiService } from '../../../core/services/api.service';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-admin-etudiant-form',
  template: `
    <app-page-header
      kicker="Administration / Étudiants"
      [title]="isEdit ? 'Modifier un étudiant' : 'Ajouter un étudiant'"
      subtitle="Renseignez les informations du dossier étudiant.">
    </app-page-header>

    <div class="card-sp" style="max-width: 720px;">
      <div *ngIf="error" style="background: #FEF3F2; color: #B42318; border: 1px solid #FECDCA; border-radius: 8px; padding: 10px 12px; font-size: 13px; margin-bottom: 14px;">
        <i class="bi bi-exclamation-circle"></i> {{ error }}
      </div>

      <form (ngSubmit)="save()">
        <div class="form-grid-2">
          <div class="form-group">
            <label class="form-label">Nom *</label>
            <input type="text" class="form-control-sp" [(ngModel)]="nom" name="nom" required placeholder="Ex. Ben Ali">
          </div>
          <div class="form-group">
            <label class="form-label">Prénom *</label>
            <input type="text" class="form-control-sp" [(ngModel)]="prenom" name="prenom" required placeholder="Ex. Sara">
          </div>
        </div>

        <div class="form-grid-2">
          <div class="form-group">
            <label class="form-label">Adresse e-mail *</label>
            <input type="email" class="form-control-sp" [(ngModel)]="email" name="email" required placeholder="etudiant@iit.tn">
          </div>
          <div class="form-group">
            <label class="form-label">Mot de passe {{ isEdit ? '(laisser vide pour conserver)' : '*' }}</label>
            <input type="password" class="form-control-sp" [(ngModel)]="motDePasse" name="motDePasse" [required]="!isEdit" placeholder="••••••••">
          </div>
        </div>

        <div class="form-grid-2">
          <div class="form-group">
            <label class="form-label">Filière *</label>
            <select class="form-control-sp" [(ngModel)]="filiere" name="filiere" required>
              <option *ngFor="let f of filiereOptions" [value]="f">{{ f }}</option>
            </select>
          </div>
          <div class="form-group">
            <label class="form-label">Niveau *</label>
            <select class="form-control-sp" [(ngModel)]="niveau" name="niveau" required>
              <option *ngFor="let n of niveauOptions" [value]="n">{{ n }}</option>
            </select>
          </div>
        </div>

        <div class="form-actions">
          <a routerLink="/admin/etudiants" class="btn-outline-sp">Annuler</a>
          <button type="submit" class="btn-primary-sp" [disabled]="saving">
            <i class="bi bi-check2"></i> {{ saving ? 'Enregistrement...' : (isEdit ? 'Enregistrer les modifications' : 'Ajouter l’étudiant') }}
          </button>
        </div>
      </form>
    </div>
  `
})
export class AdminEtudiantFormComponent implements OnInit {
  isEdit = false;
  editId?: number;
  saving = false;
  error = '';

  nom = '';
  prenom = '';
  email = '';
  motDePasse = '';
  filiere = 'Génie logiciel';
  niveau = 'ING3';

  private readonly baseFilieres = ['Génie logiciel', 'GL', 'Systèmes et réseaux', 'Multimédia', 'IA & Data'];
  private readonly baseNiveaux = ['ING1', 'ING2', 'ING3', '3A', 'L3', 'M2'];

  constructor(
    public data: StageDataService,
    private readonly api: ApiService,
    private readonly route: ActivatedRoute,
    private readonly router: Router
  ) {}

  get filiereOptions(): string[] {
    return this.filiere && !this.baseFilieres.includes(this.filiere)
      ? [this.filiere, ...this.baseFilieres]
      : this.baseFilieres;
  }

  get niveauOptions(): string[] {
    return this.niveau && !this.baseNiveaux.includes(this.niveau)
      ? [this.niveau, ...this.baseNiveaux]
      : this.baseNiveaux;
  }

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.isEdit = true;
      this.editId = Number(idParam);
      this.api.get<any>('etudiants', this.editId).subscribe({
        next: e => {
          this.nom = e.nom || '';
          this.prenom = e.prenom || '';
          this.email = e.email || '';
          this.filiere = e.filiere || 'Génie logiciel';
          this.niveau = e.niveau || 'ING3';
        },
        error: () => {
          this.error = 'Impossible de charger les informations de l’étudiant.';
        }
      });
    }
  }

  save(): void {
    this.error = '';
    if (!this.nom.trim() || !this.prenom.trim() || !this.email.trim() || !this.filiere || !this.niveau) {
      this.error = 'Veuillez remplir tous les champs obligatoires.';
      return;
    }
    if (!this.isEdit && !this.motDePasse.trim()) {
      this.error = 'Le mot de passe est obligatoire à la création.';
      return;
    }
    this.saving = true;
    this.data.saveEtudiant({
      nom: this.nom.trim(),
      prenom: this.prenom.trim(),
      email: this.email.trim(),
      motDePasse: this.motDePasse.trim() || null,
      filiere: this.filiere,
      niveau: this.niveau
    }, this.editId).subscribe({
      next: () => {
        this.saving = false;
        this.router.navigate(['/admin/etudiants']);
      },
      error: (err) => {
        this.saving = false;
        this.error = err?.error?.detail || err?.error?.erreur || 'Enregistrement impossible.';
      }
    });
  }
}
