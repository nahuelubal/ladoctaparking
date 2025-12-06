import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Notificacion {
  id: number;
  canal: string;
  destinatario: string;
  asunto: string;
  cuerpo: string;
  tipo: string;
  estado: string;
  usuarioId?: number;
  creadoEn?: string;
  enviadoEn?: string;
  error?: string;
}

export interface NotificacionCreate {
  destinatario: string;
  asunto: string;
  cuerpo: string;
  tipo?: string;
  usuarioId?: number;
  enviarAhora?: boolean;
}

@Injectable({ providedIn: 'root' })
export class NotificacionService {
  private base = 'http://localhost:8080/api/notificaciones';

  constructor(private http: HttpClient) {}

  listar(params?: {
    destinatario?: string;
    tipo?: string;
    estado?: string;
    page?: number;
    size?: number;
  }): Observable<any> {
    let p = new HttpParams();
    if (params)
      for (const [k, v] of Object.entries(params))
        if (v != null && v !== '') p = p.set(k, String(v));

    return this.http.get<any>(this.base, { params: p });
  }

  crear(body: NotificacionCreate): Observable<Notificacion> {
    return this.http.post<Notificacion>(this.base, body);
  }

  reenviar(id: number): Observable<void> {
    return this.http.post<void>(`${this.base}/${id}/reenviar`, {});
  }
}
