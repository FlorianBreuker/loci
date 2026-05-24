import { Component, Input } from '@angular/core';
import { TuiAvatar } from '@taiga-ui/kit';
import {TuiCell, TuiLink, TuiTitle} from '@taiga-ui/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-user-overview',
  imports: [TuiAvatar, TuiTitle, TuiCell, TuiLink],
  templateUrl: './user-overview.component.html',
  styleUrl: './user-overview.component.scss',
})
export class UserOverviewComponent {
  @Input() username!: string;
  @Input() displayName!: string;
  @Input() avatarUrl!: string;

  @Input() size!: string;

  constructor(private router: Router) {}

  navigateToProfile(): void {
    this.router.navigate([{outlets: {dialog: null}}], {replaceUrl: true}).then(() => {
      this.router.navigateByUrl(`/profile/${this.username}`);
    });
  }
}
