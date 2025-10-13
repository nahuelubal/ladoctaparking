// app.routes.ts
import { LoginComponent } from './login-component/login-component';
import { CreateUserComponent } from './features/user-service/components/create-user/create-user.component';


import { ConfiguracionComponent } from './configuracion-component/configuracion-component';
import { DashboardComponent } from './dashboard-component/dashboard-component';

import { EmpleadosListComponent } from './features/user-service/components/empleados-list/empleados-list';
import {Routes} from '@angular/router';
import {CreateEmpleadoComponent} from './features/user-service/components/create-employee/create-employee.component';


export const routes: Routes = [
  { path: '', component: LoginComponent },
  { path: 'crear-usuario', component: CreateUserComponent },
  { path: 'crear-empleado', component: CreateEmpleadoComponent },
  { path: 'dashboard', component: DashboardComponent },

  { path: 'configuracion', component: ConfiguracionComponent },

  { path: 'empleados', component: EmpleadosListComponent },

];
