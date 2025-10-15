import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class TokenserviceService {

constructor() { }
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

    getUserEmail(): string {
      return this.getDecodedToken()?.email || '';
    }

    getUserName(): string {
      return this.getDecodedToken()?.name || 'Empleado Parking';
    }
}
