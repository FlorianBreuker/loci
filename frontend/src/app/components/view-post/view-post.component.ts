import { Component, OnDestroy } from '@angular/core';
import { ActivatedRoute, ParamMap, Router } from '@angular/router';
import { PostService } from '../../services/post.service';
import { rxResource, toSignal } from '@angular/core/rxjs-interop';
import { PostDetailed } from '../../dtos/post';
import { LoadingFullComponent } from '../loading-full/loading-full.component';
import { map } from 'rxjs';

@Component({
  selector: 'app-view-post',
  imports: [LoadingFullComponent],
  templateUrl: './view-post.component.html',
  styleUrl: './view-post.component.scss',
})
export class ViewPostComponent implements OnDestroy {
  constructor(
    private service: PostService,
    private router: Router,
    private route: ActivatedRoute,
  ) {}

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

  ngOnDestroy(): void {
    this.router.navigate([{ outlets: { dialog: null } }], { queryParamsHandling: 'preserve' });
  }
}
