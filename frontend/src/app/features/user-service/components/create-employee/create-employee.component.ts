import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { EmpleadoService } from '../services/empleado.service';
import { Empleado } from '../models/empleado.model';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { Router } from '@angular/router';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';

@Component({
  selector: 'app-create-empleado',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatSnackBarModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatSelectModule
  ],
  templateUrl: './create-employee.component.html',
  styleUrls: ['./create-employee.component.scss']
})
export class CreateEmpleadoComponent {
  empleadoForm: FormGroup;

  roles = ['ADMIN', 'USER', 'MANAGER']; // lista de roles posibles

  constructor(
    private fb: FormBuilder,
    private empleadoService: EmpleadoService,
    private snackBar: MatSnackBar,
    private router: Router
  ) {
    this.empleadoForm = this.fb.group({
      nombre: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      telefono: ['', Validators.required],
      rol: ['', Validators.required],
      password: ['', Validators.required]
    });
  }

  onSubmit() {
    if (this.empleadoForm.invalid) return;

    const nuevoEmpleado: Empleado = {
      ...this.empleadoForm.value,
      id: 0,
      activo: true
    };

    this.empleadoService.crearEmpleado(nuevoEmpleado).subscribe({
      next: () => {
        this.snackBar.open('Empleado creado correctamente', 'Cerrar', {
          duration: 3000,
          panelClass: ['success-snackbar']
        });
        this.router.navigate(['/empleados']);
      },
      error: (err) => {
        console.error(err);
        this.snackBar.open('Error al crear el empleado', 'Cerrar', {
          duration: 3000,
          panelClass: ['error-snackbar']
        });
      }
    });
  }

  cancelar() {
    this.router.navigate(['/empleados']);
  }
}
