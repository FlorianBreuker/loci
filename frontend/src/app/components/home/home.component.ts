import {AfterViewInit, Component, ElementRef, OnDestroy, OnInit, signal, ViewChild} from '@angular/core';
import {TuiButton, TuiCell, TuiIcon, TuiLoader, TuiTitle} from '@taiga-ui/core';
import {TuiCardLarge, TuiHeader} from '@taiga-ui/layout';
import {Router} from '@angular/router';
import {PostFeed} from '../../dtos/post-feed';
import {AuthService} from '../../services/auth.service';
import {DateTimeFormatService} from '../../services/date-time-format.service';
import {PostService} from '../../services/post.service';
import {UserService} from '../../services/user.service';
import {UserOverviewComponent} from '../shared/user-overview/user-overview.component';
import {DialogUrlService} from '../../services/dialog-url.service';
import {TagRendererComponent} from '../shared/tag-renderer/tag-renderer.component';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss'],
  standalone: true,
  imports: [TuiButton, TuiCell, TuiIcon, TuiLoader, TuiTitle, TuiCardLarge, TuiHeader, UserOverviewComponent, TagRendererComponent]
})
export class HomeComponent implements OnInit, AfterViewInit, OnDestroy {
  private static readonly SCROLL_BOTTOM_THRESHOLD_PX = 300;
  private static readonly MAX_AUTO_PAGES = 10;

  userName = signal<string>('');
  displayName = signal<string>('');
  followingCount = signal<number>(0);
  feedPosts = signal<PostFeed[]>([]);
  loadingFeed = signal<boolean>(true);
  feedError = signal<string | null>(null);
  feedPage = signal<number>(0);
  hasNextPage = signal<boolean>(false);
  feedPageSize = 10;
  private bottomObserver?: IntersectionObserver;

  @ViewChild('feedBottomSentinel', {static: true})
  private feedBottomSentinel?: ElementRef<HTMLDivElement>;

  constructor(
    private authService: AuthService,
    private dateTimeFormatService: DateTimeFormatService,
    private userService: UserService,
    private postService: PostService,
    public dialogUrl: DialogUrlService,
    private router: Router
  ) {
  }

  ngOnInit(): void {
    this.userName.set(this.authService.getUserName());
    this.reloadProfile();
    this.reloadFeed();
  }

  ngAfterViewInit(): void {
    if (!this.feedBottomSentinel) {
      return;
    }

    this.bottomObserver = new IntersectionObserver(
      entries => {
        for (const entry of entries) {
          if (entry.isIntersecting) {
            this.loadNextPage();
          }
        }
      },
      {
        root: null,
        rootMargin: `${HomeComponent.SCROLL_BOTTOM_THRESHOLD_PX}px 0px`,
        threshold: 0
      }
    );

    this.bottomObserver.observe(this.feedBottomSentinel.nativeElement);
  }

  ngOnDestroy(): void {
    this.bottomObserver?.disconnect();
  }

  reloadFeed(): void {
    this.feedPosts.set([]);
    this.feedPage.set(0);
    this.hasNextPage.set(false);
    this.loadFeedPage(0, false);
  }

  private loadFeedPage(page: number, append: boolean): void {
    this.loadingFeed.set(true);
    this.feedError.set(null);

    this.postService.getFollowedFeed(page, this.feedPageSize).subscribe({
      next: (response) => {
        this.feedPosts.set(append ? [...this.feedPosts(), ...response.content] : response.content);
        this.feedPage.set(response.number);
        this.hasNextPage.set(!response.last);
        this.loadingFeed.set(false);
      },
      error: () => {
        if (!append) {
          this.feedPosts.set([]);
          this.feedPage.set(0);
          this.hasNextPage.set(false);
        }
        this.feedError.set('Feed could not be loaded...');
        this.loadingFeed.set(false);
      }
    });
  }

  private loadNextPage(): void {
    if (this.loadingFeed() || !this.hasNextPage()) {
      return;
    }
    if (this.feedPage() + 1 >= HomeComponent.MAX_AUTO_PAGES) {
      this.hasNextPage.set(false);
      return;
    }
    this.loadFeedPage(this.feedPage() + 1, true);
  }

  formatDateLabel(createdAt: string): string {
    return this.dateTimeFormatService.formatDateLabel(createdAt);
  }

  formatTime(createdAt: string): string {
    return this.dateTimeFormatService.formatTime(createdAt);
  }

  openPost(postId: number): void {
    const url = this.dialogUrl.getPostDialogUrl(postId.toString());
    this.router.navigateByUrl(url);
  }

  private reloadProfile(): void {
    this.userService.getUserProfile(this.userName()).subscribe({
      next: (profile) => {
        this.followingCount.set(profile?.followingCount ?? 0);
        if (profile?.displayName?.trim()) {
          this.displayName.set(profile.displayName);
        }
      },
      error: () => {
        this.followingCount.set(0);
        // Keep username fallback on profile load error.
      }
    });
  }
}
