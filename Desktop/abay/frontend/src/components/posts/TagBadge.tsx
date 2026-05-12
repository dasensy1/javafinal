import { Badge } from '@/components/ui/badge';
import { Tag } from 'lucide-react';

interface TagBadgeProps {
  tag: string;
  onClick?: () => void;
}

export function TagBadge({ tag, onClick }: TagBadgeProps) {
  return (
    <Badge
      variant="outline"
      className="cursor-pointer gap-1 text-xs hover:bg-indigo-600/10 hover:border-indigo-600/50 transition-colors"
      onClick={onClick}
    >
      <Tag className="h-2.5 w-2.5" />
      {tag}
    </Badge>
  );
}
