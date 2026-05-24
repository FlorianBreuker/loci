import {
  ChangeDetectionStrategy,
  Component,
  CUSTOM_ELEMENTS_SCHEMA,
  effect,
  ElementRef,
  OnDestroy,
  ViewChild,
  ViewEncapsulation
} from '@angular/core';
import {ActivatedRoute, ParamMap, Router} from '@angular/router';
import {PostService} from '../../services/post.service';
import {rxResource, toSignal} from '@angular/core/rxjs-interop';
import {PostDetailed} from '../../dtos/post';
import {LoadingFullComponent} from '../loading-full/loading-full.component';
import {map} from 'rxjs';
import {UserOverviewComponent} from '../shared/user-overview/user-overview.component';
import {MAP_CONFIG} from '../map.config';
import * as L from 'leaflet';
import {TuiButton, TuiDataList, TuiDialogService, TuiDropdown, TuiDropdownOpen, TuiIcon, TuiNotificationService} from '@taiga-ui/core';
import {DatePipe, Location} from '@angular/common';
import {TUI_CONFIRM, TuiConfirmData, TuiTextarea, TuiTooltip} from '@taiga-ui/kit';
import {AuthService} from '../../services/auth.service';
import {LocationAccuracy} from '../../dtos/LocationAccuracy.enum';
import {PolymorpheusComponent} from "@taiga-ui/polymorpheus";
import {CreateEditComponent} from "../create-edit/create-edit.component";
import { CommentCreate, CommentDetail } from '../../dtos/comment';
import { CommentItemComponent } from '../shared/comment-item/comment-item.component';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

@Component({
  selector: 'app-view-post',
  imports: [LoadingFullComponent, UserOverviewComponent, TuiButton, TuiDropdownOpen, TuiDropdown, TuiDataList, TuiIcon, DatePipe, TuiTooltip, CommentItemComponent, FormsModule, TuiTextarea, ReactiveFormsModule ],
  templateUrl: './view-post.component.html',
  styleUrl: './view-post.component.scss',
  encapsulation: ViewEncapsulation.None,
  changeDetection: ChangeDetectionStrategy.OnPush,
  schemas: [CUSTOM_ELEMENTS_SCHEMA]
})
export class ViewPostComponent implements OnDestroy {
  @ViewChild('viewPostMap') mapContainer!: ElementRef;

  currentUsername = this.authService.getUserName();

  showMetadata = false;
  protected openOptions = false;
  protected openInfo = false;

  comments: CommentDetail[] = [];
  newComment = '';
  replyingTo: CommentDetail | null = null;

  private map?: L.Map;
  private marker?: L.Marker;

  constructor(
    private service: PostService,
    private router: Router,
    private route: ActivatedRoute,
    private authService: AuthService,
    private dialogs: TuiDialogService,
    private notification: TuiNotificationService,
    private location: Location
  ) {
    effect(() => {
      const post = this.post.value();
      if (post?.latitude != null && post?.longitude != null) {
        this.initMap();
      }

      const id = this.postId();
      if (id) {
        // TODO: Add backend connection to fetch all comments
        this.comments = [
        {
          id: 1,
          content: 'Absolutely stunning shot! The lighting is perfect.',
          createdAt: new Date('2025-05-20T10:30:00'),
          username: 'johndoe',
          displayName: 'John Doe',
          avatarUrl: 'https://i.pravatar.cc/150?u=johndoe',
          replies: [
            {
              id: 3,
              content: 'Totally agree, the golden hour really made it.',
              createdAt: new Date('2025-05-20T11:00:00'),
              username: 'janedoe',
              displayName: 'Jane Doe',
              avatarUrl: 'https://i.pravatar.cc/150?u=janedoe',
              replies: []
            }
          ]
        },
        {
          id: 2,
          content: 'Where was this taken? I would love to visit!',
          createdAt: new Date('2025-05-21T08:15:00'),
          username: 'photogeek42',
          displayName: 'Photo Geek',
          avatarUrl: 'https://i.pravatar.cc/150?u=photogeek42',
          replies: []
        }
      ];
      }
    });
  }

  readonly postId = toSignal(
    this.route.paramMap.pipe(
      map((params: ParamMap) => {
        const id = params.get('postId');
        return id ? Number(id) : 0;
      })
    ),
    {initialValue: 0}
  );

  post = rxResource<PostDetailed, { id: number }>({
    params: () => ({id: this.postId()}),
    stream: ({params}) => this.service.getById(params.id)
  });

  private initMap(): void {
    if (this.map) {
      this.map.remove();
      this.map = undefined;
      this.marker = undefined;
    }

    setTimeout(() => {
      if (!this.mapContainer || !this.mapContainer.nativeElement) {
        return;
      }

      const postValue = this.post.value();
      const lat = postValue?.latitude ?? 48.198665;
      const lng = postValue?.longitude ?? 16.368457;
      const accuracy = postValue?.locationAccuracy;

      if (accuracy === LocationAccuracy.HIDDEN) {
        return;
      }

      const hasCoords = postValue?.latitude != null && postValue?.longitude != null;

      L.Icon.Default.imagePath = MAP_CONFIG.defaultImagePath;

      this.map = L.map(this.mapContainer.nativeElement, {
        center: hasCoords ? [Number(lat), Number(lng)] : MAP_CONFIG.initialCenter,
        zoom: accuracy === LocationAccuracy.PRECISE ? MAP_CONFIG.initialZoom : MAP_CONFIG.initialZoom + 3,
      });

      L.tileLayer(MAP_CONFIG.tileLayerUrl, MAP_CONFIG.tileLayerOptions).addTo(this.map);

      if (hasCoords) {
        const coords: L.LatLngExpression = [Number(lat), Number(lng)];

        if (accuracy === LocationAccuracy.PRECISE) {
          this.marker = L.marker(coords)
            .bindPopup(`${lat}, ${lng}`)
            .addTo(this.map);
        } else {
          L.circle(coords, {
            radius: 10000,
            color: '#3b82f6',
            fillColor: '#3b82f6',
            fillOpacity: 0.2,
            weight: 2,
          }).addTo(this.map);
        }
      }

      setTimeout(() => this.map?.invalidateSize(), 50);
    });
  }

  onEditPost(): void {
    const post = this.post.value();
    if (!post) {
      return;
    }
    this.dialogs.open<boolean>(new PolymorpheusComponent(CreateEditComponent), {
      size: 'l',
      appearance: 'post-edit-modal',
      closable: true,
      data: {
        post,
      },
    }).subscribe((updated) => {
      if (updated) {
        this.post.reload();
        this.initMap();
      }
    });
  }

  onDeletePost(): void {
    const data: TuiConfirmData = {
      content: 'This action cannot be undone.',
      yes: 'Delete',
      no: 'Cancel',
    };

    this.dialogs
      .open<boolean>(TUI_CONFIRM, {
        label: 'Delete post?',
        size: 's',
        data,
      })
      .subscribe((confirmed) => {
        if (confirmed) {
          const postId = this.postId();
          this.service.delete(postId).subscribe({
            next: () => {
              this.notification.open('Post deleted successfully.', {
                label: 'Deleted:',
                appearance: 'positive',
                autoClose: 3000
              }).subscribe();
              this.service.postDeleted$.next(this.postId());
              this.closeDialog();
            }
          });
        }
      });
  }

  onSubmitComment(): void {
    const content = this.newComment.trim();
    if (!content) return;

    const payload: CommentCreate = this.replyingTo
      ? { parentCommentId: this.replyingTo.id, content }
      : { parentPostId: this.postId(), content };

    // TODO: Add backend connection to create comment
    console.log(payload);
  }

  onReply(comment: CommentDetail): void {
    this.replyingTo = comment;
  }

  onCancelReply(): void {
    this.replyingTo = null;
  }

  private closeDialog(): void {
    const currentPrimaryUrl = this.location.path().replace(/\(dialog:[^)]*\)/g, '').replace('#/', '');
    this.router.navigate(
      [{outlets: {primary: currentPrimaryUrl, dialog: null}}],
      {replaceUrl: true}
    );
  }

  ngOnDestroy(): void {
    if (this.map) {
      this.map.remove();
    }
  }

  protected readonly LocationAccuracy = LocationAccuracy;
}
