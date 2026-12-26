import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { NavItem, UserRole } from '../../core/models/stage.models';

@Component({
  selector: 'app-portal-layout',
  template: `
    <app-sidebar
      [brandLink]="brandLink"
      [sectionLabel]="sectionLabel"
      [roleLabel]="roleLabel"
      [navItems]="navItems">
    </app-sidebar>

    <div class="main-wrapper">
      <app-topbar [roleTitle]="roleTitle"></app-topbar>
      <main class="content">
        <router-outlet></router-outlet>
      </main>
      <app-footer></app-footer>
    </div>
  `
})
export class PortalLayoutComponent implements OnInit {
  role: UserRole = 'admin';
  brandLink = '/admin/dashboard';
  sectionLabel = 'Pilotage';
  roleLabel = 'Administration';
  roleTitle = 'Administration pédagogique';
  navItems: NavItem[] = [];

  private readonly configs: Record<UserRole, { brandLink: string; sectionLabel: string; roleLabel: string; roleTitle: string; navItems: NavItem[] }> = {
    admin: {
      brandLink: '/admin/dashboard',
      sectionLabel: 'Pilotage',
      roleLabel: 'Administration',
      roleTitle: 'Administration pédagogique',
      navItems: [
        { label: "Vue d'ensemble", route: '/admin/dashboard', icon: 'bi-grid' },
        { label: 'Étudiants', route: '/admin/etudiants', icon: 'bi-people' },
        { label: 'Enseignants', route: '/admin/enseignants', icon: 'bi-mortarboard' },
        { label: 'Entreprises', route: '/admin/entreprises', icon: 'bi-building' },
        { label: 'Stages', route: '/admin/stages', icon: 'bi-briefcase' },
        { label: 'Offres & Candidatures', route: '/admin/offres', icon: 'bi-megaphone' },
        { label: 'Statistiques', route: '/admin/statistiques', icon: 'bi-bar-chart-line' }
      ]
    },
    enseignant: {
      brandLink: '/enseignant/dashboard',
      sectionLabel: 'Encadrement',
      roleLabel: 'Enseignant',
      roleTitle: 'Enseignant encadrant',
      navItems: [
        { label: "Vue d'ensemble", route: '/enseignant/dashboard', icon: 'bi-grid' },
        { label: 'Mes étudiants', route: '/enseignant/etudiants', icon: 'bi-people' },
        { label: 'Réunions', route: '/enseignant/reunions', icon: 'bi-calendar-event' },
        { label: 'Observations', route: '/enseignant/observations', icon: 'bi-chat-left-text' },
        { label: 'Validations', route: '/enseignant/validations', icon: 'bi-check2' }
      ]
    },
    etudiant: {
      brandLink: '/etudiant/dashboard',
      sectionLabel: 'Mon stage',
      roleLabel: 'Étudiant',
      roleTitle: 'Étudiant stagiaire',
      navItems: [
        { label: "Vue d'ensemble", route: '/etudiant/dashboard', icon: 'bi-grid' },
        { label: 'Informations du stage', route: '/etudiant/stage', icon: 'bi-briefcase' },
        { label: 'Mon avancement', route: '/etudiant/avancement', icon: 'bi-bar-chart-line' },
        { label: 'Mes livrables', route: '/etudiant/livrables', icon: 'bi-file-earmark-text' },
        { label: 'Observations', route: '/etudiant/observations', icon: 'bi-chat-left-text' },
        { label: 'Offres de stage', route: '/etudiant/offres', icon: 'bi-megaphone' }
      ]
    }
  };

  constructor(private route: ActivatedRoute) {}

  ngOnInit(): void {
    const r = (this.route.snapshot.data['role'] as UserRole) || 'admin';
    this.role = r;
    const cfg = this.configs[r];
    this.brandLink = cfg.brandLink;
    this.sectionLabel = cfg.sectionLabel;
    this.roleLabel = cfg.roleLabel;
    this.roleTitle = cfg.roleTitle;
    this.navItems = cfg.navItems;
  }
}
