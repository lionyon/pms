const db = require('../../database');
const { v4: uuidv4 } = require('uuid');

class PhaseRepository {
  findByProject(projectId) {
    return db.prepare('SELECT * FROM phases WHERE project_id = ? ORDER BY phase_order').all(projectId);
  }
  findById(id) {
    return db.prepare('SELECT * FROM phases WHERE id = ?').get(id);
  }
  create(data) {
    const id = uuidv4();
    db.prepare('INSERT INTO phases (id, project_id, name, phase_order, description, deliverables, status, start_date, end_date, created_at) VALUES (?,?,?,?,?,?,?,?,?,?)')
      .run(id, data.project_id, data.name, data.phase_order, data.description, data.deliverables, data.status, data.start_date, data.end_date, new Date().toISOString());
    return this.findById(id);
  }
  update(id, data) {
    const existing = this.findById(id);
    if (!existing) return null;
    const now = new Date().toISOString();
    const fields = ['name', 'description', 'deliverables', 'status', 'start_date', 'end_date', 'actual_start_date', 'actual_end_date'];
    const sets = fields.filter(f => data[f] !== undefined).map(f => `${f} = ?`).join(', ');
    const values = fields.filter(f => data[f] !== undefined).map(f => data[f]);
    if (!sets) return existing;
    db.prepare(`UPDATE phases SET ${sets} WHERE id = ?`).run(...values, id);
    return this.findById(id);
  }
  delete(id) {
    const p = this.findById(id);
    if (!p) return false;
    db.prepare('DELETE FROM phases WHERE id = ?').run(id);
    return true;
  }
  countByProject(projectId) {
    return db.prepare('SELECT COUNT(*) as count FROM phases WHERE project_id = ?').get(projectId).count;
  }
  initPhases(projectId) {
    const defaults = [
      { name: '概念设计', order: 1, description: '产品概念设计、可行性分析、技术方案评审', deliverables: '概念方案书、可行性分析报告' },
      { name: '详细设计', order: 2, description: '3D建模、图纸设计、BOM编制、DFMEA分析', deliverables: '3D数据、工程图纸、BOM表、DFMEA报告' },
      { name: '样件试制', order: 3, description: '原型样件制作、模具开发、工装准备', deliverables: '样件、模具验收报告、工装清单' },
      { name: '试验验证', order: 4, description: 'DV试验、PV试验、可靠性测试、性能验证', deliverables: 'DV/PV试验报告、性能验证报告' },
      { name: '小批量试产', order: 5, description: '产线调试、小批量试产、过程能力验证', deliverables: '试产报告、PPK/CPK报告' },
      { name: '量产准备', order: 6, description: 'PPAP提交、客户批准、量产条件确认', deliverables: 'PPAP文件包、客户批准函' },
      { name: '量产交付', order: 7, description: '正式量产、持续交付、售后支持', deliverables: '量产批准书、首件检验记录' },
    ];
    const insert = db.prepare('INSERT INTO phases (id, project_id, name, phase_order, description, deliverables, status, created_at) VALUES (?,?,?,?,?,?,?,?)');
    const now = new Date().toISOString();
    const tx = db.transaction(() => {
      defaults.forEach(p => insert.run(uuidv4(), projectId, p.name, p.order, p.description, p.deliverables, 'pending', now));
    });
    tx();
    return this.findByProject(projectId);
  }
}

module.exports = new PhaseRepository();