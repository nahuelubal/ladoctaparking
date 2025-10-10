import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

// Angular Material
import { MatTableModule } from '@angular/material/table';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';

interface Empleado {
  id: number;
  nombre: string;
  email: string;
  rol: string;
  activo: boolean;
}

@Component({
  selector: 'app-empleados-list',
  standalone: true,
  templateUrl: './empleados-list.html',
  styleUrls: ['./empleados-list.scss'],
  imports: [
    CommonModule,
    FormsModule,
    MatTableModule,
    MatIconModule,
    MatButtonModule,
  ],
})
export class EmpleadosListComponent implements OnInit {
  empleados: Empleado[] = [];
  columnas = ['nombre', 'rol', 'acciones'];
  editingUser: Empleado | null = null;

  ngOnInit() {
    this.empleados = [
      { id: 1, nombre: 'Ana López', email: 'ana@empresa.com', rol: 'Administrativa', activo: true },
      { id: 2, nombre: 'Juan Pérez', email: 'juan@empresa.com', rol: 'Seguridad', activo: true },
      { id: 3, nombre: 'María Gómez', email: 'maria@empresa.com', rol: 'Supervisor', activo: false },
    ];
  }

  editarEmpleado(empleado: Empleado) {
    this.editingUser = { ...empleado };
  }

  bajaEmpleado(empleado: Empleado) {
    empleado.activo = false;
  }

  guardarCambios(userEditado: Empleado) {
    const index = this.empleados.findIndex(e => e.id === userEditado.id);
    if (index >= 0) {
      this.empleados[index] = { ...userEditado };
    }
    this.editingUser = null;
  }

  cancelarEdicion() {
    this.editingUser = null;
  }
}
