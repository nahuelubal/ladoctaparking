// src/app/core/services/reserva.service.ts
import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CrearReservaRequest, ReservaDTO } from '../models/reserva.model';

@Injectable({ providedIn: 'root' })
export class ReservaService {
  private base = '/api/v1/reservas';

  constructor(private http: HttpClient) {}

  crear(body: CrearReservaRequest): Observable<ReservaDTO> {
    return this.http.post<ReservaDTO>(this.base, body);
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
    return this.http.put<ReservaDTO>(`${this.base}/${id}/cancelar`, {});
  }
}

