import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-data-toolbar',
  template: `
    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; gap: 12px; flex-wrap: wrap;">
      <div>
        <h3 style="font-size: 16px; font-weight: 700;">{{ title }}</h3>
        <p class="kpi-label" style="font-size: 12px;">{{ count }} résultat{{ count > 1 ? 's' : '' }}</p>
      </div>
      <div style="display: flex; gap: 10px; flex-wrap: wrap;">
        <input type="text"
               [placeholder]="searchPlaceholder"
               [ngModel]="searchTerm"
               (ngModelChange)="searchTermChange.emit($event)"
               class="form-control-sp"
               style="padding: 8px 14px; font-size: 13px; width: 230px;">
        <select *ngIf="filterOptions.length"
                [ngModel]="selectedFilter"
                (ngModelChange)="selectedFilterChange.emit($event)"
                class="form-control-sp"
                style="padding: 8px 14px; font-size: 13px; color: #5B46E5; font-weight: 600; width: auto;">
          <option *ngFor="let opt of filterOptions" [value]="opt">{{ opt }}</option>
        </select>
      </div>
    </div>
  `
})
export class DataToolbarComponent {
  @Input() title = '';
  @Input() count = 0;
  @Input() searchPlaceholder = 'Rechercher...';
  @Input() searchTerm = '';
  @Input() filterOptions: string[] = [];
  @Input() selectedFilter = '';
  @Output() searchTermChange = new EventEmitter<string>();
  @Output() selectedFilterChange = new EventEmitter<string>();
}
