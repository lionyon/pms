import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { api } from '../api';
import type { ProjectDetail, Phase, Task, Milestone, Supplier, Document, QualityCheck, Issue } from '../types';
import StatusBadge from '../components/StatusBadge';
import ProgressBar from '../components/ProgressBar';
import Modal, { FormField, FormInput, FormSelect, FormTextarea } from '../components/Modal';

type Tab = 'phases' | 'tasks' | 'milestones' | 'suppliers' | 'documents' | 'quality' | 'issues';

const tabs: { key: Tab; label: string }[] = [
  { key: 'phases', label: '阶段管理' },
  { key: 'tasks', label: '任务管理' },
  { key: 'milestones', label: '里程碑' },
  { key: 'suppliers', label: '供应商' },
  { key: 'documents', label: '文档管理' },
  { key: 'quality', label: '质量检查' },
  { key: 'issues', label: '问题管理' },
];

export default function ProjectDetailPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [project, setProject] = useState<ProjectDetail | null>(null);
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState<Tab>('phases');
  const [showModal, setShowModal] = useState(false);
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [editId, setEditId] = useState<string | null>(null);
  const [form, setForm] = useState<Record<string, string>>({});
  const [supplierList, setSupplierList] = useState<Supplier[]>([]);
  const [phases, setPhases] = useState<Phase[]>([]);

  const loadProject = () => {
    if (!id) return;
    setLoading(true);
    api.projects.get(id).then((data) => {
      setProject(data);
      setPhases(data.phases || []);
    }).finally(() => setLoading(false));
  };

  useEffect(() => { loadProject(); }, [id]);
  useEffect(() => { api.suppliers.list().then(setSupplierList); }, []);

  const openCreateModal = (type: string, defaults: Record<string, string> = {}) => {
    setModalMode('create');
    setEditId(null);
    setForm({ ...defaults });
    setShowModal(true);
  };

  const openEditModal = (type: string, data: any) => {
    setModalMode('edit');
    setEditId(data.id);
    const flatData: Record<string, string> = {};
    Object.entries(data).forEach(([k, v]) => { flatData[k] = v === null || v === undefined ? '' : String(v); });
    setForm(flatData);
    setShowModal(true);
  };

  const initPhases = async () => {
    if (!id || !confirm('将自动初始化标准APQP七个阶段，确定继续吗？')) return;
    const result = await api.phases.init(id);
    setPhases(result);
  };

  const handlePhaseUpdate = async (phaseId: string, status: string) => {
    await api.phases.update(phaseId, { status });
    loadProject();
  };

  const handlePhaseDateUpdate = async (phaseId: string) => {
    const phase = phases.find(p => p.id === phaseId);
    if (!phase) return;
    const startDate = prompt('实际开始日期 (YYYY-MM-DD):', phase.actual_start_date || '');
    const endDate = prompt('实际结束日期 (YYYY-MM-DD):', phase.actual_end_date || '');
    await api.phases.update(phaseId, {
      actual_start_date: startDate || undefined,
      actual_end_date: endDate || undefined,
    });
    loadProject();
  };

  const handleSubmit = async () => {
    if (!id) return;
    const payload = { ...form };
    if (activeTab === 'tasks') {
      if (modalMode === 'create') {
        await api.tasks.create({ ...payload, project_id: id });
      } else if (editId) {
        await api.tasks.update(editId, payload);
      }
    } else if (activeTab === 'milestones') {
      if (modalMode === 'create') {
        await api.milestones.create({ ...payload, project_id: id });
      } else if (editId) {
        await api.milestones.update(editId, payload);
      }
    } else if (activeTab === 'documents') {
      if (modalMode === 'create') {
        await api.documents.create({ ...payload, project_id: id });
      } else if (editId) {
        await api.documents.update(editId, payload);
      }
    } else if (activeTab === 'quality') {
      if (modalMode === 'create') {
        await api.quality.create({ ...payload, project_id: id });
      } else if (editId) {
        await api.quality.update(editId, payload);
      }
    } else if (activeTab === 'issues') {
      if (modalMode === 'create') {
        await api.issues.create({ ...payload, project_id: id });
      } else if (editId) {
        await api.issues.update(editId, payload);
      }
    } else if (activeTab === 'suppliers') {
      if (form.supplier_id) {
        await api.suppliers.link(id, form.supplier_id, form.role);
      }
    }
    setShowModal(false);
    loadProject();
  };

  const handleDelete = async (type: string, itemId: string) => {
    if (!confirm('确定要删除此项吗？')) return;
    if (type === 'task') await api.tasks.delete(itemId);
    else if (type === 'milestone') await api.milestones.delete(itemId);
    else if (type === 'document') await api.documents.delete(itemId);
    else if (type === 'quality') await api.quality.delete(itemId);
    else if (type === 'issue') await api.issues.delete(itemId);
    else if (type === 'supplier') {
      const [pid, sid] = itemId.split('::');
      await api.suppliers.unlink(pid, sid);
    }
    loadProject();
  };

  const setField = (field: string, value: string) => setForm((f) => ({ ...f, [field]: value }));

  const renderModalContent = () => {
    if (activeTab === 'tasks') {
      return (
        <>
          <FormField label="任务标题 *">
            <FormInput value={form.title || ''} onChange={(e) => setField('title', e.target.value)} />
          </FormField>
          <FormField label="描述">
            <FormTextarea rows={3} value={form.description || ''} onChange={(e) => setField('description', e.target.value)} />
          </FormField>
          <FormField label="所属阶段">
            <FormSelect value={form.phase_id || ''} onChange={(e) => setField('phase_id', e.target.value)}>
              <option value="">未分配</option>
              {phases.map((p) => (
                <option key={p.id} value={p.id}>{p.name}</option>
              ))}
            </FormSelect>
          </FormField>
          <div className="grid grid-cols-2 gap-4">
            <FormField label="负责人">
              <FormInput value={form.assignee || ''} onChange={(e) => setField('assignee', e.target.value)} />
            </FormField>
            <FormField label="状态">
              <FormSelect value={form.status || 'todo'} onChange={(e) => setField('status', e.target.value)}>
                <option value="todo">待办</option>
                <option value="in_progress">进行中</option>
                <option value="review">评审中</option>
                <option value="done">已完成</option>
              </FormSelect>
            </FormField>
          </div>
          <div className="grid grid-cols-2 gap-4">
            <FormField label="优先级">
              <FormSelect value={form.priority || 'normal'} onChange={(e) => setField('priority', e.target.value)}>
                <option value="low">低</option>
                <option value="normal">普通</option>
                <option value="high">高</option>
                <option value="critical">紧急</option>
              </FormSelect>
            </FormField>
            <FormField label="截止日期">
              <FormInput type="date" value={form.due_date || ''} onChange={(e) => setField('due_date', e.target.value)} />
            </FormField>
          </div>
        </>
      );
    }
    if (activeTab === 'milestones') {
      return (
        <>
          <FormField label="里程碑名称 *">
            <FormInput value={form.name || ''} onChange={(e) => setField('name', e.target.value)} />
          </FormField>
          <FormField label="描述">
            <FormTextarea rows={3} value={form.description || ''} onChange={(e) => setField('description', e.target.value)} />
          </FormField>
          <FormField label="目标日期 *">
            <FormInput type="date" value={form.target_date || ''} onChange={(e) => setField('target_date', e.target.value)} />
          </FormField>
          <FormField label="状态">
            <FormSelect value={form.status || 'pending'} onChange={(e) => setField('status', e.target.value)}>
              <option value="pending">待开始</option>
              <option value="in_progress">进行中</option>
              <option value="completed">已完成</option>
              <option value="delayed">已延期</option>
            </FormSelect>
          </FormField>
        </>
      );
    }
    if (activeTab === 'suppliers') {
      return (
        <FormField label="选择供应商 *">
          <FormSelect value={form.supplier_id || ''} onChange={(e) => setField('supplier_id', e.target.value)}>
            <option value="">请选择</option>
            {supplierList
              .filter((s) => !project?.suppliers?.some((ps) => ps.id === s.id))
              .map((s) => (
                <option key={s.id} value={s.id}>{s.name} ({s.code})</option>
              ))}
          </FormSelect>
          <FormField label="供应角色">
            <FormInput value={form.role || ''} onChange={(e) => setField('role', e.target.value)} placeholder="如：一级供应商、原材料供应商" />
          </FormField>
        </FormField>
      );
    }
    if (activeTab === 'documents') {
      return (
        <>
          <FormField label="文档名称 *">
            <FormInput value={form.name || ''} onChange={(e) => setField('name', e.target.value)} />
          </FormField>
          <div className="grid grid-cols-2 gap-4">
            <FormField label="文档类型">
              <FormSelect value={form.doc_type || ''} onChange={(e) => setField('doc_type', e.target.value)}>
                <option value="">选择类型</option>
                <option value="DFMEA">DFMEA</option>
                <option value="PFMEA">PFMEA</option>
                <option value="图纸">图纸</option>
                <option value="BOM">BOM</option>
                <option value="控制计划">控制计划</option>
                <option value="PPAP">PPAP</option>
                <option value="试验报告">试验报告</option>
                <option value="其他">其他</option>
              </FormSelect>
            </FormField>
            <FormField label="版本">
              <FormInput value={form.version || '1.0'} onChange={(e) => setField('version', e.target.value)} />
            </FormField>
          </div>
          <FormField label="状态">
            <FormSelect value={form.status || 'draft'} onChange={(e) => setField('status', e.target.value)}>
              <option value="draft">草稿</option>
              <option value="review">评审中</option>
              <option value="approved">已批准</option>
              <option value="obsolete">已废弃</option>
            </FormSelect>
          </FormField>
        </>
      );
    }
    if (activeTab === 'quality') {
      return (
        <>
          <FormField label="检查项 *">
            <FormInput value={form.check_item || ''} onChange={(e) => setField('check_item', e.target.value)} />
          </FormField>
          <div className="grid grid-cols-2 gap-4">
            <FormField label="检查类型">
              <FormSelect value={form.check_type || 'incoming'} onChange={(e) => setField('check_type', e.target.value)}>
                <option value="incoming">来料检验</option>
                <option value="process">过程检验</option>
                <option value="final">最终检验</option>
                <option value="shipment">出货检验</option>
              </FormSelect>
            </FormField>
            <FormField label="状态">
              <FormSelect value={form.status || 'pending'} onChange={(e) => setField('status', e.target.value)}>
                <option value="pending">待检</option>
                <option value="passed">合格</option>
                <option value="failed">不合格</option>
              </FormSelect>
            </FormField>
          </div>
          <FormField label="检验标准">
            <FormTextarea rows={2} value={form.standard || ''} onChange={(e) => setField('standard', e.target.value)} />
          </FormField>
          <div className="grid grid-cols-2 gap-4">
            <FormField label="检验结果">
              <FormInput value={form.result || ''} onChange={(e) => setField('result', e.target.value)} />
            </FormField>
            <FormField label="检验人">
              <FormInput value={form.checked_by || ''} onChange={(e) => setField('checked_by', e.target.value)} />
            </FormField>
          </div>
        </>
      );
    }
    if (activeTab === 'issues') {
      return (
        <>
          <FormField label="问题标题 *">
            <FormInput value={form.title || ''} onChange={(e) => setField('title', e.target.value)} />
          </FormField>
          <FormField label="描述">
            <FormTextarea rows={3} value={form.description || ''} onChange={(e) => setField('description', e.target.value)} />
          </FormField>
          <div className="grid grid-cols-2 gap-4">
            <FormField label="严重程度">
              <FormSelect value={form.severity || 'normal'} onChange={(e) => setField('severity', e.target.value)}>
                <option value="low">低</option>
                <option value="normal">普通</option>
                <option value="high">高</option>
                <option value="critical">紧急</option>
              </FormSelect>
            </FormField>
            <FormField label="状态">
              <FormSelect value={form.status || 'open'} onChange={(e) => setField('status', e.target.value)}>
                <option value="open">未解决</option>
                <option value="in_progress">处理中</option>
                <option value="resolved">已解决</option>
                <option value="closed">已关闭</option>
              </FormSelect>
            </FormField>
          </div>
          <FormField label="指派给">
            <FormInput value={form.assigned_to || ''} onChange={(e) => setField('assigned_to', e.target.value)} />
          </FormField>
        </>
      );
    }
    return null;
  };

  if (loading || !project) {
    return <div className="flex items-center justify-center h-64 text-gray-400">加载中...</div>;
  }

  return (
    <div>
      <div className="flex items-center gap-2 mb-2">
        <button onClick={() => navigate('/projects')} className="text-blue-600 hover:text-blue-800 text-sm">&larr; 返回列表</button>
      </div>

      <div className="bg-white rounded-xl shadow-sm border p-6 mb-6">
        <div className="flex items-start justify-between">
          <div>
            <h1 className="text-xl font-bold text-gray-800">{project.name}</h1>
            <p className="text-sm text-gray-500 mt-1">{project.code} · {project.vehicle_model || '未指定车型'} / {project.part_category || '未分类'}</p>
            <p className="text-sm text-gray-400 mt-2">{project.description}</p>
          </div>
          <div className="text-right flex-shrink-0">
            <StatusBadge status={project.status} />
            <p className="text-sm text-gray-500 mt-2">负责人: {project.manager || '-'}</p>
            <p className="text-sm text-gray-500">{project.start_date} → {project.target_date}</p>
          </div>
        </div>
        <div className="mt-4">
          <div className="flex items-center gap-3">
            <span className="text-sm text-gray-500">项目进度</span>
            <div className="flex-1 max-w-md">
              <ProgressBar value={project.progress} />
            </div>
            <span className="text-sm font-medium text-gray-700">{project.progress}%</span>
          </div>
        </div>
      </div>

      <div className="bg-white rounded-xl shadow-sm border">
        <div className="border-b">
          <nav className="flex overflow-x-auto">
            {tabs.map((tab) => (
              <button
                key={tab.key}
                onClick={() => setActiveTab(tab.key)}
                className={`px-4 py-3 text-sm font-medium whitespace-nowrap border-b-2 transition-colors ${
                  activeTab === tab.key
                    ? 'border-blue-600 text-blue-600'
                    : 'border-transparent text-gray-500 hover:text-gray-700'
                }`}
              >
                {tab.label}
                {tab.key === 'tasks' && project.tasks && (
                  <span className="ml-1.5 text-xs bg-gray-100 text-gray-600 px-1.5 py-0.5 rounded">
                    {project.tasks.length}
                  </span>
                )}
                {tab.key === 'issues' && project.issues && (
                  <span className="ml-1.5 text-xs bg-red-100 text-red-600 px-1.5 py-0.5 rounded">
                    {project.issues.filter((i: Issue) => i.status === 'open').length}
                  </span>
                )}
              </button>
            ))}
          </nav>
        </div>

        <div className="p-6">
          {activeTab === 'phases' && (
            <div>
              <div className="flex items-center justify-between mb-4">
                <h3 className="font-semibold text-gray-800">APQP 阶段管理</h3>
                {phases.length === 0 ? (
                  <button onClick={initPhases} className="px-3 py-1.5 bg-green-600 text-white rounded-lg text-sm hover:bg-green-700">
                    初始化标准阶段
                  </button>
                ) : (
                  <span className="text-xs text-gray-400">{phases.filter((p) => p.status === 'completed').length}/{phases.length} 已完成</span>
                )}
              </div>
              {phases.length === 0 ? (
                <p className="text-gray-400 text-sm">尚未初始化阶段，请点击"初始化标准阶段"自动创建 APQP 七个阶段</p>
              ) : (
                <div className="space-y-3">
                  {phases.map((phase, idx) => (
                    <div key={phase.id} className={`border rounded-lg p-4 ${phase.status === 'completed' ? 'border-green-200 bg-green-50/30' : phase.status === 'in_progress' ? 'border-blue-200 bg-blue-50/30' : 'border-gray-200'}`}>
                      <div className="flex items-center justify-between">
                        <div className="flex items-center gap-3">
                          <span className="w-8 h-8 rounded-full bg-blue-600 text-white flex items-center justify-center text-sm font-bold">
                            {idx + 1}
                          </span>
                          <div>
                            <h4 className="font-medium text-gray-800">{phase.name}</h4>
                            <p className="text-xs text-gray-500">{phase.description}</p>
                          </div>
                        </div>
                        <div className="flex items-center gap-3">
                          <StatusBadge status={phase.status} />
                          <select
                            value={phase.status}
                            onChange={(e) => handlePhaseUpdate(phase.id, e.target.value)}
                            className="text-xs border rounded px-2 py-1 outline-none"
                          >
                            <option value="pending">待开始</option>
                            <option value="in_progress">进行中</option>
                            <option value="completed">已完成</option>
                            <option value="skipped">跳过</option>
                          </select>
                          <button
                            onClick={() => handlePhaseDateUpdate(phase.id)}
                            className="text-xs text-blue-600 hover:text-blue-800"
                          >
                            记录日期
                          </button>
                        </div>
                      </div>
                      {(phase.actual_start_date || phase.actual_end_date) && (
                        <div className="mt-2 text-xs text-gray-500">
                          {phase.actual_start_date && <span>实际开始: {phase.actual_start_date}</span>}
                          {phase.actual_start_date && phase.actual_end_date && <span className="mx-2">→</span>}
                          {phase.actual_end_date && <span>实际完成: {phase.actual_end_date}</span>}
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {activeTab === 'tasks' && (
            <div>
              <div className="flex items-center justify-between mb-4">
                <h3 className="font-semibold text-gray-800">任务列表</h3>
                <button onClick={() => openCreateModal('task', { status: 'todo', priority: 'normal' })} className="px-3 py-1.5 bg-blue-600 text-white rounded-lg text-sm hover:bg-blue-700">
                  + 新建任务
                </button>
              </div>
              {(!project.tasks || project.tasks.length === 0) ? (
                <p className="text-gray-400 text-sm">暂无任务</p>
              ) : (
                <div className="space-y-2">
                  {project.tasks.map((task: Task) => (
                    <div key={task.id} className="flex items-center justify-between border rounded-lg p-3 hover:bg-gray-50">
                      <div className="flex-1">
                        <div className="flex items-center gap-2">
                          <StatusBadge status={task.status} />
                          <span className="font-medium text-sm text-gray-800">{task.title}</span>
                          <StatusBadge status={task.priority} />
                        </div>
                        <p className="text-xs text-gray-400 mt-1">
                          {task.assignee && `负责人: ${task.assignee} · `}
                          {task.due_date && `截止: ${task.due_date}`}
                          {task.phase_id && ` · ${phases.find((p) => p.id === task.phase_id)?.name || ''}`}
                        </p>
                      </div>
                      <div className="flex items-center gap-2">
                        <button onClick={() => openEditModal('task', task)} className="text-xs text-blue-600 hover:text-blue-800">编辑</button>
                        <button onClick={() => handleDelete('task', task.id)} className="text-xs text-red-500 hover:text-red-700">删除</button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {activeTab === 'milestones' && (
            <div>
              <div className="flex items-center justify-between mb-4">
                <h3 className="font-semibold text-gray-800">里程碑</h3>
                <button onClick={() => openCreateModal('milestone', { status: 'pending' })} className="px-3 py-1.5 bg-blue-600 text-white rounded-lg text-sm hover:bg-blue-700">
                  + 新建里程碑
                </button>
              </div>
              {(!project.milestones || project.milestones.length === 0) ? (
                <p className="text-gray-400 text-sm">暂无里程碑</p>
              ) : (
                <div className="space-y-2">
                  {project.milestones.map((m: Milestone) => (
                    <div key={m.id} className="flex items-center justify-between border rounded-lg p-3 hover:bg-gray-50">
                      <div className="flex-1">
                        <div className="flex items-center gap-2">
                          <StatusBadge status={m.status} />
                          <span className="font-medium text-sm text-gray-800">{m.name}</span>
                        </div>
                        <p className="text-xs text-gray-400 mt-1">
                          目标: {m.target_date}
                          {m.actual_date && ` · 实际: ${m.actual_date}`}
                        </p>
                      </div>
                      <div className="flex items-center gap-2">
                        <button onClick={() => openEditModal('milestone', m)} className="text-xs text-blue-600 hover:text-blue-800">编辑</button>
                        <button onClick={() => handleDelete('milestone', m.id)} className="text-xs text-red-500 hover:text-red-700">删除</button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {activeTab === 'suppliers' && (
            <div>
              <div className="flex items-center justify-between mb-4">
                <h3 className="font-semibold text-gray-800">关联供应商</h3>
                <button
                  onClick={() => openCreateModal('supplier')}
                  disabled={supplierList.filter((s) => !project?.suppliers?.some((ps) => ps.id === s.id)).length === 0}
                  className="px-3 py-1.5 bg-blue-600 text-white rounded-lg text-sm hover:bg-blue-700 disabled:opacity-50"
                >
                  + 关联供应商
                </button>
              </div>
              {(!project.suppliers || project.suppliers.length === 0) ? (
                <p className="text-gray-400 text-sm">暂未关联供应商</p>
              ) : (
                <div className="space-y-2">
                  {project.suppliers.map((s: Supplier) => (
                    <div key={s.id} className="flex items-center justify-between border rounded-lg p-3 hover:bg-gray-50">
                      <div>
                        <span className="font-medium text-sm text-gray-800">{s.name}</span>
                        <span className="text-xs text-gray-400 ml-2">{s.code}</span>
                        {s.role && <span className="text-xs text-blue-600 ml-2">({s.role})</span>}
                      </div>
                      <button
                        onClick={() => handleDelete('supplier', `${project.id}::${s.id}`)}
                        className="text-xs text-red-500 hover:text-red-700"
                      >
                        取消关联
                      </button>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {activeTab === 'documents' && (
            <div>
              <div className="flex items-center justify-between mb-4">
                <h3 className="font-semibold text-gray-800">文档管理</h3>
                <button onClick={() => openCreateModal('document', { status: 'draft', version: '1.0' })} className="px-3 py-1.5 bg-blue-600 text-white rounded-lg text-sm hover:bg-blue-700">
                  + 新建文档
                </button>
              </div>
              {(!project.documents || project.documents.length === 0) ? (
                <p className="text-gray-400 text-sm">暂无文档</p>
              ) : (
                <div className="space-y-2">
                  {project.documents.map((d: Document) => (
                    <div key={d.id} className="flex items-center justify-between border rounded-lg p-3 hover:bg-gray-50">
                      <div className="flex-1">
                        <div className="flex items-center gap-2">
                          <StatusBadge status={d.status} />
                          <span className="font-medium text-sm text-gray-800">{d.name}</span>
                          <span className="text-xs bg-gray-100 text-gray-600 px-1.5 py-0.5 rounded">{d.doc_type}</span>
                          <span className="text-xs text-gray-400">v{d.version}</span>
                        </div>
                      </div>
                      <div className="flex items-center gap-2">
                        <button onClick={() => openEditModal('document', d)} className="text-xs text-blue-600 hover:text-blue-800">编辑</button>
                        <button onClick={() => handleDelete('document', d.id)} className="text-xs text-red-500 hover:text-red-700">删除</button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {activeTab === 'quality' && (
            <div>
              <div className="flex items-center justify-between mb-4">
                <h3 className="font-semibold text-gray-800">质量检查</h3>
                <button onClick={() => openCreateModal('quality', { check_type: 'incoming', status: 'pending' })} className="px-3 py-1.5 bg-blue-600 text-white rounded-lg text-sm hover:bg-blue-700">
                  + 新建检查
                </button>
              </div>
              {(!project.qualityChecks || project.qualityChecks.length === 0) ? (
                <p className="text-gray-400 text-sm">暂无质量检查记录</p>
              ) : (
                <div className="space-y-2">
                  {project.qualityChecks.map((q: QualityCheck) => (
                    <div key={q.id} className="flex items-center justify-between border rounded-lg p-3 hover:bg-gray-50">
                      <div className="flex-1">
                        <div className="flex items-center gap-2">
                          <StatusBadge status={q.status === 'passed' ? 'completed' : q.status === 'failed' ? 'cancelled' : q.status} />
                          <span className="font-medium text-sm text-gray-800">{q.check_item}</span>
                          <span className="text-xs text-gray-400">[
                            {q.check_type === 'incoming' ? '来料' : q.check_type === 'process' ? '过程' : q.check_type === 'final' ? '最终' : '出货'}
                          ]</span>
                        </div>
                        <p className="text-xs text-gray-400 mt-1">
                          {q.checked_by && `检验人: ${q.checked_by} · `}
                          {q.check_date && `${q.check_date} · `}
                          {q.result && `结果: ${q.result}`}
                        </p>
                      </div>
                      <div className="flex items-center gap-2">
                        <button onClick={() => openEditModal('quality', q)} className="text-xs text-blue-600 hover:text-blue-800">编辑</button>
                        <button onClick={() => handleDelete('quality', q.id)} className="text-xs text-red-500 hover:text-red-700">删除</button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {activeTab === 'issues' && (
            <div>
              <div className="flex items-center justify-between mb-4">
                <h3 className="font-semibold text-gray-800">问题管理</h3>
                <button onClick={() => openCreateModal('issue', { severity: 'normal', status: 'open' })} className="px-3 py-1.5 bg-blue-600 text-white rounded-lg text-sm hover:bg-blue-700">
                  + 新建问题
                </button>
              </div>
              {(!project.issues || project.issues.length === 0) ? (
                <p className="text-gray-400 text-sm">暂无问题记录</p>
              ) : (
                <div className="space-y-2">
                  {project.issues.map((iss: Issue) => (
                    <div key={iss.id} className="flex items-center justify-between border rounded-lg p-3 hover:bg-gray-50">
                      <div className="flex-1">
                        <div className="flex items-center gap-2">
                          <StatusBadge status={iss.status} />
                          <StatusBadge status={iss.severity} />
                          <span className="font-medium text-sm text-gray-800">{iss.title}</span>
                        </div>
                        <p className="text-xs text-gray-400 mt-1">
                          {iss.assigned_to && `指派: ${iss.assigned_to} · `}
                          {iss.resolved_at && `解决于: ${iss.resolved_at}`}
                        </p>
                      </div>
                      <div className="flex items-center gap-2">
                        <button onClick={() => openEditModal('issue', iss)} className="text-xs text-blue-600 hover:text-blue-800">编辑</button>
                        <button onClick={() => handleDelete('issue', iss.id)} className="text-xs text-red-500 hover:text-red-700">删除</button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}
        </div>
      </div>

      <Modal
        open={showModal}
        onClose={() => setShowModal(false)}
        title={
          modalMode === 'create'
            ? `新建${tabs.find((t) => t.key === activeTab)?.label || ''}`
            : `编辑${tabs.find((t) => t.key === activeTab)?.label || ''}`
        }
      >
        {renderModalContent()}
        <div className="flex justify-end gap-3 mt-6">
          <button onClick={() => setShowModal(false)} className="px-4 py-2 text-sm text-gray-600 border border-gray-300 rounded-lg hover:bg-gray-50">
            取消
          </button>
          <button onClick={handleSubmit} className="px-4 py-2 text-sm bg-blue-600 text-white rounded-lg hover:bg-blue-700">
            {modalMode === 'create' ? '创建' : '保存'}
          </button>
        </div>
      </Modal>
    </div>
  );
}