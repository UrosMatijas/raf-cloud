import { Component, OnInit } from '@angular/core';
import { ErrorService, ErrorLog } from '../../../core/services/error.service';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

@Component({ selector: 'app-error-history', templateUrl: './error-history.component.html' })
export class ErrorHistoryComponent implements OnInit {
  errors: ErrorLog[] = [];
  constructor(private errs: ErrorService, private auth: AuthService, private router: Router) {}
  ngOnInit() {
    if (!this.auth.isLoggedIn()) { this.router.navigate(['/login']); return; }
    this.errs.all().subscribe(res => this.errors = res);
  }
}
