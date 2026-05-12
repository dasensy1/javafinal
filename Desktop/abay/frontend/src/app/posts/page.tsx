'use client';

import { useState } from 'react';
import { usePosts } from '@/lib/hooks/usePosts';
import { PostCard, PostCardSkeleton } from '@/components/posts/PostCard';
import { Button } from '@/components/ui/button';
import { ChevronLeft, ChevronRight } from 'lucide-react';

export default function PostsPage() {
  const [page, setPage] = useState(0);
  const { data, isLoading } = usePosts(page, 12);

  return (
    <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6">
      <h1 className="mb-8 font-serif text-3xl font-bold">All Articles</h1>

      {isLoading ? (
        <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
          {[...Array(9)].map((_, i) => <PostCardSkeleton key={i} />)}
        </div>
      ) : (
        <>
          <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
            {data?.content.map((post, i) => (
              <PostCard key={post.id} post={post} index={i} />
            ))}
          </div>

          {data && data.totalPages > 1 && (
            <div className="mt-8 flex items-center justify-center gap-4">
              <Button variant="outline" size="sm" onClick={() => setPage((p) => p - 1)} disabled={data.first}>
                <ChevronLeft className="h-4 w-4 mr-1" /> Previous
              </Button>
              <span className="text-sm text-muted-foreground">
                Page {page + 1} of {data.totalPages}
              </span>
              <Button variant="outline" size="sm" onClick={() => setPage((p) => p + 1)} disabled={data.last}>
                Next <ChevronRight className="h-4 w-4 ml-1" />
              </Button>
            </div>
          )}
        </>
      )}
    </div>
  );
}
