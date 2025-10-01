import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-create-employee',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './create-employee.component.html',
  styleUrls: ['./create-employee.component.scss']
})
export class CreateEmployeeComponent {

  // 📌 Modelo del empleado
  empleado = {
    firstName: '',
    lastName: '',
    email: '',
    password: '',
    role: 'EMPLOYEE'
  };

  // 📌 Variables para mostrar mensajes en la vista
  errorMessage: string | null = null;
  successMessage: string | null = null;

  // 📌 Acción al enviar formulario
  onSubmit() {
    if (!this.empleado.firstName || !this.empleado.lastName || !this.empleado.email || !this.empleado.password) {
      this.errorMessage = 'Todos los campos son obligatorios';
      this.successMessage = null;
    } else {
      this.successMessage = `Empleado ${this.empleado.firstName} ${this.empleado.lastName} creado con éxito`;
      this.errorMessage = null;
      // acá después vas a llamar a tu servicio HTTP para crear empleado
    }
  }

  // 📌 Acción para el botón Cancelar
  cancelar() {
    this.empleado = { firstName: '', lastName: '', email: '', password: '', role: 'EMPLOYEE' };
    this.errorMessage = null;
    this.successMessage = null;
  }
}
