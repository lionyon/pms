-- =============================================
-- PMS PLM 平台初始化数据库脚本
-- 共107张表 + 初始化数据
-- =============================================

CREATE DATABASE IF NOT EXISTS pms_plm DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE pms_plm;

-- =============================================
-- 1. 系统管理模块 (14张表)
-- =============================================

-- 部门表
DROP TABLE IF EXISTS sys_dept;
CREATE TABLE sys_dept (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '部门ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父部门ID',
    dept_name VARCHAR(100) NOT NULL COMMENT '部门名称',
    dept_code VARCHAR(50) COMMENT '部门编码',
    order_num INT DEFAULT 0 COMMENT '显示顺序',
    leader VARCHAR(50) COMMENT '负责人',
    phone VARCHAR(20) COMMENT '联系电话',
    email VARCHAR(100) COMMENT '邮箱',
    status TINYINT DEFAULT 1 COMMENT '状态(0停用 1正常)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- 岗位表
DROP TABLE IF EXISTS sys_post;
CREATE TABLE sys_post (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '岗位ID',
    post_code VARCHAR(50) NOT NULL COMMENT '岗位编码',
    post_name VARCHAR(100) NOT NULL COMMENT '岗位名称',
    order_num INT DEFAULT 0 COMMENT '显示顺序',
    status TINYINT DEFAULT 1 COMMENT '状态(0停用 1正常)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_post_code (post_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='岗位表';

-- 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(255) COMMENT '头像',
    dept_id BIGINT COMMENT '部门ID',
    post_id BIGINT COMMENT '岗位ID',
    status TINYINT DEFAULT 1 COMMENT '状态(0停用 1正常)',
    last_login_time DATETIME COMMENT '最后登录时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    INDEX idx_dept_id (dept_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 角色表
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL COMMENT '角色编码',
    data_scope TINYINT DEFAULT 1 COMMENT '数据范围(1全部 2部门 3本部门及以下 4本人)',
    status TINYINT DEFAULT 1 COMMENT '状态(0停用 1正常)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 菜单表
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    menu_name VARCHAR(100) NOT NULL COMMENT '菜单名称',
    menu_type CHAR(1) DEFAULT 'M' COMMENT '菜单类型(M目录 C菜单 F按钮)',
    path VARCHAR(200) COMMENT '路由地址',
    component VARCHAR(255) COMMENT '组件路径',
    perms VARCHAR(100) COMMENT '权限标识',
    icon VARCHAR(100) COMMENT '菜单图标',
    order_num INT DEFAULT 0 COMMENT '显示顺序',
    visible TINYINT DEFAULT 1 COMMENT '是否可见(0隐藏 1可见)',
    status TINYINT DEFAULT 1 COMMENT '状态(0停用 1正常)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- 用户角色关联表
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 角色菜单关联表
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_menu (role_id, menu_id),
    INDEX idx_menu_id (menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- 字典类型表
DROP TABLE IF EXISTS sys_dict_type;
CREATE TABLE sys_dict_type (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '字典类型ID',
    dict_name VARCHAR(100) NOT NULL COMMENT '字典名称',
    dict_type VARCHAR(100) NOT NULL COMMENT '字典类型',
    status TINYINT DEFAULT 1 COMMENT '状态(0停用 1正常)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_dict_type (dict_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典类型表';

-- 字典数据表
DROP TABLE IF EXISTS sys_dict_data;
CREATE TABLE sys_dict_data (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '字典数据ID',
    dict_type_id BIGINT COMMENT '字典类型ID',
    dict_type VARCHAR(100) COMMENT '字典类型',
    dict_label VARCHAR(100) NOT NULL COMMENT '字典标签',
    dict_value VARCHAR(100) NOT NULL COMMENT '字典值',
    css_class VARCHAR(50) COMMENT '样式属性',
    list_class VARCHAR(50) COMMENT '回显样式',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认',
    order_num INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态(0停用 1正常)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_dict_type (dict_type),
    INDEX idx_dict_type_id (dict_type_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典数据表';

-- 系统配置表
DROP TABLE IF EXISTS sys_config;
CREATE TABLE sys_config (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '配置ID',
    config_name VARCHAR(100) NOT NULL COMMENT '配置名称',
    config_key VARCHAR(100) NOT NULL COMMENT '配置键',
    config_value VARCHAR(500) NOT NULL COMMENT '配置值',
    config_type TINYINT DEFAULT 1 COMMENT '配置类型(1系统 2业务)',
    status TINYINT DEFAULT 1 COMMENT '状态(0停用 1正常)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 操作日志表
DROP TABLE IF EXISTS sys_oper_log;
CREATE TABLE sys_oper_log (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    title VARCHAR(100) COMMENT '操作模块',
    business_type TINYINT COMMENT '业务类型',
    method VARCHAR(200) COMMENT '请求方法',
    request_method VARCHAR(10) COMMENT '请求方式',
    oper_url VARCHAR(200) COMMENT '请求URL',
    oper_ip VARCHAR(50) COMMENT '操作IP',
    oper_name VARCHAR(50) COMMENT '操作人',
    dept_name VARCHAR(50) COMMENT '部门名称',
    oper_param TEXT COMMENT '请求参数',
    json_result TEXT COMMENT '返回结果',
    status TINYINT DEFAULT 1 COMMENT '操作状态(0失败 1成功)',
    error_msg VARCHAR(2000) COMMENT '错误信息',
    oper_time DATETIME COMMENT '操作时间',
    cost_time BIGINT COMMENT '耗时(ms)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_oper_time (oper_time),
    INDEX idx_oper_name (oper_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 登录日志表
DROP TABLE IF EXISTS sys_login_log;
CREATE TABLE sys_login_log (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    username VARCHAR(50) COMMENT '用户名',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    login_location VARCHAR(100) COMMENT '登录地点',
    browser VARCHAR(100) COMMENT '浏览器',
    os VARCHAR(100) COMMENT '操作系统',
    status TINYINT DEFAULT 1 COMMENT '状态(0失败 1成功)',
    msg VARCHAR(200) COMMENT '提示消息',
    login_time DATETIME COMMENT '登录时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_login_time (login_time),
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

-- 通知公告表
DROP TABLE IF EXISTS sys_notice;
CREATE TABLE sys_notice (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    notice_title VARCHAR(100) NOT NULL COMMENT '公告标题',
    notice_type TINYINT DEFAULT 1 COMMENT '公告类型(1通知 2公告)',
    notice_content TEXT COMMENT '公告内容',
    status TINYINT DEFAULT 1 COMMENT '状态(0关闭 1正常)',
    create_by VARCHAR(50) COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知公告表';

-- 消息通知表
DROP TABLE IF EXISTS sys_notification;
CREATE TABLE sys_notification (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '通知ID',
    user_id BIGINT NOT NULL COMMENT '接收用户ID',
    title VARCHAR(200) NOT NULL COMMENT '通知标题',
    content TEXT COMMENT '通知内容',
    notification_type VARCHAR(50) COMMENT '通知类型',
    business_type VARCHAR(50) COMMENT '业务类型',
    business_id VARCHAR(100) COMMENT '业务ID',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读(0未读 1已读)',
    read_time DATETIME COMMENT '阅读时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_user_id (user_id),
    INDEX idx_is_read (user_id, is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息通知表';
-- =============================================
-- 2. 样品管理模块 (6张表)
-- =============================================

DROP TABLE IF EXISTS sp_sample;
CREATE TABLE sp_sample (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '样品ID',
    sample_code VARCHAR(50) NOT NULL COMMENT '样品编号',
    sample_name VARCHAR(200) NOT NULL COMMENT '样品名称',
    sample_type VARCHAR(50) COMMENT '样品类型',
    product_id BIGINT COMMENT '关联产品ID',
    project_id BIGINT COMMENT '关联项目ID',
    supplier_id BIGINT COMMENT '供应商ID',
    quantity INT DEFAULT 1 COMMENT '数量',
    unit VARCHAR(20) COMMENT '单位',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态(PENDING/IN_ANALYSIS/APPROVED/REJECTED)',
    submit_user_id BIGINT COMMENT '提交人',
    submit_time DATETIME COMMENT '提交时间',
    description TEXT COMMENT '描述',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sample_code (sample_code),
    INDEX idx_product_id (product_id),
    INDEX idx_project_id (project_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='样品表';

DROP TABLE IF EXISTS sp_attachment;
CREATE TABLE sp_attachment (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '附件ID',
    business_type VARCHAR(50) NOT NULL COMMENT '业务类型',
    business_id BIGINT NOT NULL COMMENT '业务ID',
    file_name VARCHAR(200) NOT NULL COMMENT '文件名',
    file_path VARCHAR(500) NOT NULL COMMENT '文件路径',
    file_size BIGINT COMMENT '文件大小(字节)',
    file_type VARCHAR(50) COMMENT '文件类型',
    upload_user_id BIGINT COMMENT '上传人',
    upload_time DATETIME COMMENT '上传时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_business (business_type, business_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='附件表';

DROP TABLE IF EXISTS sp_analysis_config;
CREATE TABLE sp_analysis_config (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '配置ID',
    config_name VARCHAR(100) NOT NULL COMMENT '配置名称',
    config_code VARCHAR(50) NOT NULL COMMENT '配置编码',
    analysis_type VARCHAR(50) COMMENT '分析类型',
    config_value TEXT COMMENT '配置值(JSON)',
    status TINYINT DEFAULT 1 COMMENT '状态(0停用 1启用)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_config_code (config_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分析配置表';

DROP TABLE IF EXISTS sp_analysis_result;
CREATE TABLE sp_analysis_result (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '结果ID',
    sample_id BIGINT NOT NULL COMMENT '样品ID',
    config_id BIGINT COMMENT '分析配置ID',
    result_data TEXT COMMENT '分析结果数据(JSON)',
    result_status VARCHAR(20) COMMENT '结果状态',
    analysis_user_id BIGINT COMMENT '分析人',
    analysis_time DATETIME COMMENT '分析时间',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_sample_id (sample_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分析结果表';

DROP TABLE IF EXISTS sp_analysis_report;
CREATE TABLE sp_analysis_report (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '报告ID',
    report_code VARCHAR(50) NOT NULL COMMENT '报告编号',
    report_name VARCHAR(200) NOT NULL COMMENT '报告名称',
    sample_id BIGINT COMMENT '样品ID',
    analysis_result_id BIGINT COMMENT '分析结果ID',
    report_content TEXT COMMENT '报告内容',
    report_status VARCHAR(20) COMMENT '报告状态',
    approval_user_id BIGINT COMMENT '审批人',
    approval_time DATETIME COMMENT '审批时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_report_code (report_code),
    INDEX idx_sample_id (sample_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分析报告表';

DROP TABLE IF EXISTS sp_sample_merge;
CREATE TABLE sp_sample_merge (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '合并ID',
    merge_code VARCHAR(50) NOT NULL COMMENT '合并编号',
    source_sample_id BIGINT NOT NULL COMMENT '源样品ID',
    target_sample_id BIGINT NOT NULL COMMENT '目标样品ID',
    merge_type VARCHAR(50) COMMENT '合并类型',
    merge_reason VARCHAR(500) COMMENT '合并原因',
    merge_user_id BIGINT COMMENT '合并人',
    merge_time DATETIME COMMENT '合并时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_merge_code (merge_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='样品合并记录表';

-- =============================================
-- 3. 产品管理模块 (5张表)
-- =============================================

DROP TABLE IF EXISTS pd_product;
CREATE TABLE pd_product (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '产品ID',
    product_code VARCHAR(50) NOT NULL COMMENT '产品编码',
    product_name VARCHAR(200) NOT NULL COMMENT '产品名称',
    product_type VARCHAR(50) COMMENT '产品类型',
    category VARCHAR(50) COMMENT '产品分类',
    specification VARCHAR(500) COMMENT '规格说明',
    unit VARCHAR(20) COMMENT '单位',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态',
    version VARCHAR(20) COMMENT '版本号',
    create_user_id BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_product_code (product_code),
    INDEX idx_category (category),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品表';

DROP TABLE IF EXISTS pd_product_sample;
CREATE TABLE pd_product_sample (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    product_id BIGINT NOT NULL COMMENT '产品ID',
    sample_id BIGINT NOT NULL COMMENT '样品ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_product_sample (product_id, sample_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品样品关联表';

DROP TABLE IF EXISTS pd_product_mold;
CREATE TABLE pd_product_mold (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    product_id BIGINT NOT NULL COMMENT '产品ID',
    mold_id BIGINT NOT NULL COMMENT '模具ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_product_mold (product_id, mold_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品模具关联表';

DROP TABLE IF EXISTS pd_product_document;
CREATE TABLE pd_product_document (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    product_id BIGINT NOT NULL COMMENT '产品ID',
    document_id BIGINT NOT NULL COMMENT '文档ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_product_document (product_id, document_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品文档关联表';

DROP TABLE IF EXISTS pd_product_cost;
CREATE TABLE pd_product_cost (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    product_id BIGINT NOT NULL COMMENT '产品ID',
    cost_id BIGINT NOT NULL COMMENT '成本ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_product_cost (product_id, cost_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品成本关联表';

-- =============================================
-- 4. 项目管理模块 (10张表)
-- =============================================

DROP TABLE IF EXISTS pj_project;
CREATE TABLE pj_project (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '项目ID',
    project_code VARCHAR(50) NOT NULL COMMENT '项目编号',
    project_name VARCHAR(200) NOT NULL COMMENT '项目名称',
    project_type VARCHAR(50) COMMENT '项目类型',
    priority VARCHAR(20) COMMENT '优先级',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态',
    description TEXT COMMENT '项目描述',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '计划完成日期',
    actual_end_date DATE COMMENT '实际完成日期',
    progress INT DEFAULT 0 COMMENT '进度(%)',
    dept_id BIGINT COMMENT '负责部门',
    manager_user_id BIGINT COMMENT '项目经理',
    budget DECIMAL(18,2) COMMENT '预算',
    actual_cost DECIMAL(18,2) COMMENT '实际成本',
    create_user_id BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_project_code (project_code),
    INDEX idx_status (status),
    INDEX idx_manager (manager_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目表';

DROP TABLE IF EXISTS pj_project_product;
CREATE TABLE pj_project_product (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    product_id BIGINT NOT NULL COMMENT '产品ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_project_product (project_id, product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目产品关联表';

DROP TABLE IF EXISTS pj_milestone;
CREATE TABLE pj_milestone (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '里程碑ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    milestone_name VARCHAR(200) NOT NULL COMMENT '里程碑名称',
    milestone_code VARCHAR(50) COMMENT '里程碑编码',
    planned_date DATE COMMENT '计划日期',
    actual_date DATE COMMENT '实际日期',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态',
    order_num INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_project_id (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='里程碑表';

DROP TABLE IF EXISTS pj_task;
CREATE TABLE pj_task (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '任务ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    milestone_id BIGINT COMMENT '里程碑ID',
    parent_task_id BIGINT DEFAULT 0 COMMENT '父任务ID',
    task_name VARCHAR(200) NOT NULL COMMENT '任务名称',
    task_type VARCHAR(50) COMMENT '任务类型',
    priority VARCHAR(20) COMMENT '优先级',
    status VARCHAR(20) DEFAULT 'TODO' COMMENT '状态',
    assignee_user_id BIGINT COMMENT '负责人',
    start_date DATE COMMENT '开始日期',
    due_date DATE COMMENT '截止日期',
    actual_end_date DATE COMMENT '实际完成日期',
    estimated_hours DECIMAL(8,2) COMMENT '预估工时',
    actual_hours DECIMAL(8,2) COMMENT '实际工时',
    progress INT DEFAULT 0 COMMENT '进度(%)',
    description TEXT COMMENT '任务描述',
    order_num INT DEFAULT 0 COMMENT '排序',
    create_user_id BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_project_id (project_id),
    INDEX idx_assignee (assignee_user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务表';

DROP TABLE IF EXISTS pj_task_attachment;
CREATE TABLE pj_task_attachment (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    file_name VARCHAR(200) NOT NULL COMMENT '文件名',
    file_path VARCHAR(500) NOT NULL COMMENT '文件路径',
    file_size BIGINT COMMENT '文件大小',
    file_type VARCHAR(50) COMMENT '文件类型',
    upload_user_id BIGINT COMMENT '上传人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_task_id (task_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务附件表';

DROP TABLE IF EXISTS pj_task_comment;
CREATE TABLE pj_task_comment (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    comment_user_id BIGINT COMMENT '评论人',
    comment_content TEXT NOT NULL COMMENT '评论内容',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_task_id (task_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务评论表';

DROP TABLE IF EXISTS pj_task_log;
CREATE TABLE pj_task_log (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    operate_type VARCHAR(50) COMMENT '操作类型',
    operate_user_id BIGINT COMMENT '操作人',
    operate_content VARCHAR(500) COMMENT '操作内容',
    old_value TEXT COMMENT '旧值',
    new_value TEXT COMMENT '新值',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_task_id (task_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务日志表';

DROP TABLE IF EXISTS pj_project_member;
CREATE TABLE pj_project_member (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_type VARCHAR(50) COMMENT '角色类型',
    join_time DATETIME COMMENT '加入时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_project_user (project_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目成员表';

DROP TABLE IF EXISTS pj_project_template;
CREATE TABLE pj_project_template (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '模板ID',
    template_name VARCHAR(200) NOT NULL COMMENT '模板名称',
    template_code VARCHAR(50) COMMENT '模板编码',
    project_type VARCHAR(50) COMMENT '适用项目类型',
    description TEXT COMMENT '模板描述',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认模板',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_template_code (template_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目模板表';

DROP TABLE IF EXISTS pj_template_task;
CREATE TABLE pj_template_task (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    template_id BIGINT NOT NULL COMMENT '模板ID',
    task_name VARCHAR(200) NOT NULL COMMENT '任务名称',
    task_type VARCHAR(50) COMMENT '任务类型',
    parent_id BIGINT DEFAULT 0 COMMENT '父任务ID',
    estimated_hours DECIMAL(8,2) COMMENT '预估工时',
    order_num INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_template_id (template_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模板任务表';

DROP TABLE IF EXISTS pj_project_risk;
CREATE TABLE pj_project_risk (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '风险ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    risk_name VARCHAR(200) NOT NULL COMMENT '风险名称',
    risk_type VARCHAR(50) COMMENT '风险类型',
    risk_level VARCHAR(20) COMMENT '风险等级(HIGH/MEDIUM/LOW)',
    probability VARCHAR(20) COMMENT '发生概率',
    impact VARCHAR(20) COMMENT '影响程度',
    description TEXT COMMENT '风险描述',
    mitigation VARCHAR(500) COMMENT '缓解措施',
    status VARCHAR(20) DEFAULT 'OPEN' COMMENT '状态',
    identified_user_id BIGINT COMMENT '识别人员',
    identified_date DATE COMMENT '识别日期',
    resolved_date DATE COMMENT '解决日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_project_id (project_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目风险表';

-- =============================================
-- 5. BOM管理模块 (4张表)
-- =============================================

DROP TABLE IF EXISTS bom_header;
CREATE TABLE bom_header (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'BOM头ID',
    bom_code VARCHAR(50) NOT NULL COMMENT 'BOM编号',
    bom_name VARCHAR(200) NOT NULL COMMENT 'BOM名称',
    product_id BIGINT COMMENT '关联产品ID',
    version VARCHAR(20) DEFAULT '1.0' COMMENT '版本号',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态',
    effective_date DATE COMMENT '生效日期',
    expiration_date DATE COMMENT '失效日期',
    description TEXT COMMENT '描述',
    create_user_id BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_bom_code (bom_code),
    INDEX idx_product_id (product_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='BOM头表';

DROP TABLE IF EXISTS bom_item;
CREATE TABLE bom_item (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'BOM项ID',
    bom_id BIGINT NOT NULL COMMENT 'BOM头ID',
    parent_item_id BIGINT DEFAULT 0 COMMENT '父项ID',
    item_code VARCHAR(50) NOT NULL COMMENT '物料编码',
    item_name VARCHAR(200) NOT NULL COMMENT '物料名称',
    item_type VARCHAR(50) COMMENT '物料类型',
    specification VARCHAR(500) COMMENT '规格',
    unit VARCHAR(20) COMMENT '单位',
    quantity DECIMAL(12,4) DEFAULT 1 COMMENT '用量',
    position VARCHAR(100) COMMENT '位号',
    is_critical TINYINT DEFAULT 0 COMMENT '是否关键件',
    remark VARCHAR(500) COMMENT '备注',
    order_num INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_bom_id (bom_id),
    INDEX idx_parent_item (parent_item_id),
    INDEX idx_item_code (item_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='BOM明细表';

DROP TABLE IF EXISTS bom_version_log;
CREATE TABLE bom_version_log (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    bom_id BIGINT NOT NULL COMMENT 'BOM头ID',
    from_version VARCHAR(20) COMMENT '原版本',
    to_version VARCHAR(20) COMMENT '新版本',
    change_type VARCHAR(50) COMMENT '变更类型',
    change_reason VARCHAR(500) COMMENT '变更原因',
    change_user_id BIGINT COMMENT '变更人',
    change_time DATETIME COMMENT '变更时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_bom_id (bom_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='BOM版本日志表';

DROP TABLE IF EXISTS bom_compare_result;
CREATE TABLE bom_compare_result (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    source_bom_id BIGINT NOT NULL COMMENT '源BOM ID',
    target_bom_id BIGINT NOT NULL COMMENT '目标BOM ID',
    compare_type VARCHAR(50) COMMENT '对比类型',
    diff_data TEXT COMMENT '差异数据(JSON)',
    compare_user_id BIGINT COMMENT '对比人',
    compare_time DATETIME COMMENT '对比时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_source_bom (source_bom_id),
    INDEX idx_target_bom (target_bom_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='BOM对比结果表';

-- =============================================
-- 6. 零部件管理模块 (5张表)
-- =============================================

DROP TABLE IF EXISTS pt_part_category;
CREATE TABLE pt_part_category (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID',
    category_name VARCHAR(100) NOT NULL COMMENT '分类名称',
    category_code VARCHAR(50) COMMENT '分类编码',
    order_num INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='零部件分类表';

DROP TABLE IF EXISTS pt_part;
CREATE TABLE pt_part (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '零部件ID',
    part_code VARCHAR(50) NOT NULL COMMENT '零部件编码',
    part_name VARCHAR(200) NOT NULL COMMENT '零部件名称',
    category_id BIGINT COMMENT '分类ID',
    part_type VARCHAR(50) COMMENT '零部件类型',
    specification VARCHAR(500) COMMENT '规格',
    material VARCHAR(200) COMMENT '材质',
    weight DECIMAL(10,4) COMMENT '重量(kg)',
    unit VARCHAR(20) COMMENT '单位',
    drawing_no VARCHAR(50) COMMENT '图号',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态',
    is_standard TINYINT DEFAULT 0 COMMENT '是否标准件',
    supplier_id BIGINT COMMENT '默认供应商',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_part_code (part_code),
    INDEX idx_category_id (category_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='零部件表';

DROP TABLE IF EXISTS pt_part_mold;
CREATE TABLE pt_part_mold (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    part_id BIGINT NOT NULL COMMENT '零部件ID',
    mold_id BIGINT NOT NULL COMMENT '模具ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_part_mold (part_id, mold_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='零部件模具关联表';

DROP TABLE IF EXISTS pt_part_supplier;
CREATE TABLE pt_part_supplier (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    part_id BIGINT NOT NULL COMMENT '零部件ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    supply_price DECIMAL(18,4) COMMENT '供货价格',
    min_order_qty INT COMMENT '最小起订量',
    lead_time INT COMMENT '交货周期(天)',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认供应商',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_part_supplier (part_id, supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='零部件供应商关联表';

DROP TABLE IF EXISTS pt_part_usage;
CREATE TABLE pt_part_usage (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    part_id BIGINT NOT NULL COMMENT '零部件ID',
    product_id BIGINT COMMENT '产品ID',
    bom_id BIGINT COMMENT 'BOM ID',
    usage_quantity DECIMAL(12,4) COMMENT '用量',
    usage_position VARCHAR(100) COMMENT '使用位置',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_part_id (part_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='零部件使用情况表';

-- =============================================
-- 7. 模具管理模块 (8张表)
-- =============================================

DROP TABLE IF EXISTS md_mold;
CREATE TABLE md_mold (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '模具ID',
    mold_code VARCHAR(50) NOT NULL COMMENT '模具编号',
    mold_name VARCHAR(200) NOT NULL COMMENT '模具名称',
    mold_type VARCHAR(50) COMMENT '模具类型',
    mold_category VARCHAR(50) COMMENT '模具分类',
    specification VARCHAR(500) COMMENT '规格',
    material VARCHAR(200) COMMENT '材质',
    cavity_count INT DEFAULT 1 COMMENT '穴数',
    weight DECIMAL(10,4) COMMENT '重量(kg)',
    manufacturer VARCHAR(200) COMMENT '制造商',
    manufacturer_date DATE COMMENT '制造日期',
    purchase_date DATE COMMENT '采购日期',
    life_cycle INT COMMENT '设计寿命(模次)',
    current_cycle INT DEFAULT 0 COMMENT '当前模次',
    status VARCHAR(20) DEFAULT 'NORMAL' COMMENT '状态',
    location VARCHAR(200) COMMENT '存放位置',
    dept_id BIGINT COMMENT '归属部门',
    responsible_user_id BIGINT COMMENT '责任人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_mold_code (mold_code),
    INDEX idx_status (status),
    INDEX idx_dept (dept_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模具表';

DROP TABLE IF EXISTS md_mold_project;
CREATE TABLE md_mold_project (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    mold_id BIGINT NOT NULL COMMENT '模具ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_mold_project (mold_id, project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模具项目关联表';

DROP TABLE IF EXISTS md_mold_product;
CREATE TABLE md_mold_product (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    mold_id BIGINT NOT NULL COMMENT '模具ID',
    product_id BIGINT NOT NULL COMMENT '产品ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_mold_product (mold_id, product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模具产品关联表';

DROP TABLE IF EXISTS md_mold_part;
CREATE TABLE md_mold_part (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    mold_id BIGINT NOT NULL COMMENT '模具ID',
    part_id BIGINT NOT NULL COMMENT '零部件ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_mold_part (mold_id, part_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模具零部件关联表';

DROP TABLE IF EXISTS md_mold_maintenance;
CREATE TABLE md_mold_maintenance (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '维保ID',
    mold_id BIGINT NOT NULL COMMENT '模具ID',
    maintenance_type VARCHAR(50) COMMENT '维保类型(日常/定期/大修)',
    maintenance_date DATE COMMENT '维保日期',
    maintenance_content TEXT COMMENT '维保内容',
    maintenance_cost DECIMAL(18,2) COMMENT '维保费用',
    maintenance_user_id BIGINT COMMENT '维保人员',
    before_cycle INT COMMENT '维保前模次',
    after_cycle INT COMMENT '维保后模次',
    next_maintenance_date DATE COMMENT '下次维保日期',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_mold_id (mold_id),
    INDEX idx_maintenance_date (maintenance_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模具维保记录表';

DROP TABLE IF EXISTS md_mold_lifecycle_log;
CREATE TABLE md_mold_lifecycle_log (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    mold_id BIGINT NOT NULL COMMENT '模具ID',
    event_type VARCHAR(50) COMMENT '事件类型',
    event_description VARCHAR(500) COMMENT '事件描述',
    current_cycle INT COMMENT '当前模次',
    event_user_id BIGINT COMMENT '操作人',
    event_time DATETIME COMMENT '事件时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_mold_id (mold_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模具生命周期日志表';

DROP TABLE IF EXISTS md_mold_trial;
CREATE TABLE md_mold_trial (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '试模ID',
    mold_id BIGINT NOT NULL COMMENT '模具ID',
    trial_code VARCHAR(50) COMMENT '试模编号',
    trial_date DATE COMMENT '试模日期',
    trial_result VARCHAR(20) COMMENT '试模结果(PASS/FAIL/REWORK)',
    trial_content TEXT COMMENT '试模内容',
    trial_user_id BIGINT COMMENT '试模人员',
    problem_description TEXT COMMENT '问题描述',
    solution TEXT COMMENT '解决方案',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_mold_id (mold_id),
    INDEX idx_trial_result (trial_result)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试模记录表';

DROP TABLE IF EXISTS md_mold_spare_part;
CREATE TABLE md_mold_spare_part (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    mold_id BIGINT NOT NULL COMMENT '模具ID',
    spare_part_name VARCHAR(200) NOT NULL COMMENT '备件名称',
    spare_part_code VARCHAR(50) COMMENT '备件编码',
    specification VARCHAR(500) COMMENT '规格',
    quantity INT DEFAULT 0 COMMENT '库存数量',
    safety_stock INT DEFAULT 0 COMMENT '安全库存',
    unit VARCHAR(20) COMMENT '单位',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_mold_id (mold_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模具备件表';

-- =============================================
-- 8. 变更管理模块 (5张表)
-- =============================================

DROP TABLE IF EXISTS chg_change_order;
CREATE TABLE chg_change_order (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '变更单ID',
    change_code VARCHAR(50) NOT NULL COMMENT '变更单号',
    change_title VARCHAR(200) NOT NULL COMMENT '变更标题',
    change_type VARCHAR(50) COMMENT '变更类型',
    change_level VARCHAR(20) COMMENT '变更等级',
    business_type VARCHAR(50) COMMENT '业务类型',
    business_id BIGINT COMMENT '业务ID',
    change_reason TEXT COMMENT '变更原因',
    change_content TEXT COMMENT '变更内容',
    before_value TEXT COMMENT '变更前',
    after_value TEXT COMMENT '变更后',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态',
    apply_user_id BIGINT COMMENT '申请人',
    apply_time DATETIME COMMENT '申请时间',
    approval_user_id BIGINT COMMENT '审批人',
    approval_time DATETIME COMMENT '审批时间',
    approval_comment VARCHAR(500) COMMENT '审批意见',
    effective_date DATE COMMENT '生效日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_change_code (change_code),
    INDEX idx_status (status),
    INDEX idx_business (business_type, business_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='变更单表';

DROP TABLE IF EXISTS chg_change_approval;
CREATE TABLE chg_change_approval (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    change_id BIGINT NOT NULL COMMENT '变更单ID',
    approval_node VARCHAR(100) COMMENT '审批节点',
    approval_user_id BIGINT COMMENT '审批人',
    approval_status VARCHAR(20) COMMENT '审批状态',
    approval_comment VARCHAR(500) COMMENT '审批意见',
    approval_time DATETIME COMMENT '审批时间',
    order_num INT DEFAULT 0 COMMENT '审批顺序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_change_id (change_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='变更审批记录表';

DROP TABLE IF EXISTS chg_change_affected;
CREATE TABLE chg_change_affected (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    change_id BIGINT NOT NULL COMMENT '变更单ID',
    affected_type VARCHAR(50) COMMENT '影响类型',
    affected_id BIGINT COMMENT '影响对象ID',
    affected_name VARCHAR(200) COMMENT '影响对象名称',
    impact_description VARCHAR(500) COMMENT '影响描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_change_id (change_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='变更影响对象表';

DROP TABLE IF EXISTS chg_approval_flow_config;
CREATE TABLE chg_approval_flow_config (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    config_name VARCHAR(200) NOT NULL COMMENT '配置名称',
    config_code VARCHAR(50) NOT NULL COMMENT '配置编码',
    change_type VARCHAR(50) COMMENT '适用变更类型',
    flow_definition TEXT COMMENT '流程定义(JSON)',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_config_code (config_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批流程配置表';

DROP TABLE IF EXISTS chg_change_notification;
CREATE TABLE chg_change_notification (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    change_id BIGINT NOT NULL COMMENT '变更单ID',
    notify_user_id BIGINT COMMENT '通知用户',
    notify_type VARCHAR(50) COMMENT '通知方式',
    notify_status TINYINT DEFAULT 0 COMMENT '通知状态',
    notify_time DATETIME COMMENT '通知时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_change_id (change_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='变更通知表';

DROP TABLE IF EXISTS chg_change_task;
CREATE TABLE chg_change_task (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    change_id BIGINT NOT NULL COMMENT '变更单ID',
    task_name VARCHAR(200) NOT NULL COMMENT '任务名称',
    task_type VARCHAR(50) COMMENT '任务类型',
    assignee_user_id BIGINT COMMENT '负责人',
    status VARCHAR(20) DEFAULT 'TODO' COMMENT '状态',
    due_date DATE COMMENT '截止日期',
    completed_time DATETIME COMMENT '完成时间',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_change_id (change_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='变更任务表';

-- =============================================
-- 9. 供应商管理模块 (6张表)
-- =============================================

DROP TABLE IF EXISTS sup_supplier;
CREATE TABLE sup_supplier (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '供应商ID',
    supplier_code VARCHAR(50) NOT NULL COMMENT '供应商编码',
    supplier_name VARCHAR(200) NOT NULL COMMENT '供应商名称',
    supplier_type VARCHAR(50) COMMENT '供应商类型',
    contact_person VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    email VARCHAR(100) COMMENT '邮箱',
    address VARCHAR(500) COMMENT '地址',
    qualification_level VARCHAR(20) COMMENT '资质等级',
    cooperation_status VARCHAR(20) COMMENT '合作状态',
    bank_name VARCHAR(200) COMMENT '开户行',
    bank_account VARCHAR(50) COMMENT '银行账号',
    tax_number VARCHAR(50) COMMENT '税号',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_supplier_code (supplier_code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

DROP TABLE IF EXISTS sup_outsource_order;
CREATE TABLE sup_outsource_order (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '外协单ID',
    order_code VARCHAR(50) NOT NULL COMMENT '外协单号',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    project_id BIGINT COMMENT '关联项目ID',
    order_type VARCHAR(50) COMMENT '外协类型',
    description TEXT COMMENT '外协内容',
    quantity DECIMAL(12,4) COMMENT '数量',
    unit VARCHAR(20) COMMENT '单位',
    unit_price DECIMAL(18,4) COMMENT '单价',
    total_amount DECIMAL(18,2) COMMENT '总金额',
    planned_delivery_date DATE COMMENT '计划交付日期',
    actual_delivery_date DATE COMMENT '实际交付日期',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态',
    apply_user_id BIGINT COMMENT '申请人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_code (order_code),
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='外协订单表';

DROP TABLE IF EXISTS sup_outsource_acceptance;
CREATE TABLE sup_outsource_acceptance (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '验收ID',
    order_id BIGINT NOT NULL COMMENT '外协单ID',
    acceptance_code VARCHAR(50) COMMENT '验收单号',
    acceptance_date DATE COMMENT '验收日期',
    acceptance_quantity DECIMAL(12,4) COMMENT '验收数量',
    qualified_quantity DECIMAL(12,4) COMMENT '合格数量',
    acceptance_result VARCHAR(20) COMMENT '验收结果',
    acceptance_user_id BIGINT COMMENT '验收人',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='外协验收表';

DROP TABLE IF EXISTS sup_supplier_evaluation;
CREATE TABLE sup_supplier_evaluation (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '评估ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    evaluation_date DATE COMMENT '评估日期',
    quality_score DECIMAL(5,2) COMMENT '质量评分',
    delivery_score DECIMAL(5,2) COMMENT '交付评分',
    cost_score DECIMAL(5,2) COMMENT '成本评分',
    service_score DECIMAL(5,2) COMMENT '服务评分',
    total_score DECIMAL(5,2) COMMENT '综合评分',
    evaluation_level VARCHAR(20) COMMENT '评估等级',
    evaluation_comment TEXT COMMENT '评估意见',
    evaluation_user_id BIGINT COMMENT '评估人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_evaluation_date (evaluation_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商评估表';

DROP TABLE IF EXISTS sup_supplier_contact;
CREATE TABLE sup_supplier_contact (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    contact_name VARCHAR(50) NOT NULL COMMENT '联系人姓名',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_email VARCHAR(100) COMMENT '邮箱',
    department VARCHAR(100) COMMENT '部门',
    position VARCHAR(100) COMMENT '职位',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认联系人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_supplier_id (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商联系人表';

DROP TABLE IF EXISTS sup_outsource_delivery_tracking;
CREATE TABLE sup_outsource_delivery_tracking (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    order_id BIGINT NOT NULL COMMENT '外协单ID',
    tracking_status VARCHAR(50) COMMENT '跟踪状态',
    tracking_content VARCHAR(500) COMMENT '跟踪内容',
    estimated_delivery_date DATE COMMENT '预计交付日期',
    tracking_user_id BIGINT COMMENT '跟踪人',
    tracking_time DATETIME COMMENT '跟踪时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='外协交付跟踪表';

DROP TABLE IF EXISTS sup_supplier_audit;
CREATE TABLE sup_supplier_audit (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '审核ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    audit_type VARCHAR(50) COMMENT '审核类型',
    audit_date DATE COMMENT '审核日期',
    audit_result VARCHAR(20) COMMENT '审核结果',
    audit_comment TEXT COMMENT '审核意见',
    audit_user_id BIGINT COMMENT '审核人',
    non_conformity_count INT DEFAULT 0 COMMENT '不符合项数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_supplier_id (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商审核表';

-- =============================================
-- 10. 质量管理模块 (11张表)
-- =============================================

DROP TABLE IF EXISTS qc_inspection_plan;
CREATE TABLE qc_inspection_plan (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '计划ID',
    plan_code VARCHAR(50) NOT NULL COMMENT '计划编号',
    plan_name VARCHAR(200) NOT NULL COMMENT '计划名称',
    inspection_type VARCHAR(50) COMMENT '检验类型',
    product_id BIGINT COMMENT '产品ID',
    part_id BIGINT COMMENT '零部件ID',
    inspection_frequency VARCHAR(50) COMMENT '检验频次',
    inspection_standard TEXT COMMENT '检验标准',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_plan_code (plan_code),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='检验计划表';

DROP TABLE IF EXISTS qc_incoming_inspection;
CREATE TABLE qc_incoming_inspection (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '检验ID',
    inspection_code VARCHAR(50) NOT NULL COMMENT '检验单号',
    supplier_id BIGINT COMMENT '供应商ID',
    inspection_date DATE COMMENT '检验日期',
    lot_number VARCHAR(50) COMMENT '批次号',
    total_quantity DECIMAL(12,4) COMMENT '总数量',
    sample_quantity DECIMAL(12,4) COMMENT '抽样数量',
    qualified_quantity DECIMAL(12,4) COMMENT '合格数量',
    inspection_result VARCHAR(20) COMMENT '检验结果',
    inspector_user_id BIGINT COMMENT '检验员',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_inspection_code (inspection_code),
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_inspection_date (inspection_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='来料检验表';

DROP TABLE IF EXISTS qc_incoming_inspection_detail;
CREATE TABLE qc_incoming_inspection_detail (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    inspection_id BIGINT NOT NULL COMMENT '检验单ID',
    item_name VARCHAR(200) COMMENT '检验项目',
    standard_value VARCHAR(200) COMMENT '标准值',
    actual_value VARCHAR(200) COMMENT '实测值',
    is_qualified TINYINT COMMENT '是否合格',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_inspection_id (inspection_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='来料检验明细表';

DROP TABLE IF EXISTS qc_trial_inspection;
CREATE TABLE qc_trial_inspection (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '检验ID',
    inspection_code VARCHAR(50) NOT NULL COMMENT '检验单号',
    mold_id BIGINT COMMENT '模具ID',
    product_id BIGINT COMMENT '产品ID',
    trial_date DATE COMMENT '试模检验日期',
    inspection_result VARCHAR(20) COMMENT '检验结果',
    inspector_user_id BIGINT COMMENT '检验员',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_inspection_code (inspection_code),
    INDEX idx_mold_id (mold_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试模检验表';

DROP TABLE IF EXISTS qc_trial_inspection_detail;
CREATE TABLE qc_trial_inspection_detail (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    inspection_id BIGINT NOT NULL COMMENT '检验单ID',
    item_name VARCHAR(200) COMMENT '检验项目',
    standard_value VARCHAR(200) COMMENT '标准值',
    actual_value VARCHAR(200) COMMENT '实测值',
    is_qualified TINYINT COMMENT '是否合格',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_inspection_id (inspection_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试模检验明细表';

DROP TABLE IF EXISTS qc_assembly_inspection;
CREATE TABLE qc_assembly_inspection (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '检验ID',
    inspection_code VARCHAR(50) NOT NULL COMMENT '检验单号',
    product_id BIGINT COMMENT '产品ID',
    project_id BIGINT COMMENT '项目ID',
    inspection_date DATE COMMENT '检验日期',
    inspection_result VARCHAR(20) COMMENT '检验结果',
    inspector_user_id BIGINT COMMENT '检验员',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_inspection_code (inspection_code),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='装配检验表';

DROP TABLE IF EXISTS qc_assembly_inspection_detail;
CREATE TABLE qc_assembly_inspection_detail (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    inspection_id BIGINT NOT NULL COMMENT '检验单ID',
    item_name VARCHAR(200) COMMENT '检验项目',
    standard_value VARCHAR(200) COMMENT '标准值',
    actual_value VARCHAR(200) COMMENT '实测值',
    is_qualified TINYINT COMMENT '是否合格',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_inspection_id (inspection_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='装配检验明细表';

DROP TABLE IF EXISTS qc_outgoing_inspection;
CREATE TABLE qc_outgoing_inspection (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '检验ID',
    inspection_code VARCHAR(50) NOT NULL COMMENT '检验单号',
    product_id BIGINT COMMENT '产品ID',
    customer VARCHAR(200) COMMENT '客户',
    inspection_date DATE COMMENT '检验日期',
    total_quantity DECIMAL(12,4) COMMENT '总数量',
    inspection_result VARCHAR(20) COMMENT '检验结果',
    inspector_user_id BIGINT COMMENT '检验员',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_inspection_code (inspection_code),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出货检验表';

DROP TABLE IF EXISTS qc_ncr;
CREATE TABLE qc_ncr (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'NCR ID',
    ncr_code VARCHAR(50) NOT NULL COMMENT 'NCR编号',
    ncr_type VARCHAR(50) COMMENT '不合格类型',
    source_type VARCHAR(50) COMMENT '来源类型',
    source_id BIGINT COMMENT '来源ID',
    ncr_description TEXT COMMENT '不合格描述',
    severity VARCHAR(20) COMMENT '严重程度',
    status VARCHAR(20) DEFAULT 'OPEN' COMMENT '状态',
    reported_user_id BIGINT COMMENT '报告人',
    reported_date DATE COMMENT '报告日期',
    handler_user_id BIGINT COMMENT '处理人',
    disposition VARCHAR(50) COMMENT '处置方式',
    disposition_description TEXT COMMENT '处置描述',
    closed_date DATE COMMENT '关闭日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_ncr_code (ncr_code),
    INDEX idx_status (status),
    INDEX idx_source (source_type, source_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='不合格报告表(NCR)';

DROP TABLE IF EXISTS qc_capa;
CREATE TABLE qc_capa (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'CAPA ID',
    capa_code VARCHAR(50) NOT NULL COMMENT 'CAPA编号',
    ncr_id BIGINT COMMENT '关联NCR ID',
    capa_type VARCHAR(50) COMMENT 'CAPA类型(CORRECTIVE/PREVENTIVE)',
    root_cause TEXT COMMENT '根本原因',
    action_plan TEXT COMMENT '行动计划',
    responsible_user_id BIGINT COMMENT '负责人',
    due_date DATE COMMENT '截止日期',
    completed_date DATE COMMENT '完成日期',
    effectiveness_verification TEXT COMMENT '有效性验证',
    status VARCHAR(20) DEFAULT 'OPEN' COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_capa_code (capa_code),
    INDEX idx_ncr_id (ncr_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='纠正预防措施表(CAPA)';

DROP TABLE IF EXISTS qc_measuring_equipment;
CREATE TABLE qc_measuring_equipment (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '设备ID',
    equipment_code VARCHAR(50) NOT NULL COMMENT '设备编号',
    equipment_name VARCHAR(200) NOT NULL COMMENT '设备名称',
    equipment_type VARCHAR(50) COMMENT '设备类型',
    model VARCHAR(100) COMMENT '型号',
    manufacturer VARCHAR(200) COMMENT '制造商',
    location VARCHAR(200) COMMENT '存放位置',
    calibration_date DATE COMMENT '校准日期',
    next_calibration_date DATE COMMENT '下次校准日期',
    calibration_cycle INT COMMENT '校准周期(月)',
    status VARCHAR(20) COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_equipment_code (equipment_code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测量设备表';

DROP TABLE IF EXISTS qc_inspection_standard;
CREATE TABLE qc_inspection_standard (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '标准ID',
    standard_code VARCHAR(50) NOT NULL COMMENT '标准编码',
    standard_name VARCHAR(200) NOT NULL COMMENT '标准名称',
    standard_type VARCHAR(50) COMMENT '标准类型',
    product_id BIGINT COMMENT '适用产品ID',
    part_id BIGINT COMMENT '适用零部件ID',
    content TEXT COMMENT '标准内容',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_standard_code (standard_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='检验标准表';

-- =============================================
-- 11. 文档管理模块 (6张表)
-- =============================================

DROP TABLE IF EXISTS doc_document;
CREATE TABLE doc_document (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '文档ID',
    document_code VARCHAR(50) NOT NULL COMMENT '文档编号',
    document_name VARCHAR(200) NOT NULL COMMENT '文档名称',
    document_type VARCHAR(50) COMMENT '文档类型',
    folder_id BIGINT COMMENT '文件夹ID',
    business_type VARCHAR(50) COMMENT '关联业务类型',
    business_id BIGINT COMMENT '关联业务ID',
    file_path VARCHAR(500) COMMENT '文件路径',
    file_size BIGINT COMMENT '文件大小',
    file_type VARCHAR(50) COMMENT '文件类型',
    version VARCHAR(20) DEFAULT '1.0' COMMENT '版本号',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态',
    is_public TINYINT DEFAULT 0 COMMENT '是否公开',
    create_user_id BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_document_code (document_code),
    INDEX idx_folder_id (folder_id),
    INDEX idx_business (business_type, business_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档表';

DROP TABLE IF EXISTS doc_document_version;
CREATE TABLE doc_document_version (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    document_id BIGINT NOT NULL COMMENT '文档ID',
    version VARCHAR(20) NOT NULL COMMENT '版本号',
    file_path VARCHAR(500) COMMENT '文件路径',
    file_size BIGINT COMMENT '文件大小',
    change_log VARCHAR(500) COMMENT '变更说明',
    create_user_id BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_document_id (document_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档版本表';

DROP TABLE IF EXISTS doc_document_approval;
CREATE TABLE doc_document_approval (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    document_id BIGINT NOT NULL COMMENT '文档ID',
    approval_user_id BIGINT COMMENT '审批人',
    approval_status VARCHAR(20) COMMENT '审批状态',
    approval_comment VARCHAR(500) COMMENT '审批意见',
    approval_time DATETIME COMMENT '审批时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_document_id (document_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档审批表';

DROP TABLE IF EXISTS doc_document_access_log;
CREATE TABLE doc_document_access_log (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    document_id BIGINT NOT NULL COMMENT '文档ID',
    access_user_id BIGINT COMMENT '访问人',
    access_type VARCHAR(20) COMMENT '访问类型(VIEW/DOWNLOAD/EDIT)',
    access_ip VARCHAR(50) COMMENT '访问IP',
    access_time DATETIME COMMENT '访问时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_document_id (document_id),
    INDEX idx_access_user (access_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档访问日志表';

DROP TABLE IF EXISTS doc_document_share;
CREATE TABLE doc_document_share (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    document_id BIGINT NOT NULL COMMENT '文档ID',
    share_user_id BIGINT COMMENT '分享人',
    share_to_user_id BIGINT COMMENT '被分享人',
    share_permission VARCHAR(20) COMMENT '权限(VIEW/DOWNLOAD/EDIT)',
    share_time DATETIME COMMENT '分享时间',
    expire_time DATETIME COMMENT '过期时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_document_id (document_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档分享表';

DROP TABLE IF EXISTS doc_document_folder;
CREATE TABLE doc_document_folder (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '文件夹ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父文件夹ID',
    folder_name VARCHAR(200) NOT NULL COMMENT '文件夹名称',
    folder_type VARCHAR(50) COMMENT '文件夹类型',
    order_num INT DEFAULT 0 COMMENT '排序',
    create_user_id BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档文件夹表';

DROP TABLE IF EXISTS doc_document_category;
CREATE TABLE doc_document_category (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID',
    category_name VARCHAR(100) NOT NULL COMMENT '分类名称',
    category_code VARCHAR(50) COMMENT '分类编码',
    order_num INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档分类表';

-- =============================================
-- 12. 成本管理模块 (6张表)
-- =============================================

DROP TABLE IF EXISTS cst_mold_cost;
CREATE TABLE cst_mold_cost (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    mold_id BIGINT NOT NULL COMMENT '模具ID',
    cost_type VARCHAR(50) COMMENT '费用类型',
    cost_amount DECIMAL(18,2) COMMENT '费用金额',
    cost_date DATE COMMENT '费用日期',
    description VARCHAR(500) COMMENT '费用说明',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_mold_id (mold_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模具成本表';

DROP TABLE IF EXISTS cst_part_cost;
CREATE TABLE cst_part_cost (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    part_id BIGINT NOT NULL COMMENT '零部件ID',
    cost_type VARCHAR(50) COMMENT '成本类型',
    material_cost DECIMAL(18,4) COMMENT '材料成本',
    labor_cost DECIMAL(18,4) COMMENT '人工成本',
    manufacturing_cost DECIMAL(18,4) COMMENT '制造成本',
    total_cost DECIMAL(18,4) COMMENT '总成本',
    effective_date DATE COMMENT '生效日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_part_id (part_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='零部件成本表';

DROP TABLE IF EXISTS cst_outsource_cost;
CREATE TABLE cst_outsource_cost (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    order_id BIGINT NOT NULL COMMENT '外协单ID',
    supplier_id BIGINT COMMENT '供应商ID',
    cost_type VARCHAR(50) COMMENT '费用类型',
    cost_amount DECIMAL(18,2) COMMENT '费用金额',
    cost_date DATE COMMENT '费用日期',
    description VARCHAR(500) COMMENT '费用说明',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_order_id (order_id),
    INDEX idx_supplier_id (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='外协成本表';

DROP TABLE IF EXISTS cst_product_cost;
CREATE TABLE cst_product_cost (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    product_id BIGINT NOT NULL COMMENT '产品ID',
    cost_type VARCHAR(50) COMMENT '成本类型',
    material_cost DECIMAL(18,2) COMMENT '材料成本',
    labor_cost DECIMAL(18,2) COMMENT '人工成本',
    manufacturing_cost DECIMAL(18,2) COMMENT '制造成本',
    mold_amortization DECIMAL(18,2) COMMENT '模具摊销',
    packaging_cost DECIMAL(18,2) COMMENT '包装成本',
    transportation_cost DECIMAL(18,2) COMMENT '运输成本',
    total_cost DECIMAL(18,2) COMMENT '总成本',
    effective_date DATE COMMENT '生效日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品成本表';

DROP TABLE IF EXISTS cst_cost_snapshot;
CREATE TABLE cst_cost_snapshot (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    snapshot_code VARCHAR(50) NOT NULL COMMENT '快照编号',
    snapshot_name VARCHAR(200) COMMENT '快照名称',
    business_type VARCHAR(50) COMMENT '业务类型',
    business_id BIGINT COMMENT '业务ID',
    cost_data TEXT COMMENT '成本数据(JSON)',
    snapshot_date DATE COMMENT '快照日期',
    create_user_id BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_snapshot_code (snapshot_code),
    INDEX idx_business (business_type, business_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成本快照表';

DROP TABLE IF EXISTS cst_budget;
CREATE TABLE cst_budget (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '预算ID',
    budget_code VARCHAR(50) NOT NULL COMMENT '预算编号',
    budget_name VARCHAR(200) NOT NULL COMMENT '预算名称',
    budget_type VARCHAR(50) COMMENT '预算类型',
    project_id BIGINT COMMENT '关联项目ID',
    budget_amount DECIMAL(18,2) COMMENT '预算金额',
    actual_amount DECIMAL(18,2) DEFAULT 0 COMMENT '实际金额',
    remaining_amount DECIMAL(18,2) COMMENT '剩余金额',
    budget_year INT COMMENT '预算年度',
    status VARCHAR(20) COMMENT '状态',
    create_user_id BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_budget_code (budget_code),
    INDEX idx_project_id (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预算表';

DROP TABLE IF EXISTS cst_cost_detail;
CREATE TABLE cst_cost_detail (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    cost_id BIGINT NOT NULL COMMENT '成本ID',
    cost_type VARCHAR(50) COMMENT '成本类型',
    item_name VARCHAR(200) COMMENT '费用项目',
    amount DECIMAL(18,4) COMMENT '金额',
    unit_price DECIMAL(18,4) COMMENT '单价',
    quantity DECIMAL(12,4) COMMENT '数量',
    unit VARCHAR(20) COMMENT '单位',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_cost_id (cost_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成本明细表';

-- =============================================
-- 13. 知识库模块 (6张表)
-- =============================================

DROP TABLE IF EXISTS kb_category;
CREATE TABLE kb_category (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID',
    category_name VARCHAR(100) NOT NULL COMMENT '分类名称',
    category_code VARCHAR(50) COMMENT '分类编码',
    category_type VARCHAR(50) COMMENT '分类类型',
    icon VARCHAR(100) COMMENT '图标',
    order_num INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识库分类表';

DROP TABLE IF EXISTS kb_article;
CREATE TABLE kb_article (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '文章ID',
    article_code VARCHAR(50) COMMENT '文章编号',
    article_title VARCHAR(200) NOT NULL COMMENT '文章标题',
    category_id BIGINT COMMENT '分类ID',
    article_type VARCHAR(50) COMMENT '文章类型',
    content LONGTEXT COMMENT '文章内容',
    summary VARCHAR(500) COMMENT '摘要',
    keywords VARCHAR(200) COMMENT '关键词',
    tags VARCHAR(500) COMMENT '标签',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶',
    create_user_id BIGINT COMMENT '创建人',
    publish_time DATETIME COMMENT '发布时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_category_id (category_id),
    INDEX idx_status (status),
    INDEX idx_create_user (create_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识文章表';

DROP TABLE IF EXISTS kb_standard_part;
CREATE TABLE kb_standard_part (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    part_code VARCHAR(50) NOT NULL COMMENT '标准件编码',
    part_name VARCHAR(200) NOT NULL COMMENT '标准件名称',
    category_id BIGINT COMMENT '分类ID',
    standard_type VARCHAR(50) COMMENT '标准类型',
    specification VARCHAR(500) COMMENT '规格',
    material VARCHAR(200) COMMENT '材质',
    standard_no VARCHAR(100) COMMENT '标准号',
    manufacturer VARCHAR(200) COMMENT '制造商',
    supplier VARCHAR(200) COMMENT '供应商',
    unit_price DECIMAL(18,4) COMMENT '参考价格',
    unit VARCHAR(20) COMMENT '单位',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_part_code (part_code),
    INDEX idx_category_id (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标准件库表';

DROP TABLE IF EXISTS kb_material_lib;
CREATE TABLE kb_material_lib (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    material_code VARCHAR(50) NOT NULL COMMENT '物料编码',
    material_name VARCHAR(200) NOT NULL COMMENT '物料名称',
    category_id BIGINT COMMENT '分类ID',
    material_type VARCHAR(50) COMMENT '物料类型',
    specification VARCHAR(500) COMMENT '规格',
    density DECIMAL(10,4) COMMENT '密度',
    unit VARCHAR(20) COMMENT '单位',
    unit_price DECIMAL(18,4) COMMENT '参考价格',
    supplier VARCHAR(200) COMMENT '供应商',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_material_code (material_code),
    INDEX idx_category_id (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='材料库表';

DROP TABLE IF EXISTS kb_attachment;
CREATE TABLE kb_attachment (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    article_id BIGINT COMMENT '文章ID',
    file_name VARCHAR(200) NOT NULL COMMENT '文件名',
    file_path VARCHAR(500) NOT NULL COMMENT '文件路径',
    file_size BIGINT COMMENT '文件大小',
    file_type VARCHAR(50) COMMENT '文件类型',
    upload_user_id BIGINT COMMENT '上传人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_article_id (article_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识库附件表';

DROP TABLE IF EXISTS kb_comment;
CREATE TABLE kb_comment (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    article_id BIGINT NOT NULL COMMENT '文章ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父评论ID',
    comment_content TEXT NOT NULL COMMENT '评论内容',
    comment_user_id BIGINT COMMENT '评论人',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_article_id (article_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识库评论表';

DROP TABLE IF EXISTS kb_knowledge_tag;
CREATE TABLE kb_knowledge_tag (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    tag_name VARCHAR(50) NOT NULL COMMENT '标签名称',
    tag_type VARCHAR(50) COMMENT '标签类型',
    color VARCHAR(20) COMMENT '标签颜色',
    order_num INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_tag_name (tag_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识标签表';

-- =============================================
-- 14. 报表管理模块 (4张表)
-- =============================================

DROP TABLE IF EXISTS rpt_dashboard_config;
CREATE TABLE rpt_dashboard_config (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    config_name VARCHAR(200) NOT NULL COMMENT '配置名称',
    config_code VARCHAR(50) COMMENT '配置编码',
    dashboard_type VARCHAR(50) COMMENT '仪表盘类型',
    layout_config TEXT COMMENT '布局配置(JSON)',
    chart_config TEXT COMMENT '图表配置(JSON)',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认',
    create_user_id BIGINT COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_config_code (config_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仪表盘配置表';

DROP TABLE IF EXISTS rpt_report_template;
CREATE TABLE rpt_report_template (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '模板ID',
    template_name VARCHAR(200) NOT NULL COMMENT '模板名称',
    template_code VARCHAR(50) NOT NULL COMMENT '模板编码',
    report_type VARCHAR(50) COMMENT '报表类型',
    template_content TEXT COMMENT '模板内容',
    query_sql TEXT COMMENT '查询SQL',
    parameters TEXT COMMENT '参数定义(JSON)',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_template_code (template_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报表模板表';

DROP TABLE IF EXISTS rpt_schedule_task;
CREATE TABLE rpt_schedule_task (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '任务ID',
    task_name VARCHAR(200) NOT NULL COMMENT '任务名称',
    task_code VARCHAR(50) COMMENT '任务编码',
    template_id BIGINT COMMENT '报表模板ID',
    cron_expression VARCHAR(100) COMMENT 'Cron表达式',
    task_params TEXT COMMENT '任务参数',
    status TINYINT DEFAULT 1 COMMENT '状态',
    last_run_time DATETIME COMMENT '上次执行时间',
    next_run_time DATETIME COMMENT '下次执行时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_task_code (task_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定时任务表';

DROP TABLE IF EXISTS rpt_schedule_task_log;
CREATE TABLE rpt_schedule_task_log (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    run_status TINYINT COMMENT '执行状态(0失败 1成功)',
    run_time DATETIME COMMENT '执行时间',
    duration BIGINT COMMENT '执行耗时(ms)',
    error_msg TEXT COMMENT '错误信息',
    result_data TEXT COMMENT '执行结果',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_task_id (task_id),
    INDEX idx_run_time (run_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定时任务执行日志表';

-- =============================================
-- 15. ERP同步模块 (4张表)
-- =============================================

DROP TABLE IF EXISTS erp_sync_log;
CREATE TABLE erp_sync_log (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    sync_type VARCHAR(50) COMMENT '同步类型',
    sync_direction VARCHAR(20) COMMENT '同步方向(TO_ERP/FROM_ERP)',
    sync_status TINYINT COMMENT '同步状态(0失败 1成功)',
    sync_count INT DEFAULT 0 COMMENT '同步数量',
    error_msg TEXT COMMENT '错误信息',
    sync_time DATETIME COMMENT '同步时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_sync_type (sync_type),
    INDEX idx_sync_time (sync_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='ERP同步日志表';

DROP TABLE IF EXISTS erp_material_mapping;
CREATE TABLE erp_material_mapping (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    pms_product_id BIGINT COMMENT 'PMS产品ID',
    pms_part_id BIGINT COMMENT 'PMS零部件ID',
    erp_material_code VARCHAR(50) COMMENT 'ERP物料编码',
    erp_material_name VARCHAR(200) COMMENT 'ERP物料名称',
    mapping_status TINYINT DEFAULT 1 COMMENT '映射状态',
    last_sync_time DATETIME COMMENT '最后同步时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_erp_material (erp_material_code),
    INDEX idx_pms_product (pms_product_id),
    INDEX idx_pms_part (pms_part_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='ERP物料映射表';

DROP TABLE IF EXISTS erp_bom_mapping;
CREATE TABLE erp_bom_mapping (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    pms_bom_id BIGINT COMMENT 'PMS BOM ID',
    pms_bom_item_id BIGINT COMMENT 'PMS BOM项ID',
    erp_bom_no VARCHAR(50) COMMENT 'ERP BOM编号',
    erp_bom_item_no VARCHAR(50) COMMENT 'ERP BOM项编号',
    mapping_status TINYINT DEFAULT 1 COMMENT '映射状态',
    last_sync_time DATETIME COMMENT '最后同步时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_pms_bom (pms_bom_id),
    INDEX idx_erp_bom (erp_bom_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='ERP BOM映射表';

DROP TABLE IF EXISTS erp_supplier_mapping;
CREATE TABLE erp_supplier_mapping (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    pms_supplier_id BIGINT COMMENT 'PMS供应商ID',
    erp_supplier_code VARCHAR(50) COMMENT 'ERP供应商编码',
    erp_supplier_name VARCHAR(200) COMMENT 'ERP供应商名称',
    mapping_status TINYINT DEFAULT 1 COMMENT '映射状态',
    last_sync_time DATETIME COMMENT '最后同步时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_erp_supplier (erp_supplier_code),
    INDEX idx_pms_supplier (pms_supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='ERP供应商映射表';

-- =============================================
-- 初始化数据
-- =============================================

-- 初始化部门 (6条)
INSERT INTO sys_dept (id, parent_id, dept_name, dept_code, order_num, leader, phone, status) VALUES
(1, 0, '总公司', 'ROOT', 1, '张总', '13800000001', 1),
(2, 1, '研发部', 'RD', 2, '李经理', '13800000002', 1),
(3, 1, '生产部', 'PROD', 3, '王经理', '13800000003', 1),
(4, 1, '质量部', 'QC', 4, '赵经理', '13800000004', 1),
(5, 1, '采购部', 'PURCHASE', 5, '钱经理', '13800000005', 1),
(6, 1, '销售部', 'SALES', 6, '孙经理', '13800000006', 1);

-- 初始化岗位 (6条)
INSERT INTO sys_post (id, post_code, post_name, order_num, status) VALUES
(1, 'CEO', '总经理', 1, 1),
(2, 'MANAGER', '部门经理', 2, 1),
(3, 'ENGINEER', '工程师', 3, 1),
(4, 'TECHNICIAN', '技术员', 4, 1),
(5, 'INSPECTOR', '质检员', 5, 1),
(6, 'OPERATOR', '操作员', 6, 1);

-- 初始化角色 (7条)
INSERT INTO sys_role (id, role_name, role_code, data_scope, status) VALUES
(1, '超级管理员', 'SUPER_ADMIN', 1, 1),
(2, '系统管理员', 'ADMIN', 1, 1),
(3, '项目经理', 'PROJECT_MANAGER', 3, 1),
(4, '研发工程师', 'RD_ENGINEER', 4, 1),
(5, '质量工程师', 'QC_ENGINEER', 4, 1),
(6, '采购专员', 'PURCHASE_SPECIALIST', 4, 1),
(7, '普通用户', 'USER', 4, 1);

-- 初始化用户 (6条, 密码BCrypt加密: admin123)
INSERT INTO sys_user (id, username, password, real_name, email, phone, dept_id, post_id, status) VALUES
(1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '超级管理员', 'admin@pms.com', '13800000000', 1, 1, 1),
(2, 'zhangsan', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '张三', 'zhangsan@pms.com', '13800000011', 2, 2, 1),
(3, 'lisi', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '李四', 'lisi@pms.com', '13800000012', 2, 3, 1),
(4, 'wangwu', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '王五', 'wangwu@pms.com', '13800000013', 3, 4, 1),
(5, 'zhaoliu', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '赵六', 'zhaoliu@pms.com', '13800000014', 4, 5, 1),
(6, 'sunqi', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '孙七', 'sunqi@pms.com', '13800000015', 5, 6, 1);

-- 用户角色关联 (6条)
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1), (2, 3), (3, 4), (4, 4), (5, 5), (6, 6);

-- 初始化菜单 (120+条)
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, visible, status) VALUES
-- 一级菜单
(1, 0, '系统管理', 'M', '/system', NULL, NULL, 'system', 1, 1, 1),
(2, 0, '样品管理', 'M', '/sample', NULL, NULL, 'sample', 2, 1, 1),
(3, 0, '产品管理', 'M', '/product', NULL, NULL, 'product', 3, 1, 1),
(4, 0, '项目管理', 'M', '/project', NULL, NULL, 'project', 4, 1, 1),
(5, 0, 'BOM管理', 'M', '/bom', NULL, NULL, 'bom', 5, 1, 1),
(6, 0, '零部件管理', 'M', '/part', NULL, NULL, 'part', 6, 1, 1),
(7, 0, '模具管理', 'M', '/mold', NULL, NULL, 'mold', 7, 1, 1),
(8, 0, '变更管理', 'M', '/change', NULL, NULL, 'change', 8, 1, 1),
(9, 0, '供应商管理', 'M', '/supplier', NULL, NULL, 'supplier', 9, 1, 1),
(10, 0, '质量管理', 'M', '/quality', NULL, NULL, 'quality', 10, 1, 1),
(11, 0, '文档管理', 'M', '/document', NULL, NULL, 'document', 11, 1, 1),
(12, 0, '成本管理', 'M', '/cost', NULL, NULL, 'cost', 12, 1, 1),
(13, 0, '知识库', 'M', '/knowledge', NULL, NULL, 'knowledge', 13, 1, 1),
(14, 0, '报表管理', 'M', '/report', NULL, NULL, 'report', 14, 1, 1),
(15, 0, 'ERP同步', 'M', '/erp', NULL, NULL, 'erp', 15, 1, 1),
-- 系统管理子菜单
(101, 1, '用户管理', 'C', '/system/user', NULL, 'system:user:list', 'user', 1, 1, 1),
(102, 101, '新增用户', 'F', NULL, NULL, 'system:user:add', NULL, 1, 1, 1),
(103, 101, '编辑用户', 'F', NULL, NULL, 'system:user:edit', NULL, 2, 1, 1),
(104, 101, '删除用户', 'F', NULL, NULL, 'system:user:delete', NULL, 3, 1, 1),
(105, 101, '重置密码', 'F', NULL, NULL, 'system:user:resetPwd', NULL, 4, 1, 1),
(106, 1, '角色管理', 'C', '/system/role', NULL, 'system:role:list', 'role', 2, 1, 1),
(107, 106, '新增角色', 'F', NULL, NULL, 'system:role:add', NULL, 1, 1, 1),
(108, 106, '编辑角色', 'F', NULL, NULL, 'system:role:edit', NULL, 2, 1, 1),
(109, 106, '删除角色', 'F', NULL, NULL, 'system:role:delete', NULL, 3, 1, 1),
(110, 1, '菜单管理', 'C', '/system/menu', NULL, 'system:menu:list', 'menu', 3, 1, 1),
(111, 110, '新增菜单', 'F', NULL, NULL, 'system:menu:add', NULL, 1, 1, 1),
(112, 110, '编辑菜单', 'F', NULL, NULL, 'system:menu:edit', NULL, 2, 1, 1),
(113, 110, '删除菜单', 'F', NULL, NULL, 'system:menu:delete', NULL, 3, 1, 1),
(114, 1, '部门管理', 'C', '/system/dept', NULL, 'system:dept:list', 'dept', 4, 1, 1),
(115, 114, '新增部门', 'F', NULL, NULL, 'system:dept:add', NULL, 1, 1, 1),
(116, 114, '编辑部门', 'F', NULL, NULL, 'system:dept:edit', NULL, 2, 1, 1),
(117, 114, '删除部门', 'F', NULL, NULL, 'system:dept:delete', NULL, 3, 1, 1),
(118, 1, '岗位管理', 'C', '/system/post', NULL, 'system:post:list', 'post', 5, 1, 1),
(119, 118, '新增岗位', 'F', NULL, NULL, 'system:post:add', NULL, 1, 1, 1),
(120, 118, '编辑岗位', 'F', NULL, NULL, 'system:post:edit', NULL, 2, 1, 1),
(121, 118, '删除岗位', 'F', NULL, NULL, 'system:post:delete', NULL, 3, 1, 1),
(122, 1, '字典管理', 'C', '/system/dict', NULL, 'system:dict:list', 'dict', 6, 1, 1),
(123, 122, '新增字典', 'F', NULL, NULL, 'system:dict:add', NULL, 1, 1, 1),
(124, 122, '编辑字典', 'F', NULL, NULL, 'system:dict:edit', NULL, 2, 1, 1),
(125, 122, '删除字典', 'F', NULL, NULL, 'system:dict:delete', NULL, 3, 1, 1),
(126, 1, '系统配置', 'C', '/system/config', NULL, 'system:config:list', 'config', 7, 1, 1),
(127, 126, '新增配置', 'F', NULL, NULL, 'system:config:add', NULL, 1, 1, 1),
(128, 126, '编辑配置', 'F', NULL, NULL, 'system:config:edit', NULL, 2, 1, 1),
(129, 1, '操作日志', 'C', '/system/operLog', NULL, 'system:operLog:list', 'log', 8, 1, 1),
(130, 1, '登录日志', 'C', '/system/loginLog', NULL, 'system:loginLog:list', 'log', 9, 1, 1),
(131, 1, '通知公告', 'C', '/system/notice', NULL, 'system:notice:list', 'notice', 10, 1, 1),
(132, 131, '新增公告', 'F', NULL, NULL, 'system:notice:add', NULL, 1, 1, 1),
(133, 131, '编辑公告', 'F', NULL, NULL, 'system:notice:edit', NULL, 2, 1, 1),
-- 样品管理子菜单
(201, 2, '样品列表', 'C', '/sample/list', NULL, 'sample:list', 'list', 1, 1, 1),
(202, 201, '新增样品', 'F', NULL, NULL, 'sample:add', NULL, 1, 1, 1),
(203, 201, '编辑样品', 'F', NULL, NULL, 'sample:edit', NULL, 2, 1, 1),
(204, 201, '删除样品', 'F', NULL, NULL, 'sample:delete', NULL, 3, 1, 1),
(205, 2, '分析配置', 'C', '/sample/analysisConfig', NULL, 'sample:analysisConfig:list', 'config', 2, 1, 1),
(206, 2, '分析结果', 'C', '/sample/analysisResult', NULL, 'sample:analysisResult:list', 'result', 3, 1, 1),
(207, 2, '分析报告', 'C', '/sample/analysisReport', NULL, 'sample:analysisReport:list', 'report', 4, 1, 1),
-- 产品管理子菜单
(301, 3, '产品列表', 'C', '/product/list', NULL, 'product:list', 'list', 1, 1, 1),
(302, 301, '新增产品', 'F', NULL, NULL, 'product:add', NULL, 1, 1, 1),
(303, 301, '编辑产品', 'F', NULL, NULL, 'product:edit', NULL, 2, 1, 1),
(304, 301, '删除产品', 'F', NULL, NULL, 'product:delete', NULL, 3, 1, 1),
(305, 3, '产品样品', 'C', '/product/sample', NULL, 'product:sample:list', 'sample', 2, 1, 1),
(306, 3, '产品模具', 'C', '/product/mold', NULL, 'product:mold:list', 'mold', 3, 1, 1),
(307, 3, '产品成本', 'C', '/product/cost', NULL, 'product:cost:list', 'cost', 4, 1, 1),
-- 项目管理子菜单
(401, 4, '项目列表', 'C', '/project/list', NULL, 'project:list', 'list', 1, 1, 1),
(402, 401, '新增项目', 'F', NULL, NULL, 'project:add', NULL, 1, 1, 1),
(403, 401, '编辑项目', 'F', NULL, NULL, 'project:edit', NULL, 2, 1, 1),
(404, 401, '删除项目', 'F', NULL, NULL, 'project:delete', NULL, 3, 1, 1),
(405, 4, '里程碑管理', 'C', '/project/milestone', NULL, 'project:milestone:list', 'milestone', 2, 1, 1),
(406, 4, '任务管理', 'C', '/project/task', NULL, 'project:task:list', 'task', 3, 1, 1),
(407, 406, '新增任务', 'F', NULL, NULL, 'project:task:add', NULL, 1, 1, 1),
(408, 406, '编辑任务', 'F', NULL, NULL, 'project:task:edit', NULL, 2, 1, 1),
(409, 4, '项目成员', 'C', '/project/member', NULL, 'project:member:list', 'member', 4, 1, 1),
(410, 4, '项目模板', 'C', '/project/template', NULL, 'project:template:list', 'template', 5, 1, 1),
(411, 4, '项目风险', 'C', '/project/risk', NULL, 'project:risk:list', 'risk', 6, 1, 1),
-- BOM管理子菜单
(501, 5, 'BOM列表', 'C', '/bom/list', NULL, 'bom:list', 'list', 1, 1, 1),
(502, 501, '新增BOM', 'F', NULL, NULL, 'bom:add', NULL, 1, 1, 1),
(503, 501, '编辑BOM', 'F', NULL, NULL, 'bom:edit', NULL, 2, 1, 1),
(504, 501, '删除BOM', 'F', NULL, NULL, 'bom:delete', NULL, 3, 1, 1),
(505, 5, 'BOM明细', 'C', '/bom/item', NULL, 'bom:item:list', 'detail', 2, 1, 1),
(506, 5, '版本历史', 'C', '/bom/versionLog', NULL, 'bom:versionLog:list', 'version', 3, 1, 1),
(507, 5, 'BOM对比', 'C', '/bom/compare', NULL, 'bom:compare', 'compare', 4, 1, 1),
-- 零部件管理子菜单
(601, 6, '零件分类', 'C', '/part/category', NULL, 'part:category:list', 'category', 1, 1, 1),
(602, 6, '零件列表', 'C', '/part/list', NULL, 'part:list', 'list', 2, 1, 1),
(603, 602, '新增零件', 'F', NULL, NULL, 'part:add', NULL, 1, 1, 1),
(604, 602, '编辑零件', 'F', NULL, NULL, 'part:edit', NULL, 2, 1, 1),
(605, 602, '删除零件', 'F', NULL, NULL, 'part:delete', NULL, 3, 1, 1),
(606, 6, '零件供应商', 'C', '/part/supplier', NULL, 'part:supplier:list', 'supplier', 3, 1, 1),
-- 模具管理子菜单
(701, 7, '模具列表', 'C', '/mold/list', NULL, 'mold:list', 'list', 1, 1, 1),
(702, 701, '新增模具', 'F', NULL, NULL, 'mold:add', NULL, 1, 1, 1),
(703, 701, '编辑模具', 'F', NULL, NULL, 'mold:edit', NULL, 2, 1, 1),
(704, 7, '维保记录', 'C', '/mold/maintenance', NULL, 'mold:maintenance:list', 'maintenance', 2, 1, 1),
(705, 7, '生命周期', 'C', '/mold/lifecycle', NULL, 'mold:lifecycle:list', 'lifecycle', 3, 1, 1),
(706, 7, '试模记录', 'C', '/mold/trial', NULL, 'mold:trial:list', 'trial', 4, 1, 1),
(707, 7, '备件管理', 'C', '/mold/sparePart', NULL, 'mold:sparePart:list', 'spare', 5, 1, 1),
-- 变更管理子菜单
(801, 8, '变更单列表', 'C', '/change/order', NULL, 'change:order:list', 'list', 1, 1, 1),
(802, 801, '新增变更', 'F', NULL, NULL, 'change:order:add', NULL, 1, 1, 1),
(803, 801, '编辑变更', 'F', NULL, NULL, 'change:order:edit', NULL, 2, 1, 1),
(804, 8, '审批记录', 'C', '/change/approval', NULL, 'change:approval:list', 'approval', 2, 1, 1),
(805, 8, '审批流程配置', 'C', '/change/approvalConfig', NULL, 'change:approvalConfig:list', 'config', 3, 1, 1),
(806, 8, '变更任务', 'C', '/change/task', NULL, 'change:task:list', 'task', 4, 1, 1),
-- 供应商管理子菜单
(901, 9, '供应商列表', 'C', '/supplier/list', NULL, 'supplier:list', 'list', 1, 1, 1),
(902, 901, '新增供应商', 'F', NULL, NULL, 'supplier:add', NULL, 1, 1, 1),
(903, 901, '编辑供应商', 'F', NULL, NULL, 'supplier:edit', NULL, 2, 1, 1),
(904, 9, '外协订单', 'C', '/supplier/outsourceOrder', NULL, 'supplier:outsourceOrder:list', 'order', 2, 1, 1),
(905, 9, '外协验收', 'C', '/supplier/outsourceAcceptance', NULL, 'supplier:outsourceAcceptance:list', 'acceptance', 3, 1, 1),
(906, 9, '供应商评估', 'C', '/supplier/evaluation', NULL, 'supplier:evaluation:list', 'evaluation', 4, 1, 1),
(907, 9, '供应商审核', 'C', '/supplier/audit', NULL, 'supplier:audit:list', 'audit', 5, 1, 1),
-- 质量管理子菜单
(1001, 10, '检验计划', 'C', '/quality/inspectionPlan', NULL, 'quality:inspectionPlan:list', 'plan', 1, 1, 1),
(1002, 10, '来料检验', 'C', '/quality/incomingInspection', NULL, 'quality:incomingInspection:list', 'incoming', 2, 1, 1),
(1003, 10, '试模检验', 'C', '/quality/trialInspection', NULL, 'quality:trialInspection:list', 'trial', 3, 1, 1),
(1004, 10, '装配检验', 'C', '/quality/assemblyInspection', NULL, 'quality:assemblyInspection:list', 'assembly', 4, 1, 1),
(1005, 10, '出货检验', 'C', '/quality/outgoingInspection', NULL, 'quality:outgoingInspection:list', 'outgoing', 5, 1, 1),
(1006, 10, 'NCR管理', 'C', '/quality/ncr', NULL, 'quality:ncr:list', 'ncr', 6, 1, 1),
(1007, 1006, '新增NCR', 'F', NULL, NULL, 'quality:ncr:add', NULL, 1, 1, 1),
(1008, 10, 'CAPA管理', 'C', '/quality/capa', NULL, 'quality:capa:list', 'capa', 7, 1, 1),
(1009, 10, '测量设备', 'C', '/quality/measuringEquipment', NULL, 'quality:measuringEquipment:list', 'equipment', 8, 1, 1),
(1010, 10, '检验标准', 'C', '/quality/inspectionStandard', NULL, 'quality:inspectionStandard:list', 'standard', 9, 1, 1),
-- 文档管理子菜单
(1101, 11, '文档列表', 'C', '/document/list', NULL, 'document:list', 'list', 1, 1, 1),
(1102, 1101, '上传文档', 'F', NULL, NULL, 'document:upload', NULL, 1, 1, 1),
(1103, 1101, '编辑文档', 'F', NULL, NULL, 'document:edit', NULL, 2, 1, 1),
(1104, 1101, '删除文档', 'F', NULL, NULL, 'document:delete', NULL, 3, 1, 1),
(1105, 11, '文件夹管理', 'C', '/document/folder', NULL, 'document:folder:list', 'folder', 2, 1, 1),
(1106, 11, '文档分类', 'C', '/document/category', NULL, 'document:category:list', 'category', 3, 1, 1),
(1107, 11, '文档审批', 'C', '/document/approval', NULL, 'document:approval:list', 'approval', 4, 1, 1),
-- 成本管理子菜单
(1201, 12, '模具成本', 'C', '/cost/moldCost', NULL, 'cost:moldCost:list', 'mold', 1, 1, 1),
(1202, 12, '零件成本', 'C', '/cost/partCost', NULL, 'cost:partCost:list', 'part', 2, 1, 1),
(1203, 12, '外协成本', 'C', '/cost/outsourceCost', NULL, 'cost:outsourceCost:list', 'outsource', 3, 1, 1),
(1204, 12, '产品成本', 'C', '/cost/productCost', NULL, 'cost:productCost:list', 'product', 4, 1, 1),
(1205, 12, '成本快照', 'C', '/cost/costSnapshot', NULL, 'cost:costSnapshot:list', 'snapshot', 5, 1, 1),
(1206, 12, '预算管理', 'C', '/cost/budget', NULL, 'cost:budget:list', 'budget', 6, 1, 1),
-- 知识库子菜单
(1301, 13, '知识分类', 'C', '/knowledge/category', NULL, 'knowledge:category:list', 'category', 1, 1, 1),
(1302, 13, '文章管理', 'C', '/knowledge/article', NULL, 'knowledge:article:list', 'article', 2, 1, 1),
(1303, 1302, '新增文章', 'F', NULL, NULL, 'knowledge:article:add', NULL, 1, 1, 1),
(1304, 1302, '编辑文章', 'F', NULL, NULL, 'knowledge:article:edit', NULL, 2, 1, 1),
(1305, 13, '标准件库', 'C', '/knowledge/standardPart', NULL, 'knowledge:standardPart:list', 'standard', 3, 1, 1),
(1306, 13, '材料库', 'C', '/knowledge/materialLib', NULL, 'knowledge:materialLib:list', 'material', 4, 1, 1),
(1307, 13, '标签管理', 'C', '/knowledge/tag', NULL, 'knowledge:tag:list', 'tag', 5, 1, 1),
-- 报表管理子菜单
(1401, 14, '仪表盘配置', 'C', '/report/dashboardConfig', NULL, 'report:dashboardConfig:list', 'dashboard', 1, 1, 1),
(1402, 14, '报表模板', 'C', '/report/reportTemplate', NULL, 'report:reportTemplate:list', 'template', 2, 1, 1),
(1403, 14, '定时任务', 'C', '/report/scheduleTask', NULL, 'report:scheduleTask:list', 'schedule', 3, 1, 1),
(1404, 14, '任务日志', 'C', '/report/scheduleTaskLog', NULL, 'report:scheduleTaskLog:list', 'log', 4, 1, 1),
-- ERP同步子菜单
(1501, 15, '同步日志', 'C', '/erp/syncLog', NULL, 'erp:syncLog:list', 'log', 1, 1, 1),
(1502, 15, '物料映射', 'C', '/erp/materialMapping', NULL, 'erp:materialMapping:list', 'material', 2, 1, 1),
(1503, 15, 'BOM映射', 'C', '/erp/bomMapping', NULL, 'erp:bomMapping:list', 'bom', 3, 1, 1),
(1504, 15, '供应商映射', 'C', '/erp/supplierMapping', NULL, 'erp:supplierMapping:list', 'supplier', 4, 1, 1);

-- 角色菜单关联 (超级管理员拥有所有菜单权限)
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu WHERE status = 1;

-- 项目经理角色菜单
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(3, 2), (3, 201), (3, 202), (3, 203), (3, 3), (3, 301), (3, 302), (3, 303),
(3, 4), (3, 401), (3, 402), (3, 403), (3, 404), (3, 405), (3, 406), (3, 407), (3, 408), (3, 409), (3, 410), (3, 411),
(3, 5), (3, 501), (3, 502), (3, 503), (3, 505), (3, 506), (3, 507),
(3, 6), (3, 601), (3, 602), (3, 603), (3, 604),
(3, 7), (3, 701), (3, 702), (3, 703), (3, 704), (3, 705), (3, 706),
(3, 8), (3, 801), (3, 802), (3, 803), (3, 804), (3, 806),
(3, 9), (3, 901), (3, 902), (3, 903), (3, 904), (3, 905), (3, 906),
(3, 10), (3, 1001), (3, 1002), (3, 1003), (3, 1004), (3, 1005), (3, 1006), (3, 1007), (3, 1008),
(3, 11), (3, 1101), (3, 1102), (3, 1103), (3, 1105),
(3, 12), (3, 1201), (3, 1202), (3, 1203), (3, 1204), (3, 1205), (3, 1206),
(3, 13), (3, 1301), (3, 1302), (3, 1303), (3, 1304), (3, 1305), (3, 1306),
(3, 14), (3, 1401), (3, 1402);

-- 研发工程师角色菜单
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(4, 2), (4, 201), (4, 3), (4, 301), (4, 4), (4, 401), (4, 406), (4, 407), (4, 408),
(4, 5), (4, 501), (4, 502), (4, 503), (4, 505), (4, 6), (4, 601), (4, 602), (4, 603), (4, 604),
(4, 7), (4, 701), (4, 8), (4, 801), (4, 802), (4, 803),
(4, 11), (4, 1101), (4, 1102), (4, 1103), (4, 1105),
(4, 13), (4, 1301), (4, 1302), (4, 1303), (4, 1304), (4, 1305), (4, 1306);

-- 字典类型 (60+条)
INSERT INTO sys_dict_type (id, dict_name, dict_type, status) VALUES
(1, '用户状态', 'sys_user_status', 1),
(2, '性别', 'sys_user_sex', 1),
(3, '菜单类型', 'sys_menu_type', 1),
(4, '显示状态', 'sys_show_hide', 1),
(5, '是否状态', 'sys_yes_no', 1),
(6, '操作类型', 'sys_oper_type', 1),
(7, '操作状态', 'sys_oper_status', 1),
(8, '登录状态', 'sys_login_status', 1),
(9, '通知类型', 'sys_notice_type', 1),
(10, '数据范围', 'sys_data_scope', 1),
(11, '项目状态', 'pj_project_status', 1),
(12, '项目类型', 'pj_project_type', 1),
(13, '项目优先级', 'pj_priority', 1),
(14, '任务状态', 'pj_task_status', 1),
(15, '任务类型', 'pj_task_type', 1),
(16, '产品状态', 'pd_product_status', 1),
(17, '产品类型', 'pd_product_type', 1),
(18, '样品状态', 'sp_sample_status', 1),
(19, '样品类型', 'sp_sample_type', 1),
(20, 'BOM状态', 'bom_status', 1),
(21, '零部件状态', 'pt_part_status', 1),
(22, '零部件类型', 'pt_part_type', 1),
(23, '模具状态', 'md_mold_status', 1),
(24, '模具类型', 'md_mold_type', 1),
(25, '模具分类', 'md_mold_category', 1),
(26, '维保类型', 'md_maintenance_type', 1),
(27, '试模结果', 'md_trial_result', 1),
(28, '变更单状态', 'chg_change_status', 1),
(29, '变更类型', 'chg_change_type', 1),
(30, '变更等级', 'chg_change_level', 1),
(31, '审批状态', 'chg_approval_status', 1),
(32, '供应商状态', 'sup_supplier_status', 1),
(33, '供应商类型', 'sup_supplier_type', 1),
(34, '供应商等级', 'sup_qualification_level', 1),
(35, '外协单状态', 'sup_order_status', 1),
(36, '外协类型', 'sup_order_type', 1),
(37, '验收结果', 'sup_acceptance_result', 1),
(38, '检验结果', 'qc_inspection_result', 1),
(39, '检验类型', 'qc_inspection_type', 1),
(40, 'NCR状态', 'qc_ncr_status', 1),
(41, 'NCR类型', 'qc_ncr_type', 1),
(42, '不合格严重程度', 'qc_ncr_severity', 1),
(43, 'NCR处置方式', 'qc_ncr_disposition', 1),
(44, 'CAPA状态', 'qc_capa_status', 1),
(45, 'CAPA类型', 'qc_capa_type', 1),
(46, '文档状态', 'doc_document_status', 1),
(47, '文档类型', 'doc_document_type', 1),
(48, '分享权限', 'doc_share_permission', 1),
(49, '文章状态', 'kb_article_status', 1),
(50, '文章类型', 'kb_article_type', 1),
(51, '预算状态', 'cst_budget_status', 1),
(52, '预算类型', 'cst_budget_type', 1),
(53, '成本类型', 'cst_cost_type', 1),
(54, '同步状态', 'erp_sync_status', 1),
(55, '同步方向', 'erp_sync_direction', 1),
(56, '审核结果', 'sup_audit_result', 1),
(57, '审核类型', 'sup_audit_type', 1),
(58, '事件类型', 'md_lifecycle_event', 1),
(59, '报表类型', 'rpt_report_type', 1),
(60, '项目成员角色', 'pj_member_role', 1);

-- 字典数据 (150+条)
INSERT INTO sys_dict_data (dict_type, dict_label, dict_value, order_num, is_default, status) VALUES
-- 用户状态
('sys_user_status', '正常', '1', 1, 1, 1),
('sys_user_status', '停用', '0', 2, 0, 1),
-- 性别
('sys_user_sex', '男', '0', 1, 1, 1),
('sys_user_sex', '女', '1', 2, 0, 1),
-- 菜单类型
('sys_menu_type', '目录', 'M', 1, 0, 1),
('sys_menu_type', '菜单', 'C', 2, 0, 1),
('sys_menu_type', '按钮', 'F', 3, 0, 1),
-- 是否
('sys_yes_no', '是', '1', 1, 1, 1),
('sys_yes_no', '否', '0', 2, 0, 1),
-- 显示状态
('sys_show_hide', '显示', '1', 1, 1, 1),
('sys_show_hide', '隐藏', '0', 2, 0, 1),
-- 通知类型
('sys_notice_type', '通知', '1', 1, 1, 1),
('sys_notice_type', '公告', '2', 2, 0, 1),
-- 数据范围
('sys_data_scope', '全部数据', '1', 1, 0, 1),
('sys_data_scope', '部门数据', '2', 2, 0, 1),
('sys_data_scope', '本部门及以下', '3', 3, 1, 1),
('sys_data_scope', '本人数据', '4', 4, 0, 1),
-- 项目状态
('pj_project_status', '草稿', 'DRAFT', 1, 0, 1),
('pj_project_status', '进行中', 'IN_PROGRESS', 2, 0, 1),
('pj_project_status', '已完成', 'COMPLETED', 3, 0, 1),
('pj_project_status', '已暂停', 'PAUSED', 4, 0, 1),
('pj_project_status', '已取消', 'CANCELLED', 5, 0, 1),
-- 项目类型
('pj_project_type', '新产品开发', 'NEW_PRODUCT', 1, 0, 1),
('pj_project_type', '产品改进', 'IMPROVEMENT', 2, 0, 1),
('pj_project_type', '模具开发', 'MOLD_DEV', 3, 0, 1),
('pj_project_type', '工艺优化', 'PROCESS_OPT', 4, 0, 1),
-- 项目优先级
('pj_priority', '高', 'HIGH', 1, 0, 1),
('pj_priority', '中', 'MEDIUM', 2, 1, 1),
('pj_priority', '低', 'LOW', 3, 0, 1),
-- 任务状态
('pj_task_status', '待办', 'TODO', 1, 0, 1),
('pj_task_status', '进行中', 'IN_PROGRESS', 2, 0, 1),
('pj_task_status', '已完成', 'DONE', 3, 0, 1),
('pj_task_status', '已关闭', 'CLOSED', 4, 0, 1),
-- 任务类型
('pj_task_type', '设计', 'DESIGN', 1, 0, 1),
('pj_task_type', '开发', 'DEVELOPMENT', 2, 0, 1),
('pj_task_type', '测试', 'TESTING', 3, 0, 1),
('pj_task_type', '评审', 'REVIEW', 4, 0, 1),
('pj_task_type', '文档', 'DOCUMENTATION', 5, 0, 1),
-- 产品状态
('pd_product_status', '草稿', 'DRAFT', 1, 0, 1),
('pd_product_status', '设计中', 'DESIGNING', 2, 0, 1),
('pd_product_status', '验证中', 'VERIFYING', 3, 0, 1),
('pd_product_status', '已发布', 'RELEASED', 4, 0, 1),
('pd_product_status', '已停用', 'OBSOLETE', 5, 0, 1),
-- 产品类型
('pd_product_type', '成品', 'FINISHED', 1, 0, 1),
('pd_product_type', '半成品', 'SEMI_FINISHED', 2, 0, 1),
('pd_product_type', '组件', 'ASSEMBLY', 3, 0, 1),
-- 样品状态
('sp_sample_status', '待处理', 'PENDING', 1, 0, 1),
('sp_sample_status', '分析中', 'IN_ANALYSIS', 2, 0, 1),
('sp_sample_status', '已批准', 'APPROVED', 3, 0, 1),
('sp_sample_status', '已拒绝', 'REJECTED', 4, 0, 1),
-- 样品类型
('sp_sample_type', '原型样件', 'PROTOTYPE', 1, 0, 1),
('sp_sample_type', '试模样件', 'TRIAL', 2, 0, 1),
('sp_sample_type', '量产样件', 'PRODUCTION', 3, 0, 1),
-- BOM状态
('bom_status', '草稿', 'DRAFT', 1, 0, 1),
('bom_status', '审批中', 'APPROVING', 2, 0, 1),
('bom_status', '已发布', 'RELEASED', 3, 0, 1),
('bom_status', '已作废', 'OBSOLETE', 4, 0, 1),
-- 零部件状态
('pt_part_status', '草稿', 'DRAFT', 1, 0, 1),
('pt_part_status', '审批中', 'APPROVING', 2, 0, 1),
('pt_part_status', '已发布', 'RELEASED', 3, 0, 1),
('pt_part_status', '已停用', 'OBSOLETE', 4, 0, 1),
-- 零部件类型
('pt_part_type', '自制件', 'SELF_MADE', 1, 0, 1),
('pt_part_type', '外购件', 'PURCHASED', 2, 0, 1),
('pt_part_type', '外协件', 'OUTSOURCED', 3, 0, 1),
('pt_part_type', '标准件', 'STANDARD', 4, 0, 1),
-- 模具状态
('md_mold_status', '正常', 'NORMAL', 1, 0, 1),
('md_mold_status', '维修中', 'REPAIRING', 2, 0, 1),
('md_mold_status', '报废', 'SCRAPPED', 3, 0, 1),
('md_mold_status', '封存', 'STORED', 4, 0, 1),
-- 模具类型
('md_mold_type', '注塑模', 'INJECTION', 1, 0, 1),
('md_mold_type', '冲压模', 'STAMPING', 2, 0, 1),
('md_mold_type', '压铸模', 'DIE_CASTING', 3, 0, 1),
('md_mold_type', '锻模', 'FORGING', 4, 0, 1),
-- 模具分类
('md_mold_category', '新模具', 'NEW', 1, 0, 1),
('md_mold_category', '复制模具', 'COPY', 2, 0, 1),
('md_mold_category', '修改模具', 'MODIFIED', 3, 0, 1),
-- 维保类型
('md_maintenance_type', '日常保养', 'DAILY', 1, 0, 1),
('md_maintenance_type', '定期保养', 'PERIODIC', 2, 0, 1),
('md_maintenance_type', '大修', 'OVERHAUL', 3, 0, 1),
-- 试模结果
('md_trial_result', '合格', 'PASS', 1, 0, 1),
('md_trial_result', '不合格', 'FAIL', 2, 0, 1),
('md_trial_result', '需返修', 'REWORK', 3, 0, 1),
-- 变更单状态
('chg_change_status', '草稿', 'DRAFT', 1, 0, 1),
('chg_change_status', '审批中', 'APPROVING', 2, 0, 1),
('chg_change_status', '已批准', 'APPROVED', 3, 0, 1),
('chg_change_status', '已拒绝', 'REJECTED', 4, 0, 1),
('chg_change_status', '已实施', 'IMPLEMENTED', 5, 0, 1),
-- 变更类型
('chg_change_type', '设计变更', 'DESIGN', 1, 0, 1),
('chg_change_type', '工艺变更', 'PROCESS', 2, 0, 1),
('chg_change_type', '材料变更', 'MATERIAL', 3, 0, 1),
('chg_change_type', 'BOM变更', 'BOM', 4, 0, 1),
-- 变更等级
('chg_change_level', '重大', 'MAJOR', 1, 0, 1),
('chg_change_level', '一般', 'MINOR', 2, 0, 1),
('chg_change_level', '轻微', 'TRIVIAL', 3, 0, 1),
-- 审批状态
('chg_approval_status', '待审批', 'PENDING', 1, 0, 1),
('chg_approval_status', '已通过', 'APPROVED', 2, 0, 1),
('chg_approval_status', '已拒绝', 'REJECTED', 3, 0, 1),
-- 供应商状态
('sup_supplier_status', '正常合作', 'ACTIVE', 1, 0, 1),
('sup_supplier_status', '暂停合作', 'SUSPENDED', 2, 0, 1),
('sup_supplier_status', '黑名单', 'BLACKLIST', 3, 0, 1),
-- 供应商类型
('sup_supplier_type', '原材料供应商', 'RAW_MATERIAL', 1, 0, 1),
('sup_supplier_type', '零部件供应商', 'PART', 2, 0, 1),
('sup_supplier_type', '外协供应商', 'OUTSOURCE', 3, 0, 1),
('sup_supplier_type', '模具供应商', 'MOLD', 4, 0, 1),
-- 供应商等级
('sup_qualification_level', 'A级', 'A', 1, 0, 1),
('sup_qualification_level', 'B级', 'B', 2, 0, 1),
('sup_qualification_level', 'C级', 'C', 3, 0, 1),
('sup_qualification_level', 'D级', 'D', 4, 0, 1),
-- 外协单状态
('sup_order_status', '草稿', 'DRAFT', 1, 0, 1),
('sup_order_status', '已下单', 'ORDERED', 2, 0, 1),
('sup_order_status', '生产中', 'IN_PRODUCTION', 3, 0, 1),
('sup_order_status', '已交付', 'DELIVERED', 4, 0, 1),
('sup_order_status', '已验收', 'ACCEPTED', 5, 0, 1),
-- 外协类型
('sup_order_type', '机加工', 'MACHINING', 1, 0, 1),
('sup_order_type', '表面处理', 'SURFACE_TREATMENT', 2, 0, 1),
('sup_order_type', '热处理', 'HEAT_TREATMENT', 3, 0, 1),
('sup_order_type', '装配', 'ASSEMBLY', 4, 0, 1),
-- 验收结果
('sup_acceptance_result', '合格', 'PASS', 1, 0, 1),
('sup_acceptance_result', '不合格', 'FAIL', 2, 0, 1),
('sup_acceptance_result', '部分合格', 'PARTIAL', 3, 0, 1),
-- 检验结果
('qc_inspection_result', '合格', 'PASS', 1, 0, 1),
('qc_inspection_result', '不合格', 'FAIL', 2, 0, 1),
('qc_inspection_result', '让步接收', 'CONCESSION', 3, 0, 1),
-- 检验类型
('qc_inspection_type', '来料检验', 'INCOMING', 1, 0, 1),
('qc_inspection_type', '过程检验', 'IN_PROCESS', 2, 0, 1),
('qc_inspection_type', '出货检验', 'OUTGOING', 3, 0, 1),
('qc_inspection_type', '试模检验', 'TRIAL', 4, 0, 1),
-- NCR状态
('qc_ncr_status', '待处理', 'OPEN', 1, 0, 1),
('qc_ncr_status', '处理中', 'IN_PROGRESS', 2, 0, 1),
('qc_ncr_status', '已关闭', 'CLOSED', 3, 0, 1),
-- NCR类型
('qc_ncr_type', '来料不合格', 'INCOMING', 1, 0, 1),
('qc_ncr_type', '过程不合格', 'IN_PROCESS', 2, 0, 1),
('qc_ncr_type', '出货不合格', 'OUTGOING', 3, 0, 1),
-- 不合格严重程度
('qc_ncr_severity', '严重', 'CRITICAL', 1, 0, 1),
('qc_ncr_severity', '主要', 'MAJOR', 2, 0, 1),
('qc_ncr_severity', '次要', 'MINOR', 3, 0, 1),
-- NCR处置方式
('qc_ncr_disposition', '退货', 'RETURN', 1, 0, 1),
('qc_ncr_disposition', '返工', 'REWORK', 2, 0, 1),
('qc_ncr_disposition', '让步接收', 'CONCESSION', 3, 0, 1),
('qc_ncr_disposition', '报废', 'SCRAP', 4, 0, 1),
-- CAPA状态
('qc_capa_status', '待处理', 'OPEN', 1, 0, 1),
('qc_capa_status', '进行中', 'IN_PROGRESS', 2, 0, 1),
('qc_capa_status', '已完成', 'COMPLETED', 3, 0, 1),
('qc_capa_status', '已验证', 'VERIFIED', 4, 0, 1),
-- CAPA类型
('qc_capa_type', '纠正措施', 'CORRECTIVE', 1, 0, 1),
('qc_capa_type', '预防措施', 'PREVENTIVE', 2, 0, 1),
-- 文档状态
('doc_document_status', '草稿', 'DRAFT', 1, 0, 1),
('doc_document_status', '审批中', 'APPROVING', 2, 0, 1),
('doc_document_status', '已发布', 'RELEASED', 3, 0, 1),
('doc_document_status', '已归档', 'ARCHIVED', 4, 0, 1),
-- 文档类型
('doc_document_type', '技术文档', 'TECHNICAL', 1, 0, 1),
('doc_document_type', '管理文档', 'MANAGEMENT', 2, 0, 1),
('doc_document_type', '质量文档', 'QUALITY', 3, 0, 1),
('doc_document_type', '项目文档', 'PROJECT', 4, 0, 1),
-- 分享权限
('doc_share_permission', '查看', 'VIEW', 1, 0, 1),
('doc_share_permission', '下载', 'DOWNLOAD', 2, 0, 1),
('doc_share_permission', '编辑', 'EDIT', 3, 0, 1),
-- 文章状态
('kb_article_status', '草稿', 'DRAFT', 1, 0, 1),
('kb_article_status', '已发布', 'PUBLISHED', 2, 0, 1),
('kb_article_status', '已下线', 'OFFLINE', 3, 0, 1),
-- 文章类型
('kb_article_type', '技术文章', 'TECHNICAL', 1, 0, 1),
('kb_article_type', '经验总结', 'EXPERIENCE', 2, 0, 1),
('kb_article_type', '标准规范', 'STANDARD', 3, 0, 1),
('kb_article_type', '培训资料', 'TRAINING', 4, 0, 1),
-- 预算状态
('cst_budget_status', '编制中', 'DRAFT', 1, 0, 1),
('cst_budget_status', '审批中', 'APPROVING', 2, 0, 1),
('cst_budget_status', '已批准', 'APPROVED', 3, 0, 1),
('cst_budget_status', '已关闭', 'CLOSED', 4, 0, 1),
-- 预算类型
('cst_budget_type', '项目预算', 'PROJECT', 1, 0, 1),
('cst_budget_type', '部门预算', 'DEPT', 2, 0, 1),
('cst_budget_type', '模具预算', 'MOLD', 3, 0, 1),
-- 成本类型
('cst_cost_type', '材料成本', 'MATERIAL', 1, 0, 1),
('cst_cost_type', '人工成本', 'LABOR', 2, 0, 1),
('cst_cost_type', '制造成本', 'MANUFACTURING', 3, 0, 1),
('cst_cost_type', '模具摊销', 'MOLD_AMORTIZATION', 4, 0, 1),
('cst_cost_type', '外协成本', 'OUTSOURCE', 5, 0, 1),
-- 同步状态
('erp_sync_status', '成功', '1', 1, 0, 1),
('erp_sync_status', '失败', '0', 2, 0, 1),
-- 同步方向
('erp_sync_direction', '推送到ERP', 'TO_ERP', 1, 0, 1),
('erp_sync_direction', '从ERP拉取', 'FROM_ERP', 2, 0, 1),
-- 审核结果
('sup_audit_result', '通过', 'PASS', 1, 0, 1),
('sup_audit_result', '不通过', 'FAIL', 2, 0, 1),
('sup_audit_result', '有条件通过', 'CONDITIONAL', 3, 0, 1),
-- 审核类型
('sup_audit_type', '准入审核', 'ENTRY', 1, 0, 1),
('sup_audit_type', '过程审核', 'PROCESS', 2, 0, 1),
('sup_audit_type', '年度审核', 'ANNUAL', 3, 0, 1),
-- 事件类型
('md_lifecycle_event', '入库', 'INBOUND', 1, 0, 1),
('md_lifecycle_event', '出库', 'OUTBOUND', 2, 0, 1),
('md_lifecycle_event', '维修', 'REPAIR', 3, 0, 1),
('md_lifecycle_event', '报废', 'SCRAP', 4, 0, 1),
('md_lifecycle_event', '试模', 'TRIAL', 5, 0, 1),
-- 报表类型
('rpt_report_type', '生产报表', 'PRODUCTION', 1, 0, 1),
('rpt_report_type', '质量报表', 'QUALITY', 2, 0, 1),
('rpt_report_type', '成本报表', 'COST', 3, 0, 1),
('rpt_report_type', '项目报表', 'PROJECT', 4, 0, 1),
-- 项目成员角色
('pj_member_role', '项目经理', 'MANAGER', 1, 0, 1),
('pj_member_role', '项目成员', 'MEMBER', 2, 0, 1),
('pj_member_role', '观察者', 'OBSERVER', 3, 0, 1);

-- 知识库分类 (6条)
INSERT INTO kb_category (id, parent_id, category_name, category_code, category_type, order_num, status) VALUES
(1, 0, '技术标准', 'TECH_STANDARD', 'STANDARD', 1, 1),
(2, 0, '设计规范', 'DESIGN_SPEC', 'SPECIFICATION', 2, 1),
(3, 0, '经验总结', 'EXPERIENCE', 'EXPERIENCE', 3, 1),
(4, 0, '培训资料', 'TRAINING', 'TRAINING', 4, 1),
(5, 0, '问题案例', 'PROBLEM_CASE', 'CASE', 5, 1),
(6, 0, '行业资讯', 'INDUSTRY_NEWS', 'NEWS', 6, 1);

-- 系统配置 (5条)
INSERT INTO sys_config (config_name, config_key, config_value, config_type, status) VALUES
('系统名称', 'sys.name', 'PMS PLM平台', 1, 1),
('系统版本', 'sys.version', '1.0.0', 1, 1),
('文件上传路径', 'sys.upload.path', '/data/pms/upload', 1, 1),
('默认密码', 'sys.default.password', 'admin123', 1, 1),
('会话超时时间(分钟)', 'sys.session.timeout', '30', 1, 1);
