import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-kpi-card',
  template: `
    <div class="card-sp" *ngIf="layout === 'vertical'">
      <div style="display: flex; align-items: center; gap: 10px; margin-bottom: 10px;">
        <div class="icon-box" [ngClass]="'icon-' + color"><i class="bi" [ngClass]="icon"></i></div>
        <span class="kpi-label">{{ label }}</span>
      </div>
      <div class="kpi-value">{{ value }}</div>
      <div class="kpi-label" style="font-size: 12px; margin-top: 4px;" *ngIf="hint">{{ hint }}</div>
    </div>

    <div class="card-sp" *ngIf="layout === 'horizontal'" style="display: flex; align-items: center; gap: 14px;">
      <div class="icon-box" [ngClass]="'icon-' + color"><i class="bi" [ngClass]="icon"></i></div>
      <div>
        <div class="kpi-value">{{ value }}</div>
        <div class="kpi-label">{{ label }}</div>
      </div>
    </div>
  `
})
export class KpiCardComponent {
  @Input() icon = 'bi-briefcase';
  @Input() color: 'purple' | 'blue' | 'amber' | 'green' = 'purple';
  @Input() label = '';
  @Input() value: string | number = 0;
  @Input() hint = '';
  @Input() layout: 'vertical' | 'horizontal' = 'vertical';
}
