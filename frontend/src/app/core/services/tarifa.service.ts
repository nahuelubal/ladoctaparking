import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class TarifaService {
  private baseUrl = 'http://localhost:8080/api/tarifas';
  private tiposUrl = 'http://localhost:8080/api/tickets/tipos-vehiculos';

  constructor(private http: HttpClient) {}

  /** 🔹 Obtener todas las tarifas activas */
  getTarifas(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/activas`, { withCredentials: true });
  }

  /** 🔹 Obtener los tipos de vehículo disponibles (para combo box del formulario) */
  getTiposVehiculo(): Observable<any[]> {
    return this.http.get<any[]>(`${this.tiposUrl}`, { withCredentials: true });
  }
  actualizarMonto(id: number, payload: any): Observable<any> {
    return this.http.put<any>(`${this.baseUrl}/${id}`, payload, { withCredentials: true });
  }
}
