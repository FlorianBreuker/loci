import { ChangeDetectionStrategy, Component, DestroyRef, inject, Injector } from '@angular/core';
import { AsyncPipe } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { UserService } from '../../services/user.service';
import { UserProfileDto } from '../../dtos/user-profile';
import { TuiAvatar, TuiTabs, TuiButtonLoading } from '@taiga-ui/kit';
import { BehaviorSubject, EMPTY, switchMap, tap } from 'rxjs';
import { TuiButton, TuiDialogService } from '@taiga-ui/core';
import { PolymorpheusComponent } from '@taiga-ui/polymorpheus';
import { SettingsComponent } from '../settings/settings.component';
import { AuthService } from '../../services/auth.service';
import { DialogUrlService } from '../../services/dialog-url.service';
import { ProfileMapComponent } from '../profile-map/profile-map.component';
import { NetworkListComponent } from '../network-list/network-list.component';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [AsyncPipe, TuiAvatar, TuiTabs, TuiButton, TuiButtonLoading, RouterLink, ProfileMapComponent],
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
  private readonly injector = inject(Injector);

  readonly profile$ = new BehaviorSubject<UserProfileDto | null>(null);
  readonly isFollowingLoading$ = new BehaviorSubject<boolean>(false);

  activeTab = 0;
  currentUsername = this.authService.getUserName();

  constructor() {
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
      dismissible: true,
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
        data: { username, type },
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
}
