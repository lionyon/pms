const { z } = require('zod');

const createProjectSchema = z.object({
  name: z.string().min(1, '项目名称必填').max(200),
  code: z.string().min(1, '项目编号必填').max(100),
  description: z.string().max(2000).optional().default(''),
  vehicle_model: z.string().max(100).optional().default(''),
  part_category: z.string().max(100).optional().default(''),
  product_type: z.string().max(100).optional().default(''),
  customer: z.string().max(100).optional().default(''),
  status: z.enum(['planning', 'in_progress', 'paused', 'completed', 'cancelled']).optional().default('planning'),
  priority: z.enum(['low', 'normal', 'high', 'critical']).optional().default('normal'),
  start_date: z.string().min(1, '开始日期必填'),
  target_date: z.string().min(1, '目标日期必填'),
  budget: z.number().min(0).optional().default(0),
  manager: z.string().max(100).optional().default(''),
});

const updateProjectSchema = z.object({
  name: z.string().min(1).max(200).optional(),
  code: z.string().min(1).max(100).optional(),
  description: z.string().max(2000).optional(),
  vehicle_model: z.string().max(100).optional(),
  part_category: z.string().max(100).optional(),
  product_type: z.string().max(100).optional(),
  customer: z.string().max(100).optional(),
  status: z.enum(['planning', 'in_progress', 'paused', 'completed', 'cancelled']).optional(),
  priority: z.enum(['low', 'normal', 'high', 'critical']).optional(),
  start_date: z.string().optional(),
  target_date: z.string().optional(),
  actual_end_date: z.string().nullable().optional(),
  budget: z.number().min(0).optional(),
  manager: z.string().max(100).optional(),
  progress: z.number().min(0).max(100).optional(),
});

const querySchema = z.object({
  page: z.coerce.number().int().min(1).optional().default(1),
  pageSize: z.coerce.number().int().min(1).max(100).optional().default(20),
  status: z.string().optional(),
  priority: z.string().optional(),
  search: z.string().optional(),
  sortBy: z.string().optional().default('created_at'),
  sortOrder: z.enum(['asc', 'desc']).optional().default('desc'),
});

module.exports = { createProjectSchema, updateProjectSchema, querySchema };