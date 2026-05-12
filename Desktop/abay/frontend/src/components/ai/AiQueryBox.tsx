'use client';

import { useState } from 'react';
import { Button } from '@/components/ui/button';
import { Textarea } from '@/components/ui/textarea';
import { Label } from '@/components/ui/label';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { AiResponseCard } from './AiResponseCard';
import { useAiQuery } from '@/lib/hooks/useAiQuery';
import { useAuthStore } from '@/lib/store/authStore';
import type { AiQueryResponse, AiQueryType } from '@/types/ai';
import { Loader2, Send, Zap } from 'lucide-react';

export function AiQueryBox() {
  const [prompt, setPrompt] = useState('');
  const [type, setType] = useState<AiQueryType>('CUSTOM');
  const [result, setResult] = useState<AiQueryResponse | null>(null);
  const { user } = useAuthStore();
  const aiQuery = useAiQuery();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!prompt.trim()) return;
    const res = await aiQuery.mutateAsync({ prompt, type });
    setResult(res);
  };

  const remaining = user ? user.requestLimit - user.requestCount : null;

  return (
    <div className="space-y-6">
      <form onSubmit={handleSubmit} className="space-y-4">
        <div className="flex gap-4">
          <div className="flex-1 space-y-2">
            <Label htmlFor="query-type">Query type</Label>
            <Select value={type} onValueChange={(v) => setType(v as AiQueryType)}>
              <SelectTrigger id="query-type">
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="CUSTOM">Custom prompt</SelectItem>
                <SelectItem value="SUMMARY">Summarize text</SelectItem>
                <SelectItem value="TAGS">Generate tags</SelectItem>
              </SelectContent>
            </Select>
          </div>

          {remaining !== null && (
            <div className="shrink-0 text-right">
              <p className="text-xs text-muted-foreground mb-1">Requests remaining</p>
              <div className="flex items-center gap-1">
                <Zap className="h-3.5 w-3.5 text-amber-400" />
                <span className={`font-mono text-sm font-semibold ${remaining <= 5 ? 'text-red-400' : 'text-foreground'}`}>
                  {remaining === -1 ? '∞' : remaining}
                </span>
                {remaining !== -1 && (
                  <span className="text-xs text-muted-foreground">/ {user?.requestLimit}</span>
                )}
              </div>
            </div>
          )}
        </div>

        <div className="space-y-2">
          <Label htmlFor="prompt">Prompt</Label>
          <Textarea
            id="prompt"
            placeholder={
              type === 'SUMMARY' ? 'Paste text to summarize...' :
              type === 'TAGS' ? 'Paste text to generate tags for...' :
              'Ask anything...'
            }
            className="min-h-[160px]"
            value={prompt}
            onChange={(e) => setPrompt(e.target.value)}
          />
        </div>

        <Button type="submit" disabled={aiQuery.isPending || !prompt.trim()} className="gap-2">
          {aiQuery.isPending ? <Loader2 className="h-4 w-4 animate-spin" /> : <Send className="h-4 w-4" />}
          {aiQuery.isPending ? 'Processing...' : 'Send query'}
        </Button>
      </form>

      {result && <AiResponseCard response={result} />}
    </div>
  );
}
