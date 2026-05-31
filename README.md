# APQP - 汽车配件项目管理系统 v2.0

企业级汽车配件全生命周期项目管理系统，从研发立项到量产交付全流程管理，符合 APQP / IATF 16949 标准。

## 🏗️ 系统架构

```
┌─────────────────────────────────────────────┐
│            Nginx (反向代理 + 静态资源)         │
├─────────────────────────────────────────────┤
│  React SPA (TanStack Query + RHF + Zod)      │
│  TypeScript · Tailwind CSS · React Router    │
├─────────────────────────────────────────────┤
│  Express API Server (分层架构)                │
│  Controller → Service → Repository → SQLite  │
├─────────────────────────────────────────────┤
│  JWT 认证 · RBAC 权限 · Zod 校验             │
│  Winston 日志 · Helmet 安全 · Rate Limiting  │
│ 审计日志 · 健康检查 · 压缩 · CORS             │
└─────────────────────────────────────────────┘
```

## 📦 技术栈

| 层 | 技术 |
|---|---|
| **前端** | React 19 + TypeScript + Vite + Tailwind CSS 4 |
| **状态管理** | TanStack Query (React Query) |
| **表单验证** | React Hook Form + Zod |
| **路由** | React Router v7 (BrowserRouter) |
| **后端** | Node.js + Express 5 |
| **数据库** | SQLite (WAL模式, 生产级性能调优) |
| **认证** | JWT + Refresh Token + 层级RBAC |
| **日志** | Winston (控制台 + 文件轮转) |
| **安全** | Helmet + CORS + Rate Limiting + bcryptjs |
| **校验** | Zod (请求/响应全链路校验) |
| **部署** | Docker + Nginx + docker-compose |

## 🚀 快速启动

### 本地开发

```bash
# 1. 启动后端
cd server
npm install
npm run seed    # 初始化演示数据
npm start       # http://localhost:3001

# 2. 启动前端
cd client
npm install
npm run dev     # http://localhost:5173
```

### 演示账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 项目经理 | manager | admin123 |
| 工程师 | engineer | admin123 |

### Docker 部署

```bash
docker-compose up -d
# 访问 http://localhost
```

## 📋 功能模块

### 🎯 项目管理
- 项目 CRUD，搜索/筛选，分页排序
- 进度自动跟踪，状态流转管理
- 项目详情包含 7 个 Tab 管理页面

### 🔄 APQP 阶段管理
- 一键初始化标准 APQP 七阶段
- 阶段状态流转（待开始 → 进行中 → 已完成）
- 实际日期记录，交付物管理
- `概念设计 → 详细设计 → 样件试制 → 试验验证 → 小批量试产 → 量产准备 → 量产交付`

### ✅ 任务管理
- 按阶段组织任务，支持多维度筛选
- 负责人分配，评审人指定
- 状态流转（待办 → 进行中 → 评审中 → 已完成）
- 工时估算 vs 实际工时对比

### 🎯 里程碑
- 内部/客户/供应商里程碑分类
- 日期管理，延期自动标记

### 🏭 供应商管理
- 供应商档案（资质等级、业务范围）
- 项目关联管理（多对多，角色标注）

### 📄 文档管理
- 版本控制，状态流转（草稿 → 评审中 → 已批准 → 废弃）
- 支持类型：DFMEA / PFMEA / 图纸 / BOM / 控制计划 / PPAP / 试验报告

### ✅ 质量检查
- 来料 → 过程 → 最终 → 出货 全链路检验
- 合格/不合格判定，检验标准记录

### 🐛 问题管理
- 问题跟踪（开放 → 处理中 → 已解决 → 已关闭）
- 严重程度分级，根因分析 & 解决方案记录

### 👥 用户管理
- 管理员可管理用户角色和状态
- 防自禁用，最后管理员保护

### 📊 仪表盘
- 项目/任务/问题/供应商 KPI 统计
- 状态分布可视化
- 逾期里程碑预警

### 📜 审计日志
- 全操作记录（用户、操作、资源、IP、详情）
- 按资源/操作/用户多维度筛选

## 🔐 权限模型

| 角色 | 权限等级 | 说明 |
|------|---------|------|
| admin | 100 | 全部权限，用户管理，审计查看 |
| manager | 80 | 项目管理，供应商管理，审计查看 |
| engineer | 50 | 任务执行，阶段推进 |
| viewer | 20 | 只读查看 |

## 📁 项目结构

```
├── server/                    # 后端服务
│   ├── src/
│   │   ├── index.js           # 入口，Express 配置
│   │   ├── config/            # 环境配置
│   │   ├── database/          # SQLite + 种子数据
│   │   ├── middleware/        # 认证/校验/审计/错误处理
│   │   ├── modules/           # 业务模块 (分层架构)
│   │   │   ├── auth/          # 认证模块
│   │   │   ├── projects/      # 项目模块
│   │   │   ├── phases/        # 阶段模块
│   │   │   ├── tasks/         # 任务模块
│   │   │   ├── milestones/    # 里程碑模块
│   │   │   ├── suppliers/     # 供应商模块
│   │   │   ├── documents/     # 文档模块
│   │   │   ├── quality/       # 质量模块
│   │   │   ├── issues/        # 问题模块
│   │   │   ├── users/         # 用户模块
│   │   │   ├── dashboard/     # 仪表盘模块
│   │   │   └── audit/         # 审计模块
│   │   └── utils/             # 工具类
│   └── logs/                  # 日志文件
├── client/                    # 前端 (SPA)
│   └── src/
│       ├── api/               # API 客户端
│       ├── auth/              # 认证上下文
│       ├── components/        # UI 组件库
│       │   ├── layout/        # 布局组件
│       │   └── ui/            # 通用组件
│       └── pages/             # 页面组件
├── Dockerfile                 # 后端容器
├── Dockerfile.client          # 前端容器
├── nginx.conf                 # Nginx 配置
└── docker-compose.yml         # 编排配置
```

## 📐 数据库设计

9 张核心业务表 + 索引优化：

`users` · `refresh_tokens` · `projects` · `phases` · `tasks` ·
`milestones` · `suppliers` · `project_suppliers` · `documents` ·
`quality_checks` · `issues` · `audit_logs` · `notifications`