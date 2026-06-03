const { z } = require('zod');

const taskStatuses = ['todo', 'in_progress', 'review', 'done'];
const taskPriorities = ['low', 'normal', 'high', 'critical'];

const createTaskSchema = z.object({
  project_id: z.string().min(1, '项目ID不能为空'),
  phase_id: z.string().optional().nullable(),
  title: z.string().min(1, '标题不能为空').max(200, '标题不能超过200字符'),
  description: z.string().optional().default(''),
  assignee: z.string().optional().default(''),
  reviewer: z.string().optional().default(''),
  status: z.enum(taskStatuses).optional().default('todo'),
  priority: z.enum(taskPriorities).optional().default('normal'),
  start_date: z.string().optional().nullable(),
  due_date: z.string().optional().nullable(),
  estimated_hours: z.number().min(0).optional().default(0),
  actual_hours: z.number().min(0).optional().default(0),
  tags: z.string().optional().default(''),
});

const updateTaskSchema = z.object({
  phase_id: z.string().optional().nullable(),
  title: z.string().min(1, '标题不能为空').max(200, '标题不能超过200字符').optional(),
  description: z.string().optional(),
  assignee: z.string().optional(),
  reviewer: z.string().optional(),
  status: z.enum(taskStatuses).optional(),
  priority: z.enum(taskPriorities).optional(),
  start_date: z.string().optional().nullable(),
  due_date: z.string().optional().nullable(),
  estimated_hours: z.number().min(0).optional(),
  actual_hours: z.number().min(0).optional(),
  tags: z.string().optional(),
});

module.exports = { createTaskSchema, updateTaskSchema };