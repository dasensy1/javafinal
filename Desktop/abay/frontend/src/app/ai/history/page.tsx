'use client';

import { HistoryList } from '@/components/ai/HistoryList';
import { useAuthStore } from '@/lib/store/authStore';
import { History } from 'lucide-react';
import Link from 'next/link';
import { Button } from '@/components/ui/button';
import { ArrowLeft } from 'lucide-react';

export default function AiHistoryPage() {
  const { isAuthenticated } = useAuthStore();

  if (!isAuthenticated) {
    return (
      <div className="mx-auto max-w-2xl px-4 py-20 text-center">
        <p className="text-muted-foreground">Sign in to view your AI history.</p>
        <Link href="/login" className="mt-4 inline-block">
          <Button>Sign in</Button>
        </Link>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-3xl px-4 py-10 sm:px-6">
      <div className="mb-8">
        <Link href="/ai" className="mb-4 inline-flex items-center gap-1.5 text-sm text-muted-foreground hover:text-foreground">
          <ArrowLeft className="h-3.5 w-3.5" /> Back to playground
        </Link>
        <div className="flex items-center gap-2">
          <History className="h-6 w-6 text-indigo-400" />
          <h1 className="font-serif text-3xl font-bold">AI Query History</h1>
        </div>
      </div>

      <HistoryList />
    </div>
  );
}
