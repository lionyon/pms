import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api';
import type { DashboardData } from '../types';
import StatusBadge from '../components/StatusBadge';
import ProgressBar from '../components/ProgressBar';

const statusLabel: Record<string, string> = {
  planning: '规划中', in_progress: '进行中', paused: '已暂停',
  completed: '已完成', cancelled: '已取消',
  todo: '待办', review: '评审中', done: '已完成',
};

export default function Dashboard() {
  const [data, setData] = useState<DashboardData | null>(null);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    api.dashboard.get().then(setData).finally(() => setLoading(false));
  }, []);

  if (loading) {
    return <div className="flex items-center justify-center h-64 text-gray-400">加载中...</div>;
  }

  if (!data) return null;

  const stats = [
    { label: '项目总数', value: data.totalProjects, sub: `${data.activeProjects} 进行中`, color: 'text-blue-600', bg: 'bg-blue-50' },
    { label: '已完成项目', value: data.completedProjects, sub: `共 ${data.totalProjects} 个项目`, color: 'text-green-600', bg: 'bg-green-50' },
    { label: '进行中任务', value: data.inProgressTasks, sub: `已完成 ${data.completedTasks} 个`, color: 'text-orange-600', bg: 'bg-orange-50' },
    { label: '未解决问题', value: data.openIssues, sub: `${data.criticalIssues} 个紧急`, color: 'text-red-600', bg: 'bg-red-50' },
    { label: '活跃供应商', value: data.activeSuppliers, sub: '合作中', color: 'text-purple-600', bg: 'bg-purple-50' },
  ];

  return (
    <div>
      <div className="flex items-center justify-between mb-6">
        <h2 className="text-2xl font-bold text-gray-800">📊 仪表盘</h2>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 lg:grid-cols-5 gap-4 mb-8">
        {stats.map((s) => (
          <div key={s.label} className={`${s.bg} rounded-xl p-4`}>
            <p className="text-sm text-gray-500">{s.label}</p>
            <p className={`text-3xl font-bold mt-1 ${s.color}`}>{s.value}</p>
            <p className="text-xs text-gray-400 mt-1">{s.sub}</p>
          </div>
        ))}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 bg-white rounded-xl shadow-sm border p-6">
          <h3 className="font-semibold text-gray-800 mb-4">最近项目</h3>
          <div className="space-y-3">
            {data.recentProjects.length === 0 ? (
              <p className="text-gray-400 text-sm">暂无项目数据</p>
            ) : (
              data.recentProjects.map((p) => (
                <div
                  key={p.id}
                  className="flex items-center justify-between p-3 bg-gray-50 rounded-lg cursor-pointer hover:bg-gray-100 transition-colors"
                  onClick={() => navigate(`/projects/${p.id}`)}
                >
                  <div className="flex-1 min-w-0">
                    <p className="font-medium text-gray-800 truncate">{p.name}</p>
                    <p className="text-xs text-gray-400">{p.code}</p>
                  </div>
                  <div className="flex items-center gap-3 ml-4">
                    <div className="w-24">
                      <ProgressBar value={p.progress} size="sm" />
                    </div>
                    <span className="text-xs text-gray-500 w-10 text-right">{p.progress}%</span>
                    <StatusBadge status={p.status} />
                  </div>
                </div>
              ))
            )}
          </div>
        </div>

        <div className="bg-white rounded-xl shadow-sm border p-6">
          <h3 className="font-semibold text-gray-800 mb-4">逾期里程碑</h3>
          <div className="space-y-3">
            {data.overdueMilestones.length === 0 ? (
              <p className="text-green-600 text-sm">✅ 无逾期里程碑</p>
            ) : (
              data.overdueMilestones.map((m) => (
                <div key={m.id} className="p-3 bg-red-50 rounded-lg">
                  <p className="font-medium text-gray-800 text-sm">{m.name}</p>
                  <p className="text-xs text-gray-500">{m.project_name}</p>
                  <p className="text-xs text-red-600 mt-1">目标日期: {m.target_date}</p>
                  <StatusBadge status={m.status} />
                </div>
              ))
            )}
          </div>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mt-6">
        <div className="bg-white rounded-xl shadow-sm border p-6">
          <h3 className="font-semibold text-gray-800 mb-4">项目状态分布</h3>
          <div className="space-y-2">
            {data.projectByStatus.map((item) => {
              const total = data.totalProjects || 1;
              const pct = Math.round((item.count / total) * 100);
              return (
                <div key={item.status} className="flex items-center gap-3">
                  <span className="text-sm text-gray-600 w-20">{statusLabel[item.status] || item.status}</span>
                  <div className="flex-1 bg-gray-200 rounded-full h-2">
                    <div className="bg-blue-500 h-2 rounded-full" style={{ width: `${pct}%` }} />
                  </div>
                  <span className="text-sm text-gray-500 w-10 text-right">{item.count}</span>
                </div>
              );
            })}
          </div>
        </div>

        <div className="bg-white rounded-xl shadow-sm border p-6">
          <h3 className="font-semibold text-gray-800 mb-4">任务状态分布</h3>
          <div className="space-y-2">
            {data.taskByStatus.map((item) => {
              const total = data.totalTasks || 1;
              const pct = Math.round((item.count / total) * 100);
              return (
                <div key={item.status} className="flex items-center gap-3">
                  <span className="text-sm text-gray-600 w-20">{statusLabel[item.status] || item.status}</span>
                  <div className="flex-1 bg-gray-200 rounded-full h-2">
                    <div className="bg-green-500 h-2 rounded-full" style={{ width: `${pct}%` }} />
                  </div>
                  <span className="text-sm text-gray-500 w-10 text-right">{item.count}</span>
                </div>
              );
            })}
          </div>
        </div>
      </div>
    </div>
  );
}