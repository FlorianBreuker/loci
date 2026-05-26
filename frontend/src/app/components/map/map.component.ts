import {Component, inject, input, NgZone, OnInit, PLATFORM_ID} from '@angular/core';
import {isPlatformBrowser} from '@angular/common';
import {PostMapPinDto} from "../../dtos/post-map-pin";
import * as L from 'leaflet';
import {MAP_CONFIG} from '../map.config';
import type {Marker, MarkerClusterGroup, MarkerOptions} from 'leaflet';
import {DialogUrlService} from "../../services/dialog-url.service";
import {Router} from "@angular/router";

interface CustomPinMarkerOptions extends MarkerOptions {
  customData: {
    thumbUrl: string;
    score: number;
  };
}

@Component({
  selector: 'app-map',
  imports: [],
  templateUrl: './map.component.html',
  styleUrl: './map.component.scss',
})
export class MapComponent implements OnInit {
  private readonly dialogUrlService = inject(DialogUrlService);
  private readonly router = inject(Router);
  private readonly ngZone = inject(NgZone);
  private readonly platformId = inject(PLATFORM_ID);

  readonly pins = input.required<PostMapPinDto[]>();

  private map!: L.Map;
  private markerClusterGroup!: MarkerClusterGroup;
  private leaflet!: typeof L;
  private maxScoreAllPins = 0;
  private mapReady = false;

  async ngOnInit(): Promise<void> {
    await this.initMap();
    this.mapReady = true;
    this.addMarkersToMap(this.pins());
  }

  ngOnChanges(): void {
    if (!this.mapReady) return;
    this.addMarkersToMap(this.pins());
  }

  private async initMap(): Promise<void> {
    if (!isPlatformBrowser(this.platformId)) return;

    await import('leaflet.markercluster');

    this.leaflet = ((window as any).L ?? L) as typeof L;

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

    this.maxScoreAllPins = Math.max(...pins.map(p => p.score || 0), 1);

    this.markerClusterGroup = this.createMarkerClusterGroup();

    pins.forEach((pin) => {
      const marker = this.createPinMarker(pin);
      this.markerClusterGroup.addLayer(marker);
    });

    this.map.addLayer(this.markerClusterGroup);
  }

  private createMarkerClusterGroup(): MarkerClusterGroup {
    return ((window as any).L as typeof L).markerClusterGroup({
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

        const totalScore = childMarkers.reduce((sum, marker) => {
          const options = marker.options as CustomPinMarkerOptions;
          return sum + (options.customData?.score || 0);
        }, 0);

        const size = this.calculateMarkerSize(totalScore);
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
    const minSize = 25;
    const maxSize = 60;
    const fraction = Math.sqrt(relevance / this.maxScoreAllPins);
    return minSize + fraction * (maxSize - minSize);
  }
}
