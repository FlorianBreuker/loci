import { Component, Input } from '@angular/core';
import { TuiAvatar } from '@taiga-ui/kit';
import {TuiCell, TuiLink, TuiTitle} from '@taiga-ui/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-user-overview',
  imports: [TuiAvatar, TuiTitle, RouterLink, TuiCell, TuiLink],
  templateUrl: './user-overview.component.html',
  styleUrl: './user-overview.component.scss',
})
export class UserOverviewComponent {
    @Input() username!: string;
    @Input() displayName!: string;
    @Input() avatarUrl!: string;

    @Input() size!: string;
}
