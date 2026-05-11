import {Component, OnInit} from '@angular/core';
import {AuthService} from '../../services/auth.service';
import {UserService} from "../../services/user.service";

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss'],
  standalone: false
})
export class HomeComponent implements OnInit {

  userName: string = "";
  displayName: string = "";

  constructor(
    private authService: AuthService,
    private userService: UserService
  ) {
  }

  ngOnInit(): void {
    this.userName = this.authService.getUserName();
    this.displayName = this.userName;
    this.reloadProfile();
  }

  private reloadProfile(): void {
    this.userService.getUserProfile(this.userName).subscribe({
      next: (profile) => {
        if (profile?.displayName?.trim()) {
          this.displayName = profile.displayName;
        }
      },
      error: () => {
        // Keep username fallback on profile load error.
      }
    });
  }

}
