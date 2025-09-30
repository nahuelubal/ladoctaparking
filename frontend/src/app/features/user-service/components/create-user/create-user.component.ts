import { Component, QueryList, ViewChildren, ElementRef, AfterViewInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { UserService, CreateUserDto } from './services/user.service';
import { CommonModule } from '@angular/common';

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

  // Capturamos todos los inputs del formulario
  @ViewChildren('inputField') inputs!: QueryList<ElementRef>;

  constructor(private fb: FormBuilder, private userService: UserService) {
    this.userForm = this.fb.group({
      nombre: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required],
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

  onSubmit() {
    if (this.userForm.valid) {
      const user: CreateUserDto = this.userForm.value;
      if (user.password !== user.confirmPassword) {
        this.errorMessage = 'Las contraseñas no coinciden';
        return;
      }

      this.userService.createUser(user).subscribe({
        next: (res) => {
          this.successMessage = 'Usuario creado correctamente';
          this.errorMessage = '';
          this.userForm.reset();
        },
        error: (err) => {
          console.error(err);
          this.errorMessage = err.error?.message || 'Error al crear usuario';
          this.successMessage = '';
        }
      });
    }
  }

  volver() {
    // TODO redirigir al login
  }
}
