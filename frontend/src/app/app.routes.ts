import { Routes } from '@angular/router';
import { adminGuard } from './core/admin.guard';
import { authGuard } from './core/auth.guard';
import { staffGuard } from './core/staff.guard';

export const routes: Routes = [
  {
    path: 'auth',
    loadComponent: () => import('./auth/auth-page.component').then((m) => m.AuthPageComponent),
  },
  {
    path: 'app',
    loadComponent: () => import('./shell/shell.component').then((m) => m.ShellComponent),
    canActivate: [authGuard],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'inicio' },
      {
        path: 'inicio',
        loadComponent: () =>
          import('./pages/home-page/home-page.component').then((m) => m.HomePageComponent),
      },
      {
        path: 'ejemplares',
        loadComponent: () =>
          import('./pages/horses-page/horses-page.component').then((m) => m.HorsesPageComponent),
      },
      {
        path: 'productos',
        loadComponent: () =>
          import('./pages/products-page/products-page.component').then((m) => m.ProductsPageComponent),
      },
      {
        path: 'carrito',
        loadComponent: () =>
          import('./pages/cart-page/cart-page.component').then((m) => m.CartPageComponent),
      },
      {
        path: 'pedidos',
        loadComponent: () =>
          import('./pages/orders-page/orders-page.component').then((m) => m.OrdersPageComponent),
      },
      {
        path: 'carreras',
        loadComponent: () =>
          import('./pages/races-page/races-page.component').then((m) => m.RacesPageComponent),
      },
      {
        path: 'panel-carreras',
        canActivate: [staffGuard],
        loadComponent: () =>
          import('./pages/races-page/races-page.component').then((m) => m.RacesPageComponent),
      },
      {
        path: 'dashboard',
        canActivate: [staffGuard],
        loadComponent: () =>
          import('./pages/dashboard-page/dashboard-page.component').then((m) => m.DashboardPageComponent),
      },
      {
        path: 'usuarios',
        canActivate: [adminGuard],
        loadComponent: () =>
          import('./pages/users-page/users-page.component').then((m) => m.UsersPageComponent),
      },
      {
        path: 'producto-nuevo',
        canActivate: [staffGuard],
        loadComponent: () =>
          import('./pages/product-create-page/product-create-page.component').then(
            (m) => m.ProductCreatePageComponent,
          ),
      },
      {
        path: 'producto-editar',
        canActivate: [staffGuard],
        loadComponent: () =>
          import('./pages/product-edit-page/product-edit-page.component').then(
            (m) => m.ProductEditPageComponent,
          ),
      },
      {
        path: 'ejemplar-nuevo',
        canActivate: [staffGuard],
        loadComponent: () =>
          import('./pages/horse-create-page/horse-create-page.component').then(
            (m) => m.HorseCreatePageComponent,
          ),
      },
      {
        path: 'ejemplar-editar',
        canActivate: [staffGuard],
        loadComponent: () =>
          import('./pages/horse-edit-page/horse-edit-page.component').then(
            (m) => m.HorseEditPageComponent,
          ),
      },
      {
        path: 'inventario',
        canActivate: [staffGuard],
        loadComponent: () =>
          import('./pages/inventory-page/inventory-page.component').then((m) => m.InventoryPageComponent),
      },
      {
        path: 'registro-ejemplares',
        canActivate: [staffGuard],
        loadComponent: () =>
          import('./pages/horse-registry-page/horse-registry-page.component').then(
            (m) => m.HorseRegistryPageComponent,
          ),
      },
    ],
  },
  { path: '', pathMatch: 'full', redirectTo: 'auth' },
  { path: '**', redirectTo: 'auth' },
];
