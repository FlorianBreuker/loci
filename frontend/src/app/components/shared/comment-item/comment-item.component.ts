import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommentThread } from '../../../dtos/comment';
import { UserOverviewComponent } from '../user-overview/user-overview.component';
import { TuiButton, TuiHint, TuiIcon } from '@taiga-ui/core';
import { TuiTooltip } from '@taiga-ui/kit';
import { CommonModule } from '@angular/common';
import { TagRendererComponent } from '../tag-renderer/tag-renderer.component';

@Component({
  selector: 'app-comment-item',
  imports: [CommonModule, UserOverviewComponent, TuiButton, TuiHint, TagRendererComponent],
  templateUrl: './comment-item.component.html',
  styleUrl: './comment-item.component.scss',
})
export class CommentItemComponent {
  @Input() comment!: CommentThread;
  @Input() currentUsername: string | null = null;
  @Output() reply = new EventEmitter<CommentThread>();
  @Output() delete = new EventEmitter<CommentThread>();
}