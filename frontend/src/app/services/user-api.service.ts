import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { Globals } from '../global/globals';
import { UserProfileDto } from '../dtos/user-profile';

@Injectable({ providedIn: 'root' })
export class UserApiService {
  private readonly baseUri = this.globals.backendUri + '/users';

  constructor(private http: HttpClient, private globals: Globals) {}

  getUserProfile(username: string): Observable<UserProfileDto> {
    return this.http.get<UserProfileDto>(`${this.baseUri}/${encodeURIComponent(username)}`)
      .pipe(map(p => ({...p})));
  }
}
