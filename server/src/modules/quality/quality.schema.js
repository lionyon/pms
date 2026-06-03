const { z } = require('zod');

const checkTypes = ['incoming', 'process', 'final', 'shipment'];
const checkStatuses = ['pending', 'passed', 'failed'];

const createQualitySchema = z.object({
  project_id: z.string().min(1, '项目ID不能为空'),
  task_id: z.string().optional().nullable(),
  check_item: z.string().min(1, '检查项不能为空').max(200, '检查项不能超过200字符'),
  check_type: z.enum(checkTypes).optional().default('incoming'),
  standard: z.string().optional().default(''),
  measurement_method: z.string().optional().default(''),
  result: z.string().optional().default(''),
  is_conforming: z.union([z.literal(0), z.literal(1)]).optional().default(0),
  status: z.enum(checkStatuses).optional().default('pending'),
  checked_by: z.string().optional().default(''),
  check_date: z.string().optional().nullable(),
  remarks: z.string().optional().default(''),
});

const updateQualitySchema = z.object({
  task_id: z.string().optional().nullable(),
  check_item: z.string().min(1).max(200).optional(),
  check_type: z.enum(checkTypes).optional(),
  standard: z.string().optional(),
  measurement_method: z.string().optional(),
  result: z.string().optional(),
  is_conforming: z.union([z.literal(0), z.literal(1)]).optional(),
  status: z.enum(checkStatuses).optional(),
  checked_by: z.string().optional(),
  check_date: z.string().optional().nullable(),
  remarks: z.string().optional(),
});

module.exports = { createQualitySchema, updateQualitySchema };