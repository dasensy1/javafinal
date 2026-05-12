export type PostStatus = 'DRAFT' | 'PUBLISHED' | 'ARCHIVED';

export interface Post {
  id: number;
  title: string;
  body: string;
  tags: string[];
  category: string | null;
  status: PostStatus;
  authorId: number;
  authorEmail: string;
  createdAt: string;
  updatedAt: string;
}

export interface CreatePostRequest {
  title: string;
  body: string;
  tags: string[];
  category: string;
  status?: PostStatus;
  autoTags: boolean;
}

export interface UpdatePostRequest {
  title?: string;
  body?: string;
  tags?: string[];
  category?: string;
  status?: PostStatus;
}

export interface PostsPage {
  content: Post[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  last: boolean;
  first: boolean;
}
