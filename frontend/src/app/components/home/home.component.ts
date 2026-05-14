import {Component, OnInit, signal} from '@angular/core';
import {AuthService} from '../../services/auth.service';
import {UserService} from "../../services/user.service";

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss'],
  standalone: true
})
export class HomeComponent implements OnInit {

  userName = signal<string>('');
  displayName = signal<string>('');

  constructor(
    private authService: AuthService,
    private userService: UserService
  ) {
  }

  ngOnInit(): void {
    this.userName.set(this.authService.getUserName());
    this.reloadProfile();
  }

  private reloadProfile(): void {
    this.userService.getUserProfile(this.userName()).subscribe({
      next: (profile) => {
        if (profile?.displayName?.trim()) {
          this.displayName.set(profile.displayName);
        }
      },
      error: () => {
        // Keep username fallback on profile load error.
      }
    });
  }

}
