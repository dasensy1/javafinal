'use client';

import { useState, useEffect, useRef, useCallback } from 'react';
import { useInfinitePosts } from '@/lib/hooks/usePosts';
import { PostCard, PostCardSkeleton } from '@/components/posts/PostCard';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Badge } from '@/components/ui/badge';
import { useAuthStore } from '@/lib/store/authStore';
import { Brain, PenLine, Search, Loader2 } from 'lucide-react';
import Link from 'next/link';
import { motion } from 'framer-motion';

const CATEGORIES = ['All', 'Technology', 'Science', 'AI', 'Programming', 'Research'];

export default function HomePage() {
  const [search, setSearch] = useState('');
  const [category, setCategory] = useState('All');
  const { isAuthenticated } = useAuthStore();
  const { isEditor } = { isEditor: useAuthStore((s) => s.user?.role === 'EDITOR' || s.user?.role === 'ADMIN') };

  const { data, fetchNextPage, hasNextPage, isFetchingNextPage, isLoading } = useInfinitePosts(9);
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
  const filtered = allPosts.filter((p) => {
    const matchSearch = !search || p.title.toLowerCase().includes(search.toLowerCase());
    const matchCategory = category === 'All' || p.category === category;
    return matchSearch && matchCategory;
  });

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6">
      {/* Hero */}
      <section className="mb-12 text-center">
        <motion.div initial={{ opacity: 0, y: -20 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: 0.5 }}>
          <div className="mb-4 inline-flex items-center gap-2 rounded-full bg-indigo-600/10 px-4 py-1.5 text-sm text-indigo-300">
            <Brain className="h-3.5 w-3.5" />
            AI-Powered Blog Platform
          </div>
          <h1 className="font-serif text-4xl font-bold text-foreground sm:text-5xl">
            Explore Ideas,{' '}
            <span className="text-gradient-indigo">Powered by AI</span>
          </h1>
          <p className="mt-4 text-lg text-muted-foreground">
            Discover articles enhanced with AI summaries, tags, and insights.
          </p>
          {isAuthenticated && isEditor && (
            <Link href="/posts/new" className="mt-6 inline-block">
              <Button className="gap-2">
                <PenLine className="h-4 w-4" /> Write an article
              </Button>
            </Link>
          )}
        </motion.div>
      </section>

      {/* Filters */}
      <div className="mb-8 flex flex-col gap-4 sm:flex-row sm:items-center">
        <div className="relative flex-1">
          <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            placeholder="Search articles..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="pl-9"
          />
        </div>
        <div className="flex flex-wrap gap-2">
          {CATEGORIES.map((cat) => (
            <Badge
              key={cat}
              variant={category === cat ? 'default' : 'outline'}
              className="cursor-pointer"
              onClick={() => setCategory(cat)}
            >
              {cat}
            </Badge>
          ))}
        </div>
      </div>

      {/* Posts grid */}
      {isLoading ? (
        <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
          {[...Array(6)].map((_, i) => <PostCardSkeleton key={i} />)}
        </div>
      ) : filtered.length === 0 ? (
        <div className="flex flex-col items-center justify-center py-20 text-center">
          <Brain className="mb-4 h-12 w-12 text-muted-foreground/30" />
          <h3 className="font-serif text-xl text-muted-foreground">No articles yet</h3>
          <p className="mt-2 text-sm text-muted-foreground/60">
            {isAuthenticated ? 'Be the first to write one!' : 'Sign in to create articles.'}
          </p>
        </div>
      ) : (
        <>
          <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
            {filtered.map((post, i) => (
              <PostCard key={post.id} post={post} index={i} />
            ))}
          </div>

          <div ref={loaderRef} className="mt-8 flex justify-center">
            {isFetchingNextPage && (
              <Loader2 className="h-6 w-6 animate-spin text-muted-foreground" />
            )}
            {!hasNextPage && filtered.length > 0 && (
              <p className="text-sm text-muted-foreground">All articles loaded</p>
            )}
          </div>
        </>
      )}
    </div>
  );
}
