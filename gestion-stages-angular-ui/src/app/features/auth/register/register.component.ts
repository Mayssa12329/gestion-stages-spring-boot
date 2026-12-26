import { Component } from '@angular/core';
import { AuthService } from '../../../core/services/auth.service';
import { ApiService } from '../../../core/services/api.service';

@Component({
  selector: 'app-register',
  template: `
    <div class="auth-page">
      <div class="auth-card auth-card-wide">
        <div class="brand" style="justify-content: center; padding-bottom: 18px;">
          <div class="brand-icon"><i class="bi bi-mortarboard-fill"></i></div>
          <div>
            <div class="brand-title">StagePilot</div>
            <div class="brand-sub">Inscription étudiant · IIT</div>
          </div>
        </div>

        <h1 style="font-size: 22px; font-weight: 700; text-align: center; margin-bottom: 6px;">Créer un compte étudiant</h1>
        <p style="font-size: 13px; color: #667085; text-align: center; margin-bottom: 20px;">
          Réservé aux étudiants stagiaires. Les comptes admin et enseignants sont gérés par l'administration.
        </p>

        <div *ngIf="error" style="background: #FEF3F2; color: #B42318; border: 1px solid #FECDCA; border-radius: 8px; padding: 10px 12px; font-size: 13px; margin-bottom: 14px;">
          <i class="bi bi-exclamation-circle"></i> {{ error }}
        </div>

        <form (ngSubmit)="onSubmit()">
          <div class="form-grid-2">
            <div class="form-group">
              <label class="form-label">Nom complet *</label>
              <input type="text" class="form-control-sp" [(ngModel)]="nom" name="nom" required placeholder="Amira Ben Salem">
            </div>
            <div class="form-group">
              <label class="form-label">Niveau *</label>
              <select class="form-control-sp" [(ngModel)]="niveau" name="niveau" required>
                <option value="ING1">ING1</option>
                <option value="ING2">ING2</option>
                <option value="ING3">ING3</option>
                <option value="3A">3A</option>
                <option value="L3">L3</option>
                <option value="M2">M2</option>
              </select>
            </div>
          </div>

          <div class="form-grid-2">
            <div class="form-group">
              <label class="form-label">Filière *</label>
              <select class="form-control-sp" [(ngModel)]="filiere" name="filiere">
                <option>Génie logiciel</option>
                <option>Systèmes et réseaux</option>
                <option>Multimédia</option>
              </select>
            </div>
            <div class="form-group">
              <label class="form-label">Adresse e-mail *</label>
              <input type="email" class="form-control-sp" [(ngModel)]="email" name="email" required
                     autocomplete="username" placeholder="etudiant@iit.tn">
            </div>
          </div>

          <div class="form-grid-2">
            <div class="form-group">
              <label class="form-label">Mot de passe *</label>
              <input type="password" class="form-control-sp" [(ngModel)]="password" name="password" required
                     minlength="6" autocomplete="new-password" placeholder="Min. 6 caractères">
            </div>
            <div class="form-group">
              <label class="form-label">Confirmer *</label>
              <input type="password" class="form-control-sp" [(ngModel)]="confirmPassword" name="confirmPassword" required
                     autocomplete="new-password" placeholder="••••••••">
            </div>
          </div>

          <button type="submit" class="btn-primary-sp" [disabled]="loading" style="width: 100%; justify-content: center; margin-top: 8px;">
            <i class="bi bi-person-plus"></i> {{ loading ? 'Création...' : "S'inscrire" }}
          </button>
        </form>

        <div style="text-align: center; margin-top: 18px; font-size: 13px; color: #667085;">
          Déjà inscrit ?
          <a routerLink="/auth/login" style="color: #5B46E5; font-weight: 600; text-decoration: none;">
            Se connecter
          </a>
        </div>
      </div>
    </div>
  `
})
export class RegisterComponent {
  nom = '';
  niveau = 'ING3';
  filiere = 'Génie logiciel';
  email = '';
  password = '';
  confirmPassword = '';
  error = '';
  loading = false;

  constructor(private readonly api: ApiService, private readonly auth: AuthService) {}

  onSubmit(): void {
    this.error = '';
    if (!this.nom.trim() || !this.email.trim() || !this.password) {
      this.error = 'Veuillez remplir tous les champs obligatoires.';
      return;
    }
    if (this.password.length < 6) {
      this.error = 'Le mot de passe doit contenir au moins 6 caractères.';
      return;
    }
    if (this.password !== this.confirmPassword) {
      this.error = 'Les mots de passe ne correspondent pas.';
      return;
    }
    const [nom, ...prenom] = this.nom.trim().split(/\s+/);
    this.loading = true;
    this.api.create('etudiants', {
      nom,
      prenom: prenom.join(' ') || nom,
      email: this.email.trim(),
      motDePasse: this.password,
      filiere: this.filiere,
      niveau: this.niveau.trim() || 'ING3'
    }).subscribe({
      next: () => {
        this.auth.login(this.email, this.password).subscribe({
          next: () => { this.loading = false; },
          error: () => { this.loading = false; this.error = 'Compte créé, mais connexion automatique échouée.'; }
        });
      },
      error: (err) => {
        this.loading = false;
        this.error = err?.error?.detail || err?.error?.erreur || 'Inscription impossible. Vérifiez les données saisies.';
      }
    });
  }
}
