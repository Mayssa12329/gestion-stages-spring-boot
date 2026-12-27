import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-hero-banner',
  template: `
    <div class="hero-banner">
      <div>
        <div style="font-size: 11px; letter-spacing: 0.08em; opacity: 0.75; margin-bottom: 6px; text-transform: uppercase;">
          {{ kicker }}
        </div>
        <h2 style="font-size: 24px; font-weight: 700; margin-bottom: 8px;">{{ title }}</h2>
        <p style="font-size: 14px; opacity: 0.85; margin-bottom: 18px;" *ngIf="description">
          {{ description }}
        </p>
        <a *ngIf="ctaLabel && ctaLink" [routerLink]="ctaLink" class="btn-outline-sp"
           style="background: #fff; color: #5B46E5; border: none;">
          {{ ctaLabel }} <i class="bi bi-arrow-right"></i>
        </a>
      </div>
      <div style="opacity: 0.9;" *ngIf="showChart">
        <svg width="210" height="100" viewBox="0 0 210 100" fill="none">
          <rect x="1" y="1" width="208" height="98" rx="12" fill="rgba(255,255,255,0.06)"
                stroke="rgba(255,255,255,0.12)" />
          <polyline points="20,76 60,76 90,56 125,56 155,36 185,22" fill="none" stroke="#A594FF"
                    stroke-width="2.5" />
          <circle cx="60" cy="76" r="4" fill="#251D5A" stroke="#A594FF" stroke-width="2" />
          <circle cx="125" cy="56" r="4" fill="#251D5A" stroke="#A594FF" stroke-width="2" />
          <circle cx="185" cy="22" r="8" fill="#A594FF" />
        </svg>
      </div>
    </div>
  `
})
export class HeroBannerComponent {
  @Input() kicker = "VUE D'ENSEMBLE";
  @Input() title = '';
  @Input() description = '';
  @Input() ctaLabel = '';
  @Input() ctaLink = '';
  @Input() showChart = true;
}
