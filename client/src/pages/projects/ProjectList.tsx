import { useState, useMemo } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { projectsApi } from '../../api';
import { Table, type Column } from '../../components/ui/Table';
import { Modal, FormField, FormInput, FormSelect, FormTextarea } from '../../components/ui/Modal';
import { StatusBadge } from '../../components/ui/StatusBadge';
import { ProgressBar } from '../../components/ui/ProgressBar';
import { Pagination } from '../../components/ui/Pagination';
import { ConfirmDialog } from '../../components/ui/ConfirmDialog';
import { useToast } from '../../components/ui/Toast';
import type { Project, PaginationMeta } from '../../types';

const projectSchema = z.object({
  name: z.string().min(1, '请输入项目名称'),
  code: z.string().min(1, '请输入项目代号'),
  description: z.string().optional(),
  vehicle_model: z.string().optional(),
  part_category: z.string().optional(),
  product_type: z.string().optional(),
  customer: z.string().optional(),
  status: z.string().optional(),
  priority: z.string().optional(),
  start_date: z.string().optional(),
  target_date: z.string().optional(),
  budget: z.string().optional(),
  manager: z.string().optional(),
});

type ProjectForm = z.infer<typeof projectSchema>;

const statusOptions = [
  { value: '', label: '全部状态' },
  { value: 'planning', label: '规划中' },
  { value: 'in_progress', label: '进行中' },
  { value: 'completed', label: '已完成' },
  { value: 'paused', label: '已暂停' },
  { value: 'cancelled', label: '已取消' },
];

const priorityOptions = [
  { value: '', label: '全部优先级' },
  { value: 'normal', label: '普通' },
  { value: 'high', label: '高' },
  { value: 'critical', label: '紧急' },
];

const formStatusOptions = [
  { value: 'planning', label: '规划中' },
  { value: 'in_progress', label: '进行中' },
  { value: 'completed', label: '已完成' },
  { value: 'paused', label: '已暂停' },
  { value: 'cancelled', label: '已取消' },
];

const formPriorityOptions = [
  { value: 'normal', label: '普通' },
  { value: 'high', label: '高' },
  { value: 'critical', label: '紧急' },
];

export function ProjectList() {
  const navigate = useNavigate();
  const toast = useToast();
  const queryClient = useQueryClient();

  const [page, setPage] = useState(1);
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [editingProject, setEditingProject] = useState<Project | null>(null);
  const [deleteTarget, setDeleteTarget] = useState<Project | null>(null);

  const queryParams = useMemo(() => ({
    page,
    pageSize: 10,
    search: search || undefined,
    status: statusFilter || undefined,
  }), [page, search, statusFilter]);

  const { data, isLoading, error, refetch } = useQuery({
    queryKey: ['projects', queryParams],
    queryFn: async () => {
      const res = await projectsApi.list(queryParams);
      return {
        items: (res.data as Project[]) || [],
        meta: res.meta as PaginationMeta | undefined,
      };
    },
  });

  const createMutation = useMutation({
    mutationFn: (formData: ProjectForm) => {
      const payload = {
        ...formData,
        budget: formData.budget ? parseFloat(formData.budget) : undefined,
      } as Record<string, unknown>;
      if (editingProject) {
        return projectsApi.update(editingProject.id, payload as Partial<Project>);
      }
      return projectsApi.create(payload as Partial<Project>);
    },
    onSuccess: () => {
      toast.success(editingProject ? '项目更新成功' : '项目创建成功');
      queryClient.invalidateQueries({ queryKey: ['projects'] });
      setModalOpen(false);
      setEditingProject(null);
    },
    onError: (err: Error) => {
      toast.error(err.message);
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => projectsApi.delete(id),
    onSuccess: () => {
      toast.success('项目已删除');
      queryClient.invalidateQueries({ queryKey: ['projects'] });
      setDeleteTarget(null);
    },
    onError: (err: Error) => {
      toast.error(err.message);
    },
  });

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<ProjectForm>({
    resolver: zodResolver(projectSchema),
  });

  const openCreateModal = () => {
    setEditingProject(null);
    reset({
      name: '',
      code: '',
      description: '',
      vehicle_model: '',
      part_category: '',
      product_type: '',
      customer: '',
      status: 'planning',
      priority: 'normal',
      start_date: '',
      target_date: '',
      budget: '',
      manager: '',
    });
    setModalOpen(true);
  };

  const openEditModal = (project: Project) => {
    setEditingProject(project);
    reset({
      name: project.name,
      code: project.code,
      description: project.description || '',
      vehicle_model: project.vehicle_model || '',
      part_category: project.part_category || '',
      product_type: project.product_type || '',
      customer: project.customer || '',
      status: project.status,
      priority: project.priority,
      start_date: project.start_date || '',
      target_date: project.target_date || '',
      budget: project.budget ? String(project.budget) : '',
      manager: project.manager || '',
    });
    setModalOpen(true);
  };

  const onSubmit = (formData: ProjectForm) => {
    createMutation.mutate(formData);
  };

  const columns: Column<Project>[] = [
    {
      key: 'name',
      header: '项目信息',
      render: (row) => (
        <div>
          <p className="font-medium text-slate-800">{row.name}</p>
          <p className="text-xs text-slate-400">{row.code}</p>
        </div>
      ),
    },
    {
      key: 'vehicle_model',
      header: '车型/零件',
      render: (row) => (
        <div>
          <p className="text-sm">{row.vehicle_model || '-'}</p>
          <p className="text-xs text-slate-400">{row.part_category || '-'}</p>
        </div>
      ),
    },
    {
      key: 'progress',
      header: '进度',
      render: (row) => (
        <div className="w-28">
          <ProgressBar progress={row.progress} size="sm" />
        </div>
      ),
    },
    {
      key: 'status',
      header: '状态',
      render: (row) => <StatusBadge status={row.status} />,
    },
    {
      key: 'manager',
      header: '负责人',
      className: 'text-sm',
    },
    {
      key: 'target_date',
      header: '目标日期',
      render: (row) => (
        <span className="text-xs text-slate-500">{row.target_date || '-'}</span>
      ),
    },
    {
      key: 'actions',
      header: '操作',
      render: (row) => (
        <div className="flex gap-2" onClick={(e) => e.stopPropagation()}>
          <button
            onClick={() => openEditModal(row)}
            className="text-xs text-blue-600 hover:text-blue-800"
          >
            编辑
          </button>
          <button
            onClick={() => setDeleteTarget(row)}
            className="text-xs text-red-600 hover:text-red-800"
          >
            删除
          </button>
        </div>
      ),
    },
  ];

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <h2 className="text-lg font-semibold text-slate-900">项目管理</h2>
        <button
          onClick={openCreateModal}
          className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white text-sm font-medium rounded-lg transition-colors"
        >
          + 新建项目
        </button>
      </div>

      <div className="flex gap-3">
        <input
          type="text"
          value={search}
          onChange={(e) => { setSearch(e.target.value); setPage(1); }}
          placeholder="搜索项目名称或代号..."
          className="flex-1 px-4 py-2 border border-slate-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
        />
        <select
          value={statusFilter}
          onChange={(e) => { setStatusFilter(e.target.value); setPage(1); }}
          className="px-3 py-2 border border-slate-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
        >
          {statusOptions.map((opt) => (
            <option key={opt.value} value={opt.value}>{opt.label}</option>
          ))}
        </select>
      </div>

      <Table<Project>
        columns={columns}
        data={data?.items || []}
        isLoading={isLoading}
        error={error ? (error as Error).message : null}
        onRetry={() => refetch()}
        onRowClick={(row) => navigate(`/projects/${row.id}`)}
        rowKey={(row) => row.id}
        emptyTitle="暂无项目"
        emptyDescription="点击上方按钮创建第一个项目"
        emptyAction={{ label: '新建项目', onClick: openCreateModal }}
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

      <Modal
        open={modalOpen}
        onClose={() => { setModalOpen(false); setEditingProject(null); }}
        title={editingProject ? '编辑项目' : '新建项目'}
        maxWidth="max-w-2xl"
      >
        <form onSubmit={handleSubmit(onSubmit)}>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <FormField label="项目名称" required error={errors.name?.message}>
              <FormInput {...register('name')} placeholder="请输入项目名称" />
            </FormField>
            <FormField label="项目代号" required error={errors.code?.message}>
              <FormInput {...register('code')} placeholder="如 PRJ-2025-001" />
            </FormField>
            <FormField label="车型" error={errors.vehicle_model?.message}>
              <FormInput {...register('vehicle_model')} placeholder="如 Model X" />
            </FormField>
            <FormField label="零件类别" error={errors.part_category?.message}>
              <FormInput {...register('part_category')} placeholder="如 外饰件" />
            </FormField>
            <FormField label="产品类型" error={errors.product_type?.message}>
              <FormInput {...register('product_type')} placeholder="如 注塑成型件" />
            </FormField>
            <FormField label="客户" error={errors.customer?.message}>
              <FormInput {...register('customer')} placeholder="如 上汽集团" />
            </FormField>
            <FormField label="状态" error={errors.status?.message}>
              <FormSelect {...register('status')} options={formStatusOptions} />
            </FormField>
            <FormField label="优先级" error={errors.priority?.message}>
              <FormSelect {...register('priority')} options={formPriorityOptions} />
            </FormField>
            <FormField label="开始日期" error={errors.start_date?.message}>
              <FormInput {...register('start_date')} type="date" />
            </FormField>
            <FormField label="目标日期" error={errors.target_date?.message}>
              <FormInput {...register('target_date')} type="date" />
            </FormField>
            <FormField label="预算(万元)" error={errors.budget?.message}>
              <FormInput {...register('budget')} placeholder="预算金额" type="number" />
            </FormField>
            <FormField label="负责人" error={errors.manager?.message}>
              <FormInput {...register('manager')} placeholder="负责人姓名" />
            </FormField>
          </div>
          <FormField label="项目描述" error={errors.description?.message}>
            <FormTextarea {...register('description')} placeholder="请输入项目描述" />
          </FormField>
          <div className="flex justify-end gap-3 mt-4">
            <button
              type="button"
              onClick={() => { setModalOpen(false); setEditingProject(null); }}
              className="px-4 py-2 text-sm font-medium text-slate-700 bg-white border border-slate-300 rounded-lg hover:bg-slate-50"
            >
              取消
            </button>
            <button
              type="submit"
              disabled={createMutation.isPending}
              className="px-4 py-2 text-sm font-medium text-white bg-blue-600 rounded-lg hover:bg-blue-700 disabled:opacity-50 flex items-center gap-2"
            >
              {createMutation.isPending && (
                <svg className="animate-spin h-4 w-4" viewBox="0 0 24 24">
                  <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" fill="none" />
                  <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
                </svg>
              )}
              {editingProject ? '更新' : '创建'}
            </button>
          </div>
        </form>
      </Modal>

      <ConfirmDialog
        open={!!deleteTarget}
        onClose={() => setDeleteTarget(null)}
        onConfirm={() => deleteTarget && deleteMutation.mutate(deleteTarget.id)}
        title="确认删除"
        message={`确定要删除项目 "${deleteTarget?.name}" 吗？此操作不可撤销。`}
        confirmText="删除"
        variant="danger"
        loading={deleteMutation.isPending}
      />
    </div>
  );
}