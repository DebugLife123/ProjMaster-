# ProjMaster 项目大师 — 全面项目总结

## 1. 项目概述

**ProjMaster（Software Project Management，SPM）** 是一个企业级全栈软件项目管理系统，基于 Spring Boot 2.7 + Vue 3 架构，覆盖软件项目从立项到归档的全生命周期管理。

系统提供项目管理、任务分解（WBS）、需求跟踪、缺陷管理、资源工时、预算控制、团队即时通讯及共享文件等核心功能，采用 RBAC 权限模型保障数据安全。

---

## 2. 技术架构

### 2.1 整体技术栈

| 层级 | 技术 | 版本 | 用途 |
|------|------|------|------|
| 后端框架 | Spring Boot | 2.7.18 | 应用容器与 IOC |
| 安全框架 | Spring Security + JWT (jjwt) | 0.12.5 | 认证与授权 |
| ORM | MyBatis-Plus | 3.5.5 | 数据持久化 |
| 数据库 | MySQL | 8.0+ | 关系数据库 |
| 缓存 | Redis | 6.0+（可选） | Token 黑名单 |
| 文件存储 | 本地磁盘 / MinIO | 8.5.10（可选） | 文件上传存储 |
| API 文档 | Knife4j (OpenAPI 3) | 4.4.0 | 接口文档生成 |
| Excel | EasyExcel | 3.3.3 | Excel 导入导出 |
| 工具库 | Hutool | 5.8.25 | 通用工具集 |
| 前端框架 | Vue 3 (Composition API) | 3.4 | SPA 前端框架 |
| 构建工具 | Vite | 5 | 前端构建与 HMR |
| UI 组件 | Element Plus | 2.6 | 企业级 UI 组件库 |
| 状态管理 | Pinia | 2 | Vue 3 状态管理 |
| 图表 | ECharts (vue-echarts) | 5.5 | 可视化仪表盘 |

### 2.2 系统架构图（逻辑分层）

```
┌─────────────────────────────────────────────┐
│               前端 SPA 层                      │
│  Vue 3 + Element Plus + Pinia + ECharts      │
│  Axios HTTP 客户端 + JWT Token 管理           │
├─────────────────────────────────────────────┤
│              Nginx 反向代理                     │
│  ┌─ 静态资源托管 ──  ┌─ API 代理 /api/* ──    │
├─────────────────────────────────────────────┤
│             后端 REST API 层                    │
│  ┌──────────────────────────────────────┐     │
│  │     Controller 层（13 个控制器）       │     │
│  │  Auth/Project/Task/Requirement/      │     │
│  │  Defect/Resource/Dashboard/          │     │
│  │  Message/File/Comment/User/Role/Log  │     │
│  └──────────────────────────────────────┘     │
│  ┌──────────────────────────────────────┐     │
│  │     Service 层（接口 + 实现）          │     │
│  │  业务逻辑编排、事务管理、数据校验      │     │
│  └──────────────────────────────────────┘     │
│  ┌──────────────────────────────────────┐     │
│  │     Mapper 层（MyBatis-Plus + XML）   │     │
│  │  15 个实体映射 + 自定义 SQL 查询       │     │
│  └──────────────────────────────────────┘     │
├──── 横切关注点 ────────────────────────────────┤
│  JWT 认证过滤器 (OncePerRequestFilter)        │
│  AOP 操作日志切面 (Controller 环绕通知)        │
│  全局异常处理器 (@RestControllerAdvice)        │
│  CORS 跨域过滤器                               │
└─────────────────────────────────────────────┘
┌─────────────────────────────────────────────┐
│              数据存储层                        │
│  MySQL 8.0+ (spm_db)  ─  15 张业务表         │
│  Redis (可选) ─ Token 黑名单 / 缓存           │
│  本地磁盘 / MinIO ─ 文件存储                  │
└─────────────────────────────────────────────┘
```

### 2.3 前后端交互模式

- **认证方式**：JWT (JSON Web Token)，Access Token + Refresh Token 双令牌机制
- **Token 生命周期**：Access Token 24 小时，Refresh Token 7 天
- **API 格式**：统一 JSON 响应体 `ApiResponse<T>`，包含 `code` / `message` / `data` / `timestamp`
- **分页模型**：统一 `PageResult<T>`，包含 `total` / `page` / `pageSize` / `pages` / `records`
- **前端请求**：Axios 封装，请求拦截器自动注入 `Authorization: Bearer`，响应拦截器统一处理 401/403/500
- **权限控制**：前端路由守卫 + 后端 `@PreAuthorize` 双校验，按钮级权限通过 Pinia store 中的 `permissions` 数组控制显隐

---

## 3. 数据库设计

### 3.1 表结构总览

系统包含 15 张核心业务表：

| 编号 | 表名 | 说明 | 核心字段 |
|------|------|------|----------|
| 1 | `sys_user` | 系统用户 | username, password(BCrypt), real_name, status, role_id |
| 2 | `sys_role` | 系统角色 | role_name, role_code(唯一), status |
| 3 | `sys_permission` | 系统权限/菜单树 | parent_id, name, permission(编码), type(菜单/按钮) |
| 4 | `sys_role_permission` | 角色-权限关联 | role_id, permission_id (联合唯一) |
| 5 | `project` | 项目 | project_name, status, priority, manager_id, dates |
| 6 | `project_member` | 项目成员 | project_id, user_id, role(项目角色) |
| 7 | `project_milestone` | 项目里程碑 | name, plan_date, actual_date, status |
| 8 | `task` | 任务(WBS) | parent_id(WBS), type, status, assignee, hours, progress |
| 9 | `requirement` | 需求 | category, source, status(7种), reviewer, review_result |
| 10 | `requirement_change` | 需求变更历史 | change_type, content, old/new_version, reason |
| 11 | `defect` | 缺陷 | severity, priority, status, type, root_cause, solution |
| 12 | `resource_work_hour` | 工时记录 | work_date, work_hours, overtime_hours, task_id |
| 13 | `project_budget` | 项目预算 | budget_type, planned_amount, actual_amount |
| 14 | `comment` | 评论 | entity_type(多态), entity_id, parent_id(回复) |
| 15 | `file_record` | 文件记录 | entity_type/entity_id(多态), file_path, file_size |
| 16 | `message` | 消息通知/聊天 | sender_id, receiver_id, type, is_read |
| 17 | `notification_config` | 通知配置 | notify_type, event_type, enabled |
| 18 | `operation_log` | 操作日志 | user, module, method, ip, duration, params |

### 3.2 表间关系

```
sys_user ──role_id──▶ sys_role ◀──role_id── sys_role_permission ──permission_id──▶ sys_permission
    │                                                                                   │
    │  ┌────────────────── project ──manager_id──▶ sys_user                              │
    │  │       │              │                                                          │
    │  │  project_member ──user_id──▶ sys_user                                           │
    │  │       │                                                                         │
    │  │  project_milestone                                                              │
    │  │       │                                                                         │
    │  │  task ──parent_id──▶ task (WBS 自引用)                                          │
    │  │   │    ──project_id──▶ project                                                  │
    │  │   │    ──assignee_id──▶ sys_user                                                │
    │  │   │                                                                             │
    │  │  requirement ──project_id──▶ project                                            │
    │  │   │    ──requirement_change                                                     │
    │  │   │                                                                             │
    │  │  defect ──project_id──▶ project                                                 │
    │  │   │    ──assignee_id──▶ sys_user                                                │
    │  │   │                                                                             │
    │  │  resource_work_hour ──project_id──▶ project                                     │
    │  │   │                  ──user_id──▶ sys_user                                      │
    │  │   │                  ──task_id──▶ task                                          │
    │  │  project_budget ──project_id──▶ project                                         │
    │  │                                                                                 │
    │  │  comment (多态: entity_type + entity_id)                                        │
    │  │  file_record (多态: entity_type + entity_id)                                    │
    │  │                                                                                 │
    │  └──── message (聊天/系统通知: sender_id→sys_user, receiver_id→sys_user)            │
    └───────────────────────────────────────────────────────────────────────────────┘
```

### 3.3 状态机设计

系统多个实体定义了严格的状态流转：

**项目状态**：`0=立项` → `1=进行中` → `2=暂停` | `3=已完成` → `4=已归档`
- 特殊行为：当当前日期到达 `start_date` 时，状态自动从 0 推进到 1

**任务状态**：`0=待办` → `1=进行中` → `2=已完成` | `3=已关闭` | `4=已取消`
- 进度 100% 时自动设为已完成
- 工时到达预估工时 100% 时自动推进状态

**需求状态**：`0=待评审` → `1=已评审` → `2=开发中` → `3=测试中` → `4=已完成` → `5=已关闭` | `6=已拒绝`

**缺陷状态**：`0=待确认` → `1=待修复` → `2=修复中` → `3=待验证` → `4=已关闭` | `5=已拒绝`

**里程碑状态**：`0=未开始` → `1=进行中` → `2=已完成` → `3=已延迟`

---

## 4. 后端模块详解

### 4.1 启动与配置

- **启动类**：`SPMApplication.java` — 标注 `@EnableCaching` + `@EnableScheduling`
- **核心配置**：`application.yml` — 数据库连接、Redis、JWT、文件上传、MinIO、Knife4j、日志级别
- **Profile 配置**：`application-dev.yml` — 开发环境覆盖

### 4.2 安全体系（`security` 包）

| 组件 | 说明 |
|------|------|
| `SecurityConfig` | Spring Security 配置：无状态 Session、CORS、CSRF 关闭、白名单 URL、JWT 过滤器注册 |
| `JwtTokenProvider` | JWT 令牌生成/解析：HMAC-SHA256 签名、Access/Refresh 双令牌、user_id/username/role 声明 |
| `JwtAuthenticationFilter` | OncePerRequestFilter：从 Authorization 头提取 Token → 解析 → 加载数据库权限 → 构建 Authentication |
| `JwtUserDetails` | 自定义 UserDetails：封装 userId, username, role, authorities |

**权限模型**（RBAC）：
- 数据库动态加载用户的权限编码列表
- 支持 `@PreAuthorize("hasAuthority('system:user:list')")` 注解
- 同时注入 `ROLE_角色代码` 以支持基于角色的检查

### 4.3 API 端点总览

| 控制器 | 路径前缀 | 端点数 | 核心功能 |
|--------|----------|--------|----------|
| `AuthController` | `/api/auth` | 5 | 登录、刷新Token、获取当前用户、登出、修改密码 |
| `ProjectController` | `/api/projects` | 15 | 项目CRUD、分页搜索、归档、成员管理、里程碑管理 |
| `TaskController` | `/api/tasks` | 9 | 任务CRUD、WBS子任务、进度更新、逾期查询、统计、甘特图数据 |
| `RequirementController` | `/api/requirements` | 8 | 需求CRUD、评审、变更历史、统计 |
| `DefectController` | `/api/defects` | 6 | 缺陷CRUD、状态流转、统计 |
| `ResourceController` | `/api/resources` | 8 | 工时登记、工时列表、月度报告、成员负载、预算管理、预算汇总 |
| `DashboardController` | `/api/dashboard` | 3 | 仪表盘统计、项目趋势、缺陷趋势 |
| `MessageController` | `/api/messages` | 9 | 系统消息CRUD、未读数、会话列表、聊天发送/删除、标记已读 |
| `FileController` | `/api/files` | 6 | 文件上传/删除/列表、协作共享文件、文件下载 |
| `CommentController` | `/api/comments` | 3 | 评论获取/添加/删除 |
| `UserController` | `/api/users` | 7 | 用户CRUD、密码重置、下拉框数据 |
| `RoleController` | `/api/roles` | 7 | 角色CRUD、权限树、角色权限分配 |
| `OperationLogController` | `/api/operation-logs` | 1 | 操作日志分页查询 |

总计：**87 个 REST API 端点**

### 4.4 业务服务层

| 服务 | 关键实现特性 |
|------|-------------|
| `AuthServiceImpl` | BCrypt 密码验证、JWT 双令牌签发、登录时间更新、Refresh Token 类型校验 |
| `ProjectServiceImpl` | 自动编号生成(PRJ-yyyyMMdd-xxxx)、自动状态推进(start_date 到达)、自动将项目经理添加为成员 |
| `TaskServiceImpl` | WBS 层级支持、进度自动从工时计算(actual/estimated)、自动状态推进(进度100%)、子任务级联删除检查 |
| `RequirementServiceImpl` | 评审流程(通过/拒绝/驳回)状态推进、变更历史记录、自动编号(REQ-yyyyMMdd-xxxx) |
| `DefectServiceImpl` | 状态独立更新端点、严重等级统计、自动编号(BUG-yyyyMMdd-xxxx) |
| `ResourceServiceImpl` | 工时登记自动触发任务进度重新计算、预算使用率计算、期望工时基于工作日计算 |
| `MessageServiceImpl` | 系统消息/聊天消息双模式、会话列表聚合(最新消息+未读数)、聊天消息仅发送者可删除 |
| `FileServiceImpl` | UUID 去重文件名、按日期分目录存储、本地磁盘/MinIO双模式、文件下载流式响应 |
| `DashboardServiceImpl` | 聚合全系统统计、ECharts 图表数据(项目饼图/任务柱状图)、12 月项目趋势、N 天缺陷趋势 |
| `CommentServiceImpl` | 多态评论(支持 task/requirement/defect)、仅评论作者可删除 |

### 4.5 横切关注点

| 组件 | 说明 |
|------|------|
| `GlobalExceptionHandler` | 统一 `BusinessException(400)` / 校验异常(400) / 权限异常(403) / 系统异常(500) 处理 |
| `OperationLogAspect` | AOP Controller 环绕通知：自动记录操作人、IP、方法、参数、耗时、结果；自动跳过 list/me 等查询操作 |
| `MyMetaObjectHandler` | MyBatis-Plus 自动填充：createTime/updateTime/deleted |
| `MyBatisPlusConfig` | 分页插件 + Mapper 包扫描 |
| `Knife4jConfig` | OpenAPI 文档信息配置 |
| `RedisConfig` | 条件装配 RedisTemplate (仅当 RedisConnectionFactory bean 存在) |
| `MinioConfig` | MinIO 客户端配置 (endpoint/accessKey/secretKey/bucketName) |

---

## 5. 前端模块详解

### 5.1 项目结构

```
frontend/src/
├── main.js              # 入口：Element Plus + Pinia + Router + 全局样式
├── App.vue              # 根组件（仅 router-view）
├── layout/
│   ├── Layout.vue       # 主布局（Sidebar + Header + Content）
│   ├── Sidebar.vue      # 侧边导航（动态菜单、权限控制显隐、折叠功能）
│   └── Header.vue       # 顶部栏（面包屑、未读消息提醒、用户下拉菜单）
├── router/
│   └── index.js         # 路由配置（JWT 守卫 + 权限守卫 + 懒加载）
├── store/
│   ├── app.js           # 应用状态（侧边栏折叠等）
│   └── user.js          # 用户状态（登录/登出/token/权限列表）
├── utils/
│   └── request.js       # Axios 封装（Token 注入 + 错误统一处理）
├── api/                 # API 请求层（每个模块对应一个文件）
│   ├── user.js          # 用户/认证相关 API
│   ├── project.js       # 项目管理 API
│   ├── task.js          # 任务管理 API
│   ├── requirement.js   # 需求管理 API
│   ├── defect.js        # 缺陷管理 API
│   ├── resource.js      # 资源管理 API
│   ├── message.js       # 消息/聊天 API
│   ├── file.js          # 文件管理 API
│   ├── comment.js       # 评论 API
│   ├── dashboard.js     # 仪表盘 API
│   └── system.js        # 系统通用 API
├── views/
│   ├── login/Login.vue  # 登录页（3D 几何视觉 + 极简下划线表单）
│   ├── dashboard/Dashboard.vue   # 仪表盘（统计卡片 + ECharts 图表 + 最近任务）
│   ├── project/
│   │   ├── ProjectList.vue       # 项目列表（多条件搜索 + 分页）
│   │   ├── ProjectForm.vue       # 项目创建/编辑表单
│   │   ├── ProjectDetail.vue     # 项目详情（概览/成员/里程碑/任务/甘特图）
│   │   └── ProjectGantt.vue      # 甘特图时间线（自定义实现）
│   ├── task/TaskList.vue         # 任务列表（WBS 分解 + 进度 + 工时对比）
│   ├── requirement/RequirementList.vue  # 需求列表（评审流 + 变更历史）
│   ├── defect/DefectList.vue     # 缺陷列表（状态流转 + 严重等级统计）
│   ├── resource/ResourceList.vue # 资源管理（工时登记 + 月度报告 + 预算）
│   ├── collaboration/Collaboration.vue  # 协同管理（聊天 + 共享文件）
│   └── system/
│       ├── UserList.vue          # 用户管理
│       ├── RoleList.vue          # 角色管理（权限树分配）
│       ├── OperationLog.vue      # 操作日志
│       └── NotFound.vue          # 404 页面
└── assets/styles/global.scss     # 全局样式
```

### 5.2 页面功能详情

#### 登录页 (`Login.vue`)
- 左侧 60%：3D 几何空间视觉区域（球体、圆柱体、立方体、粒子动画、光线效果）
- 右侧 40%：下划线风格登录表单（简洁无卡片，与背景无缝融合）
- 表单验证、错误抖动动画、登录成功提示

#### 仪表盘 (`Dashboard.vue`)
- 4 个统计卡片（项目总数/进行中/未关闭缺陷/待处理需求）
- ECharts 项目状态饼状图 + 任务状态柱状图
- 最近任务列表表格

#### 项目管理 (`ProjectList.vue` / `ProjectForm.vue` / `ProjectDetail.vue`)
- **列表**：多条件搜索（关键词/状态/类型）+ 分页 + 内联操作（查看/编辑/归档/删除）
- **表单**：创建/编辑共用一个对话框，项目类型选择器、日期范围选择
- **详情**：5 个选项卡（概览统计 + 成员管理 + 里程碑管理 + 任务列表 + 甘特图入口）
  - 成员管理：选择用户自动匹配系统角色，经理不可移除
  - 里程碑：计划/实际日期、状态跟踪、CRUD 对话框

#### 甘特图 (`ProjectGantt.vue`)
- 纯 Vue 自定义实现，无第三方甘特图库依赖
- 左侧：任务名称列（280px，支持 WBS 排序）
- 右侧：可水平滚动的日期间隔时间线（32px/天，7 天缓冲）
- 任务条形图颜色按状态区分（待办/进行中/已完成等）
- 进度填充条 + 今天红色标记线
- 周末灰色背景标识

#### 任务管理 (`TaskList.vue`)
- 搜索栏：项目选择 → 自动切换负责人下拉框为项目成员
- WBS 父子任务层级展示（树形缩进）
- 进度百分比条 + 预估工时 vs 实际工时对比
- 状态标签内联修改

#### 需求管理 (`RequirementList.vue`)
- 全生命周期状态流转（待评审 → 已评审 → 开发中 → 测试中 → 已完成 → 已关闭）
- 评审对话框（通过/驳回 + 评审意见）
- 需求来源标签（客户/内部/运营）
- 需求变更历史时间线

#### 缺陷管理 (`DefectList.vue`)
- 严重等级统计卡片（致命/严重/一般/轻微）
- 多条件搜索（项目/状态/严重等级/负责人/优先级）
- 缺陷类型标签（功能/界面/性能/安全/兼容性）
- 内联状态流转按钮 + 根因/解决方案填写

#### 资源管理 (`ResourceList.vue`)
- 工时选项卡：按项目/任务/日期维度登记工时，加班工时独立记录
- 月度报告选项卡：月度工时统计
- 预算选项卡：计划金额 vs 实际金额对比、预算使用率计算

#### 协同管理 (`Collaboration.vue`)
- **团队聊天**：
  - 左侧联系人列表（按最近聊天时间排序，未读红点）
  - 中间聊天区域（气泡布局，支持删除自己的消息）
  - 5 秒轮询刷新新消息
- **共享文件**：
  - 拖拽上传 + 文件说明
  - 文件列表（上传者/大小/时间说明）
  - 下载（fetch + Blob 方式带 Auth Header）
  - 删除确认

#### 系统管理
- **用户管理**：CRUD + 状态启用/禁用 + 重置密码
- **角色管理**：RBAC 模型，创建/编辑时权限树分配（Element Plus Tree 组件）
- **操作日志**：按用户名/模块筛选，展示 IP/耗时/参数/结果

### 5.3 路由与权限

- 路由模式：`createWebHistory()`（HTML5 History 模式）
- 路由守卫逻辑：
  1. 检查 `requiresAuth` → 无 token 重定向到 `/login`
  2. 已登录访问 `/login` → 重定向到 `/dashboard`
  3. 权限校验 → `router.meta.permission` 与 `localStorage.permissions` 比对
- 侧边栏菜单：管理员可见全部菜单，其他角色按钮级权限控制显隐
- 前端 404 捕获：`pathMatch(.*)*` 通配路由

---

## 6. 关键业务流程

### 6.1 用户认证流程

```
Login Request
    │
    ▼
AuthController.login()
    │
    ▼
AuthServiceImpl.login()
    ├── BCrypt 密码验证
    ├── 状态检查（是否禁用）
    ├── 加载角色 + 权限编码
    ├── 签发 Access Token (24h) + Refresh Token (7d)
    ├── 更新最后登录时间
    └── 返回 token + userInfo + permissions[]
    │
    ▼
前端 userStore.login()
    ├── 保存 token/refreshToken/userInfo/permissions → localStorage
    └── 跳转 /dashboard
    │
    ▼
后续请求 → Axios 拦截器 → Authorization: Bearer token
    │
    ▼
JwtAuthenticationFilter
    ├── 提取 Token → 解析 Claims
    ├── 查询数据库角色权限 → 构建 granted authorities
    └── 注入 SecurityContext
```

### 6.2 项目状态自动推进

```
Project 状态机（自动触发）：
                   ┌── 到达 start_date ──┐
   0=立项 ─────────▶ 1=进行中 ────────────▶ ...
                   （autoUpdateStatusByDate）

任务进度自动计算：
  工时登记(ResourceWorkHour) → recalculateTaskProgress(taskId)
    └── progress = (loggedHours / estimatedHours) × 100
    └── progress >= 100 → status=2(已完成) + actualEndDate=today
```

### 6.3 需求评审流程

```
   创建需求(status=0)
        │
        ▼
   待评审 ───▶ 审核通过(status=1) ───▶ 开发中(status=2) ───▶ ...
        │
        └──▶ 审核驳回(status=6=已拒绝)
```

---

## 7. 安全设计

| 安全维度 | 实现方式 |
|----------|----------|
| 密码存储 | BCrypt 加密（`BCryptPasswordEncoder`） |
| 认证方式 | JWT Access Token + Refresh Token 双机制 |
| Token 签名 | HMAC-SHA256（`Keys.hmacShaKeyFor`） |
| 会话管理 | 无状态（`SessionCreationPolicy.STATELESS`） |
| 权限控制 | 后端 `@PreAuthorize` + 前端路由/按钮级双校验 |
| 跨域处理 | 全局 CORS Filter（允许所有 Origin/Method/Header） |
| 参数校验 | `@Valid` + `@NotBlank` 等 Jakarta Validation 注解 |
| SQL 注入防护 | MyBatis-Plus 参数预编译（`#{}` 占位符） |
| 文件上传限制 | `max-file-size: 50MB`, `max-request-size: 100MB` |
| 逻辑删除 | 所有业务表均支持 `deleted` 软删除字段 |
| 操作审计 | AOP 自动记录所有 Controller 请求日志 |

---

## 8. 数据统计与图表

系统通过 `DashboardService` 提供多维度的统计分析：

| 维度 | 统计项 | 图表类型 |
|------|--------|----------|
| 项目 | 总数 / 进行中 / 已完成 / 按状态聚合 | 饼状图（ECharts） |
| 任务 | 总数 / 已完成 / 逾期 / 按状态聚合 | 柱状图（ECharts） |
| 缺陷 | 未关闭数 / 已解决数 / 近期趋势 | 趋势折线图 |
| 需求 | 待处理 / 已完成 | 统计卡片 |
| 工作量 | 当前用户近 30 条工时记录 | 表格 |
| 项目趋势 | 近 12 月月度项目创建量 | 趋势数据 |
| 缺陷趋势 | 近 N 天每日缺陷创建量 | 趋势数据 |
| 任务统计 | 按项目聚合各状态任务数 | 统计接口 |
| 缺陷统计 | 按项目聚合各严重等级数量 | 统计卡片 |
| 预算汇总 | 计划总额 / 实际总额 / 差额 / 使用率 | 汇总接口 |
| 月度工时报告 | 按年月聚合工时 | 报告接口 |
| 成员负载 | 各成员总工时 vs 期望工时 | 负载接口 |

---

## 9. 部署架构

### 9.1 开发环境

```
Frontend (Vite dev server :3000)
    │  proxy /api → :8080
    ▼
Backend (Spring Boot :8080)
    │
    ├── MySQL (:3306 / spm_db)
    ├── Redis (:6379, 可选)
    └── MinIO (:9000, 可选)
```

### 9.2 生产环境

```
用户 → Nginx (:80/443) ─── 静态资源 ──▶ Frontend (dist/)
                       ─── proxy /api ──▶ Backend (:8080)
                                              │
                                              ├── MySQL
                                              ├── Redis (可选)
                                              └── MinIO (可选)

进程守护：systemd (spm-backend.service)
部署方式：java -jar software-project-management-1.0.0.jar
```

---

## 10. 预置账号

| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| `admin` | `admin123` | ADMIN (管理员) | 全部权限，含系统管理 |
| `pm01` | `admin123` | PM (项目经理) | 项目管理与资源分配 |
| `dev01` | `admin123` | DEV (开发) | 任务与缺陷处理 |
| `qa01` | `admin123` | QA (测试) | 缺陷验证与提交 |

---

## 11. 项目文件清单

```
softwareProjetManagement/
├── README.md                          # 项目说明文档
├── DEPLOY.md                          # 生产部署手册
├── .gitignore                         # Git 忽略规则
├── sql/
│   └── init.sql                       # 数据库初始化脚本
├── backend/
│   ├── pom.xml                        # Maven 构建配置
│   └── src/main/
│       ├── java/com/spm/
│       │   ├── SPMApplication.java    # Spring Boot 启动类
│       │   ├── common/               # 通用层 (6 files)
│       │   ├── config/               # 配置层 (6 files)
│       │   ├── controller/           # 控制器层 (13 files)
│       │   ├── dto/                  # 数据传输对象 (10 files)
│       │   ├── entity/               # 实体类 (15 files)
│       │   ├── mapper/               # Mapper 接口 (14 files)
│       │   ├── security/             # 安全组件 (4 files)
│       │   └── service/              # 业务服务 (9 interfaces + 9 impls)
│       └── resources/
│           ├── application.yml        # 主配置
│           ├── application-dev.yml    # 开发配置
│           └── mapper/               # MyBatis XML 映射 (9 files)
└── frontend/
    ├── package.json                   # npm 依赖配置
    ├── vite.config.js                 # Vite 构建配置
    ├── index.html                     # HTML 入口
    └── src/
        ├── main.js                    # Vue 应用入口
        ├── App.vue                    # 根组件
        ├── api/                       # API 请求层 (11 files)
        ├── assets/styles/             # 样式文件
        ├── layout/                    # 布局组件 (3 files)
        ├── router/                    # 路由配置
        ├── store/                     # Pinia 状态 (2 files)
        ├── utils/                     # 工具 (Axios 封装)
        └── views/                     # 页面视图 (15 files)
```

---

## 12. 技术亮点与设计决策

1. **统一响应模型**：`ApiResponse<T>` + `PageResult<T>` 确保前后端交互格式一致
2. **无状态认证**：JWT 方案无需服务端 Session，天然支持水平扩展
3. **可选基础设施**：Redis 和 MinIO 均为可选组件（`@ConditionalOnBean`），降低部署门槛
4. **自动化状态推进**：项目按 start_date 自动进入进行中，任务进度 100% 自动完成
5. **工时驱动进度**：任务进度由实际工时/预估工时比率自动计算，无需手动更新
6. **自定义甘特图**：纯 Vue 实现无第三方依赖，展示任务时间线、今天标记、周末标识
7. **即时聊天**：基于消息表的轮询方案（5 秒间隔），无需 WebSocket 基础设施
8. **AOP 操作审计**：切面自动记录所有 Controller 请求，业务代码零侵入
9. **RBAC 双校验**：后端注解 + 前端路由/组件级权限控制，全方位安全保障
10. **自动编号**：各类业务实体（项目/任务/需求/缺陷）自动生成带日期的唯一编码
