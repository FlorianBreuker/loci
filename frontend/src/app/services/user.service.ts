import {inject, Injectable} from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {Globals} from "../global/globals";
import {Password} from "../dtos/user";

@Injectable({
  providedIn: 'root',
})
export class UserService {
  private userBaseUri: string = this.globals.backendUri + '/users';

  constructor(private httpClient: HttpClient, private globals: Globals) {
  }

  /**
   * Sign up a new user
   */
  signUp(formData: FormData): Observable<any> {
    return this.httpClient.post(`${this.userBaseUri}`, formData);
  }

  //TODO missing implementation of update
  /**
   * Updates user information
   */
  updateInfo(formData: FormData): Observable<any> {
    return this.httpClient.patch(`${this.userBaseUri}/profile`, formData);
  }

  /**
   * Updates user password
   */
  changePassword(password: Password): Observable<any> {
    return this.httpClient.patch(`${this.userBaseUri}/password`, password);
  }
}
