'use client';

import { useEffect, useRef, useCallback } from 'react';
import { useInfiniteUserPosts } from '@/lib/hooks/usePosts';
import { PostCard, PostCardSkeleton } from '@/components/posts/PostCard';
import { Brain, Loader2, ArrowLeft } from 'lucide-react';
import Link from 'next/link';

interface Params { id: string }

export default function UserPostsPage({ params }: { params: Params }) {
  const userId = parseInt(params.id);
  const { data, fetchNextPage, hasNextPage, isFetchingNextPage, isLoading } = useInfiniteUserPosts(userId);
  const loaderRef = useRef<HTMLDivElement>(null);

  const handleObserver = useCallback(
    (entries: IntersectionObserverEntry[]) => {
      if (entries[0].isIntersecting && hasNextPage && !isFetchingNextPage) {
        fetchNextPage();
      }
    },
    [fetchNextPage, hasNextPage, isFetchingNextPage]
  );

  useEffect(() => {
    const el = loaderRef.current;
    if (!el) return;
    const observer = new IntersectionObserver(handleObserver, { threshold: 0.1 });
    observer.observe(el);
    return () => observer.disconnect();
  }, [handleObserver]);

  const allPosts = data?.pages.flatMap((p) => p.content) ?? [];
  const authorEmail = allPosts.length > 0 ? allPosts[0].authorEmail : 'User';

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6">
      <Link href="/" className="mb-6 inline-flex items-center gap-1.5 text-sm text-muted-foreground hover:text-foreground transition-colors">
        <ArrowLeft className="h-3.5 w-3.5" /> Back to posts
      </Link>

      <section className="mb-8 border-b border-border/50 pb-8">
        <h1 className="font-serif text-3xl font-bold text-foreground">
          Posts by <span className="text-gradient-indigo font-mono">{authorEmail?.split('@')[0] ?? authorEmail}</span>
        </h1>
      </section>

      {/* Posts grid */}
      {isLoading ? (
        <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
          {[...Array(6)].map((_, i) => <PostCardSkeleton key={i} />)}
        </div>
      ) : allPosts.length === 0 ? (
        <div className="flex flex-col items-center justify-center py-20 text-center">
          <Brain className="mb-4 h-12 w-12 text-muted-foreground/30" />
          <h3 className="font-serif text-xl text-muted-foreground">No articles yet</h3>
          <p className="mt-2 text-sm text-muted-foreground/60">
            This user hasn&apos;t published any articles.
          </p>
        </div>
      ) : (
        <>
          <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
            {allPosts.map((post, i) => (
              <PostCard key={post.id} post={post} index={i} />
            ))}
          </div>

          <div ref={loaderRef} className="mt-8 flex justify-center">
            {isFetchingNextPage && (
              <Loader2 className="h-6 w-6 animate-spin text-muted-foreground" />
            )}
            {!hasNextPage && allPosts.length > 0 && (
              <p className="text-sm text-muted-foreground">All articles loaded</p>
            )}
          </div>
        </>
      )}
    </div>
  );
}
