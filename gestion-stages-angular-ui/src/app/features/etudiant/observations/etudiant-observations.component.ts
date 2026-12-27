import { Component } from '@angular/core';
import { StageDataService } from '../../../core/services/stage-data.service';

@Component({
  selector: 'app-etudiant-observations',
  template: `
    <app-page-header
      kicker="Mon stage"
      title="Observations & recommandations"
      subtitle="Consultez les retours et recommandations publiés par votre encadrant.">
    </app-page-header>

    <div style="display: flex; flex-direction: column; gap: 16px;">
      <div class="card-sp" *ngFor="let o of data.observations">
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px;">
          <div style="display: flex; align-items: center; gap: 10px;">
            <div class="avatar-soft"><i class="bi bi-chat-left-text"></i></div>
            <div>
              <strong>{{ o.titre }}</strong>
              <div style="font-size: 12px; color: #667085;">{{ o.auteur }} · {{ o.date }}</div>
            </div>
          </div>
          <app-status-badge [label]="o.type"></app-status-badge>
        </div>
        <p style="font-size: 14px; color: #475467; line-height: 1.6; margin-bottom: 12px;">
          {{ o.message }}
        </p>

        <div *ngIf="o.recommandations.length" style="background: #F9FAFB; border-radius: 8px; padding: 12px 14px; border: 1px solid #EAECF0;">
          <div style="font-size: 12px; font-weight: 600; color: #5B46E5; margin-bottom: 8px;">
            <i class="bi bi-lightbulb"></i> Recommandations de l'encadrant
          </div>
          <ul style="margin: 0; padding-left: 18px; font-size: 13px; color: #344054; line-height: 1.6;">
            <li *ngFor="let rec of o.recommandations">
              {{ rec.texte }} <span style="font-size: 11px; color: #98A2B3;">({{ rec.date }})</span>
            </li>
          </ul>
        </div>
      </div>

      <div class="card-sp" *ngIf="!data.observations.length">
        <p style="font-size: 14px; color: #667085; margin: 0;">Aucune observation publiée pour le moment.</p>
      </div>
    </div>
  `
})
export class EtudiantObservationsComponent {
  constructor(public data: StageDataService) {}
}
