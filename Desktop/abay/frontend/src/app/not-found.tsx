import Link from 'next/link';
import { Button } from '@/components/ui/button';
import { Brain } from 'lucide-react';

export default function NotFound() {
  return (
    <div className="flex min-h-[60vh] flex-col items-center justify-center text-center px-4">
      <Brain className="mb-6 h-16 w-16 text-muted-foreground/30" />
      <h1 className="font-serif text-6xl font-bold text-muted-foreground/50">404</h1>
      <p className="mt-4 text-xl font-serif">Page not found</p>
      <p className="mt-2 text-muted-foreground">The page you&apos;re looking for doesn&apos;t exist.</p>
      <Link href="/" className="mt-8">
        <Button>Back to home</Button>
      </Link>
    </div>
  );
}
