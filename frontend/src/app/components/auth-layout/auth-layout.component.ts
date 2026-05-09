import {Component} from '@angular/core';
import {RouterLink, RouterOutlet} from "@angular/router";
import {TuiButton, TuiTitle} from "@taiga-ui/core";
import {TuiHeader} from "@taiga-ui/layout";

@Component({
  selector: 'app-auth-layout',
  imports: [
    RouterOutlet,
    TuiButton,
    RouterLink
  ],
  templateUrl: './auth-layout.component.html',
  styleUrl: './auth-layout.component.scss',
})
export class AuthLayoutComponent {

}
