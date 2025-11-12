import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { LoginService } from './services/loginService.service';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';  // 👈 IMPORTAMOS RouterModule
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    CommonModule,
    MatIconModule,
    RouterModule // 👈 AGREGARLO AQUÍ TAMBIÉN
  ],
  templateUrl: './login-component.html',
  styleUrls: ['./login-component.css']
})
export class LoginComponent {
  loginForm: FormGroup;
  errorMessage: string | null = null;
  successMessage: string | null = null;

  constructor(
    private fb: FormBuilder,
    private loginService: LoginService,
    private router: Router
  ) {
    this.loginForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required]
    });
  }

  onSubmit() {
    if (this.loginForm.invalid) {
      this.errorMessage = 'Por favor, complete todos los campos correctamente';
      this.successMessage = null;
      return;
    }

    this.loginService.login(this.loginForm.value).subscribe({
      next: (res) => {
        console.log('Login exitoso:', res.token);
        localStorage.setItem('token', res.token);
        localStorage.setItem('idUsuario', res.idUsuario.toString());
        this.errorMessage = null;
        this.successMessage = 'Inicio de sesión exitoso';

        try {
          const payload = JSON.parse(atob(res.token.split('.')[1]));
          const role = payload.role || payload.rol || res.rol;
          if (role === 'CLIENTE') {
            this.router.navigate(['/inicio']);
          } else if (role === 'OPERADOR') {
            this.router.navigate(['/empleado']);
          } else if (role === 'ADMIN') {
            this.router.navigate(['/admin']);
          }
        } catch (error) {
          console.error('Error al decodificar el token:', error);
          this.router.navigate(['/dashboard']);
        }
      },
      error: (err) => {
        console.error('Error en login:', err);
        this.errorMessage = 'Credenciales inválidas, por favor intenta de nuevo';
        this.successMessage = null;
      }
    });
  }

  onRegister() {
    this.router.navigate(['/crear-usuario']);
  }
}
