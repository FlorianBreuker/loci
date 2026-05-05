import {inject, Injectable} from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {Globals} from "../global/globals";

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
  update(formData: FormData): Observable<any> {
    return this.httpClient.post(`${this.userBaseUri}`, formData);
  }
}
