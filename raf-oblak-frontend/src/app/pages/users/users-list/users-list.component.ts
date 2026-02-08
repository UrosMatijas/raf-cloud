import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { UserService, UserDTO } from '../../../core/services/user.service';
import { AuthService } from '../../../core/services/auth.service';

@Component({ selector: 'app-users-list', templateUrl: './users-list.component.html' })
export class UsersListComponent implements OnInit {
  users: UserDTO[] = [];
  constructor(private usersSvc: UserService, private auth: AuthService, private router: Router) {}
  ngOnInit() {
    if (!this.auth.isLoggedIn()) { this.router.navigate(['/login']); return; }
    this.refresh();
  }
  refresh() { this.usersSvc.all().subscribe(res => this.users = res); }
  remove(id: string) { this.usersSvc.delete(id).subscribe(() => this.refresh()); }
}
