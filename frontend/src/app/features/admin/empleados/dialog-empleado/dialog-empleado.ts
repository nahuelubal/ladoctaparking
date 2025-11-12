import { Component, Inject, OnInit } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators, FormGroup } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { UserService } from '../../../../core/services/user.service';

@Component({
  selector: 'app-dialog-empleado',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatSnackBarModule
  ],
  templateUrl:'./dialog-empleado.html' ,
  styleUrls: ['./dialog-empleado.css']
})
export class DialogEmpleadoComponent implements OnInit {
  form!: FormGroup;

  constructor(
    @Inject(MAT_DIALOG_DATA) public data: any,
    private dialogRef: MatDialogRef<DialogEmpleadoComponent>,
    private fb: FormBuilder,
    private snack: MatSnackBar,
    private empleadoService: UserService
  ) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      nombre: [this.data?.nombre || '', Validators.required],
      email: [this.data?.email || '', [Validators.required, Validators.email]],
      dni: [''] // solo para crear
    });
  }

  guardar(): void {
    const payload = this.form.value;
    if (this.data) {
      this.empleadoService.editarEmpleado(this.data.id, payload).subscribe({
        next: () => {
          this.snack.open('✅ Empleado actualizado', 'Cerrar', { duration: 2500 });
          this.dialogRef.close(true);
        },
        error: () => this.snack.open('❌ Error al actualizar empleado', 'Cerrar', { duration: 2500 })
      });
    } else {
      const nuevoEmpleado = {
        nombre: payload.nombre,
        email: payload.email,
        password: payload.dni // se usa el dni como contraseña
      };
      this.empleadoService.crearEmpleado(nuevoEmpleado).subscribe({
        next: () => {
          this.snack.open('✅ Empleado creado correctamente', 'Cerrar', { duration: 2500 });
          this.dialogRef.close(true);
        },
        error: () => this.snack.open('❌ Error al crear empleado', 'Cerrar', { duration: 2500 })
      });
    }
  }

  cerrar(): void {
    this.dialogRef.close(false);
  }
}