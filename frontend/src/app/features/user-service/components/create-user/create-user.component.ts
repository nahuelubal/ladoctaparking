import { Component, QueryList, ViewChildren, ElementRef, AfterViewInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { UserService, CreateUserDto } from './services/user.service';
import { CommonModule } from '@angular/common';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Router } from '@angular/router';

@Component({
  selector: 'app-create-user',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './create-user.component.html',
  styleUrls: ['./create-user.component.scss']
})
export class CreateUserComponent implements AfterViewInit {
  userForm: FormGroup;
  successMessage: string = '';
  errorMessage: string = '';
  @ViewChildren('inputField') inputs!: QueryList<ElementRef>;

  constructor(private fb: FormBuilder, private userService: UserService,private router: Router,private snackBar: MatSnackBar) {
    this.userForm = this.fb.group({
      nombre: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required,Validators.minLength(6)]],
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
  // Validador personalizado
  passwordsMatchValidator(form: FormGroup) {
    const password = form.get('password')?.value;
    const confirm = form.get('confirmPassword')?.value;
    return password === confirm ? true : false;
  }
  onSubmit() {
    if (this.userForm.invalid) {
      this.errorMessage = 'Por favor, complete todos los campos correctamente';
      return;
    }
    if(!this.passwordsMatchValidator(this.userForm)){
      this.errorMessage = 'Las contraseñas deben ser identicas';
      return;
    }
    
    const { nombre, email, password } = this.userForm.value;

    const user: CreateUserDto = { nombre, email, password };

    this.userService.createUser(user).subscribe({
      next: () => {
        this.snackBar.open('Usuario creado correctamente. Inicie sesión para ingresar.', 'Cerrar', {
          duration: 4000,
          horizontalPosition: 'center',
          verticalPosition: 'top',
          panelClass: ['success-snackbar']
        });
        this.router.navigate(['']);
      },
      error: (err) => {
        console.error(err);
        this.errorMessage = err.error?.message || 'Error al crear usuario';
      }
    });
  }
  volver() {
    this.router.navigate(['']);
  }
}
