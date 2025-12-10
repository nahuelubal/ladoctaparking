import { Component, QueryList, ViewChildren, ElementRef, AfterViewInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { MatIconModule } from '@angular/material/icon';

interface UserClient {
  nombre: string;
  email: string;
  password: string;
}

@Component({
  selector: 'app-create-user',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatSnackBarModule, MatIconModule],
  templateUrl: './create-user.component.html',
  styleUrls: ['./create-user.component.scss']
})
export class CreateUserComponent implements AfterViewInit {
  userForm: FormGroup;
  successMessage: string = '';
  errorMessage: string = '';
  @ViewChildren('inputField') inputs!: QueryList<ElementRef>;

  private baseUrl = 'http://localhost:8080';

  constructor(
    private fb: FormBuilder,
    private router: Router,
    private snackBar: MatSnackBar,
    private http: HttpClient
  ) {
    this.userForm = this.fb.group({
      nombre: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', Validators.required]
    });
  }

  ngAfterViewInit() {
    this.inputs.forEach((input, index) => {
      input.nativeElement.addEventListener('keydown', (event: KeyboardEvent) => {
        if (event.key === 'ArrowDown') {
          event.preventDefault();
          const nextIndex = (index + 1) % this.inputs.length;
          this.inputs.toArray()[nextIndex].nativeElement.focus();
        } else if (event.key === 'ArrowUp') {
          event.preventDefault();
          const prevIndex = (index - 1 + this.inputs.length) % this.inputs.length;
          this.inputs.toArray()[prevIndex].nativeElement.focus();
        }
      });
    });
  }

  passwordsMatchValidator(): boolean {
    return this.userForm.get('password')?.value === this.userForm.get('confirmPassword')?.value;
  }

  onSubmit() {
    if (this.userForm.invalid) {
      this.errorMessage = 'Por favor, complete todos los campos correctamente';
      return;
    }

    if (!this.passwordsMatchValidator()) {
      this.errorMessage = 'Las contraseñas deben ser idénticas';
      return;
    }

    const user: UserClient = {
      nombre: this.userForm.value.nombre,
      email: this.userForm.value.email,
      password: this.userForm.value.password
    };

    this.http.post(`${this.baseUrl}/api/users/clientes`, user).subscribe({
      next: () => {
        this.snackBar.open('Cliente creado correctamente.', 'Cerrar', {
          duration: 3000,
          horizontalPosition: 'center',
          verticalPosition: 'top'
        });
        this.router.navigate(['']);
      },
      error: (err) => {
        console.error('Error al crear cliente:', err);

        this.errorMessage = err.error?.message || 'Ya existe una cuenta registrada con ese email.';
        

        this.snackBar.open(this.errorMessage, 'Cerrar', {
          duration: 4000,
          horizontalPosition: 'center',
          verticalPosition: 'top'
        });
      }

    });
  }

  volver() {
    this.router.navigate(['']);
  }
}
