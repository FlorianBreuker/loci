import {Component, Input, Output, EventEmitter, inject} from '@angular/core';
import { CommentThread } from '../../../dtos/comment';
import { UserOverviewComponent } from '../user-overview/user-overview.component';
import { TuiButton, TuiHint} from '@taiga-ui/core';
import { CommonModule } from '@angular/common';
import { TagRendererComponent } from '../tag-renderer/tag-renderer.component';
import {AuthService} from '../../../services/auth.service';

@Component({
  selector: 'app-comment-item',
  imports: [CommonModule, UserOverviewComponent, TuiButton, TuiHint, TagRendererComponent],
  templateUrl: './comment-item.component.html',
  styleUrl: './comment-item.component.scss',
})
export class CommentItemComponent {
  private readonly authService = inject(AuthService);

  @Input() comment!: CommentThread;
  @Input() currentUsername: string | null = null;
  @Output() reply = new EventEmitter<CommentThread>();
  @Output() delete = new EventEmitter<CommentThread>();

  protected canManageComment(): boolean {
    return (this.currentUsername === this.comment.authorUsername || this.authService.getUserRole() === 'ADMIN');
  }
}
