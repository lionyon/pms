import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { auditApi } from '../../api';
import { Table, type Column } from '../../components/ui/Table';
import { Pagination } from '../../components/ui/Pagination';
import { EmptyState } from '../../components/ui/EmptyState';
import type { AuditLog, PaginationMeta } from '../../types';

const resourceOptions = [
  { value: '', label: '全部资源' },
  { value: 'project', label: '项目' },
  { value: 'phase', label: '阶段' },
  { value: 'task', label: '任务' },
  { value: 'milestone', label: '里程碑' },
  { value: 'supplier', label: '供应商' },
  { value: 'document', label: '文档' },
  { value: 'issue', label: '问题' },
  { value: 'user', label: '用户' },
];

const actionOptions = [
  { value: '', label: '全部操作' },
  { value: 'create', label: '创建' },
  { value: 'update', label: '更新' },
  { value: 'delete', label: '删除' },
  { value: 'link', label: '关联' },
  { value: 'unlink', label: '取消关联' },
  { value: 'update_status', label: '更新状态' },
];

const actionLabels: Record<string, string> = {
  create: '创建', update: '更新', delete: '删除', link: '关联', unlink: '取消关联', update_status: '更新状态',
};

export function AuditList() {
  const [page, setPage] = useState(1);
  const [resourceFilter, setResourceFilter] = useState('');
  const [actionFilter, setActionFilter] = useState('');

  const { data, isLoading, error, refetch } = useQuery({
    queryKey: ['audit', { page, resourceFilter, actionFilter }],
    queryFn: async () => {
      const res = await auditApi.list({
        page,
        pageSize: 15,
        resource: resourceFilter || undefined,
        action: actionFilter || undefined,
      });
      return {
        items: (res.data as AuditLog[]) || [],
        meta: res.meta as PaginationMeta | undefined,
      };
    },
  });

  const columns: Column<AuditLog>[] = [
    {
      key: 'created_at',
      header: '时间',
      render: (row) => <span className="text-xs text-slate-500 whitespace-nowrap">{row.created_at ? new Date(row.created_at).toLocaleString('zh-CN') : '-'}</span>,
    },
    { key: 'username', header: '用户', render: (row) => <span className="text-sm font-medium">{row.username || '-'}</span> },
    {
      key: 'action',
      header: '操作',
      render: (row) => (
        <span className={`inline-flex px-2 py-0.5 rounded-full text-xs font-medium ${
          row.action === 'delete' ? 'bg-red-100 text-red-700' :
          row.action === 'create' ? 'bg-green-100 text-green-700' :
          row.action === 'update' ? 'bg-blue-100 text-blue-700' :
          'bg-slate-100 text-slate-700'
        }`}>
          {actionLabels[row.action] || row.action}
        </span>
      ),
    },
    { key: 'resource', header: '资源类型', render: (row) => <span className="text-sm">{row.resource || '-'}</span> },
    { key: 'resource_id', header: '资源ID', render: (row) => <span className="text-xs text-slate-400 font-mono">{row.resource_id || '-'}</span> },
    { key: 'details', header: '详情', render: (row) => <span className="text-xs text-slate-500 truncate max-w-[200px] block">{row.details || '-'}</span> },
    { key: 'ip_address', header: 'IP', render: (row) => <span className="text-xs text-slate-400">{row.ip_address || '-'}</span> },
  ];

  return (
    <div className="space-y-4">
      <h2 className="text-lg font-semibold text-slate-900">审计日志</h2>

      <div className="flex gap-3">
        <select value={resourceFilter} onChange={(e) => { setResourceFilter(e.target.value); setPage(1); }} className="px-3 py-2 border border-slate-300 rounded-lg text-sm">
          {resourceOptions.map((o) => (<option key={o.value} value={o.value}>{o.label}</option>))}
        </select>
        <select value={actionFilter} onChange={(e) => { setActionFilter(e.target.value); setPage(1); }} className="px-3 py-2 border border-slate-300 rounded-lg text-sm">
          {actionOptions.map((o) => (<option key={o.value} value={o.value}>{o.label}</option>))}
        </select>
      </div>

      <Table<AuditLog>
        columns={columns}
        data={data?.items || []}
        isLoading={isLoading}
        error={error ? (error as Error).message : null}
        onRetry={() => refetch()}
        rowKey={(row) => row.id}
      />

      {data?.meta && (
        <Pagination
          page={data.meta.page}
          totalPages={data.meta.totalPages}
          total={data.meta.total}
          pageSize={data.meta.pageSize}
          onPageChange={setPage}
        />
      )}
    </div>
  );
}