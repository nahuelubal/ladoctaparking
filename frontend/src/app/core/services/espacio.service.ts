import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface EspacioDTO {
  id: number;
  codigo: string;
  estado: 'LIBRE' | 'OCUPADO' | 'RESERVADO' | 'MANTENIMIENTO' | string;
  tipoVehiculoId?: number;
}

export interface MapaEspaciosResponse {
  allSpaces: EspacioDTO[];
  freeSpaces: EspacioDTO[];
  occupiedSpaces: EspacioDTO[];
  reservedSpaces: EspacioDTO[];
}

@Injectable({ providedIn: 'root' })
export class EspacioService {
  // 👉 Gateway (asegurate de tener route en 8080 → core-service:8082 para /api/v1/espacios/**)
  private base = 'http://localhost:8080/api/v1/espacios';

  constructor(private http: HttpClient) {}

  /** Mapa agrupado (libres/ocupados/reservados) */
  getMapa(): Observable<MapaEspaciosResponse> {
    return this.http.get<MapaEspaciosResponse>(`${this.base}/map`);
  }

  /** Listado general o por estado */
  listar(estado?: 'LIBRE' | 'OCUPADO' | 'RESERVADO' | 'MANTENIMIENTO'): Observable<EspacioDTO[]> {
    let params = new HttpParams();
    if (estado) params = params.set('estado', estado);
    return this.http.get<EspacioDTO[]>(this.base, { params });
  }
}
