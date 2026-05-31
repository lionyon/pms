const { z } = require('zod');

const createSupplierSchema = z.object({
  name: z.string().min(1, '名称不能为空').max(200, '名称不能超过200字符'),
  code: z.string().min(1, '编码不能为空').max(50, '编码不能超过50字符'),
  contact_person: z.string().optional().default(''),
  contact_phone: z.string().optional().default(''),
  contact_email: z.string().email('邮箱格式不正确').optional().or(z.literal('')).default(''),
  address: z.string().optional().default(''),
  qualification: z.string().optional().default(''),
  scope: z.string().optional().default(''),
  status: z.enum(['active', 'inactive']).optional().default('active'),
});

const updateSupplierSchema = z.object({
  name: z.string().min(1).max(200).optional(),
  code: z.string().min(1).max(50).optional(),
  contact_person: z.string().optional(),
  contact_phone: z.string().optional(),
  contact_email: z.string().email('邮箱格式不正确').optional().or(z.literal('')),
  address: z.string().optional(),
  qualification: z.string().optional(),
  scope: z.string().optional(),
  status: z.enum(['active', 'inactive']).optional(),
});

const linkProjectSchema = z.object({
  project_id: z.string().min(1, '项目ID不能为空'),
  supplier_id: z.string().min(1, '供应商ID不能为空'),
  role: z.string().optional().default(''),
});

module.exports = { createSupplierSchema, updateSupplierSchema, linkProjectSchema };