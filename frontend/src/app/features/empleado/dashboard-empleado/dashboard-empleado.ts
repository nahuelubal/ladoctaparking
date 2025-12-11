import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { RouterModule, Router } from '@angular/router';

@Component({
  selector: 'app-dashboard-empleado',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatIconModule, RouterModule],
  templateUrl: './dashboard-empleado.html',
  styleUrls: ['./dashboard-empleado.css'],
})
export class DashboardEmpleadoComponent {
  constructor(private router: Router) {}

  navegar(ruta: string) {
    this.router.navigate([`/empleado/${ruta}`]);
  }
}
