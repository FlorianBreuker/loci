import {LocationAccuracy} from "./LocationAccuracy.enum";

export interface PostSummary {
  id: number;
  content: string;
  createdAt: Date;
  imageUrl: string;
  tags: string[];
}

export interface PostDetailed {
  id: number;
  camera?: string;
  aperture?: number;
  shutterSpeed?: number;
  focalLength?: number;
  iso?: number;
  latitude?: number;
  longitude?: number;
  locationAccuracy?: LocationAccuracy;
  content?: string;
  imageCreatedAt?: Date;
  imageUrl: string;
  createdAt: Date;

  username: string;
  displayName: string;
  avatarUrl: string;
}

export interface PostCreate {
  camera?: string;
  aperture?: string;
  shutterSpeed?: string;
  focalLength?: string;
  iso?: string;
  latitude?: string;
  longitude?: string;
  accuracy?: LocationAccuracy;
  content?: string;
  imageCreatedAt?: Date;
  image: File;
}

export interface PostEdit {
  camera?: string;
  aperture?: string;
  shutterSpeed?: string;
  focalLength?: string;
  iso?: string;
  latitude?: string;
  longitude?: string;
  locationAccuracy?: LocationAccuracy;
  content?: string;
  imageCreatedAt?: Date;
}

export interface LikeStatus {
  likeCount: number;
  likedByCurrentUser: boolean;
}