import { useState, useMemo } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { suppliersApi } from '../../api';
import { Modal, FormField, FormInput } from '../../components/ui/Modal';
import { StatusBadge } from '../../components/ui/StatusBadge';
import { Pagination } from '../../components/ui/Pagination';
import { ConfirmDialog } from '../../components/ui/ConfirmDialog';
import { SkeletonTable } from '../../components/ui/Skeleton';
import { ErrorState } from '../../components/ui/ErrorState';
import { EmptyState } from '../../components/ui/EmptyState';
import { useToast } from '../../components/ui/Toast';
import type { Supplier, PaginationMeta } from '../../types';

const supplierSchema = z.object({
  name: z.string().min(1, '请输入供应商名称'),
  code: z.string().min(1, '请输入供应商代号'),
  contact_person: z.string().optional(),
  contact_phone: z.string().optional(),
  contact_email: z.string().optional(),
  address: z.string().optional(),
  qualification: z.string().optional(),
  scope: z.string().optional(),
  status: z.string().optional(),
});

type SupplierForm = z.infer<typeof supplierSchema>;

export function SupplierList() {
  const toast = useToast();
  const queryClient = useQueryClient();
  const [page, setPage] = useState(1);
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [editingItem, setEditingItem] = useState<Supplier | null>(null);
  const [deleteTarget, setDeleteTarget] = useState<Supplier | null>(null);

  const queryParams = useMemo(() => ({
    page,
    pageSize: 12,
    search: search || undefined,
    status: statusFilter || undefined,
  }), [page, search, statusFilter]);

  const { data, isLoading, error, refetch } = useQuery({
    queryKey: ['suppliers', queryParams],
    queryFn: async () => {
      const res = await suppliersApi.list(queryParams);
      return {
        items: (res.data as Supplier[]) || [],
        meta: res.meta as PaginationMeta | undefined,
      };
    },
  });

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<SupplierForm>({ resolver: zodResolver(supplierSchema) });

  const openCreate = () => {
    setEditingItem(null);
    reset({ name: '', code: '', contact_person: '', contact_phone: '', contact_email: '', address: '', qualification: '', scope: '', status: 'active' });
    setModalOpen(true);
  };

  const openEdit = (s: Supplier) => {
    setEditingItem(s);
    reset({ name: s.name, code: s.code, contact_person: s.contact_person || '', contact_phone: s.contact_phone || '', contact_email: s.contact_email || '', address: s.address || '', qualification: s.qualification || '', scope: s.scope || '', status: s.status });
    setModalOpen(true);
  };

  const createMutation = useMutation({
    mutationFn: (data: SupplierForm) => editingItem ? suppliersApi.update(editingItem.id, data as Partial<Supplier>) : suppliersApi.create(data as Partial<Supplier>),
    onSuccess: () => {
      toast.success(editingItem ? '更新成功' : '创建成功');
      queryClient.invalidateQueries({ queryKey: ['suppliers'] });
      setModalOpen(false);
    },
    onError: (err: Error) => toast.error(err.message),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => suppliersApi.delete(id),
    onSuccess: () => {
      toast.success('已删除');
      queryClient.invalidateQueries({ queryKey: ['suppliers'] });
      setDeleteTarget(null);
    },
    onError: (err: Error) => toast.error(err.message),
  });

  if (isLoading) return <SkeletonTable rows={4} cols={4} />;
  if (error) return <ErrorState message={(error as Error).message} onRetry={() => refetch()} />;

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <h2 className="text-lg font-semibold text-slate-900">供应商管理</h2>
        <button onClick={openCreate} className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white text-sm font-medium rounded-lg">+ 新建供应商</button>
      </div>

      <div className="flex gap-3">
        <input
          type="text"
          value={search}
          onChange={(e) => { setSearch(e.target.value); setPage(1); }}
          placeholder="搜索供应商..."
          className="flex-1 px-4 py-2 border border-slate-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
        />
        <select value={statusFilter} onChange={(e) => { setStatusFilter(e.target.value); setPage(1); }} className="px-3 py-2 border border-slate-300 rounded-lg text-sm">
          <option value="">全部状态</option>
          <option value="active">活跃</option>
          <option value="inactive">停用</option>
        </select>
      </div>

      {data?.items && data.items.length === 0 ? (
        <EmptyState title="暂无供应商" description="点击上方按钮创建供应商" action={{ label: '新建供应商', onClick: openCreate }} />
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {data?.items.map((s) => (
            <div key={s.id} className="bg-white rounded-xl shadow-sm border border-slate-200 p-5 hover:shadow-md transition-shadow">
              <div className="flex items-start justify-between mb-3">
                <div>
                  <h3 className="text-sm font-semibold text-slate-800">{s.name}</h3>
                  <p className="text-xs text-slate-400">{s.code}</p>
                </div>
                <StatusBadge status={s.status} />
              </div>
              <div className="space-y-1.5 text-xs text-slate-600">
                {s.contact_person && <p>联系人: {s.contact_person}</p>}
                {s.contact_phone && <p>电话: {s.contact_phone}</p>}
                {s.contact_email && <p>邮箱: {s.contact_email}</p>}
                {s.qualification && <p>资质: {s.qualification}</p>}
                {s.scope && <p className="truncate">范围: {s.scope}</p>}
              </div>
              <div className="flex gap-2 mt-4 pt-3 border-t border-slate-100">
                <button onClick={() => openEdit(s)} className="text-xs text-blue-600 hover:text-blue-800">编辑</button>
                <button onClick={() => setDeleteTarget(s)} className="text-xs text-red-600 hover:text-red-800">删除</button>
              </div>
            </div>
          ))}
        </div>
      )}

      {data?.meta && <Pagination page={data.meta.page} totalPages={data.meta.totalPages} total={data.meta.total} pageSize={data.meta.pageSize} onPageChange={setPage} />}

      <Modal open={modalOpen} onClose={() => setModalOpen(false)} title={editingItem ? '编辑供应商' : '新建供应商'} maxWidth="max-w-xl">
        <form onSubmit={handleSubmit((d) => createMutation.mutate(d))}>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <FormField label="名称" required error={errors.name?.message}>
              <FormInput {...register('name')} />
            </FormField>
            <FormField label="代号" required error={errors.code?.message}>
              <FormInput {...register('code')} />
            </FormField>
            <FormField label="联系人" error={errors.contact_person?.message}>
              <FormInput {...register('contact_person')} />
            </FormField>
            <FormField label="联系电话" error={errors.contact_phone?.message}>
              <FormInput {...register('contact_phone')} />
            </FormField>
            <FormField label="邮箱" error={errors.contact_email?.message}>
              <FormInput {...register('contact_email')} />
            </FormField>
            <FormField label="地址" error={errors.address?.message}>
              <FormInput {...register('address')} />
            </FormField>
            <FormField label="资质" error={errors.qualification?.message}>
              <FormInput {...register('qualification')} />
            </FormField>
            <FormField label="经营范围" error={errors.scope?.message}>
              <FormInput {...register('scope')} />
            </FormField>
            <FormField label="状态">
              <select {...register('status')} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500">
                <option value="active">活跃</option>
                <option value="inactive">停用</option>
              </select>
            </FormField>
          </div>
          <div className="flex justify-end gap-3 mt-4">
            <button type="button" onClick={() => setModalOpen(false)} className="px-4 py-2 text-sm border border-slate-300 rounded-lg">取消</button>
            <button type="submit" disabled={createMutation.isPending} className="px-4 py-2 text-sm text-white bg-blue-600 rounded-lg hover:bg-blue-700 disabled:opacity-50 flex items-center gap-2">
              {createMutation.isPending && <svg className="animate-spin h-4 w-4" viewBox="0 0 24 24"><circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" fill="none" /><path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" /></svg>}
              {editingItem ? '更新' : '创建'}
            </button>
          </div>
        </form>
      </Modal>

      <ConfirmDialog
        open={!!deleteTarget}
        onClose={() => setDeleteTarget(null)}
        onConfirm={() => deleteTarget && deleteMutation.mutate(deleteTarget.id)}
        title="确认删除"
        message={`确定要删除供应商 "${deleteTarget?.name}" 吗？`}
        confirmText="删除"
        variant="danger"
        loading={deleteMutation.isPending}
      />
    </div>
  );
}