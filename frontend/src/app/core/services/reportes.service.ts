import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

const API_BASE = 'http://localhost:8080/api/reportes';

@Injectable({ providedIn: 'root' })
export class ReportesService {
  constructor(private http: HttpClient) {}

  // === FORMATEADORES ===
  private formatDate(d: Date): string {
    // LocalDate -> YYYY-MM-DD (lo que Spring espera)
    return d.toISOString().substring(0, 10);
  }

  private formatDateTime(d: Date): string {
    // LocalDateTime -> YYYY-MM-DDTHH:mm:ss.sssZ
    return d.toISOString();
  }

  // === OCUPACIÓN DIARIA ===
  getOcupacion(from: Date, to: Date) {
    return this.http.get(`${API_BASE}/ocupacion`, {
      params: {
        from: this.formatDate(from),
        to: this.formatDate(to)
      }
    });
  }

  // === INGRESOS DIARIOS ===
  getIngresos(from: Date, to: Date): Observable<any> {
    return this.http.get(`${API_BASE}/ingresos/diarios`, {
      params: {
        from: this.formatDateTime(from),
        to: this.formatDateTime(to)
      }
    });
  }

  // === ABONOS VENCIDOS ===
  getAbonosVencidos(from: Date, to: Date): Observable<any> {
    return this.http.get(`${API_BASE}/abonos`, {
      params: {
        estado: 'VENCIDO',
        from: this.formatDate(from),
        to: this.formatDate(to)
      }
    });
  }

  // === OCUPACIÓN POR FRANJA ===
  getOcupacionPorFranja(from: Date, to: Date, bucket = 'HOUR'): Observable<any> {
    return this.http.get(`${API_BASE}/ocupacion/franja`, {
      params: {
        from: this.formatDateTime(from),
        to: this.formatDateTime(to),
        bucket
      }
    });
  }

  // === INGRESOS MENSUALES ===
  getIngresosMensuales(from: Date, to: Date): Observable<any> {
    return this.http.get(`${API_BASE}/ingresos/mensuales`, {
      params: {
        from: this.formatDate(from),
        to: this.formatDate(to)
      }
    });
  }

  // === INGRESOS ANUALES ===
  getIngresosAnuales(from: Date, to: Date): Observable<any> {
    return this.http.get(`${API_BASE}/ingresos/anuales`, {
      params: {
        from: this.formatDate(from),
        to: this.formatDate(to)
      }
    });
  }
}
