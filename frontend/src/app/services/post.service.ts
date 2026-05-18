import {Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {HttpClient} from '@angular/common/http';
import {Globals} from '../global/globals';
import { PostDetailed, PostSummary } from '../dtos/post';
import {PostFeed} from '../dtos/post-feed';

@Injectable({
  providedIn: 'root'
})
export class PostService {

  private postBaseUri: string = this.globals.backendUri + '/posts';

  constructor(
    private httpClient: HttpClient,
    private globals: Globals
  ) {}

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

    /**
     * Loads specific post from the backend
     *
     * @param id of post to load
     */
    getById(id: number): Observable<PostDetailed> {
      console.log('Load post details for ' + id);
      return this.httpClient.get<PostDetailed>(this.postBaseUri + '/' + id);
    }

  /**
   * Load feed entries from followed users, newest first.
   */
  getFollowedFeed(): Observable<PostFeed[]> {
    return this.httpClient.get<PostFeed[]>(`${this.postBaseUri}/feed`);
  }
}
