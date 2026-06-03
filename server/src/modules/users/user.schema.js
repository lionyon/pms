const { z } = require('zod');

const roles = ['admin', 'manager', 'engineer', 'viewer'];
const userStatuses = ['active', 'disabled'];

const updateUserSchema = z.object({
  display_name: z.string().min(1, '显示名不能为空').max(100, '显示名不能超过100字符').optional(),
  email: z.string().email('邮箱格式不正确').optional().or(z.literal('')),
  phone: z.string().optional(),
  department: z.string().optional(),
  role: z.enum(roles).optional(),
  status: z.enum(userStatuses).optional(),
});

module.exports = { updateUserSchema };