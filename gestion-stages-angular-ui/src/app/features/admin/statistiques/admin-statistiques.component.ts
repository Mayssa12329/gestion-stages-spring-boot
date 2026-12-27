import { Component } from '@angular/core';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-admin-statistiques',
  template: `
    <app-page-header
      kicker="Administration"
      title="Statistiques"
      subtitle="Visualisez la répartition des stages et l'évolution des dossiers en temps réel.">
    </app-page-header>

    <div class="kpi-grid-4">
      <app-kpi-card layout="horizontal" icon="bi-briefcase" color="purple" label="Stages enregistrés" [value]="total"></app-kpi-card>
      <app-kpi-card layout="horizontal" icon="bi-clock" color="blue" label="Stages en cours" [value]="enCours"></app-kpi-card>
      <app-kpi-card layout="horizontal" icon="bi-check2" color="green" label="Stages terminés" [value]="termines"></app-kpi-card>
      <app-kpi-card layout="horizontal" icon="bi-person" color="amber" label="Sans encadrant" [value]="sansEncadrant"></app-kpi-card>
    </div>

    <div class="card-sp" style="margin-bottom: 24px;">
      <h3 style="font-size: 16px; font-weight: 700;">Répartition des stages</h3>
      <p class="kpi-label" style="font-size: 12px; margin-bottom: 20px;">{{ total }} dossier(s) · par statut actuel</p>

      <div *ngFor="let item of repartition" style="margin-bottom: 18px;">
        <div style="display: flex; justify-content: space-between; font-size: 13px; margin-bottom: 6px;">
          <strong>{{ item.label }}</strong>
          <span style="color: #667085;">{{ item.count }} stage(s) · {{ item.pct }} %</span>
        </div>
        <div class="progress-track">
          <div class="progress-fill" [style.width.%]="item.pct" [style.background]="item.color"></div>
        </div>
      </div>

      <div style="border-top: 1px solid #EAECF0; padding-top: 14px; display: flex; justify-content: space-between; font-size: 13px;">
        <strong>Total</strong>
        <span style="color: #667085;">{{ total }} stage(s) · 100 %</span>
      </div>
    </div>

    <div class="hero-banner" style="padding: 20px 28px; margin-bottom: 0;">
      <div>
        <div style="font-size: 11px; letter-spacing: 0.08em; opacity: 0.75; margin-bottom: 4px;">ACTION PRIORITAIRE</div>
        <div style="font-size: 18px; font-weight: 700;">{{ sansEncadrant }} stage(s) attendent encore un encadrant.</div>
      </div>
      <a routerLink="/admin/stages" class="btn-outline-sp" style="background: #fff; color: #5B46E5; border: none;">
        Consulter les stages <i class="bi bi-arrow-right"></i>
      </a>
    </div>
  `
})
export class AdminStatistiquesComponent {
  constructor(public data: StageDataService) {}

  get total(): number {
    return this.data.statistiques?.total ?? this.data.stages.length;
  }

  get enCours(): number {
    return this.data.statistiques?.enCours ?? this.data.stages.filter(s => s.statut === 'En cours').length;
  }

  get termines(): number {
    return this.data.statistiques?.termines ?? this.data.stages.filter(s => s.statut === 'Terminé').length;
  }

  get sansEncadrant(): number {
    return this.data.statistiques?.sansEncadrant ?? this.data.stages.filter(s => !s.encadrant).length;
  }

  get repartition() {
    const t = this.total || 1;
    const pct = (n: number) => Math.round((n / t) * 1000) / 10;
    return [
      { label: 'En cours', count: this.enCours, pct: pct(this.enCours), color: '#5B46E5' },
      { label: 'Terminé', count: this.termines, pct: pct(this.termines), color: '#16A34A' },
      { label: 'Sans encadrant', count: this.sansEncadrant, pct: pct(this.sansEncadrant), color: '#D97706' }
    ];
  }
}
