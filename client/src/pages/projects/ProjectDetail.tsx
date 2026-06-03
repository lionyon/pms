import { useState, useMemo } from 'react';
import { useParams } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import {
  projectsApi,
  phasesApi,
  tasksApi,
  milestonesApi,
  suppliersApi,
  documentsApi,
  qualityApi,
  issuesApi,
} from '../../api';
import { StatusBadge, getStatusLabel } from '../../components/ui/StatusBadge';
import { ProgressBar } from '../../components/ui/ProgressBar';
import { Modal, FormField, FormInput, FormSelect, FormTextarea } from '../../components/ui/Modal';
import { ConfirmDialog } from '../../components/ui/ConfirmDialog';
import { SkeletonTable, SkeletonCard } from '../../components/ui/Skeleton';
import { ErrorState } from '../../components/ui/ErrorState';
import { EmptyState } from '../../components/ui/EmptyState';
import { Table, type Column } from '../../components/ui/Table';
import { useToast } from '../../components/ui/Toast';
import type {
  ProjectDetail,
  Phase,
  Task,
  Milestone,
  Supplier,
  Document,
  QualityCheck,
  Issue,
} from '../../types';

type TabKey = 'phases' | 'tasks' | 'milestones' | 'suppliers' | 'documents' | 'quality' | 'issues';

const tabs: { key: TabKey; label: string }[] = [
  { key: 'phases', label: 'APQP阶段' },
  { key: 'tasks', label: '任务' },
  { key: 'milestones', label: '里程碑' },
  { key: 'suppliers', label: '供应商' },
  { key: 'documents', label: '文档' },
  { key: 'quality', label: '质量检验' },
  { key: 'issues', label: '问题跟踪' },
];

const phaseStatusOptions = [
  { value: 'pending', label: '待开始' },
  { value: 'in_progress', label: '进行中' },
  { value: 'completed', label: '已完成' },
  { value: 'skipped', label: '已跳过' },
];

const taskStatusOptions = [
  { value: 'todo', label: '待办' },
  { value: 'in_progress', label: '进行中' },
  { value: 'in_review', label: '评审中' },
  { value: 'done', label: '已完成' },
];

const taskPriorityOptions = [
  { value: 'normal', label: '普通' },
  { value: 'high', label: '高' },
  { value: 'urgent', label: '紧急' },
];

const milestoneStatusOptions = [
  { value: 'pending', label: '待开始' },
  { value: 'in_progress', label: '进行中' },
  { value: 'completed', label: '已完成' },
  { value: 'delayed', label: '已延期' },
];

const docStatusOptions = [
  { value: 'draft', label: '草稿' },
  { value: 'published', label: '已发布' },
  { value: 'archived', label: '已归档' },
];

const qualityStatusOptions = [
  { value: 'pending', label: '待检验' },
  { value: 'in_progress', label: '检验中' },
  { value: 'completed', label: '已完成' },
];

const qualityTypeOptions = [
  { value: 'incoming', label: '来料检验' },
  { value: 'in_process', label: '过程检验' },
  { value: 'final', label: '最终检验' },
];

const severityOptions = [
  { value: 'normal', label: '普通' },
  { value: 'high', label: '高' },
  { value: 'critical', label: '紧急' },
];

const issueStatusOptions = [
  { value: 'open', label: '未解决' },
  { value: 'in_progress', label: '处理中' },
  { value: 'resolved', label: '已解决' },
  { value: 'closed', label: '已关闭' },
];

export function ProjectDetail() {
  const { id } = useParams<{ id: string }>();
  const toast = useToast();
  const queryClient = useQueryClient();
  const [activeTab, setActiveTab] = useState<TabKey>('phases');
  const [modalOpen, setModalOpen] = useState(false);
  const [editingItem, setEditingItem] = useState<unknown>(null);
  const [deleteTarget, setDeleteTarget] = useState<unknown>(null);
  const [modalType, setModalType] = useState<TabKey>('phases');

  const { data: project, isLoading, error, refetch } = useQuery<ProjectDetail>({
    queryKey: ['project', id],
    queryFn: async () => {
      const res = await projectsApi.getDetailed(id!);
      return res.data as ProjectDetail;
    },
    enabled: !!id,
  });

  const invalidateProject = () => {
    queryClient.invalidateQueries({ queryKey: ['project', id] });
  };

  const openCreateModal = (type: TabKey) => {
    setModalType(type);
    setEditingItem(null);
    setModalOpen(true);
  };

  const openEditModal = (type: TabKey, item: unknown) => {
    setModalType(type);
    setEditingItem(item);
    setModalOpen(true);
  };

  const closeModal = () => {
    setModalOpen(false);
    setEditingItem(null);
  };

  if (isLoading) {
    return (
      <div className="space-y-6">
        <SkeletonCard />
        <SkeletonTable rows={5} cols={4} />
      </div>
    );
  }

  if (error) {
    return <ErrorState message={(error as Error).message} onRetry={() => refetch()} />;
  }

  if (!project) {
    return <EmptyState title="项目不存在" />;
  }

  return (
    <div className="space-y-6">
      <div className="bg-white rounded-xl shadow-sm border border-slate-200 p-6">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div>
            <h2 className="text-lg font-semibold text-slate-900">{project.name}</h2>
            <div className="flex items-center gap-3 mt-1 text-xs text-slate-500">
              <span>{project.code}</span>
              <span>{project.vehicle_model && `车型: ${project.vehicle_model}`}</span>
              <span>{project.customer && `客户: ${project.customer}`}</span>
            </div>
          </div>
          <div className="flex items-center gap-3">
            <StatusBadge status={project.status} size="md" />
            <span className={`px-2.5 py-1 rounded-full text-xs font-medium ${
              project.priority === 'critical' ? 'bg-red-100 text-red-700' :
              project.priority === 'high' ? 'bg-orange-100 text-orange-700' :
              'bg-slate-100 text-slate-700'
            }`}>
              {project.priority === 'critical' ? '紧急' : project.priority === 'high' ? '高优先级' : '普通'}
            </span>
          </div>
        </div>
        <div className="mt-4 flex flex-wrap items-center gap-4 text-sm">
          <div>
            <span className="text-slate-500">进度: </span>
            <div className="inline-block w-32 ml-1">
              <ProgressBar progress={project.progress} size="sm" />
            </div>
          </div>
          <div>
            <span className="text-slate-500">负责人: </span>
            <span className="text-slate-700">{project.manager || '-'}</span>
          </div>
          <div>
            <span className="text-slate-500">开始: </span>
            <span className="text-slate-700">{project.start_date || '-'}</span>
          </div>
          <div>
            <span className="text-slate-500">目标: </span>
            <span className="text-slate-700">{project.target_date || '-'}</span>
          </div>
          {project.part_category && (
            <div>
              <span className="text-slate-500">零件类别: </span>
              <span className="text-slate-700">{project.part_category}</span>
            </div>
          )}
        </div>
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-slate-200">
        <div className="border-b border-slate-200 px-4">
          <nav className="flex gap-1 -mb-px overflow-x-auto">
            {tabs.map((tab) => (
              <button
                key={tab.key}
                onClick={() => setActiveTab(tab.key)}
                className={`px-4 py-3 text-sm font-medium border-b-2 whitespace-nowrap transition-colors ${
                  activeTab === tab.key
                    ? 'border-blue-600 text-blue-600'
                    : 'border-transparent text-slate-500 hover:text-slate-700'
                }`}
              >
                {tab.label}
              </button>
            ))}
          </nav>
        </div>

        <div className="p-4 lg:p-6">
          {activeTab === 'phases' && (
            <PhasesTab
              projectId={project.id}
              phases={project.phases || []}
              onRefresh={invalidateProject}
              openCreateModal={openCreateModal}
              openEditModal={openEditModal}
              openDelete={(item) => { setModalType('phases'); setDeleteTarget(item); }}
            />
          )}
          {activeTab === 'tasks' && (
            <TasksTab
              projectId={project.id}
              tasks={project.tasks || []}
              phases={project.phases || []}
              onRefresh={invalidateProject}
              openCreateModal={openCreateModal}
              openEditModal={openEditModal}
              openDelete={(item) => { setModalType('tasks'); setDeleteTarget(item); }}
            />
          )}
          {activeTab === 'milestones' && (
            <MilestonesTab
              projectId={project.id}
              milestones={project.milestones || []}
              onRefresh={invalidateProject}
              openCreateModal={openCreateModal}
              openEditModal={openEditModal}
              openDelete={(item) => { setModalType('milestones'); setDeleteTarget(item); }}
            />
          )}
          {activeTab === 'suppliers' && (
            <SuppliersTab
              projectId={project.id}
              suppliers={project.suppliers || []}
              onRefresh={invalidateProject}
            />
          )}
          {activeTab === 'documents' && (
            <DocumentsTab
              projectId={project.id}
              documents={project.documents || []}
              onRefresh={invalidateProject}
              openCreateModal={openCreateModal}
              openEditModal={openEditModal}
              openDelete={(item) => { setModalType('documents'); setDeleteTarget(item); }}
            />
          )}
          {activeTab === 'quality' && (
            <QualityTab
              projectId={project.id}
              checks={project.qualityChecks || []}
              onRefresh={invalidateProject}
              openCreateModal={openCreateModal}
              openEditModal={openEditModal}
              openDelete={(item) => { setModalType('quality'); setDeleteTarget(item); }}
            />
          )}
          {activeTab === 'issues' && (
            <IssuesTab
              projectId={project.id}
              issues={project.issues || []}
              onRefresh={invalidateProject}
              openCreateModal={openCreateModal}
              openEditModal={openEditModal}
              openDelete={(item) => { setModalType('issues'); setDeleteTarget(item); }}
            />
          )}
        </div>
      </div>

      {modalType === 'phases' && (
        <PhaseModal
          open={modalOpen}
          onClose={closeModal}
          editingItem={editingItem as Phase | null}
          projectId={project.id}
          onSuccess={invalidateProject}
        />
      )}
      {modalType === 'tasks' && (
        <TaskModal
          open={modalOpen}
          onClose={closeModal}
          editingItem={editingItem as Task | null}
          projectId={project.id}
          phases={project.phases || []}
          onSuccess={invalidateProject}
        />
      )}
      {modalType === 'milestones' && (
        <MilestoneModal
          open={modalOpen}
          onClose={closeModal}
          editingItem={editingItem as Milestone | null}
          projectId={project.id}
          onSuccess={invalidateProject}
        />
      )}
      {modalType === 'documents' && (
        <DocumentModal
          open={modalOpen}
          onClose={closeModal}
          editingItem={editingItem as Document | null}
          projectId={project.id}
          onSuccess={invalidateProject}
        />
      )}
      {modalType === 'quality' && (
        <QualityModal
          open={modalOpen}
          onClose={closeModal}
          editingItem={editingItem as QualityCheck | null}
          projectId={project.id}
          onSuccess={invalidateProject}
        />
      )}
      {modalType === 'issues' && (
        <IssueModal
          open={modalOpen}
          onClose={closeModal}
          editingItem={editingItem as Issue | null}
          projectId={project.id}
          onSuccess={invalidateProject}
        />
      )}

      <DeleteModal
        type={modalType}
        target={deleteTarget as Record<string, string> | null}
        onClose={() => setDeleteTarget(null)}
        onSuccess={invalidateProject}
      />
    </div>
  );
}

function PhasesTab({
  projectId,
  phases,
  onRefresh,
  openCreateModal,
  openEditModal,
  openDelete,
}: {
  projectId: string;
  phases: Phase[];
  onRefresh: () => void;
  openCreateModal: (t: TabKey) => void;
  openEditModal: (t: TabKey, item: unknown) => void;
  openDelete: (item: Phase) => void;
}) {
  const toast = useToast();
  const queryClient = useQueryClient();

  const initMutation = useMutation({
    mutationFn: () => phasesApi.initPhases(projectId),
    onSuccess: () => {
      toast.success('APQP阶段初始化成功');
      queryClient.invalidateQueries({ queryKey: ['project', projectId] });
      onRefresh();
    },
    onError: (err: Error) => toast.error(err.message),
  });

  if (phases.length === 0) {
    return (
      <div className="text-center py-8">
        <p className="text-sm text-slate-500 mb-4">该项目尚未初始化APQP阶段</p>
        <button
          onClick={() => initMutation.mutate()}
          disabled={initMutation.isPending}
          className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white text-sm font-medium rounded-lg disabled:opacity-50 flex items-center gap-2 mx-auto"
        >
          {initMutation.isPending && (
            <svg className="animate-spin h-4 w-4" viewBox="0 0 24 24">
              <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" fill="none" />
              <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
            </svg>
          )}
          初始化APQP阶段
        </button>
      </div>
    );
  }

  const sorted = [...phases].sort((a, b) => a.phase_order - b.phase_order);

  return (
    <div className="relative">
      <div className="absolute left-4 top-0 bottom-0 w-0.5 bg-slate-200" />
      <div className="space-y-6">
        {sorted.map((phase, idx) => {
          const isCompleted = phase.status === 'completed';
          const isCurrent = phase.status === 'in_progress';
          const statusColor = isCompleted ? 'bg-green-500' : isCurrent ? 'bg-blue-500' : 'bg-slate-300';
          return (
            <div key={phase.id} className="relative pl-10">
              <div className={`absolute left-2.5 top-1.5 w-3.5 h-3.5 rounded-full border-2 border-white ${statusColor} ring-2 ${statusColor.replace('500', '200')} z-10`} />
              <div className="bg-slate-50 rounded-lg p-4 border border-slate-200">
                <div className="flex items-start justify-between">
                  <div>
                    <div className="flex items-center gap-2">
                      <span className="text-xs font-bold text-slate-400">Phase {phase.phase_order}</span>
                      <h4 className="text-sm font-semibold text-slate-800">{phase.name}</h4>
                      <StatusBadge status={phase.status} />
                    </div>
                    <p className="text-xs text-slate-500 mt-1">{phase.description}</p>
                    <p className="text-xs text-slate-400 mt-1">交付物: {phase.deliverables}</p>
                  </div>
                  <div className="flex gap-2 ml-4 flex-shrink-0">
                    <button
                      onClick={() => openEditModal('phases', phase)}
                      className="text-xs text-blue-600 hover:text-blue-800"
                    >
                      编辑
                    </button>
                    <button
                      onClick={() => openDelete(phase)}
                      className="text-xs text-red-600 hover:text-red-800"
                    >
                      删除
                    </button>
                  </div>
                </div>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}

function TasksTab({
  projectId,
  tasks,
  phases,
  onRefresh,
  openCreateModal,
  openEditModal,
  openDelete,
}: {
  projectId: string;
  tasks: Task[];
  phases: Phase[];
  onRefresh: () => void;
  openCreateModal: (t: TabKey) => void;
  openEditModal: (t: TabKey, item: unknown) => void;
  openDelete: (item: Task) => void;
}) {
  const [filterStatus, setFilterStatus] = useState('');
  const [filterPriority, setFilterPriority] = useState('');

  const phaseMap = useMemo(() => {
    const map: Record<string, string> = {};
    phases.forEach((p) => { map[p.id] = p.name; });
    return map;
  }, [phases]);

  const filtered = useMemo(() => {
    return tasks.filter((t) => {
      if (filterStatus && t.status !== filterStatus) return false;
      if (filterPriority && t.priority !== filterPriority) return false;
      return true;
    });
  }, [tasks, filterStatus, filterPriority]);

  const columns: Column<Task>[] = [
    {
      key: 'title',
      header: '任务名称',
      render: (row) => (
        <div>
          <p className="font-medium text-slate-800 text-sm">{row.title}</p>
          {row.description && (
            <p className="text-xs text-slate-400 truncate max-w-[200px]">{row.description}</p>
          )}
        </div>
      ),
    },
    {
      key: 'status',
      header: '状态',
      render: (row) => <StatusBadge status={row.status} />,
    },
    {
      key: 'priority',
      header: '优先级',
      render: (row) => <StatusBadge status={row.priority} />,
    },
    {
      key: 'assignee',
      header: '负责人',
      render: (row) => <span className="text-sm">{row.assignee || '-'}</span>,
    },
    {
      key: 'phase_id',
      header: '所属阶段',
      render: (row) => <span className="text-xs text-slate-500">{row.phase_id ? phaseMap[row.phase_id] || '-' : '-'}</span>,
    },
    {
      key: 'due_date',
      header: '截止日期',
      render: (row) => <span className="text-xs text-slate-500">{row.due_date || '-'}</span>,
    },
    {
      key: 'actions',
      header: '操作',
      render: (row) => (
        <div className="flex gap-2">
          <button onClick={() => openEditModal('tasks', row)} className="text-xs text-blue-600 hover:text-blue-800">编辑</button>
          <button onClick={() => openDelete(row)} className="text-xs text-red-600 hover:text-red-800">删除</button>
        </div>
      ),
    },
  ];

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <div className="flex gap-2">
          <select value={filterStatus} onChange={(e) => setFilterStatus(e.target.value)} className="px-3 py-1.5 border border-slate-300 rounded-lg text-xs">
            <option value="">全部状态</option>
            {taskStatusOptions.map((o) => (<option key={o.value} value={o.value}>{o.label}</option>))}
          </select>
          <select value={filterPriority} onChange={(e) => setFilterPriority(e.target.value)} className="px-3 py-1.5 border border-slate-300 rounded-lg text-xs">
            <option value="">全部优先级</option>
            {taskPriorityOptions.map((o) => (<option key={o.value} value={o.value}>{o.label}</option>))}
          </select>
        </div>
        <button onClick={() => openCreateModal('tasks')} className="px-3 py-1.5 bg-blue-600 hover:bg-blue-700 text-white text-xs font-medium rounded-lg">+ 新建任务</button>
      </div>
      <Table<Task> columns={columns} data={filtered} rowKey={(row) => row.id} />
    </div>
  );
}

function MilestonesTab({
  projectId,
  milestones,
  onRefresh,
  openCreateModal,
  openEditModal,
  openDelete,
}: {
  projectId: string;
  milestones: Milestone[];
  onRefresh: () => void;
  openCreateModal: (t: TabKey) => void;
  openEditModal: (t: TabKey, item: unknown) => void;
  openDelete: (item: Milestone) => void;
}) {
  const columns: Column<Milestone>[] = [
    { key: 'name', header: '名称', render: (row) => <span className="font-medium text-sm">{row.name}</span> },
    { key: 'target_date', header: '目标日期', render: (row) => <span className="text-xs">{row.target_date || '-'}</span> },
    { key: 'actual_date', header: '实际日期', render: (row) => <span className="text-xs text-slate-500">{row.actual_date || '-'}</span> },
    { key: 'status', header: '状态', render: (row) => <StatusBadge status={row.status} /> },
    { key: 'milestone_type', header: '类型', render: (row) => <StatusBadge status={row.milestone_type} /> },
    {
      key: 'actions', header: '操作',
      render: (row) => (
        <div className="flex gap-2">
          <button onClick={() => openEditModal('milestones', row)} className="text-xs text-blue-600 hover:text-blue-800">编辑</button>
          <button onClick={() => openDelete(row)} className="text-xs text-red-600 hover:text-red-800">删除</button>
        </div>
      ),
    },
  ];

  return (
    <div className="space-y-4">
      <div className="flex justify-end">
        <button onClick={() => openCreateModal('milestones')} className="px-3 py-1.5 bg-blue-600 hover:bg-blue-700 text-white text-xs font-medium rounded-lg">+ 新建里程碑</button>
      </div>
      <Table<Milestone> columns={columns} data={milestones} rowKey={(row) => row.id} />
    </div>
  );
}

function SuppliersTab({
  projectId,
  suppliers,
  onRefresh,
}: {
  projectId: string;
  suppliers: Array<Supplier & { role: string }>;
  onRefresh: () => void;
}) {
  const toast = useToast();
  const queryClient = useQueryClient();
  const [linkOpen, setLinkOpen] = useState(false);
  const [selectedSupplier, setSelectedSupplier] = useState('');
  const [linkRole, setLinkRole] = useState('');
  const [linkLoading, setLinkLoading] = useState(false);

  const { data: allSuppliers } = useQuery<Supplier[]>({
    queryKey: ['all-suppliers'],
    queryFn: async () => { const res = await suppliersApi.list(); return res.data as Supplier[]; },
  });

  const availableSuppliers = useMemo(() => {
    if (!allSuppliers) return [];
    const linked = new Set(suppliers.map((s) => s.id));
    return allSuppliers.filter((s) => !linked.has(s.id));
  }, [allSuppliers, suppliers]);

  const handleLink = async () => {
    if (!selectedSupplier) return;
    setLinkLoading(true);
    try {
      await suppliersApi.link({ project_id: projectId, supplier_id: selectedSupplier, role: linkRole });
      toast.success('供应商关联成功');
      queryClient.invalidateQueries({ queryKey: ['project', projectId] });
      setLinkOpen(false);
      setSelectedSupplier('');
      setLinkRole('');
    } catch (err: unknown) {
      toast.error((err as Error).message);
    } finally {
      setLinkLoading(false);
    }
  };

  const handleUnlink = async (supplierId: string) => {
    try {
      await suppliersApi.unlink(projectId, supplierId);
      toast.success('已取消关联');
      queryClient.invalidateQueries({ queryKey: ['project', projectId] });
    } catch (err: unknown) {
      toast.error((err as Error).message);
    }
  };

  const columns: Column<Supplier & { role: string }>[] = [
    { key: 'name', header: '名称', render: (row) => <span className="font-medium text-sm">{row.name}</span> },
    { key: 'code', header: '代号', render: (row) => <span className="text-xs text-slate-500">{row.code}</span> },
    { key: 'role', header: '角色', render: (row) => <span className="text-xs">{row.role || '-'}</span> },
    { key: 'contact_person', header: '联系人', render: (row) => <span className="text-sm">{row.contact_person || '-'}</span> },
    { key: 'qualification', header: '资质', render: (row) => <span className="text-xs">{row.qualification || '-'}</span> },
    {
      key: 'actions', header: '操作',
      render: (row) => (
        <button onClick={() => handleUnlink(row.id)} className="text-xs text-red-600 hover:text-red-800">取消关联</button>
      ),
    },
  ];

  return (
    <div className="space-y-4">
      <div className="flex justify-end">
        <button onClick={() => setLinkOpen(true)} className="px-3 py-1.5 bg-blue-600 hover:bg-blue-700 text-white text-xs font-medium rounded-lg">+ 关联供应商</button>
      </div>
      <Table<Supplier & { role: string }> columns={columns} data={suppliers} rowKey={(row) => row.id} />

      <Modal open={linkOpen} onClose={() => setLinkOpen(false)} title="关联供应商">
        <FormField label="选择供应商" required>
          <FormSelect value={selectedSupplier} onChange={(e) => setSelectedSupplier((e.target as HTMLSelectElement).value)} options={availableSuppliers.map((s) => ({ value: s.id, label: `${s.name} (${s.code})` }))} placeholder="请选择供应商" />
        </FormField>
        <FormField label="角色">
          <FormInput value={linkRole} onChange={(e) => setLinkRole((e.target as HTMLInputElement).value)} placeholder="如 一级供应商" />
        </FormField>
        <div className="flex justify-end gap-3 mt-4">
          <button onClick={() => setLinkOpen(false)} className="px-4 py-2 text-sm border border-slate-300 rounded-lg">取消</button>
          <button onClick={handleLink} disabled={linkLoading || !selectedSupplier} className="px-4 py-2 text-sm text-white bg-blue-600 rounded-lg hover:bg-blue-700 disabled:opacity-50">
            {linkLoading ? '关联中...' : '确认关联'}
          </button>
        </div>
      </Modal>
    </div>
  );
}

function DocumentsTab({
  projectId,
  documents,
  onRefresh,
  openCreateModal,
  openEditModal,
  openDelete,
}: {
  projectId: string;
  documents: Document[];
  onRefresh: () => void;
  openCreateModal: (t: TabKey) => void;
  openEditModal: (t: TabKey, item: unknown) => void;
  openDelete: (item: Document) => void;
}) {
  const columns: Column<Document>[] = [
    { key: 'name', header: '名称', render: (row) => <span className="font-medium text-sm">{row.name}</span> },
    { key: 'doc_type', header: '类型', render: (row) => <span className="text-xs text-slate-500">{row.doc_type || '-'}</span> },
    { key: 'version', header: '版本', render: (row) => <span className="text-xs">v{row.version || '1.0'}</span> },
    { key: 'status', header: '状态', render: (row) => <StatusBadge status={row.status} /> },
    { key: 'uploaded_by', header: '上传人', render: (row) => <span className="text-sm">{row.uploaded_by || '-'}</span> },
    {
      key: 'actions', header: '操作',
      render: (row) => (
        <div className="flex gap-2">
          <button onClick={() => openEditModal('documents', row)} className="text-xs text-blue-600 hover:text-blue-800">编辑</button>
          <button onClick={() => openDelete(row)} className="text-xs text-red-600 hover:text-red-800">删除</button>
        </div>
      ),
    },
  ];

  return (
    <div className="space-y-4">
      <div className="flex justify-end">
        <button onClick={() => openCreateModal('documents')} className="px-3 py-1.5 bg-blue-600 hover:bg-blue-700 text-white text-xs font-medium rounded-lg">+ 新建文档</button>
      </div>
      <Table<Document> columns={columns} data={documents} rowKey={(row) => row.id} />
    </div>
  );
}

function QualityTab({
  projectId,
  checks,
  onRefresh,
  openCreateModal,
  openEditModal,
  openDelete,
}: {
  projectId: string;
  checks: QualityCheck[];
  onRefresh: () => void;
  openCreateModal: (t: TabKey) => void;
  openEditModal: (t: TabKey, item: unknown) => void;
  openDelete: (item: QualityCheck) => void;
}) {
  const columns: Column<QualityCheck>[] = [
    { key: 'check_item', header: '检验项目', render: (row) => <span className="font-medium text-sm">{row.check_item}</span> },
    { key: 'check_type', header: '检验类型', render: (row) => <StatusBadge status={row.check_type} /> },
    { key: 'status', header: '状态', render: (row) => <StatusBadge status={row.status} /> },
    { key: 'result', header: '结果', render: (row) => <span className="text-sm">{row.result || '-'}</span> },
    { key: 'is_conforming', header: '合格', render: (row) => row.is_conforming ? <span className="text-green-600 text-sm">✓ 合格</span> : <span className="text-red-600 text-sm">✕ 不合格</span> },
    {
      key: 'actions', header: '操作',
      render: (row) => (
        <div className="flex gap-2">
          <button onClick={() => openEditModal('quality', row)} className="text-xs text-blue-600 hover:text-blue-800">编辑</button>
          <button onClick={() => openDelete(row)} className="text-xs text-red-600 hover:text-red-800">删除</button>
        </div>
      ),
    },
  ];

  return (
    <div className="space-y-4">
      <div className="flex justify-end">
        <button onClick={() => openCreateModal('quality')} className="px-3 py-1.5 bg-blue-600 hover:bg-blue-700 text-white text-xs font-medium rounded-lg">+ 新建检验</button>
      </div>
      <Table<QualityCheck> columns={columns} data={checks} rowKey={(row) => row.id} />
    </div>
  );
}

function IssuesTab({
  projectId,
  issues,
  onRefresh,
  openCreateModal,
  openEditModal,
  openDelete,
}: {
  projectId: string;
  issues: Issue[];
  onRefresh: () => void;
  openCreateModal: (t: TabKey) => void;
  openEditModal: (t: TabKey, item: unknown) => void;
  openDelete: (item: Issue) => void;
}) {
  const columns: Column<Issue>[] = [
    { key: 'title', header: '标题', render: (row) => <span className="font-medium text-sm">{row.title}</span> },
    { key: 'severity', header: '严重程度', render: (row) => <StatusBadge status={row.severity} /> },
    { key: 'status', header: '状态', render: (row) => <StatusBadge status={row.status} /> },
    { key: 'assigned_to', header: '负责人', render: (row) => <span className="text-sm">{row.assigned_to || '-'}</span> },
    { key: 'reported_by', header: '报告人', render: (row) => <span className="text-sm">{row.reported_by || '-'}</span> },
    {
      key: 'actions', header: '操作',
      render: (row) => (
        <div className="flex gap-2">
          <button onClick={() => openEditModal('issues', row)} className="text-xs text-blue-600 hover:text-blue-800">编辑</button>
          <button onClick={() => openDelete(row)} className="text-xs text-red-600 hover:text-red-800">删除</button>
        </div>
      ),
    },
  ];

  return (
    <div className="space-y-4">
      <div className="flex justify-end">
        <button onClick={() => openCreateModal('issues')} className="px-3 py-1.5 bg-blue-600 hover:bg-blue-700 text-white text-xs font-medium rounded-lg">+ 新建问题</button>
      </div>
      <Table<Issue> columns={columns} data={issues} rowKey={(row) => row.id} />
    </div>
  );
}

function PhaseModal({ open, onClose, editingItem, projectId, onSuccess }: { open: boolean; onClose: () => void; editingItem: Phase | null; projectId: string; onSuccess: () => void }) {
  const toast = useToast();
  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm({ defaultValues: editingItem || { name: '', phase_order: 1, description: '', deliverables: '', status: 'pending' } });

  const mutation = useMutation({
    mutationFn: (data: Record<string, unknown>) =>
      editingItem ? phasesApi.update(editingItem.id, data as Partial<Phase>) : phasesApi.create({ ...data, project_id: projectId } as Partial<Phase>),
    onSuccess: () => { toast.success(editingItem ? '更新成功' : '创建成功'); onSuccess(); onClose(); },
    onError: (err: Error) => toast.error(err.message),
  });

  return (
    <Modal open={open} onClose={onClose} title={editingItem ? '编辑阶段' : '新建阶段'}>
      <form onSubmit={handleSubmit((d) => mutation.mutate(d as unknown as Record<string, unknown>))}>
        <FormField label="阶段名称" required error={errors.name?.message}>
          <FormInput {...register('name', { required: '请输入名称' })} />
        </FormField>
        <FormField label="描述" error={errors.description?.message}>
          <FormTextarea {...register('description')} />
        </FormField>
        <FormField label="交付物" error={errors.deliverables?.message}>
          <FormInput {...register('deliverables')} />
        </FormField>
        <FormField label="状态">
          <FormSelect {...register('status')} options={phaseStatusOptions} />
        </FormField>
        <div className="flex justify-end gap-3 mt-4">
          <button type="button" onClick={onClose} className="px-4 py-2 text-sm border border-slate-300 rounded-lg">取消</button>
          <button type="submit" disabled={mutation.isPending} className="px-4 py-2 text-sm text-white bg-blue-600 rounded-lg hover:bg-blue-700 disabled:opacity-50">
            {mutation.isPending ? '保存中...' : '保存'}
          </button>
        </div>
      </form>
    </Modal>
  );
}

function TaskModal({ open, onClose, editingItem, projectId, phases, onSuccess }: { open: boolean; onClose: () => void; editingItem: Task | null; projectId: string; phases: Phase[]; onSuccess: () => void }) {
  const toast = useToast();
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm({ defaultValues: editingItem || { title: '', description: '', assignee: '', reviewer: '', status: 'todo', priority: 'normal', phase_id: '', due_date: '' } });

  const mutation = useMutation({
    mutationFn: (data: Record<string, unknown>) =>
      editingItem ? tasksApi.update(editingItem.id, data as Partial<Task>) : tasksApi.create({ ...data, project_id: projectId } as Partial<Task>),
    onSuccess: () => { toast.success(editingItem ? '更新成功' : '创建成功'); onSuccess(); onClose(); },
    onError: (err: Error) => toast.error(err.message),
  });

  return (
    <Modal open={open} onClose={onClose} title={editingItem ? '编辑任务' : '新建任务'}>
      <form onSubmit={handleSubmit((d) => mutation.mutate(d as unknown as Record<string, unknown>))}>
        <FormField label="任务名称" required error={errors.title?.message}>
          <FormInput {...register('title', { required: '请输入任务名称' })} />
        </FormField>
        <FormField label="描述">
          <FormTextarea {...register('description')} />
        </FormField>
        <div className="grid grid-cols-2 gap-4">
          <FormField label="状态">
            <FormSelect {...register('status')} options={taskStatusOptions} />
          </FormField>
          <FormField label="优先级">
            <FormSelect {...register('priority')} options={taskPriorityOptions} />
          </FormField>
          <FormField label="所属阶段">
            <FormSelect {...register('phase_id')} options={phases.map((p) => ({ value: p.id, label: `${p.phase_order}. ${p.name}` }))} placeholder="请选择阶段" />
          </FormField>
          <FormField label="负责人">
            <FormInput {...register('assignee')} />
          </FormField>
        </div>
        <FormField label="截止日期">
          <FormInput {...register('due_date')} type="date" />
        </FormField>
        <div className="flex justify-end gap-3 mt-4">
          <button type="button" onClick={onClose} className="px-4 py-2 text-sm border border-slate-300 rounded-lg">取消</button>
          <button type="submit" disabled={mutation.isPending} className="px-4 py-2 text-sm text-white bg-blue-600 rounded-lg hover:bg-blue-700 disabled:opacity-50">
            {mutation.isPending ? '保存中...' : '保存'}
          </button>
        </div>
      </form>
    </Modal>
  );
}

function MilestoneModal({ open, onClose, editingItem, projectId, onSuccess }: { open: boolean; onClose: () => void; editingItem: Milestone | null; projectId: string; onSuccess: () => void }) {
  const toast = useToast();
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm({ defaultValues: editingItem || { name: '', description: '', milestone_type: 'internal', target_date: '', actual_date: '', status: 'pending' } });

  const mutation = useMutation({
    mutationFn: (data: Record<string, unknown>) =>
      editingItem ? milestonesApi.update(editingItem.id, data as Partial<Milestone>) : milestonesApi.create({ ...data, project_id: projectId } as Partial<Milestone>),
    onSuccess: () => { toast.success(editingItem ? '更新成功' : '创建成功'); onSuccess(); onClose(); },
    onError: (err: Error) => toast.error(err.message),
  });

  return (
    <Modal open={open} onClose={onClose} title={editingItem ? '编辑里程碑' : '新建里程碑'}>
      <form onSubmit={handleSubmit((d) => mutation.mutate(d as unknown as Record<string, unknown>))}>
        <FormField label="名称" required error={errors.name?.message}>
          <FormInput {...register('name', { required: '请输入名称' })} />
        </FormField>
        <FormField label="描述">
          <FormTextarea {...register('description')} />
        </FormField>
        <div className="grid grid-cols-2 gap-4">
          <FormField label="类型">
            <FormSelect {...register('milestone_type')} options={[{ value: 'internal', label: '内部' }, { value: 'customer', label: '客户' }]} />
          </FormField>
          <FormField label="状态">
            <FormSelect {...register('status')} options={milestoneStatusOptions} />
          </FormField>
        </div>
        <div className="grid grid-cols-2 gap-4">
          <FormField label="目标日期" required>
            <FormInput {...register('target_date', { required: true })} type="date" />
          </FormField>
          <FormField label="实际日期">
            <FormInput {...register('actual_date')} type="date" />
          </FormField>
        </div>
        <div className="flex justify-end gap-3 mt-4">
          <button type="button" onClick={onClose} className="px-4 py-2 text-sm border border-slate-300 rounded-lg">取消</button>
          <button type="submit" disabled={mutation.isPending} className="px-4 py-2 text-sm text-white bg-blue-600 rounded-lg hover:bg-blue-700 disabled:opacity-50">
            {mutation.isPending ? '保存中...' : '保存'}
          </button>
        </div>
      </form>
    </Modal>
  );
}

function DocumentModal({ open, onClose, editingItem, projectId, onSuccess }: { open: boolean; onClose: () => void; editingItem: Document | null; projectId: string; onSuccess: () => void }) {
  const toast = useToast();
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm({ defaultValues: editingItem || { name: '', doc_type: '', version: '1.0', status: 'draft', uploaded_by: '', remarks: '' } });

  const mutation = useMutation({
    mutationFn: (data: Record<string, unknown>) =>
      editingItem ? documentsApi.update(editingItem.id, data as Partial<Document>) : documentsApi.create({ ...data, project_id: projectId } as Partial<Document>),
    onSuccess: () => { toast.success(editingItem ? '更新成功' : '创建成功'); onSuccess(); onClose(); },
    onError: (err: Error) => toast.error(err.message),
  });

  return (
    <Modal open={open} onClose={onClose} title={editingItem ? '编辑文档' : '新建文档'}>
      <form onSubmit={handleSubmit((d) => mutation.mutate(d as unknown as Record<string, unknown>))}>
        <FormField label="文档名称" required error={errors.name?.message}>
          <FormInput {...register('name', { required: '请输入名称' })} />
        </FormField>
        <div className="grid grid-cols-2 gap-4">
          <FormField label="文档类型">
            <FormInput {...register('doc_type')} />
          </FormField>
          <FormField label="版本">
            <FormInput {...register('version')} />
          </FormField>
          <FormField label="状态">
            <FormSelect {...register('status')} options={docStatusOptions} />
          </FormField>
          <FormField label="上传人">
            <FormInput {...register('uploaded_by')} />
          </FormField>
        </div>
        <FormField label="备注">
          <FormTextarea {...register('remarks')} />
        </FormField>
        <div className="flex justify-end gap-3 mt-4">
          <button type="button" onClick={onClose} className="px-4 py-2 text-sm border border-slate-300 rounded-lg">取消</button>
          <button type="submit" disabled={mutation.isPending} className="px-4 py-2 text-sm text-white bg-blue-600 rounded-lg hover:bg-blue-700 disabled:opacity-50">
            {mutation.isPending ? '保存中...' : '保存'}
          </button>
        </div>
      </form>
    </Modal>
  );
}

function QualityModal({ open, onClose, editingItem, projectId, onSuccess }: { open: boolean; onClose: () => void; editingItem: QualityCheck | null; projectId: string; onSuccess: () => void }) {
  const toast = useToast();
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm({ defaultValues: editingItem || { check_item: '', check_type: 'incoming', standard: '', measurement_method: '', result: '', is_conforming: 0, status: 'pending', checked_by: '', remarks: '' } });

  const mutation = useMutation({
    mutationFn: (data: Record<string, unknown>) =>
      editingItem ? qualityApi.update(editingItem.id, data as Partial<QualityCheck>) : qualityApi.create({ ...data, project_id: projectId } as Partial<QualityCheck>),
    onSuccess: () => { toast.success(editingItem ? '更新成功' : '创建成功'); onSuccess(); onClose(); },
    onError: (err: Error) => toast.error(err.message),
  });

  return (
    <Modal open={open} onClose={onClose} title={editingItem ? '编辑质量检验' : '新建质量检验'}>
      <form onSubmit={handleSubmit((d) => mutation.mutate(d as unknown as Record<string, unknown>))}>
        <FormField label="检验项目" required error={errors.check_item?.message}>
          <FormInput {...register('check_item', { required: '请输入检验项目' })} />
        </FormField>
        <div className="grid grid-cols-2 gap-4">
          <FormField label="检验类型">
            <FormSelect {...register('check_type')} options={qualityTypeOptions} />
          </FormField>
          <FormField label="状态">
            <FormSelect {...register('status')} options={qualityStatusOptions} />
          </FormField>
          <FormField label="检验标准">
            <FormInput {...register('standard')} />
          </FormField>
          <FormField label="检验方法">
            <FormInput {...register('measurement_method')} />
          </FormField>
        </div>
        <FormField label="检验结果">
          <FormInput {...register('result')} />
        </FormField>
        <FormField label="是否合格">
          <FormSelect {...register('is_conforming')} options={[{ value: '1', label: '合格' }, { value: '0', label: '不合格' }]} />
        </FormField>
        <FormField label="检验人">
          <FormInput {...register('checked_by')} />
        </FormField>
        <FormField label="备注">
          <FormTextarea {...register('remarks')} />
        </FormField>
        <div className="flex justify-end gap-3 mt-4">
          <button type="button" onClick={onClose} className="px-4 py-2 text-sm border border-slate-300 rounded-lg">取消</button>
          <button type="submit" disabled={mutation.isPending} className="px-4 py-2 text-sm text-white bg-blue-600 rounded-lg hover:bg-blue-700 disabled:opacity-50">
            {mutation.isPending ? '保存中...' : '保存'}
          </button>
        </div>
      </form>
    </Modal>
  );
}

function IssueModal({ open, onClose, editingItem, projectId, onSuccess }: { open: boolean; onClose: () => void; editingItem: Issue | null; projectId: string; onSuccess: () => void }) {
  const toast = useToast();
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm({ defaultValues: editingItem || { title: '', description: '', root_cause: '', solution: '', severity: 'normal', status: 'open', reported_by: '', assigned_to: '' } });

  const mutation = useMutation({
    mutationFn: (data: Record<string, unknown>) =>
      editingItem ? issuesApi.update(editingItem.id, data as Partial<Issue>) : issuesApi.create({ ...data, project_id: projectId } as Partial<Issue>),
    onSuccess: () => { toast.success(editingItem ? '更新成功' : '创建成功'); onSuccess(); onClose(); },
    onError: (err: Error) => toast.error(err.message),
  });

  return (
    <Modal open={open} onClose={onClose} title={editingItem ? '编辑问题' : '新建问题'}>
      <form onSubmit={handleSubmit((d) => mutation.mutate(d as unknown as Record<string, unknown>))}>
        <FormField label="问题标题" required error={errors.title?.message}>
          <FormInput {...register('title', { required: '请输入标题' })} />
        </FormField>
        <FormField label="问题描述">
          <FormTextarea {...register('description')} />
        </FormField>
        <div className="grid grid-cols-2 gap-4">
          <FormField label="严重程度">
            <FormSelect {...register('severity')} options={severityOptions} />
          </FormField>
          <FormField label="状态">
            <FormSelect {...register('status')} options={issueStatusOptions} />
          </FormField>
          <FormField label="报告人">
            <FormInput {...register('reported_by')} />
          </FormField>
          <FormField label="负责人">
            <FormInput {...register('assigned_to')} />
          </FormField>
        </div>
        <FormField label="根本原因">
          <FormTextarea {...register('root_cause')} />
        </FormField>
        <FormField label="解决方案">
          <FormTextarea {...register('solution')} />
        </FormField>
        <div className="flex justify-end gap-3 mt-4">
          <button type="button" onClick={onClose} className="px-4 py-2 text-sm border border-slate-300 rounded-lg">取消</button>
          <button type="submit" disabled={mutation.isPending} className="px-4 py-2 text-sm text-white bg-blue-600 rounded-lg hover:bg-blue-700 disabled:opacity-50">
            {mutation.isPending ? '保存中...' : '保存'}
          </button>
        </div>
      </form>
    </Modal>
  );
}

function DeleteModal({ type, target, onClose, onSuccess }: { type: TabKey; target: Record<string, string> | null; onClose: () => void; onSuccess: () => void }) {
  const toast = useToast();

  const typeNameMap: Record<string, string> = {
    phases: '阶段', tasks: '任务', milestones: '里程碑', documents: '文档', quality: '质量检验', issues: '问题',
  };

  const apiMap: Record<string, (id: string) => Promise<unknown>> = {
    phases: phasesApi.delete,
    tasks: tasksApi.delete,
    milestones: milestonesApi.delete,
    documents: documentsApi.delete,
    quality: qualityApi.delete,
    issues: issuesApi.delete,
  };

  const mutation = useMutation({
    mutationFn: async () => {
      if (!target) return;
      const deleteFn = apiMap[type];
      if (deleteFn) await deleteFn(target.id);
    },
    onSuccess: () => {
      toast.success('删除成功');
      onSuccess();
      onClose();
    },
    onError: (err: Error) => toast.error(err.message),
  });

  return (
    <ConfirmDialog
      open={!!target}
      onClose={onClose}
      onConfirm={() => mutation.mutate()}
      title="确认删除"
      message={`确定要删除${typeNameMap[type] || ''} "${target?.name}" 吗？此操作不可撤销。`}
      confirmText="删除"
      variant="danger"
      loading={mutation.isPending}
    />
  );
}