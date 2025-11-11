import { Component, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { TokenserviceService } from '../../../core/services/tokenservice.service';

interface NavItem {
  id: string;
  label: string;
  icon: string;
  route: string;
}

@Component({
  selector: 'app-layout-dashboard-admin',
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
  templateUrl: './layout-dashboard-admin.html',
  styleUrls: ['./layout-dashboard-admin.css']
})
export class LayoutDashboardAdminComponent {
  sidebarOpen = true;
  screenWidth = window.innerWidth;
  admin = { nombre: '', email: '' };

  navItems: NavItem[] = [
    { id: 'dashboard', label: 'Dashboard', icon: 'dashboard', route: 'dashboard' },
    { id: 'reportes', label: 'Reportes', icon: 'bar_chart', route: 'reportes' },
    { id: 'tarifas', label: 'Gestión de Tarifas', icon: 'payments', route: 'tarifas' },
    { id: 'empleados', label: 'Empleados', icon: 'group', route: 'empleados' },
    { id: 'clientes', label: 'Clientes', icon: 'person', route: 'clientes' }
    
  ];

  constructor(
    private router: Router,
    private tokenService: TokenserviceService
  ) {}

  ngOnInit(): void {
    this.admin = {
      nombre: this.tokenService.getUserName(),
      email: this.tokenService.getUserEmail()
    };
  }

  toggleSidebar() {
    this.sidebarOpen = !this.sidebarOpen;
  }

  navegar(ruta: string) {
    this.router.navigate([`/admin/${ruta}`]);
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
    return item ? item.label : 'Panel de Administración';
  }
}
