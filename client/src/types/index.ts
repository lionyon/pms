export interface Project {
  id: string
  name: string
  code: string
  description: string
  vehicle_model: string
  part_category: string
  status: ProjectStatus
  priority: Priority
  start_date: string
  target_date: string
  actual_end_date: string | null
  budget: number
  manager: string
  progress: number
  created_at: string
  updated_at: string
}

export type ProjectStatus = 'planning' | 'in_progress' | 'paused' | 'completed' | 'cancelled'

export interface Phase {
  id: string
  project_id: string
  name: string
  phase_order: number
  description: string
  status: PhaseStatus
  start_date: string | null
  end_date: string | null
  actual_start_date: string | null
  actual_end_date: string | null
  created_at: string
}

export type PhaseStatus = 'pending' | 'in_progress' | 'completed' | 'skipped'

export interface Task {
  id: string
  project_id: string
  phase_id: string | null
  title: string
  description: string
  assignee: string
  status: TaskStatus
  priority: Priority
  start_date: string | null
  due_date: string | null
  completed_at: string | null
  created_at: string
  updated_at: string
}

export type TaskStatus = 'todo' | 'in_progress' | 'review' | 'done'
export type Priority = 'low' | 'normal' | 'high' | 'critical'

export interface Milestone {
  id: string
  project_id: string
  name: string
  description: string
  target_date: string
  actual_date: string | null
  status: MilestoneStatus
  created_at: string
}

export type MilestoneStatus = 'pending' | 'in_progress' | 'completed' | 'delayed'

export interface Supplier {
  id: string
  name: string
  code: string
  contact_person: string
  contact_phone: string
  contact_email: string
  address: string
  qualification: string
  status: string
  created_at: string
  updated_at: string
  role?: string
}

export interface Document {
  id: string
  project_id: string
  name: string
  doc_type: string
  file_url: string
  version: string
  status: string
  uploaded_by: string
  created_at: string
  updated_at: string
}

export interface QualityCheck {
  id: string
  project_id: string
  check_item: string
  check_type: string
  standard: string
  result: string
  status: string
  checked_by: string
  check_date: string | null
  created_at: string
}

export interface Issue {
  id: string
  project_id: string
  task_id: string | null
  title: string
  description: string
  severity: Priority
  status: IssueStatus
  reported_by: string
  assigned_to: string
  resolved_at: string | null
  created_at: string
}

export type IssueStatus = 'open' | 'in_progress' | 'resolved' | 'closed'

export interface ProjectDetail extends Project {
  phases: Phase[]
  tasks: Task[]
  milestones: Milestone[]
  suppliers: Supplier[]
  documents: Document[]
  qualityChecks: QualityCheck[]
  issues: Issue[]
}

export interface DashboardData {
  totalProjects: number
  activeProjects: number
  completedProjects: number
  totalTasks: number
  completedTasks: number
  inProgressTasks: number
  openIssues: number
  criticalIssues: number
  activeSuppliers: number
  taskByStatus: { status: string; count: number }[]
  projectByStatus: { status: string; count: number }[]
  recentProjects: Project[]
  overdueMilestones: (Milestone & { project_name: string })[]
}

export interface ProjectStats {
  totalTasks: number
  completedTasks: number
  totalIssues: number
  openIssues: number
  totalMilestones: number
  completedMilestones: number
}