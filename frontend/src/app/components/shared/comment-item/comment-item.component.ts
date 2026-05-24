import { Component, Input, Output, EventEmitter  } from '@angular/core';
import { CommentDetail } from '../../../dtos/comment';
import { UserOverviewComponent } from '../user-overview/user-overview.component';
import { TuiIcon } from '@taiga-ui/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-comment-item',
  imports: [CommonModule, UserOverviewComponent],
  templateUrl: './comment-item.component.html',
  styleUrl: './comment-item.component.scss',
})
export class CommentItemComponent {
  @Input() comment!: CommentDetail;
  @Output() reply = new EventEmitter<CommentDetail>();
}
