export type ProjectStatus = 'planning' | 'in_progress' | 'completed' | 'cancelled' | 'paused';
export type ProjectPriority = 'normal' | 'high' | 'critical';
export type PhaseStatus = 'pending' | 'in_progress' | 'completed' | 'skipped';
export type TaskStatus = 'todo' | 'in_progress' | 'in_review' | 'done';
export type TaskPriority = 'normal' | 'high' | 'urgent';
export type MilestoneStatus = 'pending' | 'in_progress' | 'completed' | 'delayed';
export type MilestoneType = 'internal' | 'customer';
export type SupplierStatus = 'active' | 'inactive';
export type DocumentStatus = 'draft' | 'published' | 'archived';
export type CheckType = 'incoming' | 'in_process' | 'final';
export type QualityStatus = 'pending' | 'in_progress' | 'completed';
export type IssueSeverity = 'normal' | 'high' | 'critical';
export type IssueStatus = 'open' | 'in_progress' | 'resolved' | 'closed';
export type UserRole = 'admin' | 'manager' | 'engineer' | 'viewer';
export type UserStatus = 'active' | 'disabled';

export interface User {
  id: string;
  username: string;
  display_name: string;
  email: string;
  phone: string;
  role: UserRole;
  department: string;
  avatar: string;
  status: UserStatus;
  last_login_at: string | null;
  created_at: string;
  updated_at: string;
}

export interface Project {
  id: string;
  name: string;
  code: string;
  description: string;
  vehicle_model: string;
  part_category: string;
  product_type: string;
  customer: string;
  status: ProjectStatus;
  priority: ProjectPriority;
  start_date: string;
  target_date: string;
  actual_end_date: string | null;
  budget: number;
  manager: string;
  progress: number;
  created_by: string;
  updated_by: string | null;
  created_at: string;
  updated_at: string;
}

export interface Phase {
  id: string;
  project_id: string;
  name: string;
  phase_order: number;
  description: string;
  deliverables: string;
  status: PhaseStatus;
  start_date: string | null;
  end_date: string | null;
  actual_start_date: string | null;
  actual_end_date: string | null;
  created_at: string;
}

export interface Task {
  id: string;
  project_id: string;
  phase_id: string | null;
  title: string;
  description: string;
  assignee: string;
  reviewer: string;
  status: TaskStatus;
  priority: TaskPriority;
  start_date: string | null;
  due_date: string | null;
  completed_at: string | null;
  estimated_hours: number;
  actual_hours: number;
  tags: string;
  created_by: string;
  updated_by: string | null;
  created_at: string;
  updated_at: string;
}

export interface Milestone {
  id: string;
  project_id: string;
  name: string;
  description: string;
  milestone_type: MilestoneType;
  target_date: string;
  actual_date: string | null;
  status: MilestoneStatus;
  created_at: string;
}

export interface Supplier {
  id: string;
  name: string;
  code: string;
  contact_person: string;
  contact_phone: string;
  contact_email: string;
  address: string;
  qualification: string;
  scope: string;
  status: SupplierStatus;
  created_by: string;
  created_at: string;
  updated_at: string;
}

export interface Document {
  id: string;
  project_id: string;
  name: string;
  doc_type: string;
  file_url: string;
  file_size: number;
  version: string;
  status: DocumentStatus;
  uploaded_by: string;
  remarks: string;
  created_at: string;
  updated_at: string;
}

export interface QualityCheck {
  id: string;
  project_id: string;
  task_id: string | null;
  check_item: string;
  check_type: CheckType;
  standard: string;
  measurement_method: string;
  result: string;
  is_conforming: number;
  status: QualityStatus;
  checked_by: string;
  check_date: string | null;
  remarks: string;
  created_at: string;
}

export interface Issue {
  id: string;
  project_id: string;
  task_id: string | null;
  title: string;
  description: string;
  root_cause: string;
  solution: string;
  severity: IssueSeverity;
  status: IssueStatus;
  reported_by: string;
  assigned_to: string;
  resolved_at: string | null;
  closed_at: string | null;
  created_at: string;
}

export interface AuditLog {
  id: string;
  user_id: string;
  username: string;
  action: string;
  resource: string;
  resource_id: string;
  details: string;
  ip_address: string;
  created_at: string;
}

export interface DashboardData {
  totalProjects: number;
  completedProjects: number;
  inProgressTasks: number;
  openIssues: number;
  activeSuppliers: number;
  projectStatusDistribution: { status: string; count: number }[];
  taskStatusDistribution: { status: string; count: number }[];
  recentProjects: Project[];
  overdueMilestones: (Milestone & { project_name: string; project_code: string })[] | Milestone[];
}

export interface ProjectDetail extends Project {
  phases: Phase[];
  tasks: Task[];
  milestones: Milestone[];
  suppliers: (Supplier & { role: string })[];
  documents: Document[];
  qualityChecks: QualityCheck[];
  issues: Issue[];
}

export interface PaginationMeta {
  total: number;
  page: number;
  pageSize: number;
  totalPages: number;
  hasMore: boolean;
}

export interface ApiResponse<T> {
  success: boolean;
  code: number;
  message: string;
  data: T;
  meta?: PaginationMeta;
}

export interface ApiError {
  success: false;
  code: number;
  error: string;
  message: string;
}

export interface LoginResponse {
  user: User;
  access_token: string;
  refresh_token: string;
}

export interface ProjectStats {
  totalPhases: number;
  completedPhases: number;
  totalTasks: number;
  completedTasks: number;
  totalMilestones: number;
  completedMilestones: number;
  totalIssues: number;
  openIssues: number;
}

export interface LinkProjectPayload {
  project_id: string;
  supplier_id: string;
  role: string;
}

export type ResourceType = 'project' | 'phase' | 'task' | 'milestone' | 'supplier' | 'document' | 'quality_check' | 'issue' | 'user';