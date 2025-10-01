// src/app/services/user.service.ts
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface CreateUserDto {
  nombre: string;
  email: string;
  password: string;
}


@Injectable({
  providedIn: 'root'
})
export class UserService {

  private baseUrl = 'http://localhost:8080/api/users/clientes';

  constructor(private http: HttpClient) { }

  createUser(user: CreateUserDto): Observable<any> {
    return this.http.post(this.baseUrl, user);
  }
}
