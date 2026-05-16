# ProjMaster 项目大师 (SPM)

一个基于 Spring Boot + Vue 3 的全栈软件项目管理平台，覆盖项目立项、任务分解（WBS）、需求跟踪、缺陷管理、资源工时、预算控制、团队即时通讯及文件共享等核心环节。

## 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| 后端框架 | Spring Boot | 2.7.18 |
| 安全框架 | Spring Security + JWT | jjwt 0.12.5 |
| ORM | MyBatis-Plus | 3.5.5 |
| 数据库 | MySQL | 8.0+ |
| 缓存 | Redis（可选） | — |
| 文件存储 | 本地磁盘 / MinIO（可选） | 8.5.10 |
| API 文档 | Knife4j (OpenAPI 3) | 4.4.0 |
| Excel 工具 | EasyExcel | 3.3.3 |
| 工具库 | Hutool | 5.8.25 |
| 前端框架 | Vue 3 (Composition API) | 3.4 |
| 构建工具 | Vite | 5 |
| UI 组件库 | Element Plus | 2.6 |
| 状态管理 | Pinia | 2 |
| 图表库 | ECharts (vue-echarts) | 5.5 |

## 功能模块

### 仪表盘
- 项目 / 任务 / 缺陷 / 需求统计卡片
- 项目状态饼图 + 任务状态柱状图（ECharts）
- 最近任务列表

### 项目管理
- 项目 CRUD、分页搜索与多条件筛选（状态 / 类型 / 关键词）
- 项目状态流转：立项 → 进行中 → 暂停 → 已完成 → 已归档
- 项目详情页（概览统计 / 成员 / 里程碑 / 任务 / 甘特图五个选项卡）
- 团队成员管理：添加 / 移除成员，角色下拉框同步系统角色表，选中用户自动匹配角色，项目负责人不可移除
- 里程碑管理（计划日期 / 实际日期 / 状态跟踪）
- 甘特图时间线视图

### 任务管理
- WBS 任务分解，支持父子任务层级
- 任务进度百分比跟踪
- 预估工时 vs 实际工时对比
- 状态流转：待办 → 进行中 → 已完成 → 已关闭 / 已取消
- 支持任务类型：任务 / 缺陷 / 改进
- 搜索栏支持按项目筛选后负责人下拉框自动切换为项目成员

### 需求管理
- 需求全生命周期：待评审 → 已评审 → 开发中 → 测试中 → 已完成 → 已关闭
- 评审流程（通过 / 驳回）及评审意见记录
- 需求变更历史追溯
- 需求来源管理（客户 / 内部 / 运营）

### 缺陷管理
- 缺陷生命周期：待确认 → 待修复 → 修复中 → 待验证 → 已关闭
- 严重等级（致命 / 严重 / 一般 / 轻微）与优先级（P0-P3）
- 缺陷类型分类（功能 / 界面 / 性能 / 安全 / 兼容性）
- 根因分析与解决方案记录

### 资源管理
- 工时填报（按项目 / 任务 / 日期维度）
- 加班工时独立记录
- 项目预算管理（人力 / 设备 / 软件 / 其他分类）
- 计划金额 vs 实际金额对比

### 协同管理
- **团队沟通**：全系统用户联系人列表（类即时通讯布局），支持实时聊天、消息删除、未读红点，5 秒轮询刷新
- **共享文件**：拖拽上传文件到协同空间，支持添加文件说明，列表展示含上传者/大小/时间，支持下载和删除

### 系统管理
- 用户管理（CRUD + 状态启用 / 禁用 + 重置密码）
- 角色管理（RBAC 模型，创建/编辑角色时权限树分配）
- 菜单 & 按钮级权限控制
- AOP 操作日志（记录 IP / 耗时 / 参数 / 结果）
- 密码修改

## 项目结构

```
softwareProjetManagement/
├── backend/                          # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/java/com/spm/
│       ├── SPMApplication.java       # 启动类
│       ├── common/                   # 通用类（ApiResponse、BusinessException、GlobalExceptionHandler、分页）
│       ├── config/                   # 配置（MyBatis-Plus、Redis、MinIO、Knife4j、AOP 操作日志、WebMvc）
│       ├── controller/               # 控制器（Auth、Project、Task、Requirement、Defect、Resource、Message、File、Comment、Dashboard、Role、User、OperationLog）
│       ├── dto/                      # 数据传输对象（LoginRequest、ProjectQuery、TaskQuery、DefectQuery、RequirementQuery、UserCreateRequest 等）
│       ├── entity/                   # 实体类（sys_user、sys_role、sys_permission、project、task、requirement、defect、file_record、message、comment 等）
│       ├── mapper/                   # MyBatis Mapper 接口 + XML 映射文件
│       ├── security/                 # Spring Security + JWT（SecurityConfig、JwtTokenProvider、JwtAuthenticationFilter）
│       └── service/                  # 业务接口与实现
│           └── impl/
├── frontend/                         # Vue 3 前端
│   ├── vite.config.js
│   └── src/
│       ├── main.js                   # 入口（Element Plus + Pinia + Router）
│       ├── App.vue
│       ├── api/                      # API 请求封装（user、project、task、requirement、defect、resource、message、file、comment、dashboard、system）
│       ├── assets/styles/            # 全局样式
│       ├── layout/                   # 布局组件（Layout、Sidebar、Header）
│       ├── router/                   # 路由配置（含 JWT + 权限守卫）
│       ├── store/                    # Pinia 状态管理（app、user）
│       ├── utils/                    # Axios 实例封装（拦截器、Token 注入、错误统一处理）
│       └── views/                    # 页面视图
│           ├── collaboration/        # 协同管理（团队聊天 + 共享文件）
│           ├── dashboard/            # 仪表盘
│           ├── defect/               # 缺陷管理
│           ├── login/                # 登录（3D 几何空间风格）
│           ├── project/              # 项目管理（列表、详情、表单、甘特图）
│           ├── requirement/          # 需求管理
│           ├── resource/             # 资源管理
│           ├── system/               # 系统管理（用户、角色、操作日志、404）
│           └── task/                 # 任务管理
└── sql/
    └── init.sql                      # 数据库初始化脚本（建库 + 建表 + 初始数据 + 权限种子）
```

## 快速开始

### 环境要求

- JDK 11+
- Maven 3.6+
- MySQL 8.0+
- Node.js 18+
- npm 9+
- Redis 6+（可选，仅 Token 黑名单功能需要）
- MinIO（可选，默认使用本地磁盘存储文件）

### 1. 初始化数据库

```bash
mysql -u root -p < sql/init.sql
```

默认创建 `spm_db` 数据库，含完整的表结构及初始数据（管理员、角色、权限树）。

### 2. 启动后端

```bash
cd backend
# 修改 src/main/resources/application.yml 中的数据库连接信息（url / username / password）
mvn spring-boot:run
```

后端运行在 `http://localhost:8080`，Knife4j 文档页 `http://localhost:8080/doc.html`。

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端运行在 `http://localhost:3000`，API 请求自动代理到后端 `8080` 端口。

### 4. 登录

| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| `admin` | `admin123` | 管理员 | 拥有全部权限 |
| `pm01` | `admin123` | 项目经理 | 项目管理与资源分配 |
| `dev01` | `admin123` | 开发人员 | 任务与缺陷处理 |
| `qa01` | `admin123` | 测试人员 | 缺陷验证与提交 |

## 主要配置项

| 配置项 | 位置 | 说明 |
|--------|------|------|
| 数据库连接 | `application.yml` → `spring.datasource` | MySQL 连接串 / 用户名 / 密码 |
| Redis（可选） | `application.yml` → `spring.redis` | 未配置时系统自动跳过，不影响核心功能 |
| JWT 密钥 | `application.yml` → `jwt.secret` | Token 签名密钥（生产环境务必更换） |
| JWT 有效期 | `application.yml` → `jwt.expiration` | 默认 24 小时（86400000ms） |
| 文件上传路径 | `application.yml` → `file.upload-path` | 默认 `D:/softwareProjetManagement/uploads` |
| MinIO | `application.yml` → `file.minio` | 对象存储端点与凭据（可选） |
| 前端 API 代理 | `vite.config.js` → `server.proxy` | 开发环境 API 代理目标 |
