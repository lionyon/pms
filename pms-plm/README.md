# PMS-PLM 产品生命周期管理系统

## 项目简介
PMS-PLM 是一个基于 Spring Boot + Vue3 的产品生命周期管理系统，涵盖项目管理、BOM管理、样件管理、模具管理、变更管理、供应商管理、质量管理、文档管理、成本管理、知识库和报表看板等模块。

## 技术栈
- **后端**: Spring Boot 2.7, MyBatis Plus 3.5, MySQL 8.0, Redis 7, MinIO
- **前端**: Vue 3.4, TypeScript, Vite 5, Element Plus 2.6, ECharts 5.5, Pinia 2.1
- **部署**: Docker Compose, Nginx

## 项目结构
```
pms-plm/
├── pms-api/              # 主应用模块 (Spring Boot 入口)
├── pms-knowledge/        # 知识库模块
├── pms-report/           # 报表看板模块
├── pms-frontend/         # Vue3 前端
├── deploy/               # 部署文件
│   ├── nginx.conf        # Nginx 配置
│   ├── Dockerfile        # Docker 镜像构建
│   ├── docker-compose.yml # 容器编排
│   ├── start.sh          # 启动脚本
│   ├── stop.sh           # 停止脚本
│   └── ...
└── pom.xml               # Maven 父 POM
```

## 快速开始

### 本地开发
```bash
# 1. 启动中间件 (MySQL, Redis, MinIO)
cd deploy && docker-compose up -d mysql redis minio

# 2. 初始化数据库
bash deploy/init-data.sh

# 3. 启动后端
mvn clean package -DskipTests
java -jar pms-api/target/pms-api-1.0.0.jar

# 4. 启动前端
cd pms-frontend && npm install && npm run dev
```

### Docker 部署
```bash
cd deploy
docker-compose up -d
```

### 访问地址
- 前端: http://localhost:3000 (开发) / http://localhost (部署)
- 后端: http://localhost:8080
- 健康检查: http://localhost:8080/health
- MinIO: http://localhost:9001

## 功能模块
- **仪表盘**: 项目统计、任务概览、趋势分析
- **项目管理**: 项目CRUD、WBS、甘特图、任务看板
- **产品管理**: 产品CRUD、BOM树编辑
- **样件管理**: 样件CRUD、分析
- **模具管理**: 模具生命周期管理
- **变更管理**: 变更单流程
- **供应商管理**: 供应商信息维护
- **质量管理**: 质检记录
- **文档管理**: 文件上传下载
- **成本管理**: 预算与实际成本对比
- **知识库**: 文章管理、分类树、标准件库、材料库
- **报表看板**: ECharts图表、里程碑、质量统计、成本概览
- **系统管理**: 用户、角色、菜单、部门、日志
