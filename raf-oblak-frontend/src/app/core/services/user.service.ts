import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

export interface UserDTO {
  id: string; firstName: string; lastName: string; email: string;
  admin: boolean; permissions: string[];
}
export interface UpsertReq {
  firstName: string; lastName: string; email: string; password: string;
  permissions: string[]; admin: boolean;
}

@Injectable({ providedIn: 'root' })
export class UserService {
  constructor(private http: HttpClient) {}
  all() { return this.http.get<UserDTO[]>(`${environment.apiUrl}/api/users`); }
  create(body: UpsertReq) { return this.http.post<UserDTO>(`${environment.apiUrl}/api/users`, body); }
  update(id: string, body: UpsertReq) { return this.http.put<UserDTO>(`${environment.apiUrl}/api/users/${id}`, body); }
  delete(id: string) { return this.http.delete<void>(`${environment.apiUrl}/api/users/${id}`); }
  getOne(id: string) {
    return this.http.get<UserDTO>(`${environment.apiUrl}/api/users/${id}`);
  }

  ALL_PERMISSIONS = [
    'USER_CREATE','USER_READ','USER_UPDATE','USER_DELETE',
    'MACHINE_SEARCH','MACHINE_START','MACHINE_STOP','MACHINE_RESTART','MACHINE_CREATE','MACHINE_DESTROY'
  ];
}
