import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class PagoService {

  private baseUrl = 'http://localhost:8080/api/pagos';

  constructor(private http: HttpClient) {}

  /** 🔹 Crear pago de ticket (POST /api/pagos/post) */
  crearPago(pago: any): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/post`, pago, { withCredentials: true });
  }

  /** 🔹 Crear pago de abono (POST /api/pagos/crear-pago-abono/{abonoId}?metodoPagoId=..) */
  crearPagoAbono(abonoId: number, metodoPagoId: number): Observable<any> {
    return this.http.post<any>(
      `${this.baseUrl}/crear-pago-abono/${abonoId}?metodoPagoId=${metodoPagoId}`,
      {},
      { withCredentials: true }
    );
  }

  /** 🔹 Completa un pago (PUT /api/pagos/completar/{pagoId}) */
  completarPago(pagoId: number): Observable<any> {
    return this.http.put<any>(`${this.baseUrl}/completar/${pagoId}`, {}, { withCredentials: true });
  }

  /** 🔹 Obtener pagos por ticket (GET /api/pagos/ticket/{ticketId}) */
  obtenerPorTicket(ticketId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/ticket/${ticketId}`, { withCredentials: true });
  }

  /** 🔹 Obtener todos los pagos (GET /api/pagos) */
  getAll(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}`, { withCredentials: true });
  }

  /** 🔹 Obtener métodos de pago (GET /api/pagos/metodospago) */
  getMetodos(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/metodospago`, { withCredentials: true });
  }
  confirmarPago(abonoId: number): Observable<any> {
    return this.http.put(`${this.baseUrl}/confirmar/${abonoId}`, {}, { withCredentials: true });
  }
  getPagosByUsuario(id: number) {
    return this.http.get<any[]>(`${this.baseUrl}/usuario/${id}`);
  }
}
