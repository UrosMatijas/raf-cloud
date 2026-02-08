import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private tokenKey = 'raf_token';
  private userKey  = 'raf_user';
  private currentUserSignal = signal<any | null>(JSON.parse(localStorage.getItem(this.userKey) || 'null'));

  constructor(private http: HttpClient) {}

  login(email: string, password: string) {
    return this.http.post<any>(`${environment.apiUrl}/api/auth/login`, { email, password });
  }

  setSession(loginRes: any) {
    localStorage.setItem(this.tokenKey, loginRes.token);
    const user = { email: loginRes.email, id: loginRes.userId, isAdmin: !!loginRes.admin, permissions: Array.isArray(loginRes.permissions) ? loginRes.permissions : [] };
    localStorage.setItem(this.userKey, JSON.stringify(user));
    this.currentUserSignal.set(user);
  }

  logout() {
    localStorage.removeItem(this.tokenKey);
    localStorage.removeItem(this.userKey);
    this.currentUserSignal.set(null);
  }

  getToken(): string | null { return localStorage.getItem(this.tokenKey); }
  isLoggedIn(): boolean { return !!this.getToken(); }
  currentUser() { return this.currentUserSignal(); }
}
