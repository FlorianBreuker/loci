import { PostPreviewDto } from './post-preview';

export interface UserProfileDto {
  username: string;
  displayName: string;
  avatarUrl: string;
  biography: string;
  postCount: number;
  followerCount: number;
  followingCount: number;
  isBanned: boolean;
  recentPosts: PostPreviewDto[];
  isFollowing?: boolean;
}

export interface UserOverviewDto {
  username: string;
  displayName: string;
  avatarUrl: string;
}
