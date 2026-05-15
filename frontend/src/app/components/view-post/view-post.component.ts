import { afterNextRender, ChangeDetectionStrategy, Component, CUSTOM_ELEMENTS_SCHEMA, ElementRef, OnDestroy, ViewChild, ViewEncapsulation } from '@angular/core';
import { ActivatedRoute, ParamMap, Router } from '@angular/router';
import { PostService } from '../../services/post.service';
import { rxResource, toSignal } from '@angular/core/rxjs-interop';
import { PostDetailed } from '../../dtos/post';
import { LoadingFullComponent } from '../loading-full/loading-full.component';
import { map } from 'rxjs';
import { UserOverviewComponent } from '../shared/user-overview/user-overview.component';
import { MAP_CONFIG } from '../map.config';
import * as L from 'leaflet';
import { TuiAppearance, TuiButton, TuiDataList, TuiDropdown, TuiDropdownOpen, TuiIcon } from '@taiga-ui/core';
import { DatePipe } from '@angular/common';
import { TuiTooltip } from '@taiga-ui/kit';

@Component({
  selector: 'app-view-post',
  imports: [LoadingFullComponent, UserOverviewComponent, TuiButton, TuiDropdownOpen, TuiDropdown, TuiAppearance, TuiDataList, TuiIcon, DatePipe, TuiTooltip ],
  templateUrl: './view-post.component.html',
  styleUrl: './view-post.component.scss',
  encapsulation: ViewEncapsulation.None,
  changeDetection: ChangeDetectionStrategy.OnPush,
  schemas: [CUSTOM_ELEMENTS_SCHEMA]
})
export class ViewPostComponent implements OnDestroy {
  @ViewChild('mapContainer') mapContainer!: ElementRef;

  showMetadata = false;
  protected openOptions = false;
  protected openInfo = false;

  private map?: L.Map;
  private marker?: L.Marker;

  constructor(
    private service: PostService,
    private router: Router,
    private route: ActivatedRoute,
  ) {
    afterNextRender(() => this.initMap());
  }

  readonly postId = toSignal(
    this.route.paramMap.pipe(
      map((params: ParamMap) => {
        const id = params.get('postId'); 
        return id ? Number(id) : 0;
      })
    ),
    { initialValue: 0 }
  );

  post = rxResource<PostDetailed, { id: number }>({
    params: () => ({ id: this.postId() }),
    stream: ({ params }) => this.service.getById(params.id)
  });

  private initMap(): void {
    if (this.map) {
      this.map.remove();
    }

    L.Icon.Default.imagePath = MAP_CONFIG.defaultImagePath;

    const postValue = this.post.value();
    const lat = postValue?.latitude;
    const lng = postValue?.longitude;
    const hasCoords = lat != null && lng != null;

    this.map = L.map(this.mapContainer.nativeElement, {
      center: hasCoords ? [Number(lat), Number(lng)] : MAP_CONFIG.initialCenter,
      zoom: MAP_CONFIG.initialZoom,
    });

    L.tileLayer(MAP_CONFIG.tileLayerUrl, MAP_CONFIG.tileLayerOptions).addTo(this.map);
  }

  onSubmitComment(): void {

  }

  onEditPost(): void {

  }
 
  onDeletePost(): void {

  }

  ngOnDestroy(): void {
    this.router.navigate([{ outlets: { dialog: null } }], { queryParamsHandling: 'preserve' });
  }
}
