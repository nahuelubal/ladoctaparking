import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface NotificacionInApp {
  id: number;
  mensaje: string;
  fecha: string;
  leida: boolean;
  rol: string;
}

@Injectable({
  providedIn: 'root'
})
export class NotificacionesInappService {

  private baseUrl = 'http://localhost:8080/api/notificaciones/inapp';

  constructor(private http: HttpClient) {}

  getByUsuario(usuarioId: number, rol: string): Observable<NotificacionInApp[]> {
    return this.http.get<NotificacionInApp[]>(
      `${this.baseUrl}/user/${usuarioId}?rol=${rol}`
    );
  }

  marcarTodas(usuarioId: number, rol: string) {
    return this.http.post(
      `${this.baseUrl}/user/${usuarioId}/leer-todas?rol=${rol}`,
      {}
    );
  }
}
