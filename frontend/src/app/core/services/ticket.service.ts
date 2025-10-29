import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class TicketService {
  private apiUrl = 'http://localhost:8080/api/tickets';

  constructor(private http: HttpClient) {}

  /** 🔹 Obtiene todos los tickets */
  getAllTickets(hoy: boolean = true): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/filtrar/fecha-todos?hoy=${hoy}`, { withCredentials: true });
  }

  /** 🔹 Obtiene tickets activos */
  getActivos(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/filtrar/activos`, { withCredentials: true });
  }

  /** 🔹 Obtiene tickets pagados */
  getPagados(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/filtrar/pagados`, { withCredentials: true });
  }

  /** 🔹 Obtiene tickets cancelados */
  getCancelados(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/filtrar/cancelados`, { withCredentials: true });
  }
  /** 🔹 Obtiene tickets pendientes de pago */
  getPendientesPago(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/filtrar/pendientes`, { withCredentials: true });
  }

  /** 🔹 Busca ticket por ID numérico */
  buscarPorId(id: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/id/${id}`, { withCredentials: true });
  }

  /** 🔹 Busca ticket por código único (UUID) */
  buscarPorCodigo(codigo: string): Observable<any> {
    return this.http.get<any[]>(`${this.apiUrl}/codigo/${codigo}`, { withCredentials: true });
  }

  /** 🔹 Busca ticket por patente */
  buscarPorPatente(patente: string): Observable<any> {
    return this.http.get<any[]>(`${this.apiUrl}/patente/${patente}`, { withCredentials: true });
  }

  /** 🔹 Obtiene la lista de tipos de vehículos */
  getTiposVehiculos(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/tipos-vehiculos`, { withCredentials: true });
  }

  /** 🔹 Registra la entrada de un vehículo */
  registrarEntrada(data: any): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/entrada`, data, { withCredentials: true });
  }

  /** 🔹 Registra la salida de un vehículo */
  registrarSalida(id: number): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/salida/${id}`, {}, { withCredentials: true });
  }
   /** 🔹 Cancela un ticket */
  cancelar(id: number): Observable<any> {
    // Endpoint: PUT /api/tickets/cancelar/{id}
    return this.http.put<any>(`${this.apiUrl}/cancelar/${id}`, {}, { withCredentials: true });
  }
}
