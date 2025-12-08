import { Component, HostListener, ElementRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import {Router, RouterOutlet} from '@angular/router';

/* Angular Material Modules */
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatListModule } from '@angular/material/list';
import { MatRippleModule } from '@angular/material/core';

import { TokenserviceService } from '../../../core/services/tokenservice.service';

@Component({
  selector: 'app-layout-dashboard-admin',
  standalone: true,
  templateUrl: './layout-dashboard-admin.html',
  styleUrls: ['./layout-dashboard-admin.css'],
  imports: [
    CommonModule,
    MatIconModule,
    MatToolbarModule,
    MatRippleModule,
    MatButtonModule,
    MatSidenavModule,
    MatListModule,
    RouterOutlet
  ]
})
export class LayoutDashboardAdminComponent {

  sidebarOpen = true;

  admin = { nombre: '', email: '' };

  navItems = [
    { label: 'Dashboard', icon: 'dashboard', route: '/admin/dashboard' },
    { label: 'Reportes', icon: 'bar_chart', route: '/admin/reportes' },
    { label: 'Gestión de Tarifas', icon: 'payments', route: '/admin/tarifas' },
    { label: 'Empleados', icon: 'group', route: '/admin/empleados' },
    { label: 'Clientes', icon: 'person', route: '/admin/clientes' }
  ];

  notificaciones = [
    { mensaje: 'Nuevo ticket generado', fecha: new Date() },
    { mensaje: 'Un cliente actualizó sus datos', fecha: new Date() }
  ];

  mostrarPanel = false;

  get cantidadNoLeidas(): number {
    return this.notificaciones.length;
  }

  constructor(
    private router: Router,
    private tokenService: TokenserviceService,
    private eRef: ElementRef
  ) {}

  ngOnInit() {
    this.admin.nombre = this.tokenService.getUserName();
    this.admin.email = this.tokenService.getUserEmail();
  }

  toggleSidebar() {
    this.sidebarOpen = !this.sidebarOpen;
  }

  navegar(r: string) {
    this.router.navigate([r]);
  }

  cerrarSesion() {
    localStorage.removeItem('token');
    localStorage.removeItem('idUsuario');
    this.router.navigate(['/login']);
  }

  toggleNotificaciones() {
    this.mostrarPanel = !this.mostrarPanel;
  }

  @HostListener('document:click', ['$event'])
  clickFuera(event: any) {
    if (!this.eRef.nativeElement.contains(event.target)) {
      this.mostrarPanel = false;
    }
  }

  get tituloActual(): string {
    const route = this.router.url;
    const found = this.navItems.find(i => route.includes(i.route.replace('/admin/', '')));
    return found ? found.label : 'Dashboard';
  }
}
