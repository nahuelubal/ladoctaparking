import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { EmpleadoService } from '../services/empleado.service';
import { Empleado } from '../models/empleado.model';

@Component({
  selector: 'app-empleados-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './empleados-list.html',
  styleUrls: ['./empleados-list.scss']
})
export class EmpleadosListComponent implements OnInit {

  empleados: Empleado[] = [];
  editingEmpleado: Empleado | null = null;

  constructor(private empleadoService: EmpleadoService) { }

  ngOnInit(): void {
    this.cargarEmpleados();
  }

  cargarEmpleados(): void {
    this.empleadoService.getEmpleados().subscribe({
      next: (data) => this.empleados = data,
      error: (err) => console.error('Error al cargar empleados', err)
    });
  }

  editar(empleado: Empleado): void {
    this.editingEmpleado = { ...empleado };
  }

  guardar(): void {
    if (!this.editingEmpleado) return;

    this.empleadoService.editarEmpleado(this.editingEmpleado.id!, this.editingEmpleado)
      .subscribe({
        next: () => {
          this.cargarEmpleados();
          this.editingEmpleado = null;
        },
        error: (err) => console.error('Error al guardar empleado', err)
      });
  }

  cancelar(): void {
    this.editingEmpleado = null;
  }

  baja(empleado: Empleado): void {
    if (!confirm(`¿Desea dar de baja a ${empleado.nombre}?`)) return;

    this.empleadoService.bajaEmpleado(empleado.id!).subscribe({
      next: () => this.cargarEmpleados(),
      error: (err) => console.error('Error al dar baja', err)
    });
  }
}
