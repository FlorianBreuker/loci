import { Component } from '@angular/core';
import {HeaderComponent} from "../header/header.component";
import {RouterModule} from "@angular/router";
import {FooterComponent} from "../footer/footer.component";

@Component({
  selector: 'app-main-layout',
  templateUrl: './layout.component.html',
  standalone: true, // Optional in v19+, required in v17/18
  imports: [
    RouterModule,
    HeaderComponent,
    FooterComponent
  ]
})
export class LayoutComponent {}
