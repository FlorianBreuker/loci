import { ChangeDetectionStrategy, Component, DestroyRef, inject } from '@angular/core';
import { AsyncPipe } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { UserService } from '../../services/user.service';
import { UserProfileDto } from '../../dtos/user-profile';
import { TuiAvatar, TuiTabs } from '@taiga-ui/kit';
import { BehaviorSubject, EMPTY, switchMap, tap } from 'rxjs';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [AsyncPipe, TuiAvatar, TuiTabs],
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProfileComponent {
  private readonly route = inject(ActivatedRoute);
  private readonly userService = inject(UserService); // replaces UserApiService
  private readonly destroyRef = inject(DestroyRef);

  readonly profile$ = new BehaviorSubject<UserProfileDto | null>(null);
  activeTab = 0;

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
}
