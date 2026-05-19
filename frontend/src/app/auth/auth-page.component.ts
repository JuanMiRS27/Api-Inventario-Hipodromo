import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatTabsModule } from '@angular/material/tabs';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { AuthService } from '../core/auth.service';
import { DataStoreService } from '../core/data-store.service';
import { UiLayoutService } from '../core/ui-layout.service';

@Component({
  selector: 'app-auth-page',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatCardModule,
    MatTabsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatSnackBarModule,
  ],
  templateUrl: './auth-page.component.html',
  styleUrl: './auth-page.component.scss',
})
export class AuthPageComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly snack = inject(MatSnackBar);
  private readonly data = inject(DataStoreService);
  private readonly ui = inject(UiLayoutService);

  readonly loginForm = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required]],
  });

  readonly registerForm = this.fb.nonNullable.group({
    username: ['', [Validators.required]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]],
  });

  ngOnInit(): void {
    if (this.auth.token()) {
      void this.auth.ensureSessionValid().then((ok) => {
        if (!ok) return;
        if (this.auth.isStaff()) {
          this.ui.setMode('panel');
          void this.router.navigate(['/app', 'dashboard']);
          return;
        }
        this.ui.setMode('marketplace');
        void this.router.navigate(['/app', 'inicio']);
      });
    }
  }

  submitLogin(): void {
    if (this.loginForm.invalid) return;
    const { email, password } = this.loginForm.getRawValue();
    this.auth.login(email, password).subscribe({
      next: async () => {
        try {
          await this.data.loadAll();
        } catch {
          // El errorInterceptor ya mostró el fallo HTTP; igual entramos a la app para no bloquear el login.
        }
        if (this.auth.isStaff()) {
          this.ui.setMode('panel');
          void this.router.navigate(['/app', 'dashboard']);
          return;
        }
        this.ui.setMode('marketplace');
        void this.router.navigate(['/app', 'inicio']);
      },
    });
  }

  submitRegister(): void {
    if (this.registerForm.invalid) return;
    const v = this.registerForm.getRawValue();
    this.auth.register(v.username, v.email, v.password).subscribe({
      next: () => {
        this.snack.open('Registro completado. Ahora inicia sesión.', 'OK', { duration: 4000 });
        this.registerForm.reset();
      },
    });
  }
}
