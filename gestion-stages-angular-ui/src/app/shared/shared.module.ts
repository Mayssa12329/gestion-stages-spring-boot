import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';

import { SidebarComponent } from './components/sidebar/sidebar.component';
import { TopbarComponent } from './components/topbar/topbar.component';
import { FooterComponent } from './components/footer/footer.component';
import { PageHeaderComponent } from './components/page-header/page-header.component';
import { HeroBannerComponent } from './components/hero-banner/hero-banner.component';
import { KpiCardComponent } from './components/kpi-card/kpi-card.component';
import { StatusBadgeComponent } from './components/status-badge/status-badge.component';
import { ConfirmDialogComponent } from './components/confirm-dialog/confirm-dialog.component';
import { DataToolbarComponent } from './components/data-toolbar/data-toolbar.component';

const COMPONENTS = [
  SidebarComponent,
  TopbarComponent,
  FooterComponent,
  PageHeaderComponent,
  HeroBannerComponent,
  KpiCardComponent,
  StatusBadgeComponent,
  ConfirmDialogComponent,
  DataToolbarComponent
];

@NgModule({
  declarations: [...COMPONENTS],
  imports: [CommonModule, FormsModule, ReactiveFormsModule, RouterModule],
  exports: [CommonModule, FormsModule, ReactiveFormsModule, RouterModule, ...COMPONENTS]
})
export class SharedModule {}
