import { Routes } from '@angular/router';
import { LoginComponent } from './login-component/login-component';
import { CreateUserComponent } from './features/user-service/components/create-user/create-user.component';



export const routes: Routes = [
  { path: '', component: LoginComponent },            
  { path: 'crear-usuario', component: CreateUserComponent } 
];
