import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HTTP_INTERCEPTORS, HttpClientModule } from '@angular/common/http';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { SharedModule } from './shared/shared.module';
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
import { AuthInterceptor } from './core/interceptors/auth.interceptor';

@NgModule({
  declarations: [
    AppComponent,
    PortalLayoutComponent,
    LoginComponent,
    RegisterComponent,
    AdminDashboardComponent,
    AdminEtudiantsComponent,
    AdminEtudiantFormComponent,
    AdminEnseignantsComponent,
    AdminEnseignantFormComponent,
    AdminEntreprisesComponent,
    AdminEntrepriseFormComponent,
    AdminStagesComponent,
    AdminStageFormComponent,
    AdminOffresComponent,
    AdminStatistiquesComponent,
    EnseignantDashboardComponent,
    EnseignantEtudiantsComponent,
    EnseignantReunionsComponent,
    EnseignantObservationsComponent,
    EnseignantValidationsComponent,
    EtudiantDashboardComponent,
    EtudiantStageComponent,
    EtudiantAvancementComponent,
    EtudiantLivrablesComponent,
    EtudiantObservationsComponent,
    EtudiantOffresComponent
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    SharedModule,
    HttpClientModule
  ],
  providers: [{ provide: HTTP_INTERCEPTORS, useClass: AuthInterceptor, multi: true }],
  bootstrap: [AppComponent]
})
export class AppModule {}
