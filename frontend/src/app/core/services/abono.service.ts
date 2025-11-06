import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AbonoService {
  private apiUrl = 'http://localhost:8080/api/v1/abonos';

  constructor(private http: HttpClient) {}

  /** 🔹 Obtener todos los abonos de un usuario */
  getAll(usuarioId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/todos/${usuarioId}`, { withCredentials: true });
  }

  /** 🔹 Obtener abonos de un usuario filtrados por estado */
  getByUsuarioYEstado(usuarioId: number, estado: string): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/filtros/${usuarioId}/estado/${estado}`, { withCredentials: true });
  }

  /** 🔹 Obtener abono por ID (endpoint: GET /api/v1/abonos/{id}) */
  getById(id: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/${id}`, { withCredentials: true });
  }

  /** 🔹 Crear nuevo abono (endpoint: POST /api/v1/abonos/crear) */
  crear(abono: any): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/crear`, abono, { withCredentials: true });
  }

  /** 🔹 Cancelar abono (endpoint: PUT /api/v1/abonos/cancelar/{id}) */
  cancelar(id: number): Observable<any> {
    return this.http.put(`${this.apiUrl}/cancelar/${id}`, {}, { withCredentials: true });
  }

  /** 🔹 Renovar abono (endpoint: PUT /api/v1/abonos/renovar/{id}) */
  renovar(id: number): Observable<any> {
    return this.http.put(`${this.apiUrl}/renovar/${id}`, {}, { withCredentials: true });
  }

  /** 🔹 Filtrar por usuario y/o estado (GET /api/v1/abonos?usuarioId=..&estado=..) */
  filtrar(usuarioId?: number, estado?: string): Observable<any> {
    let url = `${this.apiUrl}`;
    const params: string[] = [];
    if (usuarioId) params.push(`usuarioId=${usuarioId}`);
    if (estado) params.push(`estado=${estado}`);
    if (params.length > 0) url += `?${params.join('&')}`;
    return this.http.get<any>(url, { withCredentials: true });
  }
}
