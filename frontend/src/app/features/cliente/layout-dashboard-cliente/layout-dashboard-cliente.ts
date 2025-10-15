import { Component, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';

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
export class LayoutDashboardClienteComponent {
  sidebarOpen = true;
  screenWidth = window.innerWidth;

  navItems = [
    { icon: 'dashboard', label: 'Inicio', route: 'dashboard' },
    { icon: 'event', label: 'Reservas', route: 'reservas' },
    { icon: 'payments', label: 'Abonos', route: 'abonos' },
    { icon: 'settings', label: 'Configuración', route: 'configuracion' }
  ];

  toggleSidebar() {
    this.sidebarOpen = !this.sidebarOpen;
  }

  @HostListener('window:resize', ['$event'])
  onResize(event: any) {
    this.screenWidth = event.target.innerWidth;
  }
}
