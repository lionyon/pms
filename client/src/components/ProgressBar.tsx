export default function ProgressBar({ value, size = 'md' }: { value: number; size?: 'sm' | 'md' | 'lg' }) {
  const percent = Math.min(100, Math.max(0, value));
  const h = size === 'sm' ? 'h-1.5' : size === 'lg' ? 'h-4' : 'h-2.5';
  const getColor = () => {
    if (percent >= 100) return 'bg-green-500';
    if (percent >= 60) return 'bg-blue-500';
    if (percent >= 30) return 'bg-yellow-500';
    return 'bg-gray-400';
  };

  return (
    <div className={`w-full bg-gray-200 rounded-full ${h}`}>
      <div
        className={`${h} rounded-full transition-all duration-500 ${getColor()}`}
        style={{ width: `${percent}%` }}
      />
    </div>
  );
}