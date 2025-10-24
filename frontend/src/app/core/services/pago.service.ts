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
    return this.http.post<any>(this.baseUrl, pago);
  }

  completarPago(id: number): Observable<any> {
    return this.http.put<any>(`${this.baseUrl}/${id}/completar`, {});
  }

  obtenerPorTicket(ticketId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/ticket/${ticketId}`);
  }
}
