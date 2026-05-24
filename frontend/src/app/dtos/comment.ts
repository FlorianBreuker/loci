export interface CommentCreate {
  parentPostId?: number;
  parentCommentId?: number;
  content: string;
}

export interface CommentDetail {
  id: number;
  content: string;
  createdAt: Date;

  username: string;
  displayName: string;
  avatarUrl: string;

  replies: CommentDetail[];
}