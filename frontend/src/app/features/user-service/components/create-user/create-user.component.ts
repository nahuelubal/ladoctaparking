import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-create-user',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './create-user.component.html',
  styleUrls: ['./create-user.component.scss']
})
export class CreateUserComponent {
  nombre = '';
  email = '';
  password = '';
  confirmPassword = '';

  onSubmit() {
    console.log('Formulario enviado', {
      nombre: this.nombre,
      email: this.email,
      password: this.password,
      confirmPassword: this.confirmPassword
    });
  }
}
