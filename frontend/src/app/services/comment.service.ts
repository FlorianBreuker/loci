import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CommentCreate, CommentDetail, CommentThread } from '../dtos/comment';
import {Globals} from '../global/globals';

@Injectable({ providedIn: 'root' })
export class CommentService {
  constructor(private http: HttpClient, private globals: Globals) {}

  create(payload: CommentCreate): Observable<CommentDetail> {
    return this.http.post<CommentDetail>(`${this.globals.backendUri}/comments`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.globals.backendUri}/comments/${id}`);
  }

  deleteAsAdmin(id: number): Observable<void> {
    return this.http.delete<void>(`${this.globals.backendUri}/comments/admin/${id}`);
  }

  getByPost(postId: number, depth?: number): Observable<CommentThread[]> {
    let params = new HttpParams();
    if (depth != null) {
      params = params.set('depth', depth);
    }
    return this.http.get<CommentThread[]>(
      `${this.globals.backendUri}/posts/${postId}/comments`,
      { params }
    );
  }

  getReplies(commentId: number, depth?: number): Observable<CommentThread[]> {
    let params = new HttpParams();
    if (depth != null) {
      params = params.set('depth', depth);
    }
    return this.http.get<CommentThread[]>(
      `${this.globals.backendUri}/comments/${commentId}/replies`,
      { params }
    );
  }
}
