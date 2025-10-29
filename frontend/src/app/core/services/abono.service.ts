import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AbonoService {
  private apiUrl = 'http://localhost:8080/api/v1/abonos';

  constructor(private http: HttpClient) {}

  /** 🔹 Obtener todos los abonos (sin paginación) */
  getAll(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/listar`, { withCredentials: true });
  }

  /** 🔹 Obtener un abono específico */
  getById(id: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/obtener/${id}`, { withCredentials: true });
  }

  /** 🔹 Crear un nuevo abono */
  crear(abono: any): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/crear`, abono, { withCredentials: true });
  }

  /** 🔹 Cancelar abono */
  cancelar(id: number): Observable<any> {
    return this.http.put(`${this.apiUrl}/cancelar/${id}`, {}, { withCredentials: true });
  }

  /** 🔹 Renovar abono */
  renovar(id: number, dias: number = 30): Observable<any> {
    return this.http.put(`${this.apiUrl}/renovar/${id}?dias=${dias}`, {}, { withCredentials: true });
  }

  /** 🔹 Listar paginado (opcional, si necesitás paginación) */
  getPage(page: number = 0, size: number = 20): Observable<any> {
    return this.http.get(`${this.apiUrl}/page?page=${page}&size=${size}`, { withCredentials: true });
  }
}
