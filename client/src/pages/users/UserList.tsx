import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { usersApi } from '../../api';
import { Table, type Column } from '../../components/ui/Table';
import { StatusBadge } from '../../components/ui/StatusBadge';
import { Pagination } from '../../components/ui/Pagination';
import { useToast } from '../../components/ui/Toast';
import { useAuth } from '../../auth/AuthContext';
import type { User, PaginationMeta } from '../../types';

const roleOptions = [
  { value: 'admin', label: '管理员' },
  { value: 'manager', label: '经理' },
  { value: 'engineer', label: '工程师' },
  { value: 'viewer', label: '观察者' },
];

export function UserList() {
  const toast = useToast();
  const queryClient = useQueryClient();
  const { user: currentUser } = useAuth();
  const [page, setPage] = useState(1);

  const { data, isLoading, error, refetch } = useQuery({
    queryKey: ['users', { page }],
    queryFn: async () => {
      const res = await usersApi.list({ page, pageSize: 10 });
      return {
        items: (res.data as User[]) || [],
        meta: res.meta as PaginationMeta | undefined,
      };
    },
  });

  const roleMutation = useMutation({
    mutationFn: ({ id, role }: { id: string; role: string }) => usersApi.update(id, { role } as Partial<User>),
    onSuccess: () => {
      toast.success('角色更新成功');
      queryClient.invalidateQueries({ queryKey: ['users'] });
    },
    onError: (err: Error) => toast.error(err.message),
  });

  const statusMutation = useMutation({
    mutationFn: ({ id, status }: { id: string; status: string }) => usersApi.updateStatus(id, status),
    onSuccess: () => {
      toast.success('状态更新成功');
      queryClient.invalidateQueries({ queryKey: ['users'] });
    },
    onError: (err: Error) => toast.error(err.message),
  });

  const columns: Column<User>[] = [
    {
      key: 'user',
      header: '用户信息',
      render: (row) => (
        <div className="flex items-center gap-3">
          <div className="w-8 h-8 bg-slate-200 rounded-full flex items-center justify-center text-sm font-medium text-slate-600">
            {row.display_name?.charAt(0) || 'U'}
          </div>
          <div>
            <p className="font-medium text-sm text-slate-800">{row.display_name}</p>
            <p className="text-xs text-slate-400">{row.username}</p>
          </div>
        </div>
      ),
    },
    {
      key: 'role',
      header: '角色',
      render: (row) => (
        <select
          value={row.role}
          disabled={row.id === currentUser?.id}
          onChange={(e) => roleMutation.mutate({ id: row.id, role: e.target.value })}
          className="px-2 py-1 border border-slate-300 rounded text-xs focus:outline-none focus:ring-2 focus:ring-blue-500 disabled:opacity-50"
        >
          {roleOptions.map((o) => (<option key={o.value} value={o.value}>{o.label}</option>))}
        </select>
      ),
    },
    { key: 'department', header: '部门', render: (row) => <span className="text-sm">{row.department || '-'}</span> },
    { key: 'email', header: '邮箱', render: (row) => <span className="text-sm text-slate-500">{row.email || '-'}</span> },
    {
      key: 'status',
      header: '状态',
      render: (row) => (
        <button
          disabled={row.id === currentUser?.id}
          onClick={() => statusMutation.mutate({ id: row.id, status: row.status === 'active' ? 'disabled' : 'active' })}
          className={`px-2.5 py-1 rounded-full text-xs font-medium transition-colors disabled:opacity-50 ${
            row.status === 'active'
              ? 'bg-green-100 text-green-700 hover:bg-red-100 hover:text-red-700'
              : 'bg-red-100 text-red-700 hover:bg-green-100 hover:text-green-700'
          }`}
        >
          {row.status === 'active' ? '启用' : '禁用'}
        </button>
      ),
    },
    {
      key: 'last_login_at',
      header: '最后登录',
      render: (row) => <span className="text-xs text-slate-400">{row.last_login_at ? new Date(row.last_login_at).toLocaleString('zh-CN') : '-'}</span>,
    },
  ];

  return (
    <div className="space-y-4">
      <h2 className="text-lg font-semibold text-slate-900">用户管理</h2>
      <Table<User>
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