import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

const API_BASE = 'http://localhost:8080/api/reportes';

@Injectable({ providedIn: 'root' })
export class ReportesService {
  constructor(private http: HttpClient) {}

  private formatDate(d: Date): string {
    return d.toISOString().split("T")[0]; // LocalDate (YYYY-MM-DD)
  }

  private formatDateTime(d: Date): string {
    return d.toISOString(); // LocalDateTime
  }

  getOcupacion(from: Date, to: Date) {
    return this.http.get(`${API_BASE}/ocupacion`, {
      params: {
        from: this.formatDate(from),
        to: this.formatDate(to)
      }
    });
  }

  getIngresos(from: Date, to: Date): Observable<any> {
    const params = new HttpParams()
      .set('from', this.formatDateTime(from))
      .set('to', this.formatDateTime(to));
    return this.http.get(`${API_BASE}/ingresos`, { params });
  }

  getAbonosVencidos(from: Date, to: Date): Observable<any> {
    const params = new HttpParams()
      .set('estado', 'VENCIDO')
      .set('from', this.formatDate(from))
      .set('to', this.formatDate(to));
    return this.http.get(`${API_BASE}/abonos`, { params });
  }

  getOcupacionPorFranja(from: Date, to: Date, bucket = 'HOUR'): Observable<any> {
    const params = new HttpParams()
      .set('from', this.formatDateTime(from))
      .set('to', this.formatDateTime(to))
      .set('bucket', bucket);
    return this.http.get(`${API_BASE}/ocupacion/franja`, { params });
  }
  getIngresosMensuales(from: Date, to: Date): Observable<any> {
    const params = new HttpParams()
      .set('from', this.formatDate(from))
      .set('to', this.formatDate(to));

    return this.http.get(`${API_BASE}/ingresos/mensuales`, { params });
  }

  getIngresosAnuales(from: Date, to: Date): Observable<any> {
    const params = new HttpParams()
      .set('from', this.formatDate(from))
      .set('to', this.formatDate(to));

    return this.http.get(`${API_BASE}/ingresos/anuales`, { params });
  }


}
