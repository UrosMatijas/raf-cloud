import { Injectable } from '@angular/core';
import { Client, IMessage, StompSubscription } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { environment } from '../../../environments/environment';
import { Observable } from 'rxjs';

export interface MachineEvent { id: string; name: string; state: 'ON'|'OFF'; busy: boolean; }

@Injectable({ providedIn: 'root' })
export class WebsocketService {
  private client: Client | null = null;

  async connect(): Promise<void> {
    if (this.client?.connected) return;
    await new Promise<void>((resolve, reject) => {
      const c = new Client({
        webSocketFactory: () => new SockJS(`${environment.apiUrl}/ws`),
        reconnectDelay: 3000,
        onConnect: () => resolve(),
        onStompError: f => reject(f),
        onWebSocketError: e => reject(e),
      });
      this.client = c;
      c.activate();
    });
  }

  subscribeMachines(): Observable<MachineEvent> {
    return new Observable<MachineEvent>(obs => {
      if (!this.client) { obs.error('WS not connected'); return; }
      const sub: StompSubscription = this.client.subscribe('/topic/machines', (msg: IMessage) => {
        obs.next(JSON.parse(msg.body));
      });
      return () => sub.unsubscribe();
    });
  }

  disconnect() {
    this.client?.deactivate();
    this.client = null;
  }
}
