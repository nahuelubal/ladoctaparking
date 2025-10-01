import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface CreateEmployeeDto {
  nombre: string;
  apellido: string;
  email: string;
  password: string;
  confirmPassword: string;
}
@Injectable({
  providedIn: 'root'
})
export class EmployeeService {
  private baseUrl = 'http://localhost:8080/api/employees';
  constructor(private http: HttpClient) {}
  createEmployee(employee: CreateEmployeeDto): Observable<any> {
    return this.http.post(this.baseUrl, employee);
  }
}
