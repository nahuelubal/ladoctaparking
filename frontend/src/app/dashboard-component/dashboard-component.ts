import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { EmpleadosListComponent } from '../features/user-service/components/empleados-list/empleados-list';
import { ClientesListComponent } from '../features/user-service/components/clientes-list/clientes-list';

interface NavItem {
  id: string;
  label: string;
  icon?: string;
  subItems?: NavItem[];
}

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard-component.html',
  standalone: true,
  imports: [
    CommonModule,
    EmpleadosListComponent,
    ClientesListComponent
  ],
  styleUrls: ['./dashboard-component.css']
})
export class DashboardComponent implements OnInit {

  activeSection = 'dashboard';
  userRole = '';
  userEmail = '';
  sidebarCollapsed = false;

  // controla cuál menú está expandido (null = ninguno)
  expandedMenu: string | null = null;

  navItems: NavItem[] = [
    { id: 'dashboard', label: 'Dashboard', icon: 'fas fa-chart-line' },
    { id: 'spaces', label: 'Espacios', icon: 'fas fa-parking' },
    { id: 'vehicles', label: 'Vehículos Activos', icon: 'fas fa-car' },
    { id: 'revenue', label: 'Ingresos', icon: 'fas fa-dollar-sign' },
    {
      id: 'users',
      label: 'Usuarios',
      icon: 'fas fa-users',
      subItems: [
        { id: 'clientes', label: 'Clientes', icon: 'fas fa-user' },
        { id: 'empleados', label: 'Empleados', icon: 'fas fa-user-tie' },
      ]
    },
    { id: 'settings', label: 'Configuración', icon: 'fas fa-cog' },
  ];

  ngOnInit() {
    const token = localStorage.getItem('token');
    if (token) {
      try {
        const payload = JSON.parse(atob(token.split('.')[1]));
        this.userRole = payload.role;
        this.userEmail = payload.email;
      } catch {
        console.warn('Token inválido o corrupto');
      }
    }
  }

  toggleSidebar() {
    this.sidebarCollapsed = !this.sidebarCollapsed;
  }

  // si se selecciona una sección, cerramos el submenu abierto
  setActiveSection(section: string) {
    this.activeSection = section;
    this.expandedMenu = null;
  }

  // togglear la apertura del submenu del item
  toggleSubmenu(itemId: string) {
    this.expandedMenu = this.expandedMenu === itemId ? null : itemId;
  }

  getActiveLabel() {
    const allItems = this.navItems.flatMap(i => i.subItems || [i]);
    return allItems.find(i => i.id === this.activeSection)?.label || 'Dashboard';
  }

  logout() {
    localStorage.removeItem('token');
    window.location.href = '/login';
  }
}
