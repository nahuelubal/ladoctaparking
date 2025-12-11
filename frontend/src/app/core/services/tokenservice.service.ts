import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class TokenserviceService {

  constructor() { }

  /** Decodifica el token JWT y devuelve su payload */
  getDecodedToken(): any {
    const token = localStorage.getItem('token');
    if (!token) return null;

    const payload = token.split('.')[1];
    try {
      return JSON.parse(atob(payload));
    } catch {
      return null;
    }
  }

  /** Retorna el email del usuario */
  getUserEmail(): string {
    return this.getDecodedToken()?.email || '';
  }

  /** Retorna el nombre del usuario (por defecto 'Empleado Parking') */
  getUserName(): string {
    return this.getDecodedToken()?.name || 'Empleado Parking';
  }

  /** 🆕 Retorna el ID del usuario autenticado */
  getUserId(): number {
    const decoded = this.getDecodedToken();
    if (!decoded) return 0;

    // Ajustá el campo según cómo lo devuelva tu backend:
    // puede ser userId, id, sub, usuarioId, etc.
    return decoded.userId || decoded.id || decoded.sub || 0;
  }
}

