import { Brain } from 'lucide-react';
import Link from 'next/link';

export default function AuthLayout({ children }: { children: React.ReactNode }) {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center px-4 py-12">
      <Link href="/" className="mb-8 flex items-center gap-2">
        <Brain className="h-7 w-7 text-indigo-400" />
        <span className="font-serif text-2xl font-semibold">AI Blog</span>
      </Link>
      {children}
    </div>
  );
}
