import { inject, Injectable } from '@angular/core';
import {HttpClient, HttpParams} from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { catchError, shareReplay } from 'rxjs/operators';
import { Globals } from '../global/globals';
import { UserProfileDto, UserOverviewDto } from '../dtos/user-profile';
import { Password, UserPreferencesLocations } from '../dtos/user';
import { PostMapPinDto } from '../dtos/post-map-pin';

@Injectable({
  providedIn: 'root',
})
export class UserService {
  private readonly http = inject(HttpClient);
  private readonly globals = inject(Globals);
  private tags$?: Observable<UserPreferencesLocations>;

  private readonly userBaseUri: string = this.globals.backendUri + '/users';
  private readonly tagBaseUri: string = this.globals.backendUri + '/tags';

  /**
   * Sign up a new user.
   */
  signUp(formData: FormData): Observable<any> {
    return this.http.post(`${this.userBaseUri}`, formData);
  }

  /**
   * Fetch the public profile for a given username.
   */
  getUserProfile(username: string): Observable<UserProfileDto | null> {
    return this.http.get<UserProfileDto>(
      `${this.userBaseUri}/${encodeURIComponent(username)}`
    ).pipe(
      catchError(() => of(null))
    );
  }

  /**
   * Fetch the preferences and locations of the user.
   */
  getPreferencesLocations(): Observable<UserPreferencesLocations> {
    return this.http.get<UserPreferencesLocations>(`${this.userBaseUri}/profile/preferences`);
  }

  /**
   * Updates user information.
   */
  updateInfo(formData: FormData): Observable<any> {
    return this.http.patch(`${this.userBaseUri}/profile`, formData);
  }

  /**
   * Updates user password.
   */
  changePassword(password: Password): Observable<any> {
    return this.http.patch(`${this.userBaseUri}/password`, password);
  }

  /**
   * Deletes the user.
   */
  deleteUser(): Observable<any> {
    return this.http.delete(`${this.userBaseUri}/profile`);
  }

  /**
   * Follow a user (US37).
   */
  followUser(username: string): Observable<any> {
    return this.http.post(`${this.userBaseUri}/${encodeURIComponent(username)}/follow`, {});
  }

  /**
   * Unfollow a user (US37).
   */
  unfollowUser(username: string): Observable<any> {
    return this.http.delete(`${this.userBaseUri}/${encodeURIComponent(username)}/follow`);
  }

  /**
   * Fetch map pins for a user's profile (US40).
   */
  getProfileMapPins(username: string): Observable<PostMapPinDto[]> {
    return this.http.get<PostMapPinDto[]>(
      `${this.userBaseUri}/${encodeURIComponent(username)}/map-pins`
    ).pipe(
      catchError(() => of([]))
    );
  }

  /**
   * Fetch the list of users who follow the given username (US38).
   */
  getFollowers(username: string): Observable<UserOverviewDto[]> {
    return this.http.get<UserOverviewDto[]>(
      `${this.userBaseUri}/${encodeURIComponent(username)}/followers`
    );
  }

  /**
   * Fetch the list of users that the given username follows (US38).
   */
  getFollowing(username: string): Observable<UserOverviewDto[]> {
    return this.http.get<UserOverviewDto[]>(
      `${this.userBaseUri}/${encodeURIComponent(username)}/following`
    );
  }

  /**
   * retrieves all tags from backend
   */
  getTags(days: number, limit: number): Observable<UserPreferencesLocations> {
    if (!this.tags$) {
      const params = new HttpParams()
        .set('days', days)
        .set('limit', limit);

      this.tags$ = this.http
        .get<UserPreferencesLocations>(`${this.tagBaseUri}/options`, {params})
        .pipe(shareReplay(1));
    }

    return this.tags$;
  }

  banUser(username: string): Observable<any> {
    return this.http.patch(`${this.userBaseUri}/${username}/ban`, null);
  }

  unbanUser(username: string): Observable<any> {
    return this.http.patch(`${this.userBaseUri}/${username}/unban`, null);
  }

}
