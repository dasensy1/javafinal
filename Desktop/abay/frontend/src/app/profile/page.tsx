'use client';

import { useAuthStore } from '@/lib/store/authStore';
import { useAuth } from '@/lib/hooks/useAuth';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { RoleBadge } from '@/components/admin/RoleBadge';
import type { UserRole } from '@/types/user';
import { formatDate } from '@/lib/utils/formatDate';
import { User, LogOut, Zap, BookOpen } from 'lucide-react';
import Link from 'next/link';

export default function ProfilePage() {
  const { user, isAuthenticated } = useAuthStore();
  const { signOut } = useAuth();

  if (!isAuthenticated || !user) {
    return (
      <div className="mx-auto max-w-md px-4 py-20 text-center">
        <p className="text-muted-foreground">Please sign in to view your profile.</p>
      </div>
    );
  }

  const usagePercent = user.requestLimit > 0
    ? Math.min((user.requestCount / user.requestLimit) * 100, 100)
    : 0;

  return (
    <div className="mx-auto max-w-2xl px-4 py-10 sm:px-6">
      <h1 className="mb-8 font-serif text-3xl font-bold">Profile</h1>

      <div className="space-y-6">
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <User className="h-5 w-5 text-indigo-400" />
              Account
            </CardTitle>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="flex items-center justify-between">
              <span className="text-muted-foreground">Email</span>
              <span className="font-mono text-sm">{user.email}</span>
            </div>
            <div className="flex items-center justify-between">
              <span className="text-muted-foreground">Role</span>
              <RoleBadge role={user.role as UserRole} />
            </div>
            <div className="flex items-center justify-between">
              <span className="text-muted-foreground">Member since</span>
              <span className="text-sm">{formatDate(user.createdAt)}</span>
            </div>
              {user.oauthProvider && (
                <div className="flex items-center justify-between">
                  <span className="text-muted-foreground">Auth provider</span>
                  <span className="text-sm capitalize">{user.oauthProvider}</span>
                </div>
              )}
              <div className="mt-4 pt-4 border-t border-border/50">
                <Link href={`/users/${user.id}`}>
                  <Button variant="outline" className="w-full gap-2">
                    <BookOpen className="h-4 w-4" />
                    View my post history
                  </Button>
                </Link>
              </div>
            </CardContent>
          </Card>

        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Zap className="h-5 w-5 text-amber-400" />
              AI Usage
            </CardTitle>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="flex items-center justify-between text-sm">
              <span className="text-muted-foreground">Requests used</span>
              <span>{user.requestCount} / {user.requestLimit === -1 ? '∞' : user.requestLimit}</span>
            </div>
            {user.requestLimit > 0 && (
              <div className="h-2 w-full overflow-hidden rounded-full bg-muted">
                <div
                  className="h-full rounded-full bg-indigo-500 transition-all"
                  style={{ width: `${usagePercent}%` }}
                />
              </div>
            )}
          </CardContent>
        </Card>

        <Button variant="destructive" onClick={signOut} className="gap-2">
          <LogOut className="h-4 w-4" />
          Sign out
        </Button>
      </div>
    </div>
  );
}
