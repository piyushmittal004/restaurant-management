export function Skeleton({ className = "" }) {
  return <div className={`skeleton ${className}`.trim()} />;
}

export function DaySkeleton() {
  return (
    <div className="job" aria-hidden="true">
      <Skeleton className="h-3 w-16" />
      <Skeleton className="mt-3 h-6 w-40" />
      <Skeleton className="paper-skeleton mt-4" />
    </div>
  );
}

export function CardSkeleton() {
  return (
    <div className="card" aria-hidden="true">
      <Skeleton className="h-5 w-32" />
      <Skeleton className="mt-3 h-4 w-24" />
      <div className="choices">
        <Skeleton className="h-11" />
        <Skeleton className="h-11" />
        <Skeleton className="h-11" />
        <Skeleton className="h-11" />
      </div>
    </div>
  );
}

export function TableSkeleton() {
  return (
    <div aria-hidden="true">
      <Skeleton className="h-10 w-full" />
      <Skeleton className="mt-2 h-10 w-full" />
      <Skeleton className="mt-2 h-10 w-full" />
    </div>
  );
}
