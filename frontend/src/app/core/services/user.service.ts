import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class UserService {
  private apiUrl = 'http://localhost:8080/api/users';

  constructor(private http: HttpClient) {}

  /** Actualiza los datos del usuario logueado */
  updateUser(data: any): Observable<any> {
    return this.http.put(`${this.apiUrl}/cliente/actualizar`, data, {
      withCredentials: true
    });
  }

  /** Cambia la contraseña del usuario logueado */
  changePassword(password: string): Observable<any> {
    return this.http.put(`${this.apiUrl}/cliente/password`, { password }, {
      withCredentials: true
    });
  }

  /** Extrae los datos del usuario del token almacenado */
  getUserDataFromToken() {
    const token = localStorage.getItem('token');
    if (!token) return { nombre: '', email: '' };

    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      return {
        nombre: payload.name || '',
        email: payload.email || ''
      };
    } catch (error) {
      console.error('Error al decodificar token:', error);
      return { nombre: '', email: '' };
    }
  }
}
