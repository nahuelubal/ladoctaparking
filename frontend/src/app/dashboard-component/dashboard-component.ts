import { Component } from '@angular/core';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard-component.html',
  styleUrls: ['./dashboard-component.css']
})
export class DashboardComponent {
  activeSection = 'dashboard';
  userRole = '';
  userEmail = '';
  sidebarCollapsed = false;
  ngOnInit() {
  const token = localStorage.getItem('token');
  if (token) {
    const payload = JSON.parse(atob(token.split('.')[1]));
    this.userRole = payload.role;
    this.userEmail = payload.email;
  }
}

  
  

  navItems = [
    { id: 'dashboard', label: 'Dashboard', icon: 'fas fa-chart-line' },
    { id: 'spaces', label: 'Espacios', icon: 'fas fa-parking' },
    { id: 'vehicles', label: 'Vehículos Activos', icon: 'fas fa-car' },
    { id: 'revenue', label: 'Ingresos', icon: 'fas fa-dollar-sign' },
    { id: 'users', label: 'Usuarios', icon: 'fas fa-users' },
    { id: 'settings', label: 'Configuración', icon: 'fas fa-cog' },
  ];

  toggleSidebar() {
  this.sidebarCollapsed = !this.sidebarCollapsed;
  }
  
  setActiveSection(section: string) {
    this.activeSection = section;
  }

  getActiveLabel() {
    return this.navItems.find(i => i.id === this.activeSection)?.label || 'Dashboard';
  }

  logout() {
    localStorage.removeItem('token');
    window.location.href = '/login';
  }
}
