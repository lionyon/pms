import { useEffect, useState } from 'react';
import { api } from '../api';
import type { Supplier } from '../types';
import StatusBadge from '../components/StatusBadge';
import Modal, { FormField, FormInput, FormSelect } from '../components/Modal';

const defaultForm = {
  name: '', code: '', contact_person: '', contact_phone: '',
  contact_email: '', address: '', qualification: '', status: 'active',
};

export default function Suppliers() {
  const [suppliers, setSuppliers] = useState<Supplier[]>([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [editingId, setEditingId] = useState<string | null>(null);
  const [form, setForm] = useState(defaultForm);
  const [search, setSearch] = useState('');

  const loadSuppliers = () => {
    setLoading(true);
    api.suppliers.list().then(setSuppliers).finally(() => setLoading(false));
  };

  useEffect(() => { loadSuppliers(); }, []);

  const filtered = suppliers.filter((s) => {
    if (!search) return true;
    const q = search.toLowerCase();
    return s.name.toLowerCase().includes(q) || s.code.toLowerCase().includes(q) || s.contact_person.toLowerCase().includes(q);
  });

  const openCreate = () => {
    setEditingId(null);
    setForm(defaultForm);
    setShowModal(true);
  };

  const openEdit = (s: Supplier) => {
    setEditingId(s.id);
    setForm({
      name: s.name, code: s.code, contact_person: s.contact_person || '',
      contact_phone: s.contact_phone || '', contact_email: s.contact_email || '',
      address: s.address || '', qualification: s.qualification || '', status: s.status,
    });
    setShowModal(true);
  };

  const handleSubmit = async () => {
    if (editingId) {
      await api.suppliers.update(editingId, form);
    } else {
      await api.suppliers.create(form);
    }
    setShowModal(false);
    loadSuppliers();
  };

  const handleDelete = async (id: string) => {
    if (!confirm('确定要删除此供应商吗？')) return;
    await api.suppliers.delete(id);
    loadSuppliers();
  };

  const setField = (field: string, value: string) => setForm((f) => ({ ...f, [field]: value }));

  return (
    <div>
      <div className="flex items-center justify-between mb-6">
        <h2 className="text-2xl font-bold text-gray-800">🏭 供应商管理</h2>
        <button
          onClick={openCreate}
          className="px-4 py-2 bg-blue-600 text-white rounded-lg text-sm font-medium hover:bg-blue-700 transition-colors"
        >
          + 新建供应商
        </button>
      </div>

      <div className="mb-4">
        <input
          type="text"
          placeholder="搜索供应商名称/编号/联系人..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className="w-full md:w-80 px-4 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none"
        />
      </div>

      {loading ? (
        <div className="text-center py-12 text-gray-400">加载中...</div>
      ) : filtered.length === 0 ? (
        <div className="text-center py-12 bg-white rounded-xl border text-gray-400">
          {suppliers.length === 0 ? '暂无供应商，点击"新建供应商"开始添加' : '未找到匹配的供应商'}
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {filtered.map((s) => (
            <div key={s.id} className="bg-white rounded-xl shadow-sm border p-5 hover:shadow-md transition-shadow">
              <div className="flex items-start justify-between mb-3">
                <div>
                  <h3 className="font-semibold text-gray-800">{s.name}</h3>
                  <p className="text-xs text-gray-400">{s.code}</p>
                </div>
                <StatusBadge status={s.status} />
              </div>
              <div className="space-y-1.5 text-sm text-gray-600">
                {s.contact_person && (
                  <p className="flex items-center gap-2">
                    <span className="text-gray-400">👤</span> {s.contact_person}
                    {s.contact_phone && <span className="text-gray-400 ml-2">{s.contact_phone}</span>}
                  </p>
                )}
                {s.contact_email && (
                  <p className="flex items-center gap-2">
                    <span className="text-gray-400">📧</span> {s.contact_email}
                  </p>
                )}
                {s.address && (
                  <p className="flex items-center gap-2">
                    <span className="text-gray-400">📍</span> {s.address}
                  </p>
                )}
                {s.qualification && (
                  <p className="flex items-center gap-2">
                    <span className="text-gray-400">📜</span> {s.qualification}
                  </p>
                )}
              </div>
              <div className="flex gap-2 mt-4 pt-3 border-t">
                <button
                  onClick={() => openEdit(s)}
                  className="flex-1 py-1.5 text-sm text-blue-600 border border-blue-200 rounded-lg hover:bg-blue-50"
                >
                  编辑
                </button>
                <button
                  onClick={() => handleDelete(s.id)}
                  className="flex-1 py-1.5 text-sm text-red-500 border border-red-200 rounded-lg hover:bg-red-50"
                >
                  删除
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      <Modal open={showModal} onClose={() => setShowModal(false)} title={editingId ? '编辑供应商' : '新建供应商'}>
        <FormField label="供应商名称 *">
          <FormInput value={form.name} onChange={(e) => setField('name', e.target.value)} placeholder="供应商公司名称" />
        </FormField>
        <FormField label="供应商编号 *">
          <FormInput value={form.code} onChange={(e) => setField('code', e.target.value)} placeholder="例如：SUP-001" />
        </FormField>
        <div className="grid grid-cols-2 gap-4">
          <FormField label="联系人">
            <FormInput value={form.contact_person} onChange={(e) => setField('contact_person', e.target.value)} />
          </FormField>
          <FormField label="联系电话">
            <FormInput value={form.contact_phone} onChange={(e) => setField('contact_phone', e.target.value)} />
          </FormField>
        </div>
        <FormField label="联系邮箱">
          <FormInput value={form.contact_email} onChange={(e) => setField('contact_email', e.target.value)} type="email" />
        </FormField>
        <FormField label="地址">
          <FormInput value={form.address} onChange={(e) => setField('address', e.target.value)} />
        </FormField>
        <div className="grid grid-cols-2 gap-4">
          <FormField label="资质等级">
            <FormSelect value={form.qualification} onChange={(e) => setField('qualification', e.target.value)}>
              <option value="">请选择</option>
              <option value="A级">A级 - 优秀</option>
              <option value="B级">B级 - 良好</option>
              <option value="C级">C级 - 合格</option>
              <option value="待评估">待评估</option>
            </FormSelect>
          </FormField>
          <FormField label="状态">
            <FormSelect value={form.status} onChange={(e) => setField('status', e.target.value)}>
              <option value="active">活跃</option>
              <option value="inactive">停用</option>
            </FormSelect>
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