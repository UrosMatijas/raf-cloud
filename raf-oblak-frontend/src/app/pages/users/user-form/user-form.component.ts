import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { UserService, UpsertReq } from '../../../core/services/user.service';
import { AuthService } from '../../../core/services/auth.service';

@Component({ selector: 'app-user-form', templateUrl: './user-form.component.html' })
export class UserFormComponent implements OnInit {
  isEdit = false;
  id: string | null = null;
  allPerms = this.usersSvc.ALL_PERMISSIONS;
  errors: string[] = [];
  model: UpsertReq = { firstName: '', lastName: '', email: '', password: '', permissions: [], admin: false };

  constructor(private route: ActivatedRoute, private router: Router, private usersSvc: UserService, private auth: AuthService) {}

  ngOnInit() {
    if (!this.auth.isLoggedIn()) { this.router.navigate(['/login']); return; }

    this.id = this.route.snapshot.paramMap.get('id');
    if (this.id) {
      this.isEdit = true;
      this.usersSvc.getOne(this.id).subscribe(u => {
        this.model.firstName   = u.firstName;
        this.model.lastName    = u.lastName;
        this.model.email       = u.email;
        this.model.password    = '';
        this.model.permissions = u.permissions ?? [];
        this.model.admin       = !!u.admin;
      });
    }
  }

  togglePerm(p: string, checked: boolean) {
    const set = new Set(this.model.permissions);
    checked ? set.add(p) : set.delete(p);
    this.model.permissions = Array.from(set);
  }

  save() {
    this.errors = [];
    const { firstName, lastName, email } = this.model;
    if (!firstName?.trim()) this.errors.push('Име је обавезно.');
    if (!lastName?.trim())  this.errors.push('Презиме је обавезно.');
    if (!email?.trim())     this.errors.push('Имејл је обавезан.');
    if (!this.isEdit && !this.model.password?.trim()) this.errors.push('Лозинка је обавезна.');
    if (this.errors.length) return;

    const done = () => this.router.navigate(['/users']);
    if (this.isEdit && this.id) this.usersSvc.update(this.id, this.model).subscribe(done);
    else this.usersSvc.create(this.model).subscribe(done);
  }
}
