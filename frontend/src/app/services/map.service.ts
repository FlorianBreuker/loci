import {inject, Injectable} from '@angular/core';
import {Observable} from "rxjs";
import {HttpClient} from "@angular/common/http";
import {Globals} from "../global/globals";
import {PostMapPinDto} from "../dtos/post-map-pin";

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
  getFriendsPosts(): Observable<PostMapPinDto[]> {
    return this.http.get<PostMapPinDto[]>(this.mapBaseUri + '/friends');
  }
}
