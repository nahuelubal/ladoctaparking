import { Component, HostListener, OnInit } from '@angular/core';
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
  selector: 'app-layout-dashboard-cliente',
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
  templateUrl: './layout-dashboard-cliente.html',
  styleUrls: ['./layout-dashboard-cliente.css']
})
export class LayoutDashboardClienteComponent implements OnInit {

  sidebarOpen = true;
  screenWidth = window.innerWidth;

  cliente = { nombre: '', email: '' };

  // ⭐ NOTIFICACIONES IN-APP
  notificaciones: NotificacionInApp[] = [];
  cantidadNoLeidas = 0;
  mostrarPanel = false;
  usuarioId!: number;
  rol: string = 'CLIENTE';

  navItems: NavItem[] = [
    { id: 'dashboard', label: 'Dashboard', icon: 'dashboard', route: 'dashboard' },
    { id: 'reservas', label: 'Reservas', icon: 'event', route: 'reservas' },
    { id: 'abonos', label: 'Abonos', icon: 'payments', route: 'abonos' },
    { id: 'historial', label: 'Historial de Pagos', icon: 'receipt_long', route: 'pagos' },
    { id: 'configuracion', label: 'Configuración', icon: 'settings', route: 'configuracion' }
  ];

  constructor(
    private router: Router,
    private tokenService: TokenserviceService,
    private notifService: NotificacionesInappService
  ) {}

  ngOnInit(): void {
    this.cliente = {
      nombre: this.tokenService.getUserName(),
      email: this.tokenService.getUserEmail()
    };

    this.usuarioId = Number(localStorage.getItem("idUsuario"));
    this.cargarNotificaciones();
  }

  cargarNotificaciones() {
    this.notifService.getByUsuario(this.usuarioId, this.rol).subscribe(n => {
      this.notificaciones = n;
      this.cantidadNoLeidas = n.filter(x => !x.leida).length;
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

  toggleSidebar() {
    this.sidebarOpen = !this.sidebarOpen;
  }

  navegar(ruta: string) {
    this.router.navigate([`/cliente/${ruta}`]);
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
    return item ? item.label : 'Panel del Cliente';
  }
}
