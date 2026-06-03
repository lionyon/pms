import { useQuery } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { dashboardApi } from '../../api';
import { StatusBadge } from '../../components/ui/StatusBadge';
import { ProgressBar } from '../../components/ui/ProgressBar';
import { SkeletonDashboard } from '../../components/ui/Skeleton';
import { ErrorState } from '../../components/ui/ErrorState';
import { EmptyState } from '../../components/ui/EmptyState';
import type { DashboardData } from '../../types';

const statusColors: Record<string, string> = {
  planning: 'bg-slate-400',
  in_progress: 'bg-blue-500',
  completed: 'bg-green-500',
  cancelled: 'bg-red-500',
  paused: 'bg-yellow-500',
};

const taskStatusColors: Record<string, string> = {
  todo: 'bg-slate-400',
  in_progress: 'bg-blue-500',
  in_review: 'bg-purple-500',
  done: 'bg-green-500',
};

export function Dashboard() {
  const navigate = useNavigate();
  const { data, isLoading, error, refetch } = useQuery<DashboardData>({
    queryKey: ['dashboard'],
    queryFn: async () => {
      const res = await dashboardApi.getStats();
      return res.data;
    },
  });

  if (isLoading) return <SkeletonDashboard />;
  if (error) return <ErrorState message={(error as Error).message} onRetry={() => refetch()} />;
  if (!data) return <EmptyState title="暂无数据" />;

  const stats = data;

  const kpis = [
    { label: '项目总数', value: stats.totalProjects, color: 'text-blue-600', bg: 'bg-blue-50' },
    { label: '已完成项目', value: stats.completedProjects, color: 'text-green-600', bg: 'bg-green-50' },
    { label: '进行中任务', value: stats.inProgressTasks, color: 'text-orange-600', bg: 'bg-orange-50' },
    { label: '未解决问题', value: stats.openIssues, color: 'text-red-600', bg: 'bg-red-50' },
    { label: '活跃供应商', value: stats.activeSuppliers, color: 'text-purple-600', bg: 'bg-purple-50' },
  ];

  const maxProjectStatusCount = Math.max(
    ...(stats.projectStatusDistribution?.map((d) => d.count) || []),
    1
  );

  const maxTaskStatusCount = Math.max(
    ...(stats.taskStatusDistribution?.map((d) => d.count) || []),
    1
  );

  return (
    <div className="space-y-6">
      <h2 className="text-lg font-semibold text-slate-900">仪表盘</h2>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-4">
        {kpis.map((kpi) => (
          <div
            key={kpi.label}
            className="bg-white rounded-xl shadow-sm border border-slate-200 p-5"
          >
            <div className="flex items-center justify-between mb-2">
              <span className="text-xs text-slate-500 font-medium">{kpi.label}</span>
              <div className={`w-8 h-8 rounded-lg ${kpi.bg} flex items-center justify-center`}>
                <span className={`text-lg font-bold ${kpi.color}`}>
                  {kpi.value}
                </span>
              </div>
            </div>
            <p className={`text-2xl font-bold ${kpi.color}`}>{kpi.value}</p>
          </div>
        ))}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white rounded-xl shadow-sm border border-slate-200 p-6">
          <h3 className="text-sm font-semibold text-slate-700 mb-4">项目状态分布</h3>
          <div className="space-y-3">
            {(stats.projectStatusDistribution || []).map((item) => (
              <div key={item.status} className="flex items-center gap-3">
                <span className="text-xs text-slate-600 w-16">
                  <StatusBadge status={item.status} />
                </span>
                <div className="flex-1 bg-slate-100 rounded-full h-5 overflow-hidden">
                  <div
                    className={`h-full rounded-full transition-all ${statusColors[item.status] || 'bg-slate-400'}`}
                    style={{ width: `${(item.count / maxProjectStatusCount) * 100}%` }}
                  />
                </div>
                <span className="text-xs font-medium text-slate-600 w-8 text-right">
                  {item.count}
                </span>
              </div>
            ))}
          </div>
        </div>

        <div className="bg-white rounded-xl shadow-sm border border-slate-200 p-6">
          <h3 className="text-sm font-semibold text-slate-700 mb-4">任务状态分布</h3>
          <div className="space-y-3">
            {(stats.taskStatusDistribution || []).map((item) => (
              <div key={item.status} className="flex items-center gap-3">
                <span className="text-xs text-slate-600 w-16">
                  <StatusBadge status={item.status} />
                </span>
                <div className="flex-1 bg-slate-100 rounded-full h-5 overflow-hidden">
                  <div
                    className={`h-full rounded-full transition-all ${taskStatusColors[item.status] || 'bg-slate-400'}`}
                    style={{ width: `${(item.count / maxTaskStatusCount) * 100}%` }}
                  />
                </div>
                <span className="text-xs font-medium text-slate-600 w-8 text-right">
                  {item.count}
                </span>
              </div>
            ))}
          </div>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white rounded-xl shadow-sm border border-slate-200 p-6">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-sm font-semibold text-slate-700">最近项目</h3>
            <button
              onClick={() => navigate('/projects')}
              className="text-xs text-blue-600 hover:text-blue-700"
            >
              查看全部
            </button>
          </div>
          {stats.recentProjects && stats.recentProjects.length > 0 ? (
            <div className="space-y-3">
              {stats.recentProjects.slice(0, 5).map((project) => (
                <div
                  key={project.id}
                  onClick={() => navigate(`/projects/${project.id}`)}
                  className="flex items-center justify-between p-3 hover:bg-slate-50 rounded-lg cursor-pointer transition-colors"
                >
                  <div className="min-w-0 flex-1">
                    <p className="text-sm font-medium text-slate-700 truncate">
                      {project.name}
                    </p>
                    <p className="text-xs text-slate-400">{project.code}</p>
                  </div>
                  <div className="flex items-center gap-3 ml-4">
                    <div className="w-24">
                      <ProgressBar progress={project.progress} size="sm" />
                    </div>
                    <StatusBadge status={project.status} />
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <p className="text-sm text-slate-400 text-center py-4">暂无项目</p>
          )}
        </div>

        <div className="bg-white rounded-xl shadow-sm border border-slate-200 p-6">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-sm font-semibold text-slate-700">逾期里程碑</h3>
          </div>
          {stats.overdueMilestones && stats.overdueMilestones.length > 0 ? (
            <div className="space-y-3">
              {(stats.overdueMilestones as unknown as Array<Record<string, unknown>>).slice(0, 5).map((ms) => (
                <div
                  key={String(ms.id)}
                className="flex items-center gap-3 p-3 bg-red-50 rounded-lg"
              >
                <span className="text-red-500 text-lg">&#x26A0;</span>
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-medium text-slate-700 truncate">
                    {String(ms.name)}
                  </p>
                  {'project_name' in ms && (
                    <p className="text-xs text-slate-400">
                      {String((ms as Record<string, string>).project_name)}
                    </p>
                  )}
                  </div>
                  <span className="text-xs text-red-500 whitespace-nowrap">
                    目标: {String(ms.target_date)}
                  </span>
                </div>
              ))}
            </div>
          ) : (
            <p className="text-sm text-slate-400 text-center py-4">暂无逾期里程碑</p>
          )}
        </div>
      </div>
    </div>
  );
}