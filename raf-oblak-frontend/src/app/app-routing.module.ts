import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { LoginComponent } from './pages/login/login.component';
import { UsersListComponent } from './pages/users/users-list/users-list.component';
import { UserFormComponent } from './pages/users/user-form/user-form.component';
import { MachineSearchComponent } from './pages/machines/machine-search/machine-search.component';
import { MachineCreateComponent } from './pages/machines/machine-create/machine-create.component';
import { ErrorHistoryComponent } from './pages/errors/error-history/error-history.component';
import { NoPermissionsComponent } from './pages/no-permissions/no-permissions.component';

const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },

  { path: 'users', component: UsersListComponent },
  { path: 'users/new', component: UserFormComponent },
  { path: 'users/:id', component: UserFormComponent },

  { path: 'machines', component: MachineSearchComponent },
  { path: 'machines/new', component: MachineCreateComponent },

  { path: 'errors', component: ErrorHistoryComponent },

  { path: 'no-permissions', component: NoPermissionsComponent },
  { path: '**', redirectTo: 'login' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule {}
