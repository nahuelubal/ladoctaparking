import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators,ReactiveFormsModule } from '@angular/forms';
import { LoginService } from './services/loginService.service';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, CommonModule],
  templateUrl: './login-component.html',
  styleUrls: ['./login-component.css']
})
export class LoginComponent {
  loginForm: FormGroup;
  errorMessage: string | null = null;
  successMessage: string | null = null;

  constructor(private fb: FormBuilder, private loginService: LoginService, private router : Router) {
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
    if (this.loginForm.valid) {
      this.loginService.login(this.loginForm.value).subscribe({
        next: (res) => {
          console.log('Login exitoso:', res.token);
          localStorage.setItem('token', res.token);
          this.successMessage = 'Inicio de sesión exitoso 🎉';
          this.errorMessage = null;
        },
        error: (err) => {
          console.error('Error en login:', err);
          this.errorMessage = 'Credenciales inválidas, por favor intenta de nuevo';
          this.successMessage = null;
        }
      });
    }
  }
  onRegister() {
    this.router.navigate(['/crear-usuario']);
    
  }
}
