import {Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {HttpClient} from '@angular/common/http';
import {Globals} from '../global/globals';
import { PostSummary } from '../dtos/post';

@Injectable({
  providedIn: 'root'
})
export class PostService {

  private postBaseUri: string = this.globals.backendUri + '/posts';

  constructor(private httpClient: HttpClient, private globals: Globals) {
  }

  /**
   * Create a new post in the system.
   *
   * @param post the data for the post that should be created
   * @return an Observable for the created post
   */
  create(post: FormData
  ): Observable<PostSummary>{
    return this.httpClient.post<PostSummary>(`${this.postBaseUri}`, post);
  }
}
