import { Component, ViewEncapsulation } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';

@Component({
  selector: 'app-dashboard-cliente',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatIconModule, MatButtonModule],
  templateUrl: './dashboard-component.html',
  styleUrls: ['./dashboard-component.css']
})
export class DashboardClienteComponent {
  constructor(private router: Router) {}

  cards = [
    {
      icon: 'event',
      title: 'Mis Reservas',
      description: 'Consultar, modificar o cancelar tus reservas activas.',
      route: '/cliente/reservas'
    },
    {
      icon: 'payments',
      title: 'Abonos',
      description: 'Gestionar tus abonos mensuales o ver su estado actual.',
      route: '/cliente/abonos'
    },
    {
      icon: 'receipt_long',
      title: 'Historial de Pagos',
      description: 'Consultar tu historial de pagos',
      route: '/cliente/pagos'
    },
    {
      icon: 'settings',
      title: 'Configuración',
      description: 'Actualizar tus datos personales o cambiar contraseña.',
      route: '/cliente/configuracion'
    }
  ];

  navegar(ruta: string) {
    this.router.navigate([ruta]);
  }
}
