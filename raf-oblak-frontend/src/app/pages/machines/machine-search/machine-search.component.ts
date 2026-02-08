import { Component, OnDestroy, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import {MachineService, Machine, MachineState, Operation} from '../../../core/services/machine.service';
import { AuthService } from '../../../core/services/auth.service';
import { WebsocketService, MachineEvent } from '../../../core/services/websocket.service';
import { Subscription } from 'rxjs';

@Component({ selector: 'app-machine-search', templateUrl: './machine-search.component.html' })
export class MachineSearchComponent implements OnInit, OnDestroy {
  query = { name: '', state: '' as '' | MachineState, from: '', to: '' };
  allMachines: Machine[] = [];
  filtered: Machine[] = [];
  ops: Operation[] = ['START', 'STOP', 'RESTART'];
  opMap: Record<string, Operation | null> = {};
  whenMap: Record<string, string> = {};

  private wsSub?: Subscription;

  constructor(
    private machines: MachineService,
    private auth: AuthService,
    private router: Router,
    private ws: WebsocketService
  ) {}

  async ngOnInit() {
    if (!this.auth.isLoggedIn()) { this.router.navigate(['/login']); return; }

    // 1) Učitaj početno stanje preko REST-a
    this.load();

    this.machines.watch().subscribe(ev => {
      // ažuriraj lokalni state
      const i = this.allMachines.findIndex(m => m.id === ev.id);
      if (i >= 0) this.allMachines[i] = ev; else this.allMachines.push(ev);
      this.apply();
    });
    this.wsSub = this.ws.subscribeMachines().subscribe(ev => this.applyWs(ev));
  }

  ngOnDestroy() {
    this.wsSub?.unsubscribe();
    this.ws.disconnect();
  }

  load() {
    const states = this.query.state ? [this.query.state] : undefined;
    this.machines.search({
      name: this.query.name || undefined,
      states,
      from: this.query.from || undefined,
      to: this.query.to || undefined
    })
      .subscribe(res => { this.allMachines = res; this.apply(); });
  }

  apply() {
    const { name, state, from, to } = this.query;
    this.filtered = this.allMachines.filter((m: any) => {
      const byName  = name ? m.name.toLowerCase().includes(name.toLowerCase()) : true;
      const byState = state ? m.state === state : true;
      const d = new Date(m.createdAt).setHours(0,0,0,0);
      const fromOk = from ? d >= new Date(from).setHours(0,0,0,0) : true;
      const toOk   = to   ? d <= new Date(to).setHours(0,0,0,0)   : true;
      return byName && byState && fromOk && toOk && m.active;
    });
  }

  // >>> NOVO: primeni WebSocket događaj na postojeću listu i osveži prikaz
  private applyWs(ev: MachineEvent) {
    const i = this.allMachines.findIndex(m => m.id === ev.id);
    if (i >= 0) {
      this.allMachines[i] = {
        ...this.allMachines[i],
        name: ev.name,
        state: ev.state as any,
        busy: ev.busy
      };
    } else {
      // Ako događaj stigne za mašinu koja nije u trenutnom rezultatu pretrage:
      this.allMachines = [
        ...this.allMachines,
        {
          id: ev.id,
          name: ev.name,
          state: ev.state as any,
          busy: ev.busy,
          active: true,
          createdAt: new Date().toISOString()
        } as Machine
      ];
    }
    this.apply();
  }

  schedule(id: string) {
    const operation = this.opMap[id];
    const when = this.whenMap[id];
    if (!operation || !when) return;
    this.machines.schedule(id, {operation, when}).subscribe();
  }
}
