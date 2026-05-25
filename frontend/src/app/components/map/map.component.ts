import {Component, inject, NgZone, OnInit, signal} from '@angular/core';
import {PostMapPinDto} from "../../dtos/post-map-pin";
import {MapService} from "../../services/map.service";
import {Leaflet as L, MAP_CONFIG} from "../map.config";
import type {Map, MarkerClusterGroup, Marker, MarkerOptions} from 'leaflet';
import {TuiChevron, TuiDataListWrapperComponent, TuiSegmented, TuiSelectDirective} from "@taiga-ui/kit";
import {TuiIcon, TuiTextfield} from "@taiga-ui/core";
import {DialogUrlService} from "../../services/dialog-url.service";
import {Router} from "@angular/router";
import {FormsModule} from "@angular/forms";
import {buildMapRequestDto, TimeRangeEnum} from "../../dtos/map";

export type MapViewMode = 'friends' | 'foryou' | 'discover';

interface CustomPinMarkerOptions extends MarkerOptions {
  customData: {
    thumbUrl: string;
    score: number;
  };
}

@Component({
  selector: 'app-map',
  imports: [
    TuiSegmented,
    TuiIcon,
    TuiTextfield,
    TuiSelectDirective,
    FormsModule,
    TuiDataListWrapperComponent,
    TuiChevron,
  ],
  templateUrl: './map.component.html',
  styleUrl: './map.component.scss',
})
export class MapComponent implements OnInit {
  private readonly viewModes: MapViewMode[] = ['friends', 'foryou', 'discover'];
  protected readonly possibleTimeRanges = Object.values(TimeRangeEnum);
  private readonly mapService = inject(MapService);

  private readonly dialogUrlService = inject(DialogUrlService);
  private readonly router = inject(Router);
  private readonly ngZone = inject(NgZone);
  private pins = signal<PostMapPinDto[]>([]);

  currentView = signal<MapViewMode>('friends');
  activeIndex = signal<number>(0);
  timeRange = signal<TimeRangeEnum>(TimeRangeEnum.Days7);
  query = signal<string>("");

  private map!: L.Map;
  private markerClusterGroup!: MarkerClusterGroup;
  private totalScoreAllPins = 0;

  ngOnInit(): void {
    this.initMap();
    this.loadDataForView(this.currentView());
  }

  onTimeRangeChange(newRange: TimeRangeEnum) {
    this.timeRange.set(newRange);
    this.loadDataForView(this.currentView());
  }

  onSegmentChange(index: number): void {
    this.activeIndex.set(index);
    const selectedView = this.viewModes[index];
    this.currentView.set(selectedView);
    this.loadDataForView(selectedView);
  }

  private loadDataForView(view: MapViewMode): void {
    let dataStream$;
    let requestDto = buildMapRequestDto(this.query(), this.timeRange());

    switch (view) {
      case 'friends':
        dataStream$ = this.mapService.fetchFriendsPosts(requestDto);
        break;
      case 'foryou':
        dataStream$ = this.mapService.fetchForYouPosts(requestDto);
        break;
      case 'discover':
        dataStream$ = this.mapService.fetchDiscoverPosts(requestDto);
        break;
    }

    dataStream$.subscribe({
      next: (pins: PostMapPinDto[]) => {
        this.pins.set(pins);
        this.addMarkersToMap(pins);
      }
    });
  }

  private initMap(): void {
    L.Icon.Default.imagePath = MAP_CONFIG.defaultImagePath;

    this.map = L.map('map', {
      center: MAP_CONFIG.initialCenter,
      zoom: MAP_CONFIG.initialZoom,
    });

    L.tileLayer(MAP_CONFIG.tileLayerUrl, MAP_CONFIG.tileLayerOptions).addTo(this.map);
  }

  private addMarkersToMap(pins: PostMapPinDto[]): void {
    if (this.markerClusterGroup) {
      this.map.removeLayer(this.markerClusterGroup);
    }

    this.totalScoreAllPins = pins.reduce((sum, p) => sum + (p.score || 0), 0) || 1;

    this.markerClusterGroup = this.createMarkerClusterGroup();

    pins.forEach((pin) => {
      const marker = this.createPinMarker(pin);
      this.markerClusterGroup.addLayer(marker);
    });

    this.map.addLayer(this.markerClusterGroup);
  }

  private createMarkerClusterGroup(): MarkerClusterGroup {
    return L.markerClusterGroup({
      chunkedLoading: true,
      iconCreateFunction: (cluster) => {
        const childMarkers = cluster.getAllChildMarkers();
        const topMarker = childMarkers.reduce((best, marker) => {
          const bestScore = (best.options as CustomPinMarkerOptions).customData?.score || 0;
          const currentScore = (marker.options as CustomPinMarkerOptions).customData?.score || 0;
          return currentScore > bestScore ? marker : best;
        }, childMarkers[0]);

        const clusterImageUrl = (topMarker.options as CustomPinMarkerOptions).customData.thumbUrl;
        const count = childMarkers.length;

        const totalClusterLikes = childMarkers.reduce((sum, marker) => {
          const options = marker.options as CustomPinMarkerOptions;
          return sum + (options.customData?.score || 0);
        }, 0);

        const size = this.calculateMarkerSize(totalClusterLikes);
        const badgeCount = count > 9 ? '9+' : count;

        return L.divIcon({
          html: `
            <div class="position-relative rounded-circle" style="width:${size}px; height:${size}px; border: 3px solid var(--tui-background-elevation-1); box-sizing: border-box; cursor: pointer;">
              <img
                src="${clusterImageUrl}"
                class="custom-cluster-img w-100 h-100"
              />
              <span class="badge rounded-pill position-absolute" style="top:-6px; right:-6px; font-size:0.65rem; pointer-events:none; background-color: var(--tui-background-elevation-1)">
                ${badgeCount}
              </span>
            </div>`,
          iconSize: [size, size],
          iconAnchor: [size / 2, size / 2],
          className: '',
        });
      },
    });
  }

  private createPinMarker(pin: PostMapPinDto): Marker {
    const size = this.calculateMarkerSize(pin.score);

    const markerOptions: CustomPinMarkerOptions = {
      icon: L.icon({
        iconUrl: pin.thumbUrl,
        iconSize: [size, size],
        iconAnchor: [size / 2, size / 2],
        className: 'custom-marker-img',
      }),
      customData: {
        thumbUrl: pin.thumbUrl,
        score: pin.score
      }
    };

    const marker = L.marker([pin.latitude, pin.longitude], markerOptions);
    this.attachClickEventToMarker(marker, pin);
    return marker;
  }

  private attachClickEventToMarker(marker: Marker, pin: PostMapPinDto): void {
    marker.on('click', () => {
      this.ngZone.run(() => {
        const url = this.dialogUrlService.getPostDialogUrl(pin.postId.toString());
        this.router.navigateByUrl(url);
      });
    });
  }

  private calculateMarkerSize(relevance: number): number {
    const minSize = 30;
    const maxSize = 200;
    const fraction = relevance / this.totalScoreAllPins;
    return minSize + fraction * (maxSize - minSize);
  }
}
