export interface PageResponse<T> {
  content: T[];
  number: number;
  size: number;
  last: boolean;
}
