// app.routes.ts
import { Routes } from '@angular/router';
import { CreateUserComponent } from './features/user-service/components/create-user/create-user.component';
import {CreateEmployeeComponent} from './features/user-service/components/create-employee/create-employee.component';

export const routes: Routes = [
  { path: 'crear-usuario', component: CreateUserComponent },
  { path: 'crear-empleado', component: CreateEmployeeComponent },
  { path: '', redirectTo: '/crear-empleado', pathMatch: 'full' }

];
