import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

export interface ErrorLog {
  id: string; machineId: string; operation: 'START'|'STOP'|'RESTART';
  whenAt: string; message: string;
}

@Injectable({ providedIn: 'root' })
export class ErrorService {
  constructor(private http: HttpClient) {}
  all() { return this.http.get<ErrorLog[]>(`${environment.apiUrl}/api/errors`); }
}
