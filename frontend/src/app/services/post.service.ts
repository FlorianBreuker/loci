import {Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {HttpClient} from '@angular/common/http';
import {tap} from 'rxjs/operators';
import {jwtDecode} from 'jwt-decode';
import {Globals} from '../global/globals';

@Injectable({
  providedIn: 'root'
})
export class PostService {

  private postBaseUri: string = this.globals.backendUri + '/post';

  constructor(private httpClient: HttpClient, private globals: Globals) {
  }

  /**
   * Create a new post in the system.
   *
   * @param post the data for the post that should be created
   * @return an Observable for the created post
   */
  create(post: FormData
  ): Observable<any>{
    return this.httpClient.post(`${this.postBaseUri}`, post);
  }
}
