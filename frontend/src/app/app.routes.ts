import { Routes } from '@angular/router';

// --------------------------
// 📌 PÚBLICAS
// --------------------------
import { HomeComponent } from './home/home.component';
import { LoginComponent } from './login-component/login-component';
import { CreateUserComponent } from './features/user-service/components/create-user/create-user.component';

// Recuperación de contraseña
import { ForgotPasswordComponent } from './features/auth/forgot-password/forgot-password.component';
import { ResetPasswordComponent } from './features/auth/reset-password/reset-password.component';

// Términos
import { TerminosComponent } from './features/terminos/terminos.component';

// Pago result pages
import { PagoExitosoComponent } from './features/cliente/pago-exitoso/pago-exitoso';
import { PagoFallidoComponent } from './features/cliente/pago-fallido/pago-fallido';
import { PagoPendienteComponent } from './features/cliente/pago-pendiente/pago-pendiente';

// --------------------------
// 🧑 CLIENTE
// --------------------------
import { LayoutDashboardClienteComponent } from './features/cliente/layout-dashboard-cliente/layout-dashboard-cliente';
import { DashboardClienteComponent } from './features/cliente/dashboardCliente-component/dashboard-component';
import { ConfiguracionComponent } from './features/cliente/configuracion-component/configuracion-component';
import { ReservasComponent } from './features/cliente/reservas/reservas';
import { AbonosComponent } from './features/cliente/abonos/abonos';
import { HistorialPagosComponent } from './features/cliente/historial-pagos/historial-pagos';

// --------------------------
// 👷 EMPLEADO
// --------------------------
import { LayoutDashboardEmpleadoComponent } from './features/empleado/layout-dashboard-empleado/layout-dashboard-empleado';
import { DashboardEmpleadoComponent } from './features/empleado/dashboard-empleado/dashboard-empleado';
import { TicketBuscarComponent } from './features/empleado/tickets/tickets';
import { MapaParkingComponent } from './features/empleado/mapa-parking/mapa-parking';
import { GenerarTicketComponent } from './features/empleado/generar-ticket/generar-ticket';
import { ReportesComponent } from './reportes/reportes.component';

// --------------------------
// 🛡️ ADMIN
// --------------------------
import { LayoutDashboardAdminComponent } from './features/admin/layout-dashboard-admin/layout-dashboard-admin';
import { DashboardAdminComponent } from './features/admin/dashboard-admin/dashboard-admin';
import { TarifasComponent } from './features/admin/tarifas/tarifas';
import { EmpleadosComponent } from './features/admin/empleados/empleados';
import { ClientesComponent } from './features/admin/clientes/clientes';

// --------------------------
// 🔐 GUARD
// --------------------------
import { authGuard } from './core/guards/auth.guard';

// ===================
// 📌 RUTAS
// ===================
export const routes: Routes = [

  // ✅ HOME como base
  { path: '', redirectTo: 'home', pathMatch: 'full' },

  // --------------------------
  // 🌐 PÚBLICAS
  // --------------------------
  { path: 'home', component: HomeComponent },
  { path: 'login', component: LoginComponent },
  { path: 'crear-usuario', component: CreateUserComponent },

  // Recuperación de contraseña
  { path: 'forgot-password', component: ForgotPasswordComponent },
  { path: 'reset-password', component: ResetPasswordComponent },

  // Términos y condiciones
  { path: 'terminos', component: TerminosComponent },

  // Mercado Pago
  { path: 'pago-exitoso', component: PagoExitosoComponent },
  { path: 'pago-fallido', component: PagoFallidoComponent },
  { path: 'pago-pendiente', component: PagoPendienteComponent },

  // --------------------------
  // 🧑 CLIENTE
  // --------------------------
  {
    path: 'cliente',
    component: LayoutDashboardClienteComponent,
    canActivate: [authGuard],
    children: [
      { path: 'dashboard', component: DashboardClienteComponent },
      { path: 'reservas', component: ReservasComponent },
      { path: 'abonos', component: AbonosComponent },
      { path: 'pagos', component: HistorialPagosComponent },
      { path: 'configuracion', component: ConfiguracionComponent },
      { path: '**', redirectTo: 'dashboard' },
    ],
  },

  // --------------------------
  // 👷 EMPLEADO
  // --------------------------
  {
    path: 'empleado',
    component: LayoutDashboardEmpleadoComponent,
    canActivate: [authGuard],
    children: [
      { path: 'dashboard', component: DashboardEmpleadoComponent },
      { path: 'entrada-vehiculo', component: GenerarTicketComponent },
      { path: 'tickets', component: TicketBuscarComponent },
      { path: 'mapa', component: MapaParkingComponent },
      { path: 'reportes', component: ReportesComponent },

      {
        path: 'agenda-reservas',
        loadComponent: () =>
          import('./features/empleado/reservas/agenda-reservas')
            .then(m => m.AgendaReservasComponent),
      },
      {
        path: 'notificaciones',
        loadComponent: () =>
          import('./features/notificaciones/notificaciones.page')
            .then(m => m.NotificacionesPage),
      },

      { path: '**', redirectTo: 'dashboard' },
    ],
  },

  // --------------------------
  // 🛡️ ADMIN
  // --------------------------
  {
    path: 'admin',
    component: LayoutDashboardAdminComponent,
    canActivate: [authGuard],
    children: [
      { path: 'dashboard', component: DashboardAdminComponent },
      { path: 'tarifas', component: TarifasComponent },
      { path: 'empleados', component: EmpleadosComponent },
      { path: 'clientes', component: ClientesComponent },
      { path: 'reportes', component: ReportesComponent },
      { path: '**', redirectTo: 'dashboard' },
    ],
  },

  // --------------------------
  // 🚨 Catch-all final
  // --------------------------
  { path: '**', redirectTo: 'home' },
];
