import {Component, OnInit} from '@angular/core';
import {AuthService} from '../../services/auth.service';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss'],
  standalone: false
})
export class HomeComponent implements OnInit {

  userName: string = "";

  constructor(private authService: AuthService) {
  }

  ngOnInit(): void {
    this.userName = this.authService.getUserName();
  }
}
