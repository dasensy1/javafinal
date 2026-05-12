import { Brain } from 'lucide-react';
import Link from 'next/link';

export function Footer() {
  return (
    <footer className="border-t border-border/50 bg-background/60 py-8">
      <div className="mx-auto max-w-7xl px-4 sm:px-6">
        <div className="flex flex-col items-center justify-between gap-4 sm:flex-row">
          <div className="flex items-center gap-2 text-muted-foreground">
            <Brain className="h-4 w-4 text-indigo-400" />
            <span className="font-serif text-sm">AI Blog</span>
          </div>
          <div className="flex gap-6 text-sm text-muted-foreground">
            <Link href="/" className="hover:text-foreground transition-colors">Posts</Link>
            <Link href="/ai" className="hover:text-foreground transition-colors">AI</Link>
            <Link href="/profile" className="hover:text-foreground transition-colors">Profile</Link>
          </div>
          <p className="text-xs text-muted-foreground">© 2025 AI Blog. University project.</p>
        </div>
      </div>
    </footer>
  );
}
