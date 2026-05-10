import {Component, OnInit} from '@angular/core';
import {AuthService} from '../../services/auth.service';
import {RouterLink, RouterLinkActive} from '@angular/router';
import {TuiIcon} from '@taiga-ui/core';

@Component({
  selector: 'app-header',
  templateUrl: './header.component.html',
  imports: [
    RouterLink,
    TuiIcon,
    RouterLinkActive
  ],
  styleUrls: ['./header.component.scss']
})
export class HeaderComponent implements OnInit {
  userName: string = "";

  constructor(public authService: AuthService) {
  }

  ngOnInit() {
    this.userName = this.authService.getUserName();
  }
}
