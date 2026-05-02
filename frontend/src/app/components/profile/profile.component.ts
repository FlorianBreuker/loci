import {ChangeDetectionStrategy, Component, DestroyRef, inject} from '@angular/core';
import {CommonModule, NgFor, NgIf} from '@angular/common';
import {ActivatedRoute, RouterLink} from '@angular/router';
import {takeUntilDestroyed} from '@angular/core/rxjs-interop';
import {UserApiService} from '../../services/user-api.service';
import {UserProfileDto} from '../../dtos/user-profile';
import {TuiAvatar, TuiTabs} from '@taiga-ui/kit';
import {BehaviorSubject, EMPTY, switchMap, tap} from 'rxjs';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, NgIf, NgFor, TuiAvatar, TuiTabs],
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProfileComponent {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(UserApiService);
  private readonly destroyRef = inject(DestroyRef); // Inject the DestroyRef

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
          return this.api.getUserProfile(username).pipe(tap(p => this.profile$.next(p)));
        }),
        takeUntilDestroyed(this.destroyRef) // Closes the subscription when component unmounts
      )
      .subscribe();
  }
}
