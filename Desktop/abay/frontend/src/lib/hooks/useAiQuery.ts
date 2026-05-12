'use client';

import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { aiApi } from '@/lib/api/ai';
import type { AiQueryRequest } from '@/types/ai';
import { toast } from 'sonner';

export function useAiQuery() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: AiQueryRequest) => aiApi.query(data),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['ai-history'] });
    },
    onError: (error: unknown) => {
      const err = error as { response?: { status?: number } };
      if (err?.response?.status === 429) {
        toast.error('Rate limit exceeded');
      } else {
        toast.error('AI query failed');
      }
    },
  });
}

export function useAiHistory(page = 0) {
  return useQuery({
    queryKey: ['ai-history', page],
    queryFn: () => aiApi.history(page, 10),
  });
}
