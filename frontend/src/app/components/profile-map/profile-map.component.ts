import {
  AfterViewInit,
  ChangeDetectionStrategy,
  ChangeDetectorRef,
  Component,
  DestroyRef,
  Input,
  OnDestroy,
  inject, NgZone,
} from '@angular/core';
import {takeUntilDestroyed} from '@angular/core/rxjs-interop';
import * as L from 'leaflet';
import 'leaflet.markercluster';
import {UserService} from '../../services/user.service';
import {PostMapPinDto} from '../../dtos/post-map-pin';
import {MAP_CONFIG} from "../map.config";
import {DialogUrlService} from "../../services/dialog-url.service";
import {Router} from "@angular/router";

@Component({
  selector: 'app-profile-map',
  standalone: true,
  templateUrl: './profile-map.component.html',
  styleUrls: ['./profile-map.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProfileMapComponent implements AfterViewInit, OnDestroy {
  @Input({required: true}) username!: string;

  private readonly userService = inject(UserService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly dialogUrlService = inject(DialogUrlService);
  private readonly router = inject(Router);
  private readonly ngZone = inject(NgZone);

  protected isEmpty = false;
  private map!: L.Map;

  ngAfterViewInit(): void {
    this.initMap();
    this.loadPins();
  }

  ngOnDestroy(): void {
    if (this.map) {
      this.map.remove();
    }
  }

  private initMap(): void {
    this.map = L.map('profile-map', {
      center: MAP_CONFIG.initialCenter,
      zoom: MAP_CONFIG.initialZoom,
    });

    L.tileLayer(MAP_CONFIG.tileLayerUrl, MAP_CONFIG.tileLayerOptions).addTo(this.map);
  }

  private loadPins(): void {
    this.userService.getProfileMapPins(this.username)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(pins => {
        this.isEmpty = pins.length === 0;
        if (!this.isEmpty) {
          this.renderPins(pins);
        }
        this.cdr.markForCheck();
      });
  }

  private renderPins(pins: PostMapPinDto[]): void {
    const markers = L.markerClusterGroup({
      chunkedLoading: true,
      iconCreateFunction: (cluster) => {
        const children = cluster.getAllChildMarkers();
        const totalScore = children.reduce(
          (sum, m) => sum + ((m as any).pinScore ?? 1.0),
          0
        );
        const avgScore = totalScore / children.length;
        const size = this.calculateSize(avgScore);
        const imgUrl = (children[0] as any).customImageUrl;
        return L.icon({
          iconUrl: imgUrl,
          iconSize: [size, size],
          iconAnchor: [size / 2, size / 2],
          className: 'custom-cluster-img',
        });
      },
    });

    pins.forEach(pin => {
      const size = this.calculateSize(pin.score);
      const icon = L.icon({
        iconUrl: pin.thumbUrl,
        iconSize: [size, size],
        iconAnchor: [size / 2, size / 2],
        popupAnchor: [0, -(size / 2)],
        className: 'custom-marker-img',
      });

      const marker = L.marker([pin.latitude, pin.longitude], {icon});
      this.attachClickEventToMarker(marker, pin);

      (marker as any).customImageUrl = pin.thumbUrl;
      (marker as any).pinScore = pin.score;
      (marker as any).postId = pin.postId;

      markers.addLayer(marker);
    });

    this.map.addLayer(markers);

    // Fit map to pins so the user sees their content immediately
    const group = L.featureGroup(markers.getLayers());
    if (group.getLayers().length > 0) {
      this.map.fitBounds(group.getBounds().pad(0.2));
    }
  }

  /**
   * Maps an algorithm score to a marker pixel size.
   * Score 1.0 (current placeholder) renders at 50px — the default size.
   * Replace the 1.0 literal in PostRepository when the algorithm ships.
   *
   * @param score algorithm relevance score (>= 0)
   * @returns pixel size clamped between 30 and 90
   */
  private calculateSize(score: number): number {
    const size = Math.sqrt(score) * 50;
    return Math.min(90, Math.max(30, size));
  }

  private attachClickEventToMarker(marker: L.Marker, pin: PostMapPinDto): void {
    marker.on('click', () => {
      this.ngZone.run(() => {
        const url = this.dialogUrlService.getPostDialogUrl(pin.postId.toString());
        this.router.navigateByUrl(url);
      });
    });
  }
}
