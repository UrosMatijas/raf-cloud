import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { MachineService } from '../../../core/services/machine.service';
import { AuthService } from '../../../core/services/auth.service';

@Component({ selector: 'app-machine-create', templateUrl: './machine-create.component.html' })
export class MachineCreateComponent {
  name = '';
  errorMsg = ''; okMsg = '';

  constructor(private machines: MachineService, private auth: AuthService, private router: Router) {}

  create() {
    this.errorMsg = this.okMsg = '';
    if (!this.name.trim()) { this.errorMsg = 'Назив је обавезан.'; return; }
    this.machines.create(this.name).subscribe({
      next: () => { this.okMsg = 'Машина је направљена (у стању OFF).'; this.name = ''; },
      error: (e) => this.errorMsg = e?.error || 'Грешка при прављењу машине.'
    });
  }
}
