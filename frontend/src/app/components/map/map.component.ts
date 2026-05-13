import {Component, inject, OnInit, signal} from '@angular/core';
import * as L from 'leaflet';
import 'leaflet.markercluster';
import {PostMapPinDto} from "../../dtos/post-map-pin";
import {MapService} from "../../services/map.service";
import {MAP_CONFIG} from "../map.config";

@Component({
  selector: 'app-map',
  imports: [],
  templateUrl: './map.component.html',
  styleUrl: './map.component.scss',
})
export class MapComponent implements OnInit {
  private readonly mapService = inject(MapService);

  private pins = signal<PostMapPinDto[]>([]);
  private map!: L.Map;

  ngOnInit(): void {
    this.initMap();

    this.mapService.getFriendsPosts().subscribe({
      next: (pins: PostMapPinDto[]) => {
        this.pins.set(pins);
        this.addMarkersToMap(pins);
      }
    });
  }

  private calculateMarkerSize(relevance: number): number {
    const baseSize = 20;
    const maxSize = 120;
    const calculatedSize = baseSize + Math.sqrt(relevance) * 1.001;
    return Math.min(maxSize, calculatedSize);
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
    // eslint-disable-next-line @typescript-eslint/no-this-alias
    const self = this;

    const markers = L.markerClusterGroup({
      chunkedLoading: true,
      iconCreateFunction: function (cluster) {
        const childMarkers = cluster.getAllChildMarkers();
        const firstMarker = childMarkers[0];
        const clusterImageUrl = (firstMarker as any).thumbUrl;

        let totalClusterLikes = 0;
        childMarkers.forEach((marker) => {
          totalClusterLikes += (marker as any).score || 0;
        });

        const size = self.calculateMarkerSize(totalClusterLikes);

        return L.icon({
          iconUrl: clusterImageUrl,
          iconSize: [size, size],
          iconAnchor: [size / 2, size / 2],
          className: 'custom-cluster-img',
        });
      },
    });

    pins.forEach((pin) => {
      const size = this.calculateMarkerSize(pin.score);

      const markerIcon = L.icon({
        iconUrl: pin.thumbUrl,
        iconSize: [size, size],
        iconAnchor: [size / 2, size / 2],
        popupAnchor: [0, -(size / 2)],
        className: 'custom-marker-img',
      });

      const marker = L.marker([pin.latitude, pin.longitude], {icon: markerIcon});

      marker.bindPopup(`
        <div style="text-align: center;">
          <img src="${pin.thumbUrl}" style="width:100px; height:100px; border-radius: 8px; margin-top:5px;">
        </div>
      `);

      (marker as any).thumbUrl = pin.thumbUrl;
      (marker as any).score = pin.score;

      markers.addLayer(marker);
    });

    this.map.addLayer(markers);
  }
}
