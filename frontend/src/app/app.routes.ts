import {Routes} from '@angular/router';

import {SignInComponent} from './components/sign-in/sign-in.component';
import {MessageComponent} from './components/message/message.component';
import {HomeComponent} from './components/home/home.component';
import {LayoutComponent} from './components/layout/layout.component';
import {AuthLayoutComponent} from './components/auth-layout/auth-layout.component';
import {SignUpComponent} from './components/sign-up/sign-up.component';
import {ProfileComponent} from './components/profile/profile.component';

import {AuthGuard} from './guards/auth.guard';
import {rootRedirectGuard} from './guards/root-redirect.guard';
import {MapComponent} from "./components/map/map.component";
import {tuiGenerateDialogableRoute} from '@taiga-ui/kit';
import {ViewPostComponent} from './components/view-post/view-post.component';
import {CreateEditComponent} from "./components/create-edit/create-edit.component";

export const routes: Routes = [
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
      {path: 'signin', component: SignInComponent},
      {path: 'signup', component: SignUpComponent},
    ]
  },
  {
    path: '',
    component: LayoutComponent,
    canActivate: [AuthGuard],
    children: [
      {path: 'feed', component: HomeComponent},
      {path: 'upload', component: CreateEditComponent},
      {path: 'message', component: MessageComponent},
      {path: 'map', component: MapComponent},
      {
        path: 'profile/:username',
        canActivate: [AuthGuard],
        component: ProfileComponent,
      },
      tuiGenerateDialogableRoute(ViewPostComponent, {
        path: 'view/:postId',
        outlet: 'dialog',
        appearance: 'view-post-modal',
      })
    ]
  },
  {
    path: 'profile/:username',
    canActivate: [AuthGuard],
    component: ProfileComponent,
  },
  {path: '**', redirectTo: ''}
];
