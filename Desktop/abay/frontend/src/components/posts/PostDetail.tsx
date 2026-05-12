'use client';

import { useState } from 'react';
import { useRouter } from 'next/navigation';
import type { Post } from '@/types/post';
import { TagBadge } from './TagBadge';
import { Badge } from '@/components/ui/badge';
import { SummaryButton } from '@/components/ai/SummaryButton';
import { formatDateTime } from '@/lib/utils/formatDate';
import { useAuthStore } from '@/lib/store/authStore';
import { useDeletePost } from '@/lib/hooks/usePosts';
import { Calendar, User, Edit, Trash2 } from 'lucide-react';
import { Button } from '@/components/ui/button';
import Link from 'next/link';

interface PostDetailProps {
  post: Post;
}

export function PostDetail({ post }: PostDetailProps) {
  const { user, isAuthenticated } = useAuthStore();
  const canEdit = isAuthenticated && (user?.id === post.authorId || user?.role === 'ADMIN');
  const [confirmDelete, setConfirmDelete] = useState(false);
  const deletePost = useDeletePost();
  const router = useRouter();

  const handleDelete = async () => {
    if (!confirmDelete) { setConfirmDelete(true); return; }
    await deletePost.mutateAsync(post.id);
    router.push('/posts');
  };

  return (
    <article className="mx-auto max-w-4xl">
      <div className="flex flex-col gap-6 lg:flex-row lg:gap-10">
        {/* Main content */}
        <div className="flex-1 min-w-0">
          <header className="mb-8">
            {post.category && (
              <Badge variant="default" className="mb-3">{post.category}</Badge>
            )}
            <h1 className="font-serif text-3xl font-bold leading-tight text-foreground sm:text-4xl">
              {post.title}
            </h1>
            <div className="mt-4 flex flex-wrap items-center gap-4 text-sm text-muted-foreground">
              <Link href={`/users/${post.authorId}`} className="flex items-center gap-1.5 hover:text-indigo-400 hover:underline transition-colors">
                <User className="h-3.5 w-3.5" />
                {post.authorEmail?.split('@')[0] ?? post.authorEmail}
              </Link>
              <span className="flex items-center gap-1.5">
                <Calendar className="h-3.5 w-3.5" />
                {formatDateTime(post.createdAt)}
              </span>
              {post.status === 'DRAFT' && (
                <Badge variant="secondary">Draft</Badge>
              )}
            </div>
          </header>

          <div className="prose prose-invert prose-indigo max-w-none">
            <div className="whitespace-pre-wrap leading-relaxed text-foreground/90">
              {post.body}
            </div>
          </div>

          {post.tags.length > 0 && (
            <div className="mt-8 flex flex-wrap gap-2 border-t border-border/50 pt-6">
              {post.tags.map((tag) => (
                <TagBadge key={tag} tag={tag} />
              ))}
            </div>
          )}
        </div>

        {/* Floating side panel */}
        <aside className="lg:w-64 lg:shrink-0">
          <div className="sticky top-24 flex flex-col gap-4">
            {isAuthenticated && (
              <SummaryButton postId={post.id} postTitle={post.title} />
            )}
            {canEdit && (
              <>
                <Link href={`/posts/${post.id}/edit`}>
                  <Button variant="outline" size="sm" className="w-full gap-2">
                    <Edit className="h-4 w-4" />
                    Edit post
                  </Button>
                </Link>
                <Button
                  variant="outline"
                  size="sm"
                  className={`w-full gap-2 ${confirmDelete ? 'border-red-500 text-red-500 hover:bg-red-500/10' : 'text-muted-foreground hover:text-red-400 hover:border-red-500/50'}`}
                  onClick={handleDelete}
                  disabled={deletePost.isPending}
                >
                  <Trash2 className="h-4 w-4" />
                  {confirmDelete ? 'Click again to confirm' : 'Delete post'}
                </Button>
              </>
            )}
            <div className="rounded-lg border border-border/50 bg-card/40 p-4 text-sm">
              <p className="font-medium text-foreground mb-2">About this post</p>
              <dl className="space-y-1 text-muted-foreground">
                <div className="flex justify-between">
                  <dt>Author</dt>
                  <dd className="font-mono text-xs">
                    <Link href={`/users/${post.authorId}`} className="hover:text-indigo-400 hover:underline">
                      {post.authorEmail?.split('@')[0] ?? post.authorEmail}
                    </Link>
                  </dd>
                </div>
                <div className="flex justify-between">
                  <dt>Published</dt>
                  <dd className="text-xs">{formatDateTime(post.createdAt)}</dd>
                </div>
                {post.updatedAt && post.updatedAt !== post.createdAt && (
                  <div className="flex justify-between">
                    <dt>Updated</dt>
                    <dd className="text-xs">{formatDateTime(post.updatedAt)}</dd>
                  </div>
                )}
              </dl>
            </div>
          </div>
        </aside>
      </div>
    </article>
  );
}
