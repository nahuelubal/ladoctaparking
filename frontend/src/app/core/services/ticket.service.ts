import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class TicketService {
  private apiUrl = 'http://localhost:8080/api/tickets';

  constructor(private http: HttpClient) {}

  /** Obtiene la lista de tipos de vehículos */
  getTiposVehiculos(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/tipos-vehiculos`, {
      withCredentials: true
    });
  }

  /** Registra la entrada de un vehículo */
  registrarEntrada(data: any): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/entrada`, data, {
      withCredentials: true
    });
  }

  /** Registra la salida de un vehículo (si en algún momento lo necesitás) */
  registrarSalida(id: number): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/salida/${id}`, {}, {
      withCredentials: true
    });
  }

}
