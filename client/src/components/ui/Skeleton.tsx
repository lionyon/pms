function SkeletonLine({ className = '' }: { className?: string }) {
  return (
    <div className={`bg-slate-200 rounded animate-pulse ${className}`} />
  );
}

export function SkeletonCard() {
  return (
    <div className="bg-white rounded-xl shadow-sm border border-slate-200 p-6">
      <SkeletonLine className="h-4 w-3/4 mb-3" />
      <SkeletonLine className="h-8 w-1/2 mb-2" />
      <SkeletonLine className="h-3 w-full mb-4" />
      <SkeletonLine className="h-3 w-5/6" />
    </div>
  );
}

export function SkeletonTable({ rows = 5, cols = 4 }: { rows?: number; cols?: number }) {
  return (
    <div className="bg-white rounded-xl shadow-sm border border-slate-200">
      <div className="p-4 border-b border-slate-200">
        <SkeletonLine className="h-4 w-3/4" />
      </div>
      {Array.from({ length: rows }).map((_, i) => (
        <div
          key={i}
          className="px-4 py-3 border-b border-slate-100 flex gap-4"
        >
          {Array.from({ length: cols }).map((_, j) => (
            <SkeletonLine key={j} className="h-3 flex-1" />
          ))}
        </div>
      ))}
    </div>
  );
}

export function SkeletonDashboard() {
  return (
    <div className="space-y-6">
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-4">
        {Array.from({ length: 5 }).map((_, i) => (
          <div key={i} className="bg-white rounded-xl shadow-sm border border-slate-200 p-5">
            <SkeletonLine className="h-3 w-16 mb-2" />
            <SkeletonLine className="h-8 w-12 mb-1" />
            <SkeletonLine className="h-3 w-24" />
          </div>
        ))}
      </div>
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <SkeletonCard />
        <SkeletonCard />
      </div>
    </div>
  );
}