export interface PageResponse<T> {
  items: T[];
  total: number;
  page: number;
  size: number;
  total_pages: number;
}

export interface ListResponse<T> {
  items: T[]
}
