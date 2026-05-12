'use client';

import { usePost } from '@/lib/hooks/usePosts';
import { PostEditor } from '@/components/posts/PostEditor';
import { Skeleton } from '@/components/ui/skeleton';

export default function EditPostPage({ params }: { params: { id: string } }) {
  const { data: post, isLoading } = usePost(parseInt(params.id));

  if (isLoading) {
    return (
      <div className="mx-auto max-w-3xl px-4 py-10 sm:px-6 space-y-6">
        <Skeleton className="h-10 w-full" />
        <Skeleton className="h-40 w-full" />
        <Skeleton className="h-80 w-full" />
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-3xl px-4 py-10 sm:px-6">
      <h1 className="mb-8 font-serif text-3xl font-bold">Edit Post</h1>
      {post && <PostEditor post={post} />}
    </div>
  );
}
