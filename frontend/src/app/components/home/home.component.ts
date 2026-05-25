import {Component, OnInit, signal} from '@angular/core';
import {TuiButton, TuiCell, TuiIcon, TuiLoader, TuiTitle} from '@taiga-ui/core';
import {TuiCardLarge, TuiHeader} from '@taiga-ui/layout';
import {PostFeed} from '../../dtos/post-feed';
import {AuthService} from '../../services/auth.service';
import {DateTimeFormatService} from '../../services/date-time-format.service';
import {PostService} from '../../services/post.service';
import {UserService} from '../../services/user.service';
import {UserOverviewComponent} from '../shared/user-overview/user-overview.component';
import { TagRendererComponent } from '../shared/tag-renderer/tag-renderer.component';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss'],
  standalone: true,
  imports: [TuiButton, TuiCell, TuiIcon, TuiLoader, TuiTitle, TuiCardLarge, TuiHeader, UserOverviewComponent, TagRendererComponent]
})
export class HomeComponent implements OnInit {

  userName = signal<string>('');
  displayName = signal<string>('');
  followingCount = signal<number>(0);
  feedPosts = signal<PostFeed[]>([]);
  loadingFeed = signal<boolean>(true);
  feedError = signal<string | null>(null);

  constructor(
    private authService: AuthService,
    private dateTimeFormatService: DateTimeFormatService,
    private userService: UserService,
    private postService: PostService
  ) {
  }

  ngOnInit(): void {
    this.userName.set(this.authService.getUserName());
    this.reloadProfile();
    this.reloadFeed();
  }

  reloadFeed(): void {
    this.loadingFeed.set(true);
    this.feedError.set(null);

    this.postService.getFollowedFeed().subscribe({
      next: (posts) => {
        this.feedPosts.set(posts);
        this.loadingFeed.set(false);
      },
      error: () => {
        this.feedPosts.set([]);
        this.feedError.set('Feed could not be loaded...');
        this.loadingFeed.set(false);
      }
    });
  }

  formatDateLabel(createdAt: string): string {
    return this.dateTimeFormatService.formatDateLabel(createdAt);
  }

  formatTime(createdAt: string): string {
    return this.dateTimeFormatService.formatTime(createdAt);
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
