import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-confirm-dialog',
  template: `
    <div class="modal-backdrop" *ngIf="open" (click)="cancel.emit()">
      <div class="modal-card" (click)="$event.stopPropagation()">
        <div style="display: flex; align-items: center; gap: 12px; margin-bottom: 12px;">
          <div class="icon-box" style="background: #FEE2E2; color: #DC2626;">
            <i class="bi bi-trash3"></i>
          </div>
          <div>
            <h3 style="font-size: 16px; font-weight: 700;">{{ title }}</h3>
            <p class="kpi-label" style="font-size: 12px;">Cette action est irréversible.</p>
          </div>
        </div>
        <p style="font-size: 14px; color: #475467; line-height: 1.5; margin-bottom: 20px;">
          {{ message }}
        </p>
        <div style="display: flex; justify-content: flex-end; gap: 10px;">
          <button type="button" class="btn-outline-sp" (click)="cancel.emit()">Annuler</button>
          <button type="button" class="btn-danger-sp" (click)="confirm.emit()">
            <i class="bi bi-trash3"></i> {{ confirmLabel }}
          </button>
        </div>
      </div>
    </div>
  `
})
export class ConfirmDialogComponent {
  @Input() open = false;
  @Input() title = 'Confirmer la suppression';
  @Input() message = 'Voulez-vous vraiment supprimer cet élément ?';
  @Input() confirmLabel = 'Supprimer';
  @Output() confirm = new EventEmitter<void>();
  @Output() cancel = new EventEmitter<void>();
}
