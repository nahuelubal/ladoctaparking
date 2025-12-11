import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

interface AuthResponse {
  token: string;
  email: string;
  nombre: string;
  rol: string;
  idUsuario: number;
}

@Injectable({
  providedIn: 'root'
})
export class LoginService {
  private baseUrl = 'http://localhost:8080'; // Gateway

  constructor(private http: HttpClient) {}

  // LOGIN NORMAL
  login(credentials: { email: string; password: string }): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.baseUrl}/api/auth/login`, credentials);
  }


  forgotPassword(email: string): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/api/auth/forgot-password`, { email });
  }

  resetPassword(token: string, newPassword: string): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/api/auth/reset-password`, {
      token,
      newPassword
    });
  }
}

