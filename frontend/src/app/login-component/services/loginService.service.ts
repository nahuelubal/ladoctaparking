import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

interface AuthResponse {
  token: string;
  email: string;
  nombre: string;
  rol: string;
}

@Injectable({
  providedIn: 'root'
})
export class LoginService {
  private baseUrl = 'http://localhost:8080'; // Gateway

  constructor(private http: HttpClient) {}

  login(credentials: { email: string; password: string }): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.baseUrl}/api/auth/login`, credentials);
  }

  registerCliente(data: { nombre: string; email: string; password: string }): Observable<any> {
    return this.http.post(`${this.baseUrl}/api/users/clientes`, data);
  }

  registerEmpleado(data: { nombre: string; email: string }): Observable<any> {
    return this.http.post(`${this.baseUrl}/api/users/empleados`, data);
  }
}
