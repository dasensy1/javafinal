import { PostEditor } from '@/components/posts/PostEditor';
import type { Metadata } from 'next';

export const metadata: Metadata = { title: 'New Post' };

export default function NewPostPage() {
  return (
    <div className="mx-auto max-w-3xl px-4 py-10 sm:px-6">
      <h1 className="mb-8 font-serif text-3xl font-bold">Write a new article</h1>
      <PostEditor />
    </div>
  );
}
