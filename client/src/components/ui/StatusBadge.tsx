const statusMap: Record<string, { label: string; className: string }> = {
  planning: { label: '规划中', className: 'bg-slate-100 text-slate-700' },
  in_progress: { label: '进行中', className: 'bg-blue-100 text-blue-700' },
  completed: { label: '已完成', className: 'bg-green-100 text-green-700' },
  cancelled: { label: '已取消', className: 'bg-red-100 text-red-700' },
  paused: { label: '已暂停', className: 'bg-yellow-100 text-yellow-700' },
  pending: { label: '待开始', className: 'bg-slate-100 text-slate-700' },
  skipped: { label: '已跳过', className: 'bg-gray-100 text-gray-500' },
  todo: { label: '待办', className: 'bg-slate-100 text-slate-700' },
  in_review: { label: '评审中', className: 'bg-purple-100 text-purple-700' },
  done: { label: '已完成', className: 'bg-green-100 text-green-700' },
  delayed: { label: '已延期', className: 'bg-red-100 text-red-700' },
  active: { label: '活跃', className: 'bg-green-100 text-green-700' },
  inactive: { label: '停用', className: 'bg-slate-100 text-slate-500' },
  disabled: { label: '已禁用', className: 'bg-red-100 text-red-700' },
  draft: { label: '草稿', className: 'bg-slate-100 text-slate-700' },
  published: { label: '已发布', className: 'bg-green-100 text-green-700' },
  archived: { label: '已归档', className: 'bg-gray-100 text-gray-500' },
  open: { label: '未解决', className: 'bg-red-100 text-red-700' },
  resolved: { label: '已解决', className: 'bg-green-100 text-green-700' },
  closed: { label: '已关闭', className: 'bg-slate-100 text-slate-500' },
  normal: { label: '普通', className: 'bg-slate-100 text-slate-700' },
  high: { label: '高', className: 'bg-orange-100 text-orange-700' },
  critical: { label: '紧急', className: 'bg-red-100 text-red-700' },
  urgent: { label: '紧急', className: 'bg-red-100 text-red-700' },
  incoming: { label: '来料检验', className: 'bg-blue-100 text-blue-700' },
  in_process: { label: '过程检验', className: 'bg-indigo-100 text-indigo-700' },
  final: { label: '最终检验', className: 'bg-green-100 text-green-700' },
  internal: { label: '内部', className: 'bg-blue-100 text-blue-700' },
  customer: { label: '客户', className: 'bg-orange-100 text-orange-700' },
  admin: { label: '管理员', className: 'bg-purple-100 text-purple-700' },
  manager: { label: '经理', className: 'bg-blue-100 text-blue-700' },
  engineer: { label: '工程师', className: 'bg-green-100 text-green-700' },
  viewer: { label: '观察者', className: 'bg-slate-100 text-slate-700' },
};

interface StatusBadgeProps {
  status: string;
  size?: 'sm' | 'md';
}

export function StatusBadge({ status, size = 'sm' }: StatusBadgeProps) {
  const info = statusMap[status] || { label: status, className: 'bg-slate-100 text-slate-700' };
  const sizeClass = size === 'sm' ? 'px-2 py-0.5 text-xs' : 'px-2.5 py-1 text-sm';

  return (
    <span className={`inline-flex items-center rounded-full font-medium ${info.className} ${sizeClass}`}>
      {info.label}
    </span>
  );
}

export function getStatusLabel(status: string): string {
  return statusMap[status]?.label || status;
}