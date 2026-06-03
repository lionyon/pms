const { z } = require('zod');

const milestoneTypes = ['internal', 'external', 'customer'];
const milestoneStatuses = ['pending', 'in_progress', 'completed', 'delayed'];

const createMilestoneSchema = z.object({
  project_id: z.string().min(1, '项目ID不能为空'),
  name: z.string().min(1, '名称不能为空').max(200, '名称不能超过200字符'),
  description: z.string().optional().default(''),
  milestone_type: z.enum(milestoneTypes).optional().default('internal'),
  target_date: z.string().min(1, '目标日期不能为空'),
  actual_date: z.string().optional().nullable(),
  status: z.enum(milestoneStatuses).optional().default('pending'),
});

const updateMilestoneSchema = z.object({
  name: z.string().min(1, '名称不能为空').max(200).optional(),
  description: z.string().optional(),
  milestone_type: z.enum(milestoneTypes).optional(),
  target_date: z.string().optional(),
  actual_date: z.string().optional().nullable(),
  status: z.enum(milestoneStatuses).optional(),
});

module.exports = { createMilestoneSchema, updateMilestoneSchema };