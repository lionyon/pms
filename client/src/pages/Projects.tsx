import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api';
import type { Project } from '../types';
import StatusBadge from '../components/StatusBadge';
import ProgressBar from '../components/ProgressBar';
import Modal, { FormField, FormInput, FormSelect, FormTextarea } from '../components/Modal';

const defaultForm = {
  name: '', code: '', description: '', vehicle_model: '', part_category: '',
  start_date: '', target_date: '', budget: '0', manager: '',
  status: 'planning', priority: 'normal',
};

export default function Projects() {
  const [projects, setProjects] = useState<Project[]>([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [editingId, setEditingId] = useState<string | null>(null);
  const [form, setForm] = useState(defaultForm);
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const navigate = useNavigate();

  const loadProjects = () => {
    setLoading(true);
    api.projects.list({ search: search || undefined, status: statusFilter || undefined })
      .then(setProjects).finally(() => setLoading(false));
  };

  useEffect(() => { loadProjects(); }, [search, statusFilter]);

  const openCreate = () => {
    setEditingId(null);
    setForm(defaultForm);
    setShowModal(true);
  };

  const openEdit = (p: Project) => {
    setEditingId(p.id);
    setForm({
      name: p.name, code: p.code, description: p.description || '',
      vehicle_model: p.vehicle_model || '', part_category: p.part_category || '',
      start_date: p.start_date || '', target_date: p.target_date || '',
      budget: String(p.budget || 0), manager: p.manager || '',
      status: p.status, priority: p.priority,
    });
    setShowModal(true);
  };

  const handleSubmit = async () => {
    const payload = {
      ...form,
      budget: parseFloat(form.budget) || 0,
    };
    if (editingId) {
      await api.projects.update(editingId, payload);
    } else {
      await api.projects.create(payload);
    }
    setShowModal(false);
    loadProjects();
  };

  const handleDelete = async (id: string) => {
    if (!confirm('确定要删除此项目吗？')) return;
    await api.projects.delete(id);
    loadProjects();
  };

  const setField = (field: string, value: string) => setForm((f) => ({ ...f, [field]: value }));

  return (
    <div>
      <div className="flex items-center justify-between mb-6">
        <h2 className="text-2xl font-bold text-gray-800">📋 项目管理</h2>
        <button
          onClick={openCreate}
          className="px-4 py-2 bg-blue-600 text-white rounded-lg text-sm font-medium hover:bg-blue-700 transition-colors"
        >
          + 新建项目
        </button>
      </div>

      <div className="flex gap-3 mb-4">
        <input
          type="text"
          placeholder="搜索项目名称/编号/车型/配件..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className="flex-1 px-4 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none"
        />
        <select
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value)}
          className="px-4 py-2 border border-gray-300 rounded-lg text-sm bg-white outline-none"
        >
          <option value="">全部状态</option>
          <option value="planning">规划中</option>
          <option value="in_progress">进行中</option>
          <option value="paused">已暂停</option>
          <option value="completed">已完成</option>
          <option value="cancelled">已取消</option>
        </select>
      </div>

      {loading ? (
        <div className="text-center py-12 text-gray-400">加载中...</div>
      ) : projects.length === 0 ? (
        <div className="text-center py-12 bg-white rounded-xl border text-gray-400">
          暂无项目，点击"新建项目"开始创建
        </div>
      ) : (
        <div className="bg-white rounded-xl shadow-sm border overflow-hidden">
          <table className="w-full">
            <thead className="bg-gray-50 border-b">
              <tr>
                <th className="text-left px-4 py-3 text-xs font-medium text-gray-500 uppercase">项目信息</th>
                <th className="text-left px-4 py-3 text-xs font-medium text-gray-500 uppercase">车型 / 配件</th>
                <th className="text-left px-4 py-3 text-xs font-medium text-gray-500 uppercase">进度</th>
                <th className="text-left px-4 py-3 text-xs font-medium text-gray-500 uppercase">状态</th>
                <th className="text-left px-4 py-3 text-xs font-medium text-gray-500 uppercase">负责人</th>
                <th className="text-left px-4 py-3 text-xs font-medium text-gray-500 uppercase">目标日期</th>
                <th className="text-right px-4 py-3 text-xs font-medium text-gray-500 uppercase">操作</th>
              </tr>
            </thead>
            <tbody className="divide-y">
              {projects.map((p) => (
                <tr key={p.id} className="hover:bg-gray-50 cursor-pointer" onClick={() => navigate(`/projects/${p.id}`)}>
                  <td className="px-4 py-3">
                    <p className="font-medium text-gray-800 text-sm">{p.name}</p>
                    <p className="text-xs text-gray-400">{p.code}</p>
                  </td>
                  <td className="px-4 py-3 text-sm text-gray-600">
                    {p.vehicle_model || p.part_category ? `${p.vehicle_model} / ${p.part_category}` : '-'}
                  </td>
                  <td className="px-4 py-3">
                    <div className="w-24">
                      <ProgressBar value={p.progress} size="sm" />
                    </div>
                    <span className="text-xs text-gray-500">{p.progress}%</span>
                  </td>
                  <td className="px-4 py-3"><StatusBadge status={p.status} /></td>
                  <td className="px-4 py-3 text-sm text-gray-600">{p.manager || '-'}</td>
                  <td className="px-4 py-3 text-sm text-gray-600">{p.target_date || '-'}</td>
                  <td className="px-4 py-3 text-right" onClick={(e) => e.stopPropagation()}>
                    <button
                      onClick={() => openEdit(p)}
                      className="text-blue-600 hover:text-blue-800 text-sm mr-3"
                    >
                      编辑
                    </button>
                    <button
                      onClick={() => handleDelete(p.id)}
                      className="text-red-500 hover:text-red-700 text-sm"
                    >
                      删除
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <Modal open={showModal} onClose={() => setShowModal(false)} title={editingId ? '编辑项目' : '新建项目'}>
        <FormField label="项目名称 *">
          <FormInput value={form.name} onChange={(e) => setField('name', e.target.value)} placeholder="例如：前保险杠总成开发" />
        </FormField>
        <FormField label="项目编号 *">
          <FormInput value={form.code} onChange={(e) => setField('code', e.target.value)} placeholder="例如：PRJ-2025-001" />
        </FormField>
        <div className="grid grid-cols-2 gap-4">
          <FormField label="车型">
            <FormInput value={form.vehicle_model} onChange={(e) => setField('vehicle_model', e.target.value)} placeholder="例如：Model S" />
          </FormField>
          <FormField label="配件类别">
            <FormInput value={form.part_category} onChange={(e) => setField('part_category', e.target.value)} placeholder="例如：外饰件" />
          </FormField>
        </div>
        <FormField label="描述">
          <FormTextarea rows={3} value={form.description} onChange={(e) => setField('description', e.target.value)} />
        </FormField>
        <div className="grid grid-cols-2 gap-4">
          <FormField label="开始日期 *">
            <FormInput type="date" value={form.start_date} onChange={(e) => setField('start_date', e.target.value)} />
          </FormField>
          <FormField label="目标日期 *">
            <FormInput type="date" value={form.target_date} onChange={(e) => setField('target_date', e.target.value)} />
          </FormField>
        </div>
        <div className="grid grid-cols-2 gap-4">
          <FormField label="状态">
            <FormSelect value={form.status} onChange={(e) => setField('status', e.target.value)}>
              <option value="planning">规划中</option>
              <option value="in_progress">进行中</option>
              <option value="paused">已暂停</option>
              <option value="completed">已完成</option>
              <option value="cancelled">已取消</option>
            </FormSelect>
          </FormField>
          <FormField label="优先级">
            <FormSelect value={form.priority} onChange={(e) => setField('priority', e.target.value)}>
              <option value="low">低</option>
              <option value="normal">普通</option>
              <option value="high">高</option>
              <option value="critical">紧急</option>
            </FormSelect>
          </FormField>
        </div>
        <div className="grid grid-cols-2 gap-4">
          <FormField label="预算 (万元)">
            <FormInput type="number" value={form.budget} onChange={(e) => setField('budget', e.target.value)} />
          </FormField>
          <FormField label="负责人">
            <FormInput value={form.manager} onChange={(e) => setField('manager', e.target.value)} placeholder="负责人姓名" />
          </FormField>
        </div>
        <div className="flex justify-end gap-3 mt-6">
          <button onClick={() => setShowModal(false)} className="px-4 py-2 text-sm text-gray-600 border border-gray-300 rounded-lg hover:bg-gray-50">
            取消
          </button>
          <button onClick={handleSubmit} className="px-4 py-2 text-sm bg-blue-600 text-white rounded-lg hover:bg-blue-700">
            {editingId ? '保存' : '创建'}
          </button>
        </div>
      </Modal>
    </div>
  );
}