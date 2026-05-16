# ProjMaster 项目部署说明

## 环境要求

| 组件 | 版本要求 | 用途 |
|------|----------|------|
| JDK | 11+ | 后端运行环境 |
| Maven | 3.6+ | 后端构建 |
| MySQL | 8.0+ | 关系数据库 |
| Redis | 6.0+（可选） | Token 黑名单（未配置时自动跳过） |
| MinIO | 8+（可选） | 文件对象存储（默认使用本地磁盘） |
| Nginx | 1.20+（可选） | 反向代理 / 静态资源服务 |
| Node.js | 18+ | 前端构建 |
| npm | 9+ | 前端依赖管理 |

---

## 一、数据库部署

### 1.1 创建数据库

```sql
CREATE DATABASE IF NOT EXISTS spm_db
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;
```

### 1.2 导入初始化脚本

```bash
mysql -h <数据库IP> -u <用户名> -p spm_db < sql/init.sql
```

脚本包含建表语句及初始数据（管理员、角色、权限树）。生产环境建议导入后立即修改管理员密码。

---

## 二、后端部署

### 2.1 配置文件

编辑 `backend/src/main/resources/application.yml`，按实际环境修改以下配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://<生产数据库IP>:3306/spm_db?...    # 修改连接地址
    username: <生产数据库用户名>
    password: <生产数据库密码>

  # Redis 为可选组件，不配置也不影响系统启动和核心功能
  # redis:
  #   host: <生产Redis IP>
  #   port: 6379
  #   password: <Redis密码>

jwt:
  secret: <至少256位的随机字符串>                         # 生产环境务必更换
  expiration: 86400000                                  # Token 有效期 (ms)，默认24h

# 文件上传使用本地磁盘（默认），配置绝对路径
file:
  upload-path: /data/spm/uploads                        # 生产环境请使用绝对路径

# 如需使用 MinIO 替代本地存储，取消以下注释：
# file:
#   minio:
#     endpoint: http://<MinIO IP>:9000
#     access-key: <MinIO AccessKey>
#     secret-key: <MinIO SecretKey>
#     bucket-name: spm-files
```

### 2.2 构建

```bash
cd backend
mvn clean package -DskipTests
```

构建产物：`backend/target/software-project-management-1.0.0.jar`

### 2.3 启动

```bash
# 使用外部配置文件（推荐）
java -jar software-project-management-1.0.0.jar --spring.config.location=file:./application-prod.yml

# 或指定 Profile
java -jar software-project-management-1.0.0.jar --spring.profiles.active=prod
```

建议创建独立的 `application-prod.yml`，将敏感配置（数据库密码、JWT 密钥等）通过环境变量或外部配置中心管理。

### 2.4 验证

```bash
curl http://localhost:8080/api/auth/login -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

API 文档运行时可通过 `http://<后端地址>:8080/doc.html` 访问 Knife4j 界面。

---

## 三、前端部署

### 3.1 构建

```bash
cd frontend
npm install
npm run build
```

构建产物：`frontend/dist/`（纯静态文件）

### 3.2 部署静态资源

将 `dist/` 目录内容部署到 Nginx 或其他 Web 服务器：

```bash
cp -r frontend/dist/* /usr/share/nginx/html/spm/
```

---

## 四、Nginx 配置（推荐）

```nginx
server {
    listen       80;
    server_name  spm.example.com;

    # 前端静态资源
    location / {
        root   /usr/share/nginx/html/spm;
        index  index.html;
        try_files $uri $uri/ /index.html;    # Vue History 模式
    }

    # 后端 API 代理
    location /api/ {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;

        # 文件上传/下载大小限制
        client_max_body_size 100m;
    }
}
```

---

## 五、生产环境检查清单

### 安全

- [ ] 修改 `jwt.secret` 为随机强密钥（至少 256 位）
- [ ] 修改默认管理员密码（`admin123`）
- [ ] 数据库使用专用低权限账号，不使用 `root`
- [ ] 若启用了 Redis，务必设置密码
- [ ] 若启用了 MinIO，务必修改默认凭据（`minioadmin / minioadmin`）
- [ ] 关闭 MyBatis SQL 日志输出（`log-impl` 设为 `org.apache.ibatis.logging.nologging.NoLoggingImpl`）
- [ ] 开启 HTTPS

### 性能

- [ ] 根据实际并发调整 HikariCP 连接池（`maximum-pool-size` / `minimum-idle`）
- [ ] 若启用了 Redis，调整连接池参数（`max-active` / `max-idle`）
- [ ] 前端开启 gzip 压缩（Nginx `gzip on`）
- [ ] 静态资源配置浏览器缓存（JS / CSS 文件带 hash，可长期缓存）

### 运维

- [ ] 配置文件上传目录并确保磁盘空间充足
- [ ] 配置日志文件路径与滚动策略（logback）
- [ ] 配置数据库定时备份
- [ ] 配置进程守护（systemd / supervisor），确保服务异常退出后自动重启

### systemd 服务示例

```ini
# /etc/systemd/system/spm-backend.service
[Unit]
Description=SPM Backend Service
After=network.target mysql.service

[Service]
Type=simple
User=spm
WorkingDirectory=/opt/spm
ExecStart=/usr/bin/java -jar /opt/spm/software-project-management-1.0.0.jar --spring.profiles.active=prod
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
```

```bash
systemctl daemon-reload
systemctl enable spm-backend
systemctl start spm-backend
```

---

## 六、常见问题

**Q: 启动报错 `Access denied for user`**
检查 MySQL 用户名、密码是否正确，以及该账号是否有 `spm_db` 的访问权限。

**Q: 登录后页面空白**
检查浏览器控制台是否有跨域错误，确认 Nginx 代理配置中 API 路径与前端 `baseURL` 一致。

**Q: 文件上传失败**
1. 确认 `file.upload-path` 配置的目录存在且有写入权限
2. 若使用 MinIO，确认服务已启动、Bucket 已创建，且凭据匹配

**Q: 启动报 Redis 连接错误**
Redis 为可选组件。若未部署 Redis，在 `application.yml` 中删除或注释 `spring.redis` 相关配置即可。系统已默认排除 Redis 自动装配，不配置不影响启动和所有核心功能。

**Q: 协同管理聊天消息不显示**
确认后端已重新编译部署（需包含 MessageController 中新增的 `/conversations` 和 `/chat` 端点），并刷新页面重新登录以获取最新权限。
