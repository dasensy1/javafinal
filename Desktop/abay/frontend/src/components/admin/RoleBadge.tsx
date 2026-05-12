import type { UserRole } from '@/types/user';
import { Badge } from '@/components/ui/badge';
import { clsx } from 'clsx';

const roleConfig: Record<UserRole, { label: string; className: string }> = {
  USER: { label: 'User', className: 'bg-secondary/60 text-secondary-foreground' },
  EDITOR: { label: 'Editor', className: 'bg-indigo-600/20 text-indigo-300' },
  ADMIN: { label: 'Admin', className: 'bg-amber-500/20 text-amber-400' },
};

export function RoleBadge({ role }: { role: UserRole }) {
  const config = roleConfig[role] ?? roleConfig.USER;
  return (
    <Badge variant="outline" className={clsx('border-0', config.className)}>
      {config.label}
    </Badge>
  );
}
