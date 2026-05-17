-- =============================================
-- 软件项目管理系统
-- 数据库初始化脚本
-- MySQL 8.0+
-- =============================================

CREATE DATABASE IF NOT EXISTS spm_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE spm_db;

-- =============================================
-- 1. 系统表
-- =============================================

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码 (BCrypt加密)',
    real_name VARCHAR(50) COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '电话',
    avatar VARCHAR(255) COMMENT '头像URL',
    status TINYINT DEFAULT 0 COMMENT '状态: 0=正常, 1=禁用',
    role_id BIGINT COMMENT '角色ID',
    last_login_time DATETIME COMMENT '最后登录时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_username (username),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户';

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(255) COMMENT '描述',
    status TINYINT DEFAULT 0 COMMENT '状态: 0=正常, 1=禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统角色';

-- 权限表
CREATE TABLE IF NOT EXISTS sys_permission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    name VARCHAR(100) NOT NULL COMMENT '菜单/权限名称',
    permission VARCHAR(100) COMMENT '权限编码 (例如: system:user:list)',
    path VARCHAR(200) COMMENT '前端路由路径',
    component VARCHAR(200) COMMENT '组件路径',
    icon VARCHAR(50) COMMENT '图标',
    type TINYINT DEFAULT 0 COMMENT '类型: 0=菜单, 1=按钮',
    sort INT DEFAULT 0 COMMENT '排序',
    visible TINYINT DEFAULT 1 COMMENT '是否可见: 0=隐藏, 1=可见',
    status TINYINT DEFAULT 0 COMMENT '状态: 0=正常, 1=禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统权限';

-- 角色-权限关联
CREATE TABLE IF NOT EXISTS sys_role_permission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    UNIQUE KEY uk_role_perm (role_id, permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色-权限关联';

-- =============================================
-- 2. 项目管理
-- =============================================

-- 项目表
CREATE TABLE IF NOT EXISTS project (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_code VARCHAR(50) COMMENT '项目编号',
    project_name VARCHAR(200) NOT NULL COMMENT '项目名称',
    description TEXT COMMENT '描述',
    project_type VARCHAR(20) DEFAULT 'agile' COMMENT '项目类型: agile/waterfall',
    status TINYINT DEFAULT 0 COMMENT '状态: 0=立项, 1=进行中, 2=暂停, 3=已完成, 4=已归档',
    priority VARCHAR(10) DEFAULT 'P2' COMMENT '优先级: P0/P1/P2/P3',
    start_date DATE COMMENT '计划开始日期',
    end_date DATE COMMENT '计划结束日期',
    actual_end_date DATE COMMENT '实际结束日期',
    budget DECIMAL(15,2) DEFAULT 0 COMMENT '预算',
    manager_id BIGINT COMMENT '项目经理ID',
    create_by BIGINT COMMENT '创建者',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_manager (manager_id),
    INDEX idx_status (status),
    INDEX idx_code (project_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目';

-- 项目成员表
CREATE TABLE IF NOT EXISTS project_member (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role VARCHAR(50) COMMENT '项目角色: PM/DEV/QA/UI',
    join_time DATE COMMENT '加入日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    UNIQUE KEY uk_project_user (project_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目成员';

-- 项目里程碑表
CREATE TABLE IF NOT EXISTS project_milestone (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    name VARCHAR(200) NOT NULL COMMENT '里程碑名称',
    description TEXT COMMENT '描述',
    plan_date DATE COMMENT '计划日期',
    actual_date DATE COMMENT '实际日期',
    status TINYINT DEFAULT 0 COMMENT '状态: 0=未开始, 1=进行中, 2=已完成, 3=已延期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_project (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目里程碑';

-- =============================================
-- 3. 任务管理
-- =============================================

-- 任务表
CREATE TABLE IF NOT EXISTS task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    parent_id BIGINT DEFAULT 0 COMMENT '父任务ID (WBS)',
    task_code VARCHAR(50) COMMENT '任务编号',
    task_name VARCHAR(200) NOT NULL COMMENT '任务名称',
    description TEXT COMMENT '描述',
    type VARCHAR(20) DEFAULT 'task' COMMENT '类型: task/bug/improvement',
    priority VARCHAR(10) DEFAULT 'P2' COMMENT '优先级: P0/P1/P2/P3',
    status TINYINT DEFAULT 0 COMMENT '状态: 0=待办, 1=进行中, 2=已完成, 3=已关闭, 4=已取消',
    assignee_id BIGINT COMMENT '负责人',
    reporter_id BIGINT COMMENT '报告人',
    plan_start_date DATE COMMENT '计划开始日期',
    plan_end_date DATE COMMENT '计划结束日期',
    actual_start_date DATETIME COMMENT '实际开始时间',
    actual_end_date DATETIME COMMENT '实际结束时间',
    estimated_hours DECIMAL(8,1) DEFAULT 0 COMMENT '预估工时',
    actual_hours DECIMAL(8,1) DEFAULT 0 COMMENT '实际工时',
    progress TINYINT DEFAULT 0 COMMENT '进度百分比 0-100',
    wbs_code VARCHAR(100) COMMENT 'WBS编码 (例如: 1.1.2)',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_project (project_id),
    INDEX idx_assignee (assignee_id),
    INDEX idx_status (status),
    INDEX idx_parent (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务';

-- =============================================
-- 4. 需求管理
-- =============================================

-- 需求表
CREATE TABLE IF NOT EXISTS requirement (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    req_code VARCHAR(50) COMMENT '需求编号',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    description TEXT COMMENT '描述',
    category VARCHAR(20) DEFAULT 'functional' COMMENT '分类: functional/non-functional/optimization',
    priority VARCHAR(10) DEFAULT 'P2' COMMENT '优先级: P0/P1/P2/P3',
    status TINYINT DEFAULT 0 COMMENT '状态: 0=待审核, 1=已审核, 2=开发中, 3=测试中, 4=已完成, 5=已关闭, 6=已拒绝',
    version VARCHAR(20) COMMENT '版本号',
    source VARCHAR(50) COMMENT '来源: customer/internal/operation',
    proposer_id BIGINT COMMENT '提出人',
    assignee_id BIGINT COMMENT '负责人',
    reviewer_id BIGINT COMMENT '审核人',
    review_result TINYINT COMMENT '审核结果: 0=驳回, 1=通过',
    review_comment TEXT COMMENT '审核意见',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_project (project_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='需求';

-- 需求变更历史
CREATE TABLE IF NOT EXISTS requirement_change (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    requirement_id BIGINT NOT NULL,
    change_type VARCHAR(50) COMMENT '变更类型: content/priority/status/version',
    content TEXT COMMENT '变更内容',
    old_version VARCHAR(20) COMMENT '旧版本号',
    new_version VARCHAR(20) COMMENT '新版本号',
    operator_id BIGINT COMMENT '操作人',
    reason TEXT COMMENT '变更原因',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_requirement (requirement_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='需求变更历史';

-- =============================================
-- 5. 缺陷管理
-- =============================================

-- 缺陷表
CREATE TABLE IF NOT EXISTS defect (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    defect_code VARCHAR(50) COMMENT '缺陷编号',
    title VARCHAR(200) NOT NULL COMMENT '缺陷标题',
    description TEXT COMMENT '描述',
    severity VARCHAR(20) DEFAULT 'major' COMMENT '严重程度: critical/major/minor/trivial',
    priority VARCHAR(10) DEFAULT 'P2' COMMENT '优先级: P0/P1/P2/P3',
    status TINYINT DEFAULT 0 COMMENT '状态: 0=待确认, 1=待修复, 2=修复中, 3=待验证, 4=已关闭, 5=已拒绝',
    type VARCHAR(20) DEFAULT 'function' COMMENT '类型: 功能/界面/性能/安全/兼容性',
    submitter_id BIGINT COMMENT '提交人',
    assignee_id BIGINT COMMENT '负责人 (开发人员)',
    verifier_id BIGINT COMMENT '验证人 (QA)',
    found_version VARCHAR(20) COMMENT '发现版本',
    fixed_version VARCHAR(20) COMMENT '修复版本',
    happen_module VARCHAR(100) COMMENT '发现模块',
    root_cause TEXT COMMENT '根因分析',
    solution TEXT COMMENT '解决方案',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_project (project_id),
    INDEX idx_assignee (assignee_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='缺陷';

-- =============================================
-- 6. 资源管理
-- =============================================

-- 工时表
CREATE TABLE IF NOT EXISTS resource_work_hour (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    task_id BIGINT COMMENT '关联任务',
    work_date DATE NOT NULL COMMENT '工作日期',
    work_hours DECIMAL(4,1) NOT NULL DEFAULT 0 COMMENT '工时',
    overtime_hours DECIMAL(4,1) DEFAULT 0 COMMENT '加班工时',
    description TEXT COMMENT '工作描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_project_user (project_id, user_id),
    INDEX idx_date (work_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工时记录';

-- 预算表
CREATE TABLE IF NOT EXISTS project_budget (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    budget_type VARCHAR(20) COMMENT '类型: 人力/设备/软件/其他',
    planned_amount DECIMAL(15,2) DEFAULT 0 COMMENT '计划金额',
    actual_amount DECIMAL(15,2) DEFAULT 0 COMMENT '实际金额',
    description TEXT COMMENT '描述',
    approval_file_id BIGINT COMMENT '审批文件ID（关联file_record表）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_project (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目预算';

-- =============================================
-- 7. 协作管理
-- =============================================

-- 评论表
CREATE TABLE IF NOT EXISTS comment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    content TEXT NOT NULL COMMENT '评论内容',
    entity_type VARCHAR(50) NOT NULL COMMENT '实体类型: requirement/task/defect',
    entity_id BIGINT NOT NULL COMMENT '实体ID',
    user_id BIGINT NOT NULL COMMENT '评论人',
    parent_id BIGINT DEFAULT 0 COMMENT '回复评论ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_entity (entity_type, entity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论';

-- 文件记录表
CREATE TABLE IF NOT EXISTS file_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL COMMENT '存储文件名',
    original_name VARCHAR(255) NOT NULL COMMENT '原始文件名',
    description VARCHAR(500) COMMENT '文件描述',
    file_path VARCHAR(500) NOT NULL COMMENT '文件路径',
    file_size BIGINT DEFAULT 0 COMMENT '文件大小 (字节)',
    file_type VARCHAR(50) COMMENT 'MIME类型',
    entity_type VARCHAR(50) COMMENT '实体类型',
    entity_id BIGINT COMMENT '实体ID',
    upload_by BIGINT COMMENT '上传人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_entity (entity_type, entity_id),
    INDEX idx_uploader (upload_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件记录';

-- 消息表
CREATE TABLE IF NOT EXISTS message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) COMMENT '消息标题',
    content TEXT COMMENT '消息内容',
    type VARCHAR(20) DEFAULT 'system' COMMENT '类型: system/task/requirement/defect',
    receiver_id BIGINT NOT NULL COMMENT '接收人',
    sender_id BIGINT COMMENT '发送人',
    entity_type VARCHAR(50) COMMENT '关联实体类型',
    entity_id BIGINT COMMENT '关联实体ID',
    is_read TINYINT DEFAULT 0 COMMENT '0=未读, 1=已读',
    read_time DATETIME COMMENT '阅读时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_receiver (receiver_id, is_read),
    INDEX idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息通知';

-- =============================================
-- 8. 系统监控
-- =============================================

-- 操作日志表
CREATE TABLE IF NOT EXISTS operation_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT COMMENT '操作人ID',
    username VARCHAR(50) COMMENT '用户名',
    module VARCHAR(50) COMMENT '模块名称',
    operation VARCHAR(200) COMMENT '操作描述',
    method VARCHAR(100) COMMENT '方法签名',
    request_params TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '响应结果',
    ip VARCHAR(50) COMMENT '客户端IP',
    duration BIGINT DEFAULT 0 COMMENT '执行时长 (毫秒)',
    status TINYINT DEFAULT 0 COMMENT '0=成功, 1=失败',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user (user_id),
    INDEX idx_module (module),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志';

-- 通知配置表
CREATE TABLE IF NOT EXISTS notification_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    project_id BIGINT COMMENT 'null表示全局配置',
    notify_type VARCHAR(20) NOT NULL COMMENT '类型: system/email/wechat/dingtalk',
    event_type VARCHAR(50) NOT NULL COMMENT '事件: task_assigned/req_changed/defect_created',
    enabled TINYINT DEFAULT 1 COMMENT '0=禁用, 1=启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_event (user_id, project_id, notify_type, event_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知配置';

-- =============================================
-- 9. 初始化数据
-- =============================================

-- 管理员用户 (密码: admin123 - BCrypt加密)
-- 'admin123'的BCrypt哈希值为: $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
INSERT INTO sys_user (id, username, password, real_name, email, status, role_id) VALUES
(1, 'admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Admin', 'admin@spm.com', 0, 1),
(2, 'pm01', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Project Manager', 'pm@spm.com', 0, 2),
(3, 'dev01', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Developer', 'dev@spm.com', 0, 3),
(4, 'qa01', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'QA', 'qa@spm.com', 0, 4);

-- 角色
INSERT INTO sys_role (id, role_name, role_code, description) VALUES
(1, 'Administrator', 'ADMIN', '系统管理员，拥有所有权限'),
(2, 'Project Manager', 'PM', '项目经理 - 管理项目和资源'),
(3, 'Developer', 'DEV', '开发人员 - 管理任务和缺陷'),
(4, 'QA', 'QA', '质量保证 - 管理缺陷和验证');

-- 权限 (菜单树)
INSERT INTO sys_permission (id, parent_id, name, permission, path, component, icon, type, sort, visible) VALUES
-- 顶级菜单
(1, 0, 'Dashboard', 'dashboard', '/dashboard', 'dashboard/Dashboard', 'Odometer', 0, 1, 1),
(2, 0, 'Project Management', 'project:list', '/projects', 'project/ProjectList', 'FolderOpened', 0, 2, 1),
(3, 0, 'Task Management', 'task:list', '/tasks', 'task/TaskList', 'List', 0, 3, 1),
(4, 0, 'Requirement Management', 'requirement:list', '/requirements', 'requirement/RequirementList', 'Document', 0, 4, 1),
(5, 0, 'Defect Management', 'defect:list', '/defects', 'defect/DefectList', 'Warning', 0, 5, 1),
(6, 0, 'Resource Management', 'resource:list', '/resources', 'resource/ResourceList', 'UserFilled', 0, 6, 1),
(7, 0, 'System Settings', 'system:settings', '/system', '', 'Setting', 0, 7, 1),
(11, 0, 'Collaboration', 'collaboration:chat', '/collaboration', 'collaboration/Collaboration', 'ChatDotRound', 0, 8, 1),
-- 系统子菜单
(8, 7, 'User Management', 'system:user:list', '/users', 'system/UserList', 'User', 0, 1, 1),
(9, 7, 'Role Management', 'system:role:list', '/roles', 'system/RoleList', 'Key', 0, 2, 1),
(10, 7, 'Operation Logs', 'system:log:list', '/operation-logs', 'system/OperationLog', 'Notebook', 0, 3, 1),
-- 按钮权限
(20, 2, 'Create Project', 'project:create', '', '', '', 1, 1, 0),
(21, 2, 'Edit Project', 'project:edit', '', '', '', 1, 2, 0),
(22, 2, 'Delete Project', 'project:delete', '', '', '', 1, 3, 0),
(23, 3, 'Create Task', 'task:create', '', '', '', 1, 1, 0),
(24, 3, 'Edit Task', 'task:edit', '', '', '', 1, 2, 0),
(25, 3, 'Delete Task', 'task:delete', '', '', '', 1, 3, 0),
(26, 4, 'Create Requirement', 'requirement:create', '', '', '', 1, 1, 0),
(27, 4, 'Review Requirement', 'requirement:review', '', '', '', 1, 2, 0),
(28, 5, 'Create Defect', 'defect:create', '', '', '', 1, 1, 0),
(29, 5, 'Assign Defect', 'defect:assign', '', '', '', 1, 2, 0),
(30, 5, 'Verify Defect', 'defect:verify', '', '', '', 1, 3, 0),
(31, 8, 'Create User', 'system:user:create', '', '', '', 1, 1, 0),
(32, 8, 'Edit User', 'system:user:edit', '', '', '', 1, 2, 0),
(33, 8, 'Delete User', 'system:user:delete', '', '', '', 1, 3, 0),
(34, 9, 'Create Role', 'system:role:create', '', '', '', 1, 1, 0),
(35, 9, 'Edit Role', 'system:role:edit', '', '', '', 1, 2, 0),
(36, 9, 'Delete Role', 'system:role:delete', '', '', '', 1, 3, 0);

-- 角色-权限 (管理员拥有所有权限)
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission;

-- PM/DEV/QA 获得协作和用户列表权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 2, id FROM sys_permission WHERE permission IN ('system:user:list', 'collaboration:chat');
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 3, id FROM sys_permission WHERE permission IN ('system:user:list', 'collaboration:chat');
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 4, id FROM sys_permission WHERE permission IN ('system:user:list', 'collaboration:chat');
