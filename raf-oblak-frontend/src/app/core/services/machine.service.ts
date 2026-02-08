import { Injectable } from '@angular/core';
import {HttpClient, HttpHeaders, HttpParams} from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Client, IMessage, Stomp } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { Observable } from 'rxjs';
import {AuthService} from "./auth.service";

export type MachineState = 'ON'|'OFF';
export interface Machine {
  id:string;
  name:string;
  state:MachineState;
  busy:boolean;
  active:boolean;
  createdAt:string;
  createdByEmail?: string;
}
export type Operation = 'START' | 'STOP' | 'RESTART';

@Injectable({ providedIn: 'root' })
export class MachineService {
  private stomp?: Client;
  constructor(private http: HttpClient, private auth: AuthService) {}

  private authOpts() {
    const t = this.auth.getToken();
    return t ? { headers: new HttpHeaders({ Authorization: `Bearer ${t}` }) } : {};
  }

  create(name: string) {
    const userId = this.auth.currentUser()?.id;
    return this.http.post<Machine>(`${environment.apiUrl}/api/machines`, { name, userId });
  }
  search(q: {name?:string; states?:MachineState[]; from?:string; to?:string}) {
    let params = new HttpParams();
    if (q.name) params = params.set('name', q.name);
    if (q.states?.length) params = params.set('states', q.states.join(',')); // ili states=ON&states=OFF
    if (q.from) params = params.set('from', q.from);
    if (q.to) params = params.set('to', q.to);

    const user = JSON.parse(localStorage.getItem('raf_user') || 'null');
    let headers = new HttpHeaders();
    if (user?.email) headers = headers.set('X-User-Email', user.email);
    if (typeof user?.isAdmin === 'boolean') headers = headers.set('X-Admin', String(user.isAdmin));

    // Ako već imaš Authorization, samo ga dodaj ovde na headers.set('Authorization', `Bearer ${token}`)
    const token = localStorage.getItem('raf_token');
    if (token) headers = headers.set('Authorization', `Bearer ${token}`);

    return this.http.get<Machine[]>(
      `${environment.apiUrl}/api/machines`,
      { headers, params }
    );
  }
  start(id: string)   { return this.http.post<void>(`${environment.apiUrl}/api/machines/${id}/start`, {}); }
  stop(id: string)    { return this.http.post<void>(`${environment.apiUrl}/api/machines/${id}/stop`, {}); }
  restart(id: string) { return this.http.post<void>(`${environment.apiUrl}/api/machines/${id}/restart`, {}); }

  // NOVO: WebSocket/STOMP pretplata
  watch(): Observable<Machine> {
    return new Observable<Machine>(observer => {
      this.stomp = Stomp.over(() => new WebSocket(`${environment.wsUrl}/ws`));
      this.stomp.reconnectDelay = 5000;
      this.stomp.onConnect = () => {
        this.stomp!.subscribe('/topic/machines', (msg: IMessage) => {
          observer.next(JSON.parse(msg.body) as Machine);
        });
      };
      this.stomp.onStompError = err => observer.error(err);
      this.stomp.activate();
      return () => this.stomp?.deactivate();
    });
  }

  schedule(id: string, body: { operation: Operation; when: string }) {
    return this.http.post<void>(`${environment.apiUrl}/api/machines/${id}/schedule`, body);
  }
}
