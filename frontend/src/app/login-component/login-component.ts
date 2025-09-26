import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators,ReactiveFormsModule } from '@angular/forms';
import { LoginService } from './services/loginService.service';
import { CommonModule } from '@angular/common';
@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, CommonModule],
  templateUrl: './login-component.html',
  styleUrls: ['./login-component.css']
})
export class LoginComponent {
  loginForm: FormGroup;

  constructor(private fb: FormBuilder, private loginService: LoginService) {
    this.loginForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required]
    });
  }

  onSubmit() {
    if (this.loginForm.valid) {
      this.loginService.login(this.loginForm.value).subscribe({
        next: (res) => {
          console.log('Login exitoso:', res);
          localStorage.setItem('token', res.token); // guardás el JWT
          // acá podrías redirigir al dashboard
        },
        error: (err) => {
          console.error('Error en login:', err);
          alert('Credenciales inválidas');
        }
      });
    }
  }

  onRegister() {
    console.log('Redirigir a registro');
    // Podrías usar Router.navigate(['/register'])
  }
}
