const { z } = require('zod');

const severities = ['low', 'normal', 'high', 'critical'];
const issueStatuses = ['open', 'in_progress', 'resolved', 'closed'];

const createIssueSchema = z.object({
  project_id: z.string().min(1, '项目ID不能为空'),
  task_id: z.string().optional().nullable(),
  title: z.string().min(1, '标题不能为空').max(200, '标题不能超过200字符'),
  description: z.string().optional().default(''),
  root_cause: z.string().optional().default(''),
  solution: z.string().optional().default(''),
  severity: z.enum(severities).optional().default('normal'),
  status: z.enum(issueStatuses).optional().default('open'),
  reported_by: z.string().optional().default(''),
  assigned_to: z.string().optional().default(''),
});

const updateIssueSchema = z.object({
  task_id: z.string().optional().nullable(),
  title: z.string().min(1).max(200).optional(),
  description: z.string().optional(),
  root_cause: z.string().optional(),
  solution: z.string().optional(),
  severity: z.enum(severities).optional(),
  status: z.enum(issueStatuses).optional(),
  reported_by: z.string().optional(),
  assigned_to: z.string().optional(),
});

module.exports = { createIssueSchema, updateIssueSchema };