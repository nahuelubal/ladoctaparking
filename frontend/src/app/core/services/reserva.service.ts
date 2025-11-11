
// frontend/src/app/core/services/reserva.service.ts
import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, Subject } from 'rxjs';
import { tap } from 'rxjs/operators';
import { CrearReservaRequest, ReservaDTO } from '../models/reserva.model';

@Injectable({ providedIn: 'root' })
export class ReservaService {
  private base = 'http://localhost:8080/api/v1/reservas';

  // 👇 evento global de cambios en reservas
  private _changes = new Subject<ReservaDTO | 'reload'>();
  changes$ = this._changes.asObservable();

  constructor(private http: HttpClient) {}

  crear(body: CrearReservaRequest): Observable<ReservaDTO> {
    return this.http.post<ReservaDTO>(this.base, body, {
      headers: { 'Content-Type': 'application/json' }
    }).pipe(
      tap(res => this._changes.next(res)) // 🔔 avisa al resto
    );
  }

  obtener(id: number): Observable<ReservaDTO> {
    return this.http.get<ReservaDTO>(`${this.base}/${id}`);
  }

  listar(usuarioId?: number): Observable<ReservaDTO[]> {
    let params = new HttpParams();
    if (usuarioId) params = params.set('usuarioId', usuarioId);
    return this.http.get<ReservaDTO[]>(this.base, { params });
  }

  cancelar(id: number): Observable<ReservaDTO> {
    return this.http.put<ReservaDTO>(`${this.base}/${id}/cancelar`, {}).pipe(
      tap(res => this._changes.next(res)) // 🔔 avisa al resto
    );
  }

  // (Opcional) forzar refresh manual desde cualquier lado
  notifyReload() { this._changes.next('reload'); }
  calcularPrecio(tipoVehiculoId: number, fechaInicio: string, fechaFin: string) {
    return this.http.get<number>(`${this.base}/calcular/precio-estimado`, {
      params: { tipoVehiculoId, fechaInicio, fechaFin }
    });
  }




}

