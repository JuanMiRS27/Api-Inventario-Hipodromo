import { Component, inject } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { RouterOutlet } from '@angular/router';
import { MatIconRegistry } from '@angular/material/icon';

const HORSESHOE_SVG = `
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24">
  <path
    d="M12 3.2A7.8 7.8 0 0 0 4.2 11v7.1c0 1.5 1.2 2.7 2.7 2.7h1.5c.8 0 1.4-.6 1.4-1.4S9.2 18 8.4 18H7v-7c0-2.8 2.2-5 5-5s5 2.2 5 5v7h-1.4c-.8 0-1.4.6-1.4 1.4s.6 1.4 1.4 1.4h1.5c1.5 0 2.7-1.2 2.7-2.7V11A7.8 7.8 0 0 0 12 3.2Z"
    fill="currentColor"
  />
  <circle cx="8.4" cy="9.4" r="1.1" fill="currentColor" />
  <circle cx="12" cy="8.3" r="1.1" fill="currentColor" />
  <circle cx="15.6" cy="9.4" r="1.1" fill="currentColor" />
</svg>
`;

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  template: `<router-outlet />`,
  styles: `:host { display: block; min-height: 100%; }`,
})
export class AppComponent {
  title = 'Hipodromo Chupivacca';
  private readonly iconRegistry = inject(MatIconRegistry);
  private readonly sanitizer = inject(DomSanitizer);

  constructor() {
    this.iconRegistry.addSvgIconLiteral(
      'horseshoe',
      this.sanitizer.bypassSecurityTrustHtml(HORSESHOE_SVG),
    );
  }
}
