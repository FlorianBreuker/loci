import {Component, OnInit, signal} from '@angular/core';
import {TuiButton, TuiCell, TuiIcon, TuiLoader, TuiTitle} from '@taiga-ui/core';
import {TuiCardLarge, TuiHeader} from '@taiga-ui/layout';
import {PostFeed} from '../../dtos/post-feed';
import {AuthService} from '../../services/auth.service';
import {PostService} from '../../services/post.service';
import {UserService} from '../../services/user.service';
import {UserOverviewComponent} from '../shared/user-overview/user-overview.component';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss'],
  standalone: true,
  imports: [TuiButton, TuiCell, TuiIcon, TuiLoader, TuiTitle, TuiCardLarge, TuiHeader, UserOverviewComponent]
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
    const date = new Date(createdAt);
    const now = new Date();
    const postDay = new Date(date.getFullYear(), date.getMonth(), date.getDate());
    const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
    const diffDays = Math.floor((today.getTime() - postDay.getTime()) / 86400000);

    if (diffDays === 0) {
      return 'Today';
    }
    if (diffDays === 1) {
      return 'Yesterday';
    }

    return new Intl.DateTimeFormat('de-AT', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric'
    }).format(date);
  }

  formatTime(createdAt: string): string {
    return new Intl.DateTimeFormat('de-AT', {
      hour: '2-digit',
      minute: '2-digit',
      hour12: false
    }).format(new Date(createdAt));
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
