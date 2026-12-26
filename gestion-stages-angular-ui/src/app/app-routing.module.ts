import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { PortalLayoutComponent } from './layout/portal-layout/portal-layout.component';
import { LoginComponent } from './features/auth/login/login.component';
import { RegisterComponent } from './features/auth/register/register.component';

import { AdminDashboardComponent } from './features/admin/dashboard/admin-dashboard.component';
import { AdminEtudiantsComponent } from './features/admin/etudiants/admin-etudiants.component';
import { AdminEtudiantFormComponent } from './features/admin/etudiant-form/admin-etudiant-form.component';
import { AdminEnseignantsComponent } from './features/admin/enseignants/admin-enseignants.component';
import { AdminEnseignantFormComponent } from './features/admin/enseignant-form/admin-enseignant-form.component';
import { AdminEntreprisesComponent } from './features/admin/entreprises/admin-entreprises.component';
import { AdminEntrepriseFormComponent } from './features/admin/entreprise-form/admin-entreprise-form.component';
import { AdminStagesComponent } from './features/admin/stages/admin-stages.component';
import { AdminStageFormComponent } from './features/admin/stage-form/admin-stage-form.component';
import { AdminStatistiquesComponent } from './features/admin/statistiques/admin-statistiques.component';
import { AdminOffresComponent } from './features/admin/offres/admin-offres.component';

import { EnseignantDashboardComponent } from './features/enseignant/dashboard/enseignant-dashboard.component';
import { EnseignantEtudiantsComponent } from './features/enseignant/etudiants/enseignant-etudiants.component';
import { EnseignantReunionsComponent } from './features/enseignant/reunions/enseignant-reunions.component';
import { EnseignantObservationsComponent } from './features/enseignant/observations/enseignant-observations.component';
import { EnseignantValidationsComponent } from './features/enseignant/validations/enseignant-validations.component';

import { EtudiantDashboardComponent } from './features/etudiant/dashboard/etudiant-dashboard.component';
import { EtudiantStageComponent } from './features/etudiant/stage/etudiant-stage.component';
import { EtudiantAvancementComponent } from './features/etudiant/avancement/etudiant-avancement.component';
import { EtudiantLivrablesComponent } from './features/etudiant/livrables/etudiant-livrables.component';
import { EtudiantObservationsComponent } from './features/etudiant/observations/etudiant-observations.component';
import { EtudiantOffresComponent } from './features/etudiant/offres/etudiant-offres.component';
import { AuthGuard, GuestGuard } from './core/guards/auth.guard';

const routes: Routes = [
  { path: '', redirectTo: 'auth/login', pathMatch: 'full' },

  // Auth (shared login + student-only register)
  { path: 'auth/login', component: LoginComponent, canActivate: [GuestGuard] },
  { path: 'auth/register', component: RegisterComponent, canActivate: [GuestGuard] },

  // Admin portal
  {
    path: 'admin',
    component: PortalLayoutComponent,
    canActivate: [AuthGuard],
    canActivateChild: [AuthGuard],
    data: { role: 'admin' },
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      { path: 'dashboard', component: AdminDashboardComponent },
      { path: 'etudiants', component: AdminEtudiantsComponent },
      { path: 'etudiants/nouveau', component: AdminEtudiantFormComponent },
      { path: 'etudiants/:id/modifier', component: AdminEtudiantFormComponent },
      { path: 'enseignants', component: AdminEnseignantsComponent },
      { path: 'enseignants/nouveau', component: AdminEnseignantFormComponent },
      { path: 'enseignants/:id/modifier', component: AdminEnseignantFormComponent },
      { path: 'entreprises', component: AdminEntreprisesComponent },
      { path: 'entreprises/nouvelle', component: AdminEntrepriseFormComponent },
      { path: 'entreprises/:id/modifier', component: AdminEntrepriseFormComponent },
      { path: 'stages', component: AdminStagesComponent },
      { path: 'stages/:id/modifier', component: AdminStageFormComponent },
      { path: 'offres', component: AdminOffresComponent },
      { path: 'statistiques', component: AdminStatistiquesComponent }
    ]
  },

  // Enseignant portal
  {
    path: 'enseignant',
    component: PortalLayoutComponent,
    canActivate: [AuthGuard],
    canActivateChild: [AuthGuard],
    data: { role: 'enseignant' },
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      { path: 'dashboard', component: EnseignantDashboardComponent },
      { path: 'etudiants', component: EnseignantEtudiantsComponent },
      { path: 'reunions', component: EnseignantReunionsComponent },
      { path: 'observations', component: EnseignantObservationsComponent },
      { path: 'validations', component: EnseignantValidationsComponent }
    ]
  },

  // Étudiant portal
  {
    path: 'etudiant',
    component: PortalLayoutComponent,
    canActivate: [AuthGuard],
    canActivateChild: [AuthGuard],
    data: { role: 'etudiant' },
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      { path: 'dashboard', component: EtudiantDashboardComponent },
      { path: 'stage', component: EtudiantStageComponent },
      { path: 'avancement', component: EtudiantAvancementComponent },
      { path: 'livrables', component: EtudiantLivrablesComponent },
      { path: 'observations', component: EtudiantObservationsComponent },
      { path: 'offres', component: EtudiantOffresComponent }
    ]
  },

  { path: '**', redirectTo: 'auth/login' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule {}
