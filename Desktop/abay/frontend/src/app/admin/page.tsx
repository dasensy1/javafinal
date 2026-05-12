'use client';

import { useQuery } from '@tanstack/react-query';
import { adminApi } from '@/lib/api/admin';
import { postsApi } from '@/lib/api/posts';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Skeleton } from '@/components/ui/skeleton';
import { Users, FileText, Brain, Activity } from 'lucide-react';

function MetricCard({ title, value, icon: Icon, loading }: { title: string; value?: string | number; icon: React.ElementType; loading?: boolean }) {
  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between pb-2">
        <CardTitle className="text-sm font-medium text-muted-foreground">{title}</CardTitle>
        <Icon className="h-4 w-4 text-muted-foreground" />
      </CardHeader>
      <CardContent>
        {loading ? (
          <Skeleton className="h-8 w-20" />
        ) : (
          <p className="text-3xl font-bold font-mono">{value ?? '—'}</p>
        )}
      </CardContent>
    </Card>
  );
}

export default function AdminDashboard() {
  const { data: users, isLoading: loadingUsers } = useQuery({
    queryKey: ['admin-users', 0],
    queryFn: () => adminApi.listUsers(0, 1),
  });

  const { data: posts, isLoading: loadingPosts } = useQuery({
    queryKey: ['posts', 0, 1],
    queryFn: () => postsApi.list(0, 1),
  });

  return (
    <div className="space-y-8">
      <div>
        <h2 className="mb-4 font-serif text-xl font-semibold">Overview</h2>
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          <MetricCard
            title="Total Users"
            value={users?.totalElements}
            icon={Users}
            loading={loadingUsers}
          />
          <MetricCard
            title="Total Posts"
            value={posts?.totalElements}
            icon={FileText}
            loading={loadingPosts}
          />
          <MetricCard title="AI Queries Today" value="—" icon={Brain} />
          <MetricCard title="System Status" value="Online" icon={Activity} />
        </div>
      </div>

      <div className="rounded-lg border border-border/50 bg-card/40 p-6">
        <h2 className="mb-4 font-serif text-lg font-semibold">Quick links</h2>
        <div className="grid grid-cols-2 gap-3 sm:grid-cols-3">
          {[
            { label: 'Manage Users', href: '/admin/users', icon: Users },
            { label: 'LLM Config', href: '/admin/config', icon: Brain },
          ].map(({ label, href, icon: Icon }) => (
            <a
              key={href}
              href={href}
              className="flex items-center gap-2 rounded-md border border-border/50 p-3 text-sm hover:bg-accent hover:border-indigo-600/40 transition-colors"
            >
              <Icon className="h-4 w-4 text-indigo-400" />
              {label}
            </a>
          ))}
        </div>
      </div>
    </div>
  );
}
