import {Component, computed, inject, signal} from '@angular/core';
import {MapViewMode} from "../map.config";
import {MapService} from "../../services/map.service";
import {buildMapRequestDto, TimeRangeEnum} from "../../dtos/map";
import {PostMapPinDto} from "../../dtos/post-map-pin";
import {TuiChevron, TuiDataListWrapperComponent, TuiSegmented, TuiSelectDirective} from "@taiga-ui/kit";
import {TuiDropdownContent, TuiIcon, TuiTextfieldComponent} from "@taiga-ui/core";
import {MapComponent} from "../map/map.component";
import {FormsModule} from "@angular/forms";
import {LoadingFullComponent} from "../loading-full/loading-full.component";

@Component({
  selector: 'app-map-page',
  imports: [
    TuiSegmented,
    TuiIcon,
    MapComponent,
    TuiTextfieldComponent,
    TuiChevron,
    TuiSelectDirective,
    TuiDataListWrapperComponent,
    TuiDropdownContent,
    FormsModule,
    LoadingFullComponent
  ],
  templateUrl: './map-page.component.html',
  styleUrl: './map-page.component.scss',
})
export class MapPageComponent {
  private readonly viewModes: MapViewMode[] = ['friends', 'foryou', 'discover'];
  private readonly mapService = inject(MapService);

  protected readonly possibleTimeRanges = Object.values(TimeRangeEnum);
  activeIndex = signal(0);
  currentView = computed(() => this.viewModes[this.activeIndex()]);
  timeRange = signal<TimeRangeEnum>(TimeRangeEnum.Days7);
  pins = signal<PostMapPinDto[]>([]);

  ngOnInit(): void {
    this.loadData();
  }

  onSegmentChange(index: number): void {
    this.activeIndex.set(index);
    this.loadData();
  }

  onTimeRangeChange(range: TimeRangeEnum): void {
    this.timeRange.set(range);
    this.loadData();
  }

  private loadData(): void {
    const requestDto = buildMapRequestDto('', this.timeRange());
    const stream$ = {
      friends:  this.mapService.fetchFriendsPosts(requestDto),
      foryou:   this.mapService.fetchForYouPosts(requestDto),
      discover: this.mapService.fetchDiscoverPosts(requestDto),
    }[this.currentView()];

    stream$.subscribe({
      next: (pins) => this.pins.set(pins),
    });
  }
}
