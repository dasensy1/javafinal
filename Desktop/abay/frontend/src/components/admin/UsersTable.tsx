'use client';

import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { adminApi } from '@/lib/api/admin';
import { RoleBadge } from './RoleBadge';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import type { UserRole } from '@/types/user';
import { formatDate } from '@/lib/utils/formatDate';
import { ChevronLeft, ChevronRight, Users, BookOpen } from 'lucide-react';
import { toast } from 'sonner';
import Link from 'next/link';

export function UsersTable() {
  const [page, setPage] = useState(0);
  const qc = useQueryClient();

  const { data, isLoading } = useQuery({
    queryKey: ['admin-users', page],
    queryFn: () => adminApi.listUsers(page, 10),
  });

  const updateRole = useMutation({
    mutationFn: ({ id, role }: { id: number; role: UserRole }) =>
      adminApi.updateRole(id, { role }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin-users'] });
      toast.success('Role updated');
    },
    onError: () => toast.error('Failed to update role'),
  });

  if (isLoading) {
    return (
      <div className="space-y-2">
        {[...Array(5)].map((_, i) => <Skeleton key={i} className="h-12 w-full" />)}
      </div>
    );
  }

  if (!data || data.totalElements === 0) {
    return (
      <div className="flex flex-col items-center py-16">
        <Users className="mb-3 h-10 w-10 text-muted-foreground/40" />
        <p className="text-muted-foreground">No users found.</p>
      </div>
    );
  }

  return (
    <div className="space-y-4">
      <div className="overflow-x-auto rounded-lg border border-border/50">
        <table className="w-full text-sm">
          <thead className="bg-muted/30">
            <tr>
              <th className="px-4 py-3 text-left font-medium text-muted-foreground">ID</th>
              <th className="px-4 py-3 text-left font-medium text-muted-foreground">Email</th>
              <th className="px-4 py-3 text-left font-medium text-muted-foreground">Role</th>
              <th className="px-4 py-3 text-left font-medium text-muted-foreground">Requests</th>
              <th className="px-4 py-3 text-left font-medium text-muted-foreground">Joined</th>
              <th className="px-4 py-3 text-left font-medium text-muted-foreground">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-border/30">
            {data.content.map((user) => (
              <tr key={user.id} className="hover:bg-muted/10 transition-colors">
                <td className="px-4 py-3 font-mono text-xs text-muted-foreground">#{user.id}</td>
                <td className="px-4 py-3">{user.email}</td>
                <td className="px-4 py-3">
                  <RoleBadge role={user.role as UserRole} />
                </td>
                <td className="px-4 py-3 text-muted-foreground">
                  {user.requestCount} / {user.requestLimit === -1 ? '∞' : user.requestLimit}
                </td>
                <td className="px-4 py-3 text-muted-foreground">{formatDate(user.createdAt)}</td>
                <td className="px-4 py-3 flex items-center gap-2">
                  <Select
                    defaultValue={user.role}
                    onValueChange={(role) => updateRole.mutate({ id: user.id, role: role as UserRole })}
                  >
                    <SelectTrigger className="h-7 w-28 text-xs">
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="USER">User</SelectItem>
                      <SelectItem value="EDITOR">Editor</SelectItem>
                      <SelectItem value="ADMIN">Admin</SelectItem>
                    </SelectContent>
                  </Select>
                  <Link href={`/users/${user.id}`}>
                    <Button variant="outline" size="icon" className="h-7 w-7" title="View Post History">
                      <BookOpen className="h-3 w-3" />
                    </Button>
                  </Link>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {data.totalPages > 1 && (
        <div className="flex items-center justify-between">
          <Button variant="outline" size="sm" onClick={() => setPage((p) => p - 1)} disabled={data.first}>
            <ChevronLeft className="h-4 w-4 mr-1" /> Previous
          </Button>
          <span className="text-sm text-muted-foreground">{page + 1} / {data.totalPages} · {data.totalElements} users</span>
          <Button variant="outline" size="sm" onClick={() => setPage((p) => p + 1)} disabled={data.last}>
            Next <ChevronRight className="h-4 w-4 ml-1" />
          </Button>
        </div>
      )}
    </div>
  );
}
