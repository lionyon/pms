const bcrypt = require('bcryptjs');
const { v4: uuidv4 } = require('uuid');
const db = require('./index');
const logger = require('../utils/logger');

async function seed() {
  logger.info('Seeding database...');

  const existingAdmin = db.prepare("SELECT id FROM users WHERE username = 'admin'").get();
  if (existingAdmin) {
    logger.info('Seed data already exists, skipping...');
    return;
  }

  const hashedPassword = await bcrypt.hash('admin123', 12);
  const now = new Date().toISOString();

  const adminId = uuidv4();
  const engineerId = uuidv4();
  const managerId = uuidv4();
  const p1Id = uuidv4();
  const p2Id = uuidv4();
  const p3Id = uuidv4();
  const s1Id = uuidv4();
  const s2Id = uuidv4();

  const insertUser = db.prepare('INSERT INTO users (id, username, password, display_name, email, phone, department, role, status, created_at, updated_at) VALUES (?,?,?,?,?,?,?,?,?,?,?)');
  insertUser.run(adminId, 'admin', hashedPassword, '系统管理员', 'admin@apqp.com', '13800000000', '项目管理部', 'admin', 'active', now, now);
  insertUser.run(managerId, 'manager', hashedPassword, '项目经理李', 'manager@apqp.com', '13800000001', '项目管理部', 'manager', 'active', now, now);
  insertUser.run(engineerId, 'engineer', hashedPassword, '工程师王', 'engineer@apqp.com', '13800000002', '研发部', 'engineer', 'active', now, now);

  const insertProject = db.prepare('INSERT INTO projects (id, name, code, description, vehicle_model, part_category, product_type, customer, status, priority, start_date, target_date, budget, manager, progress, created_by, created_at, updated_at) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)');
  insertProject.run(p1Id, '前保险杠总成开发', 'PRJ-2025-001', '乘用车前保险杠总成从概念设计到量产交付的全流程开发', 'Model X', '外饰件', '注塑成型件', '上汽集团', 'in_progress', 'high', '2025-06-01', '2025-12-31', 150, '项目经理李', 35, adminId, now, now);
  insertProject.run(p2Id, 'LED大灯模组开发', 'PRJ-2025-002', '全LED矩阵大灯模组设计开发，包含光学设计和散热方案', 'Model Y', '灯具', '电子集成件', '比亚迪', 'in_progress', 'critical', '2025-03-15', '2025-09-30', 280, '工程师王', 60, adminId, now, now);
  insertProject.run(p3Id, '制动盘总成开发', 'PRJ-2025-003', '高性能通风制动盘开发，包含材料选型和台架试验', 'Model Z', '制动系统', '铸件', '吉利汽车', 'planning', 'normal', '2025-08-01', '2026-03-31', 120, '项目经理李', 10, adminId, now, now);

  const phases = [
    { name: '概念设计', order: 1, description: '产品概念设计、可行性分析、技术方案评审', deliverables: '概念方案书、可行性分析报告' },
    { name: '详细设计', order: 2, description: '3D建模、图纸设计、BOM编制、DFMEA分析', deliverables: '3D数据、工程图纸、BOM表、DFMEA报告' },
    { name: '样件试制', order: 3, description: '原型样件制作、模具开发、工装准备', deliverables: '样件、模具验收报告' },
    { name: '试验验证', order: 4, description: 'DV试验、PV试验、可靠性测试', deliverables: 'DV/PV试验报告' },
    { name: '小批量试产', order: 5, description: '产线调试、小批量试产、过程能力验证', deliverables: '试产报告、PPK/CPK报告' },
    { name: '量产准备', order: 6, description: 'PPAP提交、客户批准', deliverables: 'PPAP文件包、客户批准函' },
    { name: '量产交付', order: 7, description: '正式量产、持续交付', deliverables: '量产批准书、首件记录' },
  ];

  const insertPhase = db.prepare('INSERT INTO phases (id, project_id, name, phase_order, description, deliverables, status, start_date, end_date, created_at) VALUES (?,?,?,?,?,?,?,?,?,?)');
  const insertTask = db.prepare('INSERT INTO tasks (id, project_id, phase_id, title, description, assignee, reviewer, status, priority, start_date, due_date, estimated_hours, actual_hours, created_by, created_at, updated_at) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)');

  const tx = db.transaction(() => {
    for (const projectId of [p1Id, p2Id, p3Id]) {
      const phaseIds = [];
      for (const ph of phases) {
        const pid = uuidv4();
        phaseIds.push(pid);
        const status = projectId === p1Id ? (ph.order <= 2 ? 'completed' : ph.order === 3 ? 'in_progress' : 'pending')
          : projectId === p2Id ? (ph.order <= 3 ? 'completed' : ph.order === 4 ? 'in_progress' : 'pending')
          : 'pending';
        insertPhase.run(pid, projectId, ph.name, ph.order, ph.description, ph.deliverables, status,
          ph.order <= 3 ? `2025-0${ph.order + 2}-01` : null,
          ph.order <= 3 ? `2025-0${ph.order + 2}-28` : null, now);
      }

      const taskData = [
        { title: '产品需求分析', desc: '分析客户SOR要求，明确技术指标', assignee: '工程师王', status: 'done', phaseIdx: 0 },
        { title: '3D数据建模', desc: '使用CATIA完成3D建模', assignee: '工程师王', status: projectId === p3Id ? 'todo' : 'done', phaseIdx: 1 },
        { title: 'DFMEA分析', desc: '完成设计失效模式分析', assignee: '工程师王', reviewer: '项目经理李', status: projectId === p3Id ? 'todo' : 'in_progress', phaseIdx: 1 },
        { title: '样件制作申请', desc: '提交样件制作申请流程', assignee: '项目经理李', status: projectId === p3Id ? 'todo' : 'done', phaseIdx: 2 },
        { title: 'DV试验计划', desc: '编制设计验证试验计划', assignee: '工程师王', status: 'todo', phaseIdx: 3 },
      ];

      for (let i = 0; i < taskData.length; i++) {
        const t = taskData[i];
        const shouldCreate = projectId !== p3Id || ['done'].includes(t.status) || t.phaseIdx <= 1;
        if (shouldCreate || projectId === p1Id || projectId === p2Id) {
          insertTask.run(uuidv4(), projectId, phaseIds[t.phaseIdx], t.title, t.desc, t.assignee, t.reviewer || '', t.status, 'normal',
            `2025-0${t.phaseIdx + 3}-01`, `2025-0${t.phaseIdx + 3}-15`, (i + 1) * 8, t.status === 'done' ? (i + 1) * 7 : 0, adminId, now, now);
        }
      }
    }

    const msInsert = db.prepare('INSERT INTO milestones (id, project_id, name, description, milestone_type, target_date, status, created_at) VALUES (?,?,?,?,?,?,?,?)');
    msInsert.run(uuidv4(), p1Id, '设计冻结', '完成详细设计评审冻结', 'internal', '2025-08-15', 'completed', now);
    msInsert.run(uuidv4(), p1Id, '样件提交', '首版样件交付客户', 'customer', '2025-10-01', 'in_progress', now);
    msInsert.run(uuidv4(), p1Id, 'PPAP批准', '获得客户PPAP批准', 'customer', '2025-12-15', 'pending', now);
    msInsert.run(uuidv4(), p2Id, '光学评审通过', '光学设计通过客户评审', 'customer', '2025-06-15', 'completed', now);
    msInsert.run(uuidv4(), p2Id, 'DV试验完成', '完成设计验证试验', 'internal', '2025-08-30', 'in_progress', now);
    msInsert.run(uuidv4(), p2Id, '产线SOP', '正式量产开始', 'internal', '2025-09-30', 'pending', now);
  });
  tx();

  const insertSupplier = db.prepare('INSERT INTO suppliers (id, name, code, contact_person, contact_phone, contact_email, qualification, scope, status, created_by, created_at, updated_at) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)');
  insertSupplier.run(s1Id, '华域汽车系统', 'SUP-001', '赵总监', '13811110001', 'zhao@huayu.com', 'A级', '外饰件、内饰件', 'active', adminId, now, now);
  insertSupplier.run(s2Id, '中信戴卡股份', 'SUP-002', '钱经理', '13911110002', 'qian@dicastal.com', 'A级', '铝合金铸件', 'active', adminId, now, now);

  const insertLink = db.prepare('INSERT INTO project_suppliers (id, project_id, supplier_id, role, created_at) VALUES (?,?,?,?,?)');
  insertLink.run(uuidv4(), p1Id, s1Id, '一级供应商', now);
  insertLink.run(uuidv4(), p1Id, s2Id, '原材料供应商', now);
  insertLink.run(uuidv4(), p3Id, s2Id, '一级供应商', now);

  logger.info('Seed data created successfully');
  logger.info('Default accounts: admin/admin123, manager/admin123, engineer/admin123');
}

seed().catch(err => { logger.error('Seed failed', { error: err.message }); process.exit(1); });