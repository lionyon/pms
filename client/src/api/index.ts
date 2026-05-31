import { api } from './client';
import type {
  Project,
  Phase,
  Task,
  Milestone,
  Supplier,
  Document,
  QualityCheck,
  Issue,
  User,
  AuditLog,
  DashboardData,
  ProjectDetail,
  ProjectStats,
  LoginResponse,
  LinkProjectPayload,
} from '../types';

export const authApi = {
  login: (data: { username: string; password: string }) =>
    api.post<LoginResponse>('/auth/login', data),

  register: (data: {
    username: string;
    password: string;
    display_name: string;
    email?: string;
    phone?: string;
    department?: string;
  }) => api.post<LoginResponse>('/auth/register', data),

  refreshToken: (data: { refresh_token: string }) =>
    api.post<LoginResponse>('/auth/refresh', data),

  logout: () => api.post('/auth/logout'),

  changePassword: (data: { old_password: string; new_password: string }) =>
    api.put('/auth/change-password', data),

  getProfile: () => api.get<User>('/auth/profile'),
};

export const projectsApi = {
  list: (params?: {
    page?: number;
    pageSize?: number;
    search?: string;
    status?: string;
    priority?: string;
  }) => api.get<Project[]>('/projects', params),

  getById: (id: string) => api.get<Project>(`/projects/${id}`),

  getDetailed: (id: string) => api.get<ProjectDetail>(`/projects/${id}/detail`),

  create: (data: Partial<Project>) => api.post<Project>('/projects', data),

  update: (id: string, data: Partial<Project>) =>
    api.put<Project>(`/projects/${id}`, data),

  delete: (id: string) => api.delete(`/projects/${id}`),

  getStats: (id: string) => api.get<ProjectStats>(`/projects/${id}/stats`),
};

export const phasesApi = {
  listByProject: (projectId: string) =>
    api.get<Phase[]>(`/phases/project/${projectId}`),

  create: (data: Partial<Phase>) => api.post<Phase>('/phases', data),

  update: (id: string, data: Partial<Phase>) =>
    api.put<Phase>(`/phases/${id}`, data),

  delete: (id: string) => api.delete(`/phases/${id}`),

  initPhases: (projectId: string) =>
    api.post<Phase[]>(`/phases/init/${projectId}`),
};

export const tasksApi = {
  listByProject: (
    projectId: string,
    params?: {
      status?: string;
      priority?: string;
      phase_id?: string;
      assignee?: string;
    }
  ) => api.get<Task[]>(`/tasks/project/${projectId}`, params),

  create: (data: Partial<Task>) => api.post<Task>('/tasks', data),

  update: (id: string, data: Partial<Task>) =>
    api.put<Task>(`/tasks/${id}`, data),

  delete: (id: string) => api.delete(`/tasks/${id}`),

  getSummary: (projectId: string) =>
    api.get(`/tasks/project/${projectId}/summary`),
};

export const milestonesApi = {
  listByProject: (projectId: string) =>
    api.get<Milestone[]>(`/milestones/project/${projectId}`),

  create: (data: Partial<Milestone>) => api.post<Milestone>('/milestones', data),

  update: (id: string, data: Partial<Milestone>) =>
    api.put<Milestone>(`/milestones/${id}`, data),

  delete: (id: string) => api.delete(`/milestones/${id}`),
};

export const suppliersApi = {
  list: (params?: {
    page?: number;
    pageSize?: number;
    search?: string;
    status?: string;
  }) => api.get<Supplier[]>('/suppliers', params),

  getById: (id: string) => api.get<Supplier>(`/suppliers/${id}`),

  create: (data: Partial<Supplier>) => api.post<Supplier>('/suppliers', data),

  update: (id: string, data: Partial<Supplier>) =>
    api.put<Supplier>(`/suppliers/${id}`, data),

  delete: (id: string) => api.delete(`/suppliers/${id}`),

  link: (data: LinkProjectPayload) => api.post('/suppliers/link', data),

  unlink: (projectId: string, supplierId: string) =>
    api.delete(`/suppliers/link/${projectId}/${supplierId}`),
};

export const documentsApi = {
  listByProject: (projectId: string) =>
    api.get<Document[]>(`/documents/project/${projectId}`),

  create: (data: Partial<Document>) => api.post<Document>('/documents', data),

  update: (id: string, data: Partial<Document>) =>
    api.put<Document>(`/documents/${id}`, data),

  delete: (id: string) => api.delete(`/documents/${id}`),
};

export const qualityApi = {
  listByProject: (projectId: string) =>
    api.get<QualityCheck[]>(`/quality/project/${projectId}`),

  create: (data: Partial<QualityCheck>) =>
    api.post<QualityCheck>('/quality', data),

  update: (id: string, data: Partial<QualityCheck>) =>
    api.put<QualityCheck>(`/quality/${id}`, data),

  delete: (id: string) => api.delete(`/quality/${id}`),
};

export const issuesApi = {
  listByProject: (projectId: string) =>
    api.get<Issue[]>(`/issues/project/${projectId}`),

  create: (data: Partial<Issue>) => api.post<Issue>('/issues', data),

  update: (id: string, data: Partial<Issue>) =>
    api.put<Issue>(`/issues/${id}`, data),

  delete: (id: string) => api.delete(`/issues/${id}`),
};

export const usersApi = {
  list: (params?: { page?: number; pageSize?: number; search?: string }) =>
    api.get<User[]>('/users', params),

  update: (id: string, data: Partial<User>) =>
    api.put<User>(`/users/${id}`, data),

  updateStatus: (id: string, status: string) =>
    api.patch(`/users/${id}/status`, { status }),
};

export const dashboardApi = {
  getStats: () => api.get<DashboardData>('/dashboard'),
};

export const auditApi = {
  list: (params?: {
    page?: number;
    pageSize?: number;
    resource?: string;
    action?: string;
  }) => api.get<AuditLog[]>('/audit', params),
};

export const healthApi = {
  check: () => api.get('/health'),
};