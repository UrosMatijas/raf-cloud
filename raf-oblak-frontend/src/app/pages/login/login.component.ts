import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({ selector: 'app-login', templateUrl: './login.component.html' })
export class LoginComponent {
  email = 'admin@raf.rs';
  password = 'admin';
  error = '';

  constructor(private auth: AuthService, private router: Router) {}

  submit() {
    this.error = '';
    this.auth.login(this.email, this.password).subscribe({
      next: (res) => {
        this.auth.setSession(res);
        const u = this.auth.currentUser();
        if (!u?.isAdmin && (!u?.permissions || u.permissions.length === 0)) {
          this.router.navigate(['/no-permissions']);
        } else {
          this.router.navigate(['/users']);
        }
      },
      error: () => this.error = 'Погрешан имејл или лозинка.'
    });
  }
}
