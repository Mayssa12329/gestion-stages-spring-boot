import { Component, Input } from '@angular/core';
import { NavItem } from '../../../core/models/stage.models';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-sidebar',
  template: `
    <aside class="sidebar">
      <div>
        <a [routerLink]="brandLink" class="brand">
          <div class="brand-icon"><i class="bi bi-mortarboard-fill"></i></div>
          <div>
            <div class="brand-title">StagePilot</div>
            <div class="brand-sub">Portail des stages · IIT</div>
          </div>
        </a>

        <div class="nav-section">{{ sectionLabel }}</div>
        <ul class="nav-menu">
          <li *ngFor="let item of navItems">
            <a [routerLink]="item.route" routerLinkActive="active" class="nav-link">
              <i class="bi" [ngClass]="item.icon"></i> {{ item.label }}
            </a>
          </li>
        </ul>
      </div>

      <div class="sidebar-footer">
        <div style="display: flex; align-items: center; gap: 10px;">
          <div class="avatar-soft"><i class="bi bi-person"></i></div>
          <div>
            <div style="font-size: 13px; font-weight: 600;">{{ roleLabel }}</div>
            <div style="font-size: 11px; color: #667085;">Espace connecté</div>
          </div>
        </div>
        <button type="button" class="btn-icon" title="Déconnexion" (click)="logout()">
          <i class="bi bi-box-arrow-right"></i>
        </button>
      </div>
    </aside>
  `
})
export class SidebarComponent {
  @Input() brandLink = '/admin/dashboard';
  @Input() sectionLabel = 'Pilotage';
  @Input() roleLabel = 'Administration';
  @Input() navItems: NavItem[] = [];

  constructor(private auth: AuthService) {}

  logout(): void {
    this.auth.logout();
  }
}
