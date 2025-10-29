import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class PagoService {

  private baseUrl = 'http://localhost:8080/api/pagos';

  constructor(private http: HttpClient) {}

  crearPago(pago: any): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/post`, pago, { withCredentials: true });
  }

  /** 🔹 Completa un pago (marca como pagado) */
  completarPago(pagoId: number): Observable<any> {
    // Endpoint: PUT /api/pagos/completar/{pagoId}
    return this.http.put<any>(`${this.baseUrl}/completar/${pagoId}`, {}, { withCredentials: true });
  }

  obtenerPorTicket(ticketId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/ticket/${ticketId}`, { withCredentials: true });
  }
  getMetodos(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/metodospago`, { withCredentials: true });
  }
}
