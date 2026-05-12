import { clsx } from 'clsx';

function Skeleton({ className, ...props }: React.HTMLAttributes<HTMLDivElement>) {
  return (
    <div
      className={clsx('animate-pulse rounded-md bg-muted/50', className)}
      {...props}
    />
  );
}

export { Skeleton };
