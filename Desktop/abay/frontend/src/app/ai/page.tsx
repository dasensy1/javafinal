'use client';

import { AiQueryBox } from '@/components/ai/AiQueryBox';
import { useAuthStore } from '@/lib/store/authStore';
import { Brain } from 'lucide-react';
import Link from 'next/link';
import { Button } from '@/components/ui/button';

export default function AiPage() {
  const { isAuthenticated } = useAuthStore();

  if (!isAuthenticated) {
    return (
      <div className="mx-auto max-w-2xl px-4 py-20 text-center">
        <Brain className="mx-auto mb-4 h-12 w-12 text-indigo-400" />
        <h1 className="font-serif text-3xl font-bold">AI Playground</h1>
        <p className="mt-3 text-muted-foreground">Sign in to use AI features.</p>
        <Link href="/login" className="mt-6 inline-block">
          <Button>Sign in</Button>
        </Link>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-3xl px-4 py-10 sm:px-6">
      <div className="mb-8">
        <div className="mb-2 flex items-center gap-2">
          <Brain className="h-6 w-6 text-indigo-400" />
          <h1 className="font-serif text-3xl font-bold">AI Playground</h1>
        </div>
        <p className="text-muted-foreground">
          Query the AI with custom prompts, summaries, or tag generation.{' '}
          <Link href="/ai/history" className="text-indigo-400 hover:underline">View history →</Link>
        </p>
      </div>

      <AiQueryBox />
    </div>
  );
}
