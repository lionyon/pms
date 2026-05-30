const BASE = '/api';

async function request<T>(url: string, options?: RequestInit): Promise<T> {
  const res = await fetch(`${BASE}${url}`, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({ error: '请求失败' }));
    throw new Error(err.error || '请求失败');
  }
  return res.json();
}

export const api = {
  projects: {
    list: (params?: { status?: string; search?: string }) => {
      const sp = new URLSearchParams();
      if (params?.status) sp.set('status', params.status);
      if (params?.search) sp.set('search', params.search);
      const qs = sp.toString();
      return request<any[]>(`/projects${qs ? '?' + qs : ''}`);
    },
    get: (id: string) => request<any>(`/projects/${id}`),
    create: (data: any) => request<any>('/projects', { method: 'POST', body: JSON.stringify(data) }),
    update: (id: string, data: any) => request<any>(`/projects/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    delete: (id: string) => request<any>(`/projects/${id}`, { method: 'DELETE' }),
    stats: (id: string) => request<any>(`/projects/${id}/stats`),
  },
  phases: {
    listByProject: (projectId: string) => request<any[]>(`/phases/project/${projectId}`),
    get: (id: string) => request<any>(`/phases/${id}`),
    create: (data: any) => request<any>('/phases', { method: 'POST', body: JSON.stringify(data) }),
    update: (id: string, data: any) => request<any>(`/phases/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    delete: (id: string) => request<any>(`/phases/${id}`, { method: 'DELETE' }),
    init: (projectId: string) => request<any[]>(`/phases/init/${projectId}`, { method: 'POST' }),
  },
  tasks: {
    listByProject: (projectId: string, params?: { status?: string; priority?: string; phase_id?: string }) => {
      const sp = new URLSearchParams();
      if (params?.status) sp.set('status', params.status);
      if (params?.priority) sp.set('priority', params.priority);
      if (params?.phase_id) sp.set('phase_id', params.phase_id);
      const qs = sp.toString();
      return request<any[]>(`/tasks/project/${projectId}${qs ? '?' + qs : ''}`);
    },
    get: (id: string) => request<any>(`/tasks/${id}`),
    create: (data: any) => request<any>('/tasks', { method: 'POST', body: JSON.stringify(data) }),
    update: (id: string, data: any) => request<any>(`/tasks/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    delete: (id: string) => request<any>(`/tasks/${id}`, { method: 'DELETE' }),
  },
  milestones: {
    listByProject: (projectId: string) => request<any[]>(`/milestones/project/${projectId}`),
    get: (id: string) => request<any>(`/milestones/${id}`),
    create: (data: any) => request<any>('/milestones', { method: 'POST', body: JSON.stringify(data) }),
    update: (id: string, data: any) => request<any>(`/milestones/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    delete: (id: string) => request<any>(`/milestones/${id}`, { method: 'DELETE' }),
  },
  suppliers: {
    list: () => request<any[]>('/suppliers'),
    get: (id: string) => request<any>(`/suppliers/${id}`),
    create: (data: any) => request<any>('/suppliers', { method: 'POST', body: JSON.stringify(data) }),
    update: (id: string, data: any) => request<any>(`/suppliers/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    delete: (id: string) => request<any>(`/suppliers/${id}`, { method: 'DELETE' }),
    link: (projectId: string, supplierId: string, role?: string) =>
      request<any>('/suppliers/link', { method: 'POST', body: JSON.stringify({ project_id: projectId, supplier_id: supplierId, role }) }),
    unlink: (projectId: string, supplierId: string) =>
      request<any>(`/suppliers/link/${projectId}/${supplierId}`, { method: 'DELETE' }),
  },
  documents: {
    listByProject: (projectId: string) => request<any[]>(`/documents/project/${projectId}`),
    get: (id: string) => request<any>(`/documents/${id}`),
    create: (data: any) => request<any>('/documents', { method: 'POST', body: JSON.stringify(data) }),
    update: (id: string, data: any) => request<any>(`/documents/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    delete: (id: string) => request<any>(`/documents/${id}`, { method: 'DELETE' }),
  },
  quality: {
    listByProject: (projectId: string) => request<any[]>(`/quality/project/${projectId}`),
    get: (id: string) => request<any>(`/quality/${id}`),
    create: (data: any) => request<any>('/quality', { method: 'POST', body: JSON.stringify(data) }),
    update: (id: string, data: any) => request<any>(`/quality/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    delete: (id: string) => request<any>(`/quality/${id}`, { method: 'DELETE' }),
  },
  issues: {
    listByProject: (projectId: string, params?: { status?: string; severity?: string }) => {
      const sp = new URLSearchParams();
      if (params?.status) sp.set('status', params.status);
      if (params?.severity) sp.set('severity', params.severity);
      const qs = sp.toString();
      return request<any[]>(`/issues/project/${projectId}${qs ? '?' + qs : ''}`);
    },
    get: (id: string) => request<any>(`/issues/${id}`),
    create: (data: any) => request<any>('/issues', { method: 'POST', body: JSON.stringify(data) }),
    update: (id: string, data: any) => request<any>(`/issues/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    delete: (id: string) => request<any>(`/issues/${id}`, { method: 'DELETE' }),
  },
  dashboard: {
    get: () => request<any>('/dashboard'),
  },
};