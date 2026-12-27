import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-status-badge',
  template: `<span class="badge-sp" [ngClass]="badgeClass">{{ label }}</span>`
})
export class StatusBadgeComponent {
  @Input() label = '';
  @Input() variant?: 'success' | 'warning' | 'info' | 'neutral' | 'danger';

  get badgeClass(): string {
    if (this.variant) return `badge-${this.variant}`;
    const map: Record<string, string> = {
      'Terminé': 'badge-success',
      'Validée': 'badge-success',
      'Validé': 'badge-success',
      'Affecté': 'badge-success',
      'Disponible': 'badge-success',
      'Actif': 'badge-success',
      'Terminée': 'badge-success',
      'Observation': 'badge-success',
      'En cours': 'badge-info',
      'Prévue': 'badge-info',
      'Recommandation': 'badge-info',
      'À affecter': 'badge-warning',
      'À valider': 'badge-warning',
      'Complet': 'badge-warning',
      "Point d'attention": 'badge-warning',
      'À venir': 'badge-neutral',
      'Sans stage actif': 'badge-neutral'
    };
    return map[this.label] || 'badge-neutral';
  }
}
