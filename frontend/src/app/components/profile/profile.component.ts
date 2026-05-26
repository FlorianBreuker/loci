import {ChangeDetectionStrategy, Component, DestroyRef, inject, Injector, signal} from '@angular/core';
import {AsyncPipe} from '@angular/common';
import {ActivatedRoute, Router, RouterLink} from '@angular/router';
import {takeUntilDestroyed} from '@angular/core/rxjs-interop';
import {UserService} from '../../services/user.service';
import {UserProfileDto} from '../../dtos/user-profile';
import {TUI_CONFIRM, TuiAvatar, TuiButtonLoading, TuiConfirmData, TuiTabs} from '@taiga-ui/kit';
import {BehaviorSubject, EMPTY, switchMap, tap} from 'rxjs';
import {TuiButton, TuiDialogService, TuiIcon, TuiNotificationService} from '@taiga-ui/core';
import {PolymorpheusComponent} from '@taiga-ui/polymorpheus';
import {SettingsComponent} from '../settings/settings.component';
import {AuthService} from '../../services/auth.service';
import {DialogUrlService} from '../../services/dialog-url.service';
import {PostService} from '../../services/post.service';
import {NetworkListComponent} from '../network-list/network-list.component';
import {TagRendererComponent} from '../shared/tag-renderer/tag-renderer.component';
import {MapComponent} from "../map/map.component";
import {PostMapPinDto} from "../../dtos/post-map-pin";
import {LoadingFullComponent} from "../loading-full/loading-full.component";

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [AsyncPipe, TuiAvatar, TuiTabs,
    TuiButton, TuiButtonLoading, RouterLink,
    TuiIcon, TagRendererComponent, MapComponent, LoadingFullComponent],
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProfileComponent {
  public readonly router = inject(Router);
  public readonly dialogUrl = inject(DialogUrlService);
  private readonly route = inject(ActivatedRoute);
  private readonly userService = inject(UserService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly dialogs = inject(TuiDialogService);
  private readonly authService = inject(AuthService);
  private readonly postService = inject(PostService);
  private readonly injector = inject(Injector);

  readonly profile$ = new BehaviorSubject<UserProfileDto | null>(null);
  readonly isFollowingLoading$ = new BehaviorSubject<boolean>(false);

  pins = signal<PostMapPinDto[]>([]);

  activeTab = 0;
  currentUsername = this.authService.getUserName();
  private pinsLoaded = false;

  constructor(private notification: TuiNotificationService) {
    this.route.paramMap
      .pipe(
        switchMap(params => {
          const username = params.get('username');
          if (!username) {
            this.profile$.next(null);
            return EMPTY;
          }
          return this.userService
            .getUserProfile(username)
            .pipe(tap(p => this.profile$.next(p)));
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe();

    this.postService.postDeleted$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        const username = this.profile$.value?.username;
        if (username) {
          this.userService.getUserProfile(username).subscribe(p => this.profile$.next(p));
        }
      });
  }


  isOwnProfile(profile: UserProfileDto): boolean {
    return profile.username === this.currentUsername;
  }

  openSettings(): void {
    const profile = this.profile$.value;
    if (!profile) {
      return;
    }
    this.dialogs.open<boolean>(new PolymorpheusComponent(SettingsComponent), {
      size: 'l',
      closable: true,
      data: {
        profile,
      },
    }).subscribe((updated) => {
      if (updated) {
        const username = this.profile$.value?.username;
        if (!username) {
          return;
        }
        this.userService.getUserProfile(username).subscribe((profile) => this.profile$.next(profile));
      }
    });
  }

  openNetworkList(username: string, type: 'followers' | 'following'): void {
    this.dialogs.open(
      new PolymorpheusComponent(NetworkListComponent, this.injector),
      {
        data: {username, type},
        size: 'm',
      }
    ).subscribe();
  }

  toggleFollow(): void {
    const profile = this.profile$.value;
    if (!profile || this.isFollowingLoading$.value) {
      return;
    }

    this.isFollowingLoading$.next(true);

    const action$ = profile.isFollowing
      ? this.userService.unfollowUser(profile.username)
      : this.userService.followUser(profile.username);

    action$.subscribe({
      next: () => {
        this.userService.getUserProfile(profile.username).subscribe((updatedProfile) => {
          this.profile$.next(updatedProfile);
          this.isFollowingLoading$.next(false);
        });
      },
      error: () => {
        this.isFollowingLoading$.next(false);
      }
    });
  }

  onTabChange(index: number): void {
    this.activeTab = index;
    if (index === 1 && !this.pinsLoaded) {
      this.loadMapPins();
    }
  }

  private loadMapPins(): void {
    const username = this.profile$.value?.username;
    if (!username) return;

    this.userService.getProfileMapPins(username).subscribe({
      next: (pins) => {
        this.pins.set(pins);
        this.pinsLoaded = true;
      }
    });
  }

  protected isAdmin(): boolean {
    return (this.authService.getUserRole() === 'ADMIN');
  }

  banProfile(profile: UserProfileDto) {
    const data: TuiConfirmData = {
      content: 'Are you sure you want to ban ' + profile.username + "?<br>" +
        'This will delete all Posts and Comments of that user.',
      yes: 'Ban',
      no: 'Cancel',
    };

    this.dialogs
      .open<boolean>(TUI_CONFIRM, {
        label: 'Ban User?',
        size: 's',
        data,
      }).subscribe((confirmed) => {
      if (confirmed) {
        this.userService.banUser(profile.username).subscribe({
          next: () => {
            this.notification.open('User banned successfully.', {
              label: 'Banned:',
              appearance: 'positive',
              autoClose: 3000,
            }).subscribe();
            profile.isBanned = true;
            this.router.navigateByUrl('/', {skipLocationChange: true}).then(() => {
              this.router.navigate(['/profile', profile.username]);
            });
          },
        });
      }
    });
  }

  unbanProfile(profile: UserProfileDto) {
    this.userService.unbanUser(profile.username).subscribe({
      next: () => {
        this.notification.open('User unbanned successfully.', {
          label: 'Unbanned:',
          appearance: 'positive',
          autoClose: 3000,
        }).subscribe();
        profile.isBanned = false;
        this.router.navigateByUrl('/', {skipLocationChange: true}).then(() => {
          this.router.navigate(['/profile', profile.username]);
        });
      },
    });
  }
}
