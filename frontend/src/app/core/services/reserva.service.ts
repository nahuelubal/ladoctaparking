import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, Subject } from 'rxjs';
import { tap } from 'rxjs/operators';
import { CrearReservaRequest, ReservaDTO } from '../models/reserva.model';

@Injectable({ providedIn: 'root' })
export class ReservaService {

  private base = 'http://localhost:8080/api/v1/reservas';

  // 🔔 evento global para que otros componentes se actualicen
  private _changes = new Subject<ReservaDTO | 'reload'>();
  changes$ = this._changes.asObservable();

  constructor(private http: HttpClient) {}

  // ==========================
  //   CREAR RESERVA
  // ==========================
  crear(body: CrearReservaRequest): Observable<ReservaDTO> {
    return this.http.post<ReservaDTO>(this.base, body, {
      headers: { 'Content-Type': 'application/json' }
    }).pipe(
      tap(res => this._changes.next(res))
    );
  }

  // ==========================
  //   OBTENER UNA RESERVA
  // ==========================
  obtener(id: number): Observable<ReservaDTO> {
    return this.http.get<ReservaDTO>(`${this.base}/${id}`);
  }

  // ==========================
  //   LISTAR RESERVAS
  // ==========================
  listar(usuarioId?: number): Observable<ReservaDTO[]> {
    let params = new HttpParams();
    if (usuarioId) params = params.set('usuarioId', usuarioId);

    return this.http.get<ReservaDTO[]>(this.base, { params });
  }

  // ==========================
  //   CANCELAR RESERVA
  // ==========================
  cancelar(id: number): Observable<ReservaDTO> {
    return this.http.put<ReservaDTO>(`${this.base}/${id}/cancelar`, {})
      .pipe(tap(res => this._changes.next(res)));
  }

  // ==========================
  //   MODIFICAR RESERVA
  // ==========================
  modificar(id: number, body: CrearReservaRequest): Observable<ReservaDTO> {
    return this.http.put<ReservaDTO>(`${this.base}/${id}`, body, {
      headers: { 'Content-Type': 'application/json' }
    }).pipe(
      tap(res => this._changes.next(res))
    );
  }

  // ==========================
  //   PRECIO ESTIMADO
  // ==========================
  calcularPrecio(tipoVehiculoId: number, inicio: string, fin: string): Observable<number> {
    const params = new HttpParams()
      .set('tipoVehiculoId', tipoVehiculoId)
      .set('inicio', inicio)
      .set('fin', fin);

    return this.http.get<number>(`${this.base}/precio-estimado`, { params });
  }

  // ==========================
  //   DISPONIBILIDAD (OPCIÓN A)
  //   excluyendo la propia reserva
  // ==========================
  verificarDisponibilidad(
    reservaId: number,
    espacioId: number,
    inicio: string,
    fin: string
  ) {
    return this.http.get<boolean>(`${this.base}/disponible`, {
      params: {
        reservaId,
        espacioId,
        inicio,
        fin
      }
    });
  }

  // ==========================
  //   RECARGA GLOBAL
  // ==========================
  notifyReload() {
    this._changes.next('reload');
  }
}
