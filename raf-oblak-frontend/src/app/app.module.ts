import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';

// shared
import { NavbarComponent } from './shared/navbar/navbar.component';

import { AuthInterceptor } from './core/services/auth.interceptor';

// pages
import { LoginComponent } from './pages/login/login.component';
import { UsersListComponent } from './pages/users/users-list/users-list.component';
import { UserFormComponent } from './pages/users/user-form/user-form.component';
import { MachineSearchComponent } from './pages/machines/machine-search/machine-search.component';
import { MachineCreateComponent } from './pages/machines/machine-create/machine-create.component';
import { ErrorHistoryComponent } from './pages/errors/error-history/error-history.component';
import { NoPermissionsComponent } from './pages/no-permissions/no-permissions.component';

@NgModule({
  declarations: [
    AppComponent,
    NavbarComponent,
    LoginComponent,
    UsersListComponent,
    UserFormComponent,
    MachineSearchComponent,
    MachineCreateComponent,
    ErrorHistoryComponent,
    NoPermissionsComponent
  ],
  imports: [
    BrowserModule,
    FormsModule,
    RouterModule,
    AppRoutingModule,
    HttpClientModule
  ],
  providers: [
    { provide: HTTP_INTERCEPTORS, useClass: AuthInterceptor, multi: true }
  ],
  bootstrap: [AppComponent]
})
export class AppModule {}
