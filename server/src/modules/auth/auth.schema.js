const { z } = require('zod');

const loginSchema = z.object({
  username: z.string().min(2, '用户名至少2个字符').max(50),
  password: z.string().min(6, '密码至少6位'),
});

const registerSchema = z.object({
  username: z.string().min(2).max(50),
  password: z.string().min(6).max(100),
  display_name: z.string().min(1).max(100),
  email: z.string().email().optional().default(''),
  phone: z.string().optional().default(''),
  department: z.string().optional().default(''),
});

const refreshTokenSchema = z.object({
  refreshToken: z.string().min(1),
});

const changePasswordSchema = z.object({
  old_password: z.string().min(1),
  new_password: z.string().min(6).max(100),
});

module.exports = { loginSchema, registerSchema, refreshTokenSchema, changePasswordSchema };