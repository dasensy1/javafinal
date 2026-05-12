export type AiQueryType = 'SUMMARY' | 'TAGS' | 'CUSTOM';

export interface AiQueryRequest {
  prompt?: string;
  postId?: number;
  type: AiQueryType;
}

export interface AiQueryResponse {
  id: number;
  prompt: string;
  response: string;
  modelUsed: string;
  tokensUsed: number;
  cached: boolean;
  durationMs: number;
  requestedAt: string;
}

export interface AiHistoryPage {
  content: AiQueryResponse[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  last: boolean;
  first: boolean;
}
