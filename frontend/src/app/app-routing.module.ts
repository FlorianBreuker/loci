import { NgModule } from '@angular/core';
import { mapToCanActivate, RouterModule, Routes } from '@angular/router';
import { SignInComponent } from './components/sign-in/sign-in.component';
import { AuthGuard } from './guards/auth.guard';
import { MessageComponent } from './components/message/message.component';
import { rootRedirectGuard } from './guards/root-redirect.guard';
import { HomeComponent } from './components/home/home.component';
import { LayoutComponent } from './components/layout/layout.component';
import { UploadComponent } from './components/upload/upload.component';
import { AuthLayoutComponent } from './components/auth-layout/auth-layout.component';
import { SignUpComponent } from './components/sign-up/sign-up.component';
import { ProfileComponent } from './components/profile/profile.component';

const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    canActivate: [rootRedirectGuard],
    children: []
  },

  {
    path: '',
    component: AuthLayoutComponent,
    children: [
      { path: 'signin', component: SignInComponent },
      { path: 'signup', component: SignUpComponent },
    ]
  },

  {
    path: '',
    component: LayoutComponent,
    canActivate: mapToCanActivate([AuthGuard]),
    children: [
      { path: 'feed', component: HomeComponent },
      { path: 'upload', component: UploadComponent },
      { path: 'message', component: MessageComponent },
      {
        path: 'profile/:username',
        canActivate: mapToCanActivate([AuthGuard]),
        component: ProfileComponent,
      },
    ]
  },

  // US4: Profile route
  {
    path: 'profile/:username',
    canActivate: mapToCanActivate([AuthGuard]),
    component: ProfileComponent,
  },

  { path: '**', redirectTo: '' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes, { useHash: true })],
  exports: [RouterModule]
})
export class AppRoutingModule {}
