import { ChangeDetectionStrategy, Component, DestroyRef, inject } from '@angular/core';
import { Router } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { BehaviorSubject } from 'rxjs';
import { TuiDialogContext } from '@taiga-ui/core';
import { POLYMORPHEUS_CONTEXT } from '@taiga-ui/polymorpheus';
import { UserService } from '../../services/user.service';
import { UserOverviewDto } from '../../dtos/user-profile';
import { UserOverviewComponent } from '../shared/user-overview/user-overview.component';
import { AsyncPipe, LowerCasePipe } from '@angular/common';

export type NetworkListType = 'followers' | 'following';

@Component({
  selector: 'app-network-list',
  standalone: true,
  imports: [AsyncPipe, LowerCasePipe, UserOverviewComponent],
  templateUrl: './network-list.component.html',
  styleUrls: ['./network-list.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class NetworkListComponent {
  private readonly router = inject(Router);
  private readonly userService = inject(UserService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly context = inject<TuiDialogContext<void, { username: string, type: NetworkListType }>>(POLYMORPHEUS_CONTEXT);

  readonly users$ = new BehaviorSubject<UserOverviewDto[]>([]);
  readonly loading$ = new BehaviorSubject<boolean>(true);

  readonly username: string = this.context.data.username;
  readonly type: NetworkListType = this.context.data.type;

  constructor() {
    const fetch$ = this.type === 'followers'
      ? this.userService.getFollowers(this.username)
      : this.userService.getFollowing(this.username);

    fetch$.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (users) => {
        this.users$.next(users);
        this.loading$.next(false);
      },
      error: () => this.loading$.next(false),
    });
  }

  get title(): string {
    return this.type === 'followers' ? 'Followers' : 'Following';
  }

  goToProfile(targetUsername: string): void {
    this.context.$implicit.complete();

    if (targetUsername !== this.username) {
      this.router.navigate(['/profile', targetUsername]);
    }
  }
}
