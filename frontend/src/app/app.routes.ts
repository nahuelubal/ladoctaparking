import { Routes } from '@angular/router';
import { LoginComponent } from './login-component/login-component';
import { CreateUserComponent } from './features/user-service/components/create-user/create-user.component';
import { LayoutDashboardClienteComponent } from './features/cliente/layout-dashboard-cliente/layout-dashboard-cliente';
import { DashboardClienteComponent } from './features/cliente/dashboardCliente-component/dashboard-component';
import { ConfiguracionComponent } from './features/cliente/configuracion-component/configuracion-component';
import { authGuard } from './core/guards/auth.guard';
import { ReservasComponent } from './features/cliente/reservas/reservas';
import { AbonosComponent } from './features/cliente/abonos/abonos';
import { LayoutDashboardEmpleadoComponent } from './features/empleado/layout-dashboard-empleado/layout-dashboard-empleado';
import { DashboardEmpleadoComponent } from './features/empleado/dashboard-empleado/dashboard-empleado';
import { TicketBuscarComponent } from './features/empleado/tickets/tickets';
import { MapaParkingComponent } from './features/empleado/mapa-parking/mapa-parking';
import { GenerarTicketComponent } from './features/empleado/generar-ticket/generar-ticket';

import { ReportesComponent } from './reportes/reportes.component';
import { PagoExitosoComponent } from './features/cliente/pago-exitoso/pago-exitoso';
import { PagoFallidoComponent } from './features/cliente/pago-fallido/pago-fallido';
import { PagoPendienteComponent } from './features/cliente/pago-pendiente/pago-pendiente';
import { LayoutDashboardAdminComponent } from './features/admin/layout-dashboard-admin/layout-dashboard-admin';
import { DashboardAdminComponent } from './features/admin/dashboard-admin/dashboard-admin';
import { TarifasComponent } from './features/admin/tarifas/tarifas';

// 🆕 Importamos el nuevo componente standalone
import { TerminosComponent } from './features/terminos/terminos.component';
import { EmpleadosComponent } from './features/admin/empleados/empleados';
import { ClientesComponent } from './features/admin/clientes/clientes';
import { HistorialPagosComponent } from './features/cliente/historial-pagos/historial-pagos';

// 👇 Rutas
export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'pago-exitoso', component: PagoExitosoComponent },
  { path: 'pago-fallido', component: PagoFallidoComponent },
  { path: 'pago-pendiente', component: PagoPendienteComponent },

  // Públicas
  { path: 'login', component: LoginComponent },
  { path: 'crear-usuario', component: CreateUserComponent },

  // 🆕 Nueva ruta pública de Términos y Condiciones
  { path: 'terminos', component: TerminosComponent },

  // Dashboard Cliente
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

  // Dashboard Empleado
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
            .then((m) => m.AgendaReservasComponent),
      },
      {
        path: 'notificaciones',
        loadComponent: () =>
          import('./features/notificaciones/notificaciones.page').then(
            (m) => m.NotificacionesPage
          ),
      },
      { path: '**', redirectTo: 'dashboard' },
    ],
  },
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
    { path: '**', redirectTo: 'dashboard' }
  ],
},


  // Catch-all
  { path: '**', redirectTo: 'login' },
];
