import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { HttpClient, HttpClientModule } from '@angular/common/http';
@Component({
  selector: 'app-configuracion',
  templateUrl: './configuracion-component.html',
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatCardModule,
    MatIconModule,
    HttpClientModule
  ],
  styleUrls: ['./configuracion-component.css']
})
export class ConfiguracionComponent implements OnInit {
  userForm!: FormGroup;
  passwordForm!: FormGroup;
  editMode = false;
  showPasswordChange = false;

  constructor(private fb: FormBuilder, private http: HttpClient) {}

  ngOnInit(): void {
    const userData = this.getUserDataFromToken();

    this.userForm = this.fb.group({
      nombre: [userData.nombre, [Validators.required]],
      email: [userData.email, [Validators.required, Validators.email]]
    });

    this.passwordForm = this.fb.group({
      password: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', [Validators.required]]
    });
  }

  toggleEdit(): void {
    this.editMode = !this.editMode;
    if (!this.editMode) this.ngOnInit();
  }

  togglePasswordChange(): void {
    this.showPasswordChange = !this.showPasswordChange;
  }
  getUserDataFromToken() {
  const token = localStorage.getItem('token');
  if (!token) return { nombre: '', email: '' };

  try {
    const payload = JSON.parse(atob(token.split('.')[1]));
    return {
      nombre: payload.name || '',
      email: payload.email || ''
    };
  } catch (error) {
    console.error('Error al decodificar token:', error);
    return { nombre: '', email: '' };
  }
  }

  onSubmit(): void {
    if (this.userForm.valid) {
      const updatedData = this.userForm.value;
      this.http.put('http://localhost:8080/api/users/cliente/actualizar', updatedData)
        .subscribe({
          next: () => alert('✅ Datos actualizados correctamente'),
          error: () => alert('❌ Error al actualizar los datos')
        });
      this.editMode = false;
    }
  }

  onChangePassword(): void {
    if (this.passwordForm.valid) {
      const { password, confirmPassword } = this.passwordForm.value;
      if (password !== confirmPassword) {
        alert('Las contraseñas no coinciden ⚠️');
        return;
      }
      this.http.put('http://localhost:8080/api/users/cliente/password', { password })
        .subscribe({
          next: () => {
            alert('🔐 Contraseña actualizada correctamente');
            this.passwordForm.reset();
            this.showPasswordChange = false;
          },
          error: () => alert('❌ Error al cambiar la contraseña')
        });
    }
  }
}