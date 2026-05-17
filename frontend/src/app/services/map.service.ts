import {inject, Injectable} from '@angular/core';
import {Observable} from "rxjs";
import {HttpClient, HttpParams} from "@angular/common/http";
import {Globals} from "../global/globals";
import {PostMapPinDto} from "../dtos/post-map-pin";
import {MapRequestDto} from "../dtos/map";

@Injectable({
  providedIn: 'root',
})
export class MapService {
  private readonly http = inject(HttpClient);
  private readonly globals = inject(Globals);

  private readonly mapBaseUri: string = this.globals.backendUri + '/maps';

  /**
   * Fetches all post of friends for the map view
   */
  fetchFriendsPosts(request: MapRequestDto): Observable<PostMapPinDto[]> {
    let queryParams = new HttpParams()
      .set('query', request.query)
      .set('from', request.from)
      .set('to', request.to);

    return this.http.get<PostMapPinDto[]>(this.mapBaseUri + '/friends', {
      params: queryParams
    });
  }

  /**
   * Fetches all "for you" post for the map view
   */
  fetchForYouPosts(request: MapRequestDto): Observable<PostMapPinDto[]> {
    let queryParams = new HttpParams()
      .set('query', request.query)
      .set('from', request.from)
      .set('to', request.to);

    return this.http.get<PostMapPinDto[]>(this.mapBaseUri + '/foryou', {
      params: queryParams
    });
  }

  /**
   * Fetches all "discover" post for the map view
   */
  fetchDiscoverPosts(request: MapRequestDto): Observable<PostMapPinDto[]> {
    let queryParams = new HttpParams()
      .set('query', request.query)
      .set('from', request.from)
      .set('to', request.to);

    return this.http.get<PostMapPinDto[]>(this.mapBaseUri + '/discover', {
      params: queryParams
    });
  }
}
