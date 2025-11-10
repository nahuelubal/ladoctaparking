import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

// ✅ Ajustá la URL base a tu configuración real (core-service o gateway)
const API_BASE = 'http://localhost:8080/api/reportes';

@Injectable({ providedIn: 'root' })
export class ReportesService {
  constructor(private http: HttpClient) {}

  getOcupacion(from?: string, to?: string): Observable<any> {
    let params = new HttpParams();
    if (from) params = params.set('from', from);
    if (to) params = params.set('to', to);
    return this.http.get(`${API_BASE}/ocupacion`, { params });
  }

  getIngresos(from: string, to: string): Observable<any> {
    const params = new HttpParams().set('from', from).set('to', to);
    return this.http.get(`${API_BASE}/ingresos`, { params });
  }

  getAbonosVencidos(): Observable<any> {
    return this.http.get(`${API_BASE}/abonos`, { params: { estado: 'VENCIDO' } });
  }

  getOcupacionPorFranja(from: string, to: string, bucket = 'HOUR'): Observable<any> {
    const params = new HttpParams().set('from', from).set('to', to).set('bucket', bucket);
    return this.http.get(`${API_BASE}/ocupacion/franja`, { params });
  }
}
