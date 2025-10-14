import { Routes } from '@angular/router';
import { LoginComponent } from './login-component/login-component';
import { CreateUserComponent } from './features/user-service/components/create-user/create-user.component';
import { LayoutDashboardClienteComponent } from './features/cliente/layout-dashboard-cliente/layout-dashboard-cliente';
import { DashboardClienteComponent } from './features/cliente/dashboardCliente-component/dashboard-component';
import { ConfiguracionComponent } from './features/cliente/configuracion-component/configuracion-component';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },

  // Públicas
  { path: 'login', component: LoginComponent },
  { path: 'crear-usuario', component: CreateUserComponent },

  // Dashboard Cliente (layout + subrutas)
  {
    path: 'dashboard',
    component: LayoutDashboardClienteComponent,
    canActivate: [authGuard],
    children: [
      { path: '', component: DashboardClienteComponent, canActivate: [authGuard] }, // Página principal
      { path: 'configuracion', component: ConfiguracionComponent, canActivate: [authGuard] }
    ]
  },

  // Catch-all
  { path: '**', redirectTo: 'login' }
];
