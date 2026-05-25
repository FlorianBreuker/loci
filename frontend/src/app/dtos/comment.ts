export interface CommentCreate {
  content: string;
  postId: number;
  parentId?: number;
}

export interface CommentDetail {
  id: number;
  content: string;
  createdAt: string;
  authorUsername: string;
  authorDisplayName: string;
  authorAvatarUrl: string;
  postId: number;
  parentId: number | null;
}

export interface CommentThread {
  id: number;
  content: string;
  createdAt: string;
  authorUsername: string;
  authorDisplayName: string;
  authorAvatarUrl: string;
  postId: number;
  replies: CommentThread[];
}