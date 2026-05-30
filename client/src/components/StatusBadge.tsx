const statusConfig: Record<string, { label: string; color: string }> = {
  planning: { label: '规划中', color: 'bg-gray-100 text-gray-700' },
  in_progress: { label: '进行中', color: 'bg-blue-100 text-blue-700' },
  paused: { label: '已暂停', color: 'bg-yellow-100 text-yellow-700' },
  completed: { label: '已完成', color: 'bg-green-100 text-green-700' },
  cancelled: { label: '已取消', color: 'bg-red-100 text-red-700' },
  pending: { label: '待开始', color: 'bg-gray-100 text-gray-600' },
  skipped: { label: '已跳过', color: 'bg-gray-100 text-gray-500' },
  delayed: { label: '已延期', color: 'bg-red-100 text-red-700' },
  todo: { label: '待办', color: 'bg-gray-100 text-gray-600' },
  review: { label: '评审中', color: 'bg-purple-100 text-purple-700' },
  done: { label: '已完成', color: 'bg-green-100 text-green-700' },
  open: { label: '未解决', color: 'bg-red-100 text-red-700' },
  resolved: { label: '已解决', color: 'bg-green-100 text-green-700' },
  closed: { label: '已关闭', color: 'bg-gray-100 text-gray-500' },
  active: { label: '活跃', color: 'bg-green-100 text-green-700' },
  inactive: { label: '停用', color: 'bg-gray-100 text-gray-500' },
  draft: { label: '草稿', color: 'bg-yellow-100 text-yellow-700' },
  approved: { label: '已批准', color: 'bg-green-100 text-green-700' },
  low: { label: '低', color: 'bg-gray-100 text-gray-600' },
  normal: { label: '普通', color: 'bg-blue-100 text-blue-700' },
  high: { label: '高', color: 'bg-orange-100 text-orange-700' },
  critical: { label: '紧急', color: 'bg-red-100 text-red-700' },
};

export default function StatusBadge({ status }: { status: string }) {
  const config = statusConfig[status] || { label: status, color: 'bg-gray-100 text-gray-600' };
  return (
    <span className={`inline-block px-2 py-0.5 rounded text-xs font-medium ${config.color}`}>
      {config.label}
    </span>
  );
}