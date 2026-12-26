import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-topbar',
  template: `
    <header class="topbar">
      <div class="breadcrumb-text">
        Espace de suivi &nbsp;›&nbsp; <strong>{{ roleTitle }}</strong>
      </div>
      <div class="semester-badge">
        <i class="bi bi-calendar3"></i> Semestre 2 · 2026–2027
      </div>
    </header>
  `
})
export class TopbarComponent {
  @Input() roleTitle = 'Administration pédagogique';
}
