'use client';

import type { AiQueryResponse } from '@/types/ai';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Brain, Clock, Zap, Database } from 'lucide-react';
import { timeAgo } from '@/lib/utils/formatDate';

interface AiResponseCardProps {
  response: AiQueryResponse;
  compact?: boolean;
}

export function AiResponseCard({ response, compact = false }: AiResponseCardProps) {
  return (
    <Card className="border-indigo-600/20 bg-indigo-950/20">
      <CardHeader className="pb-2">
        <div className="flex items-center justify-between flex-wrap gap-2">
          <CardTitle className="text-base flex items-center gap-2">
            <Brain className="h-4 w-4 text-indigo-400" />
            AI Response
          </CardTitle>
          <div className="flex items-center gap-1.5">
            {response.cached && (
              <Badge variant="cached" className="text-xs">
                <Database className="mr-1 h-2.5 w-2.5" />
                Cached
              </Badge>
            )}
            <Badge variant="outline" className="font-mono text-xs">{response.modelUsed}</Badge>
          </div>
        </div>
      </CardHeader>
      <CardContent className="space-y-3">
        <div className="rounded-md bg-background/40 p-3 text-sm leading-relaxed whitespace-pre-wrap">
          {response.response}
        </div>

        {!compact && (
          <div className="flex flex-wrap gap-3 text-xs text-muted-foreground">
            <span className="flex items-center gap-1">
              <Zap className="h-3 w-3" />
              {response.tokensUsed} tokens
            </span>
            <span className="flex items-center gap-1">
              <Clock className="h-3 w-3" />
              {response.durationMs}ms
            </span>
            <span className="ml-auto">{timeAgo(response.requestedAt)}</span>
          </div>
        )}
      </CardContent>
    </Card>
  );
}
