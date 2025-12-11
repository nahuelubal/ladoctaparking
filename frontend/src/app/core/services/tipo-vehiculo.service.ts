import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface TipoVehiculoDTO {
  id: number;
  nombre: string;
}

@Injectable({ providedIn: 'root' })
export class TipoVehiculoService {
  private readonly baseUrl = 'http://localhost:8080/api/tickets/tipos-vehiculos';

  constructor(private http: HttpClient) {}

  listar(): Observable<TipoVehiculoDTO[]> {
    return this.http.get<TipoVehiculoDTO[]>(this.baseUrl);
  }
}
