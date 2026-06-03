interface ProgressBarProps {
  progress: number;
  size?: 'sm' | 'md' | 'lg';
  showLabel?: boolean;
}

export function ProgressBar({ progress, size = 'md', showLabel = true }: ProgressBarProps) {
  const pct = Math.min(100, Math.max(0, progress));
  const heightMap = { sm: 'h-1.5', md: 'h-2.5', lg: 'h-4' };

  const color =
    pct >= 100 ? 'bg-green-500' :
    pct >= 70 ? 'bg-blue-500' :
    pct >= 40 ? 'bg-yellow-500' :
    'bg-slate-400';

  return (
    <div className="flex items-center gap-2">
      <div className={`flex-1 bg-slate-200 rounded-full ${heightMap[size]} overflow-hidden`}>
        <div
          className={`${color} ${heightMap[size]} rounded-full transition-all duration-500`}
          style={{ width: `${pct}%` }}
        />
      </div>
      {showLabel && (
        <span className="text-xs font-medium text-slate-600 w-9 text-right">
          {pct}%
        </span>
      )}
    </div>
  );
}