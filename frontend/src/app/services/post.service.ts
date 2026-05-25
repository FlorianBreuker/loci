import {Injectable} from '@angular/core';
import {Observable, Subject} from 'rxjs';
import {HttpClient} from '@angular/common/http';
import {Globals} from '../global/globals';
import {LikeStatus, PostDetailed, PostEdit, PostSummary} from '../dtos/post';
import {PostFeed} from '../dtos/post-feed';
import {PageResponse} from '../dtos/page-response';

@Injectable({
  providedIn: 'root'
})
export class PostService {

  private postBaseUri: string = this.globals.backendUri + '/posts';

  readonly postDeleted$ = new Subject<number>();

  constructor(
    private httpClient: HttpClient,
    private globals: Globals
  ) {
  }

  /**
   * Create a new post in the system.
   *
   * @param post the data for the post that should be created
   * @return an Observable for the created post
   */
  create(post: FormData
  ): Observable<PostSummary> {
    return this.httpClient.post<PostSummary>(`${this.postBaseUri}`, post);
  }

  /**
   * Update an existing post in the system.
   *
   * @param id the id of the post
   * @param post the data for the post that should be edited
   * @return an Observable for the edited post
   */
  update(id: number, post: PostEdit
  ): Observable<PostSummary> {
    return this.httpClient.patch<PostSummary>(this.postBaseUri + '/' + id, post);
  }

  /**
   * Delete a post by id.
   *
   * @param id the id of the post to delete
   */
  delete(id: number): Observable<void> {
    return this.httpClient.delete<void>(`${this.postBaseUri}/${id}`);
  }

  deleteAsAdmin(id: number): Observable<void> {
    return this.httpClient.delete<void>(`${this.postBaseUri}/admin/${id}`);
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
  getFollowedFeed(page: number, size: number): Observable<PageResponse<PostFeed>> {
    return this.httpClient.get<PageResponse<PostFeed>>(`${this.postBaseUri}/feed?page=${page}&size=${size}`);
  }

  getLikeStatus(postId: number): Observable<LikeStatus> {
    return this.httpClient.get<LikeStatus>(`${this.postBaseUri}/${postId}/like`);
  }

  toggleLike(postId: number): Observable<LikeStatus> {
    return this.httpClient.post<LikeStatus>(`${this.postBaseUri}/${postId}/like`, {});
  }
}
