'use client';

import Link from 'next/link';
import { motion } from 'framer-motion';
import type { Post } from '@/types/post';
import { Card, CardContent, CardHeader } from '@/components/ui/card';
import { TagBadge } from './TagBadge';
import { Badge } from '@/components/ui/badge';
import { formatDate, timeAgo } from '@/lib/utils/formatDate';
import { truncate } from '@/lib/utils/truncate';
import { Calendar, User } from 'lucide-react';

interface PostCardProps {
  post: Post;
  index?: number;
}

export function PostCard({ post, index = 0 }: PostCardProps) {
  return (
    <motion.div
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3, delay: index * 0.05 }}
    >
      <Link href={`/posts/${post.id}`}>
        <Card className="group h-full cursor-pointer transition-all duration-200 hover:border-indigo-600/40 hover:shadow-lg hover:shadow-indigo-600/5">
          <CardHeader className="pb-2">
            <div className="flex items-center justify-between gap-2">
              {post.category && (
                <Badge variant="default" className="text-xs">{post.category}</Badge>
              )}
              <span className="ml-auto text-xs text-muted-foreground">{timeAgo(post.createdAt)}</span>
            </div>
            <h2 className="font-serif text-lg font-semibold leading-snug text-foreground group-hover:text-indigo-300 transition-colors">
              {post.title}
            </h2>
          </CardHeader>
          <CardContent className="flex flex-col gap-3">
            <p className="text-sm text-muted-foreground leading-relaxed">
              {truncate(post.body, 160)}
            </p>

            {post.tags.length > 0 && (
              <div className="flex flex-wrap gap-1">
                {post.tags.slice(0, 4).map((tag) => (
                  <TagBadge key={tag} tag={tag} />
                ))}
                {post.tags.length > 4 && (
                  <span className="text-xs text-muted-foreground">+{post.tags.length - 4}</span>
                )}
              </div>
            )}

            <div className="flex items-center gap-3 text-xs text-muted-foreground">
              <span className="flex items-center gap-1">
                <User className="h-3 w-3" />
                {post.authorEmail?.split('@')[0] ?? post.authorEmail}
              </span>
              <span className="flex items-center gap-1">
                <Calendar className="h-3 w-3" />
                {formatDate(post.createdAt)}
              </span>
            </div>
          </CardContent>
        </Card>
      </Link>
    </motion.div>
  );
}

export function PostCardSkeleton() {
  return (
    <Card className="h-full">
      <CardHeader className="pb-2">
        <div className="h-4 w-20 animate-pulse rounded bg-muted/50" />
        <div className="h-6 w-3/4 animate-pulse rounded bg-muted/50" />
      </CardHeader>
      <CardContent className="flex flex-col gap-3">
        <div className="space-y-2">
          <div className="h-3 w-full animate-pulse rounded bg-muted/50" />
          <div className="h-3 w-5/6 animate-pulse rounded bg-muted/50" />
          <div className="h-3 w-4/6 animate-pulse rounded bg-muted/50" />
        </div>
        <div className="flex gap-2">
          <div className="h-5 w-14 animate-pulse rounded-full bg-muted/50" />
          <div className="h-5 w-16 animate-pulse rounded-full bg-muted/50" />
        </div>
      </CardContent>
    </Card>
  );
}
