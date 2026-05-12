'use client';

import { useAiHistory } from '@/lib/hooks/useAiQuery';
import { AiResponseCard } from './AiResponseCard';
import { Skeleton } from '@/components/ui/skeleton';
import { Button } from '@/components/ui/button';
import { useState } from 'react';
import { ChevronLeft, ChevronRight, History } from 'lucide-react';

export function HistoryList() {
  const [page, setPage] = useState(0);
  const { data, isLoading } = useAiHistory(page);

  if (isLoading) {
    return (
      <div className="space-y-4">
        {[...Array(3)].map((_, i) => (
          <Skeleton key={i} className="h-40 w-full" />
        ))}
      </div>
    );
  }

  if (!data || data.totalElements === 0) {
    return (
      <div className="flex flex-col items-center justify-center py-16 text-center">
        <History className="mb-3 h-10 w-10 text-muted-foreground/40" />
        <p className="text-muted-foreground">No AI queries yet.</p>
        <p className="text-sm text-muted-foreground/60">Try the AI playground to get started.</p>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="space-y-4">
        {data.content.map((item) => (
          <div key={item.id}>
            <p className="mb-2 text-xs text-muted-foreground font-mono">
              Prompt: {item.prompt.slice(0, 80)}{item.prompt.length > 80 ? '...' : ''}
            </p>
            <AiResponseCard response={item} />
          </div>
        ))}
      </div>

      {data.totalPages > 1 && (
        <div className="flex items-center justify-between">
          <Button
            variant="outline"
            size="sm"
            onClick={() => setPage((p) => p - 1)}
            disabled={data.first}
          >
            <ChevronLeft className="h-4 w-4 mr-1" /> Previous
          </Button>
          <span className="text-sm text-muted-foreground">
            {page + 1} / {data.totalPages}
          </span>
          <Button
            variant="outline"
            size="sm"
            onClick={() => setPage((p) => p + 1)}
            disabled={data.last}
          >
            Next <ChevronRight className="h-4 w-4 ml-1" />
          </Button>
        </div>
      )}
    </div>
  );
}
