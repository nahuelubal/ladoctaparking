import { Component, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { TokenserviceService } from '../../../core/services/tokenservice.service';
import { NotificacionesInappService, NotificacionInApp } from '../../../core/services/notificaciones-inapp.service';

interface NavItem {
  id: string;
  label: string;
  icon: string;
  route: string;
}

@Component({
  selector: 'app-layout-dashboard-empleado',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    MatSidenavModule,
    MatToolbarModule,
    MatListModule,
    MatIconModule,
    MatButtonModule
  ],
  templateUrl: './layout-dashboard-empleado.html',
  styleUrls: ['./layout-dashboard-empleado.css']
})
export class LayoutDashboardEmpleadoComponent {

  sidebarOpen = true;
  screenWidth = window.innerWidth;
  empleado = { nombre: '', email: '' };

  // 🟣 Notificaciones
  notificaciones: NotificacionInApp[] = [];
  cantidadNoLeidas = 0;
  mostrarPanel = false;

  usuarioId!: number;
  rol: string = "EMPLEADO";

  ngOnInit(): void {
    this.empleado = {
      nombre: this.tokenService.getUserName(),
      email: this.tokenService.getUserEmail()
    };

    this.usuarioId = Number(localStorage.getItem('idUsuario'));
    this.cargarNotificaciones();
  }

  cargarNotificaciones() {
    this.notifService.getByUsuario(this.usuarioId, this.rol).subscribe((data) => {
      this.notificaciones = data;
      this.cantidadNoLeidas = data.filter(n => !n.leida).length;
    });
  }

  toggleNotificaciones() {
    this.mostrarPanel = !this.mostrarPanel;

    if (this.mostrarPanel) {
      this.notifService.marcarTodas(this.usuarioId, this.rol).subscribe(() => {
        this.cantidadNoLeidas = 0;
      });
    }
  }

  // Navegación y otros métodos
  navItems: NavItem[] = [
    { id: 'dashboard', label: 'Dashboard', icon: 'dashboard', route: 'dashboard' },
    { id: 'entrada', label: 'Entrada de Vehículos', icon: 'directions_car', route: 'entrada-vehiculo' },
    { id: 'tickets', label: 'Buscar Tickets', icon: 'search', route: 'tickets' },
    { id: 'mapa', label: 'Mapa del Parking', icon: 'map', route: 'mapa' },
    { id: 'agenda-reservas', label: 'Agenda de Reservas', icon: 'event_available', route: 'agenda-reservas' },
    { id: 'notificaciones', label: 'Notificaciones', icon: 'notifications', route: 'notificaciones' },
    { id: 'reportes', label: 'Reportes', icon: 'insights', route: 'reportes' }
  ];

  toggleSidebar() {
    this.sidebarOpen = !this.sidebarOpen;
  }

  navegar(ruta: string) {
    this.router.navigate([`/empleado/${ruta}`]);
  }

  cerrarSesion() {
    localStorage.removeItem('token');
    localStorage.removeItem('idUsuario');
    this.router.navigate(['/login']);
  }

  @HostListener('window:resize', ['$event'])
  onResize(event: any) {
    this.screenWidth = event.target.innerWidth;
  }

  get tituloActual(): string {
    const item = this.navItems.find(i => this.router.url.includes(i.route));
    return item ? item.label : 'Panel del Empleado';
  }

  constructor(
    private router: Router,
    private tokenService: TokenserviceService,
    private notifService: NotificacionesInappService
  ) {}
}
