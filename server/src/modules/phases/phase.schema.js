const { z } = require('zod');
const phaseSchema = z.object({
  project_id: z.string().min(1),
  name: z.string().min(1).max(200),
  phase_order: z.number().int().min(0),
  description: z.string().optional().default(''),
  deliverables: z.string().optional().default(''),
  status: z.enum(['pending', 'in_progress', 'completed', 'skipped']).optional().default('pending'),
  start_date: z.string().nullable().optional(),
  end_date: z.string().nullable().optional(),
});
const updatePhaseSchema = z.object({
  name: z.string().min(1).max(200).optional(),
  description: z.string().optional(),
  deliverables: z.string().optional(),
  status: z.enum(['pending', 'in_progress', 'completed', 'skipped']).optional(),
  start_date: z.string().nullable().optional(),
  end_date: z.string().nullable().optional(),
  actual_start_date: z.string().nullable().optional(),
  actual_end_date: z.string().nullable().optional(),
});
module.exports = { phaseSchema, updatePhaseSchema };