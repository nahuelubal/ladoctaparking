import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class UserService {
  private apiUrl = 'http://localhost:8080/api/users';

  constructor(private http: HttpClient) {}

  // =====================================================
  // 🔹 ACTUALIZAR DATOS DEL USUARIO
  // =====================================================

  updateUser(data: any): Observable<any> {
    return this.http.put(`${this.apiUrl}/cliente/actualizar`, data, {
      withCredentials: true
    });
  }

  changePassword(password: string): Observable<any> {
    return this.http.put(`${this.apiUrl}/cliente/password`, { password }, {
      withCredentials: true
    });
  }

  // =====================================================
  // 🔹 GESTIÓN CLIENTES
  // =====================================================

  getClientesActivos(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/clientes`, { withCredentials: true });
  }

  bajaCliente(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`, {
      headers: { 'X-User-Role': 'ADMIN' },
      withCredentials: true
    });
  }

  // =====================================================
  // 🔹 GESTIÓN EMPLEADOS
  // =====================================================

  getEmpleadosActivos(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/empleados`, { withCredentials: true });
  }

  crearEmpleado(payload: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/empleados`, payload, { withCredentials: true });
  }

  editarEmpleado(id: number, payload: any): Observable<any> {
    return this.http.put(`${this.apiUrl}/empleados/${id}`, payload, { withCredentials: true });
  }

  bajaEmpleado(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`, { withCredentials: true });
  }

  // =====================================================
  // 🔥 NUEVO: DECODIFICAR TOKEN — MÁS COMPLETO Y ROBUSTO
  // =====================================================

  private decodeToken(): any | null {
    const token = localStorage.getItem('token');
    if (!token) return null;

    try {
      const payloadBase64 = token.split('.')[1];
      const json = atob(payloadBase64);
      return JSON.parse(json);
    } catch (err) {
      console.error("❌ Error al decodificar token", err);
      return null;
    }
  }

  /** Devuelve TODOS los datos del usuario disponibles en el token */
  getUserDataFromToken(): any {
    const d = this.decodeToken();
    if (!d) return { idUsuario: null, nombre: '', email: '', rol: '' };

    return {
      idUsuario: d.idUsuario ?? d.userId ?? d.id ?? d.sub ?? null,
      nombre: d.nombre ?? d.name ?? '',
      email: d.email ?? '',
      rol: d.rol ?? d.role ?? ''
    };
  }

  /** Devuelve solo el ID del usuario */
  getUsuarioId(): number | null {
    const d = this.getUserDataFromToken();
    return d.idUsuario;
  }
}
