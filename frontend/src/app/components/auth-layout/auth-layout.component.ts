import { Component } from '@angular/core';
import {RouterLink, RouterOutlet} from "@angular/router";
import {TuiButton} from "@taiga-ui/core";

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
