import {Component, inject, NgZone, OnInit, signal} from '@angular/core';
import * as L from 'leaflet';
import 'leaflet.markercluster';
import {PostMapPinDto} from "../../dtos/post-map-pin";
import {MapService} from "../../services/map.service";
import {MAP_CONFIG} from "../map.config";
import {TuiChevron, TuiDataListWrapperComponent, TuiSegmented, TuiSelectDirective} from "@taiga-ui/kit";
import {TuiDropdownOptionsDirective, TuiIcon, TuiTextfield} from "@taiga-ui/core";
import {DialogUrlService} from "../../services/dialog-url.service";
import {Router} from "@angular/router";
import {FormsModule} from "@angular/forms";
import {buildMapRequestDto, TimeRangeEnum} from "../../dtos/map";

export type MapViewMode = 'friends' | 'foryou' | 'discover';

interface CustomPinMarkerOptions extends L.MarkerOptions {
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
  protected readonly possibleTimeRanges = Object.values(TimeRangeEnum)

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
  private markerClusterGroup!: L.MarkerClusterGroup;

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

    this.markerClusterGroup = this.createMarkerClusterGroup();

    pins.forEach((pin) => {
      const marker = this.createPinMarker(pin);
      this.markerClusterGroup.addLayer(marker);
    });

    this.map.addLayer(this.markerClusterGroup);
  }

  private createMarkerClusterGroup(): L.MarkerClusterGroup {
    return L.markerClusterGroup({
      chunkedLoading: true,
      iconCreateFunction: (cluster) => {
        const childMarkers = cluster.getAllChildMarkers();
        const firstMarkerOptions = childMarkers[0].options as CustomPinMarkerOptions;
        const clusterImageUrl = firstMarkerOptions.customData.thumbUrl;
        const count = childMarkers.length;

        const totalClusterLikes = childMarkers.reduce((sum, marker) => {
          const options = marker.options as CustomPinMarkerOptions;
          return sum + (options.customData?.score || 0);
        }, 0);

        const size = this.calculateMarkerSize(totalClusterLikes);
        const badgeCount = count > 99 ? '99+' : count;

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

  private createPinMarker(pin: PostMapPinDto): L.Marker {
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

  private attachClickEventToMarker(marker: L.Marker, pin: PostMapPinDto): void {
    marker.on('click', () => {
      this.ngZone.run(() => {
        const url = this.dialogUrlService.getPostDialogUrl(pin.postId.toString());
        this.router.navigateByUrl(url);
      });
    });
  }

  private calculateMarkerSize(relevance: number): number {
    const baseSize = 30;
    const maxSize = 120;
    const calculatedSize = baseSize + Math.sqrt(relevance) * 1.001;
    return Math.min(maxSize, calculatedSize);
  }
}
