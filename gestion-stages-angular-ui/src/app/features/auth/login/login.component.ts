import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { UserRole } from '../../../core/models/stage.models';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  template: `
    <div class="auth-page">
      <div class="auth-card">
        <div class="brand" style="justify-content: center; padding-bottom: 20px;">
          <div class="brand-icon"><i class="bi bi-mortarboard-fill"></i></div>
          <div>
            <div class="brand-title">StagePilot</div>
            <div class="brand-sub">Portail des stages · IIT</div>
          </div>
        </div>

        <h1 style="font-size: 22px; font-weight: 700; text-align: center; margin-bottom: 6px;">Connexion</h1>
        <p style="font-size: 13px; color: #667085; text-align: center; margin-bottom: 20px;">
          Connectez-vous avec votre compte IIT (authentification JWT sécurisée).
        </p>

        <div class="role-tabs">
          <button type="button" class="role-tab" [class.active]="role === 'admin'" (click)="selectRole('admin')">
            Admin
          </button>
          <button type="button" class="role-tab" [class.active]="role === 'enseignant'" (click)="selectRole('enseignant')">
            Enseignant
          </button>
          <button type="button" class="role-tab" [class.active]="role === 'etudiant'" (click)="selectRole('etudiant')">
            Étudiant
          </button>
        </div>

        <div *ngIf="error" style="background: #FEF3F2; color: #B42318; border: 1px solid #FECDCA; border-radius: 8px; padding: 10px 12px; font-size: 13px; margin-bottom: 14px;">
          <i class="bi bi-exclamation-circle"></i> {{ error }}
        </div>

        <form (ngSubmit)="onSubmit()">
          <div class="form-group">
            <label class="form-label">Adresse e-mail *</label>
            <input type="email" class="form-control-sp" [(ngModel)]="email" name="email" required
                   autocomplete="username" placeholder="nom@iit.tn">
          </div>

          <div class="form-group">
            <label class="form-label">Mot de passe *</label>
            <input type="password" class="form-control-sp" [(ngModel)]="password" name="password" required
                   autocomplete="current-password" placeholder="••••••••">
          </div>

          <button type="submit" class="btn-primary-sp" [disabled]="loading" style="width: 100%; justify-content: center; margin-top: 8px;">
            <i class="bi bi-box-arrow-in-right"></i> {{ loading ? 'Connexion...' : 'Se connecter' }}
          </button>
        </form>

        <div *ngIf="role === 'etudiant'" style="text-align: center; margin-top: 18px; font-size: 13px; color: #667085;">
          Nouveau stagiaire ?
          <a routerLink="/auth/register" style="color: #5B46E5; font-weight: 600; text-decoration: none;">
            Créer un compte étudiant
          </a>
        </div>

        <div style="text-align: center; margin-top: 14px; font-size: 12px; color: #98A2B3;">
          API Spring Boot · JWT Stateless
        </div>
      </div>
    </div>
  `
})
export class LoginComponent implements OnInit {
  role: UserRole = 'admin';
  email = 'admin@iit.tn';
  password = '';
  error = '';
  loading = false;

  constructor(private readonly auth: AuthService, private readonly route: ActivatedRoute) {}

  ngOnInit(): void {
    if (this.route.snapshot.queryParamMap.get('expired') === '1') {
      this.error = 'Votre session a expiré. Veuillez vous reconnecter.';
    }
  }

  selectRole(r: UserRole): void {
    this.role = r;
    const defaults: Record<UserRole, string> = {
      admin: 'admin@iit.tn',
      enseignant: 'sami@iit.tn',
      etudiant: 'sara@iit.tn'
    };
    this.email = defaults[r];
    this.error = '';
  }

  onSubmit(): void {
    if (!this.email.trim() || !this.password) {
      this.error = 'Veuillez saisir votre e-mail et votre mot de passe.';
      return;
    }
    this.error = '';
    this.loading = true;
    this.auth.login(this.email, this.password).subscribe({
      next: () => { this.loading = false; },
      error: (err) => {
        this.loading = false;
        this.error = err?.error?.erreur || err?.error?.detail || 'Identifiants invalides ou serveur indisponible.';
      }
    });
  }
}
