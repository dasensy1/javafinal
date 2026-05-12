'use client';

import { useState } from 'react';
import { Button } from '@/components/ui/button';
import { AiResponseCard } from './AiResponseCard';
import { useAiQuery } from '@/lib/hooks/useAiQuery';
import type { AiQueryResponse } from '@/types/ai';
import { Sparkles, Loader2, X } from 'lucide-react';

interface SummaryButtonProps {
  postId: number;
  postTitle: string;
}

export function SummaryButton({ postId, postTitle }: SummaryButtonProps) {
  const [result, setResult] = useState<AiQueryResponse | null>(null);
  const aiQuery = useAiQuery();

  const handleSummary = async () => {
    if (result) { setResult(null); return; }
    const res = await aiQuery.mutateAsync({
      type: 'SUMMARY',
      postId,
      prompt: `Summarize the blog post titled: "${postTitle}"`,
    });
    setResult(res);
  };

  return (
    <div className="flex flex-col gap-3">
      <Button
        variant={result ? 'outline' : 'default'}
        size="sm"
        className="w-full gap-2"
        onClick={handleSummary}
        disabled={aiQuery.isPending}
      >
        {aiQuery.isPending ? (
          <Loader2 className="h-4 w-4 animate-spin" />
        ) : result ? (
          <X className="h-4 w-4" />
        ) : (
          <Sparkles className="h-4 w-4" />
        )}
        {aiQuery.isPending ? 'Generating...' : result ? 'Hide summary' : 'AI Summary'}
      </Button>

      {result && <AiResponseCard response={result} compact />}
    </div>
  );
}
