import { HttpClient } from '@angular/common/http';
import {
  ChangeDetectionStrategy,
  Component,
  Input,
  OnChanges,
  OnDestroy,
  SimpleChanges,
  inject,
  signal,
} from '@angular/core';

@Component({
  selector: 'app-secure-img',
  standalone: true,
  template: `<img [src]="url()" [alt]="alt" [class]="imgClass" loading="lazy" (error)="onImgError()" />`,
  styles: `
    :host {
      display: block;
      overflow: hidden;
      height: 100%;
      min-height: 0;
    }
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      object-position: center center;
      display: block;
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SecureImgComponent implements OnChanges, OnDestroy {
  private readonly http = inject(HttpClient);

  @Input({ required: true }) apiPath = '';
  @Input() hasPhoto = false;
  /** Si está definido, se muestra esta URL (p. ej. /ejemplares/Nombre.jpg) y tiene prioridad sobre la API. */
  @Input() directSrc = '';
  @Input() alt = '';
  @Input() imgClass = '';
  @Input() fallback = 'https://placehold.co/720x420?text=Sin+imagen';

  readonly url = signal(this.fallback);
  private objectUrl: string | null = null;
  private triedApiAfterDirectFailed = false;
  private cacheBustSeed = 0;

  ngOnChanges(changes: SimpleChanges): void {
    if (!changes['apiPath'] && !changes['hasPhoto'] && !changes['directSrc']) return;
    this.triedApiAfterDirectFailed = false;
    this.revoke();
    if (this.directSrc) {
      this.url.set(this.directSrc);
      return;
    }
    if (!this.hasPhoto || !this.apiPath) {
      this.url.set(this.fallback);
      return;
    }
    this.loadFromApi(this.nextApiUrl());
  }

  onImgError(): void {
    if (
      !this.triedApiAfterDirectFailed &&
      this.directSrc &&
      this.hasPhoto &&
      this.apiPath
    ) {
      this.triedApiAfterDirectFailed = true;
      this.loadFromApi(this.nextApiUrl());
      return;
    }
    this.url.set(this.fallback);
  }

  ngOnDestroy(): void {
    this.revoke();
  }

  private revoke(): void {
    if (this.objectUrl) {
      URL.revokeObjectURL(this.objectUrl);
      this.objectUrl = null;
    }
  }

  private nextApiUrl(): string {
    this.cacheBustSeed += 1;
    const sep = this.apiPath.includes('?') ? '&' : '?';
    return `${this.apiPath}${sep}v=${this.cacheBustSeed}`;
  }

  private loadFromApi(url: string): void {
    this.http.get(url, { responseType: 'blob', observe: 'response' }).subscribe({
      next: (res) => {
        const blob = res.body;
        if (!blob) {
          this.url.set(this.fallback);
          return;
        }
        const headerType = res.headers.get('content-type')?.split(';')[0]?.trim();
        const typed =
          headerType &&
          (!blob.type || blob.type === 'application/octet-stream' || blob.type === '')
            ? new Blob([blob], { type: headerType })
            : blob;
        this.revoke();
        this.objectUrl = URL.createObjectURL(typed);
        this.url.set(this.objectUrl);
      },
      error: () => this.url.set(this.fallback),
    });
  }
}
