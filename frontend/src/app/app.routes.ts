import { Routes } from '@angular/router';
import { LoginComponent } from './login-component/login-component';
import { CreateUserComponent } from './features/user-service/components/create-user/create-user.component';



export const routes: Routes = [
  { path: '', component: LoginComponent },            // ruta raíz
  { path: 'crear-usuario', component: CreateUserComponent } // ruta /crear-usuario
];
