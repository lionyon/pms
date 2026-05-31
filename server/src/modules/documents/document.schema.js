const { z } = require('zod');

const docTypes = ['DFMEA', 'PFMEA', '图纸', 'BOM', '控制计划', 'PPAP', '试验报告', '其他'];
const docStatuses = ['draft', 'review', 'approved', 'obsolete'];

const createDocumentSchema = z.object({
  project_id: z.string().min(1, '项目ID不能为空'),
  name: z.string().min(1, '名称不能为空').max(200, '名称不能超过200字符'),
  doc_type: z.enum(docTypes).optional().default('其他'),
  file_url: z.string().optional().default(''),
  version: z.string().optional().default('1.0'),
  status: z.enum(docStatuses).optional().default('draft'),
  uploaded_by: z.string().optional().default(''),
  remarks: z.string().optional().default(''),
});

const updateDocumentSchema = z.object({
  name: z.string().min(1).max(200).optional(),
  doc_type: z.enum(docTypes).optional(),
  file_url: z.string().optional(),
  version: z.string().optional(),
  status: z.enum(docStatuses).optional(),
  uploaded_by: z.string().optional(),
  remarks: z.string().optional(),
});

module.exports = { createDocumentSchema, updateDocumentSchema };