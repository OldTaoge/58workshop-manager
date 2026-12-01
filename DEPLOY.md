# 58 创新创业工坊管理系统部署说明

本文档说明系统的生产环境拓扑、本地构建测试方法、标准发布流程（SOP）、TiDB 运维注意事项以及回滚与验收操作。

> **安全提示**：文档中的所有口令、密钥、API Key 均使用占位符表示，**严禁将真实数据库密码、OIDC `client-secret` 或门禁 `DOOR_SERVICE_API_KEY` 写入文档或代码仓库**。

---

## 1. 生产环境架构与目录清单

- **服务器**：`srv-58manager`（`100.68.140.140`，Debian/Linux x86_64）
- **公网入口**：`https://58res.app.itouc.cn`
- **数据库**：外部 TiDB v8.5.7 集群（连接配置内嵌于生产 JAR 的 `BOOT-INF/classes/application.yml` 中，由数据库主机提供服务）

| 组件 | 部署路径 | 运行方式 / 服务名 | 说明 |
| --- | --- | --- | --- |
| 后端服务 | `/root/resource-manager-1.0.0.jar` | `resource-manager.service` | OpenJDK 21 运行，监听 `127.0.0.1:8080`，Context Path 为 `/api` |
| 后端扩展配置 | `/etc/systemd/system/resource-manager.service.d/*.conf` | systemd drop-in | `99-58manager-timezone.conf` 设置 `TZ=Asia/Shanghai`；`door-sync.conf` 注入 `DOOR_SERVICE_URL` 与 `DOOR_SERVICE_API_KEY` |
| 上传与人脸目录 | `/root/uploads`（含 `/root/uploads/avatars`） | 后端静态资源映射 `/api/uploads/**` | 存放线上用户头像与门禁人脸底片，**部署或清理时严禁覆盖或删除** |
| 前端静态资源 | `/var/www/58manager` | `nginx.service` | 配置位于 `/etc/nginx/sites-available/58manager`（软链至 `sites-enabled/58manager`；`/api` 反代建议配置 `client_max_body_size 100m;` 以匹配批量照片导入） |
| 门禁同步中间件 | `/opt/58manager-middleware/door_sync_service.py` | `door-sync.service` | Python 3 + venv，环境变量位于 `/etc/58manager/door-sync.env`，健康端口 `8766` |
| 发布与备份归档 | `/root/58manager-releases/<release-id>/` | 目录权限 `0700` | 每次发布的包、清单、`backup/`、发布状态与验收结果均归档于此 |

---

## 2. 本地测试与生产构建

### 2.1 工具链准备（使用 `mise`）

后端要求 **JDK 17** 与 **Maven 3.9+**，统一通过 [`mise`](https://mise.jdx.dev/) 管理，避免系统全局裸装污染环境：

```bash
# 安装 mise（如尚未安装）
curl -fsSL https://mise.run | sh
export PATH="$HOME/.local/bin:$HOME/.local/share/mise/shims:$PATH"

# 安装并启用 Java 17 与 Maven 3.9
mise use -g java@temurin-17 maven@3.9
mise exec -- java -version
mise exec -- mvn -version
```

前端构建环境要求 **Node.js 20+**（当前验证为 Node.js v24.x）。

### 2.2 后端测试与打包

```bash
cd backend
mise exec -- mvn -B clean test package
```

构建完成后生成 `backend/target/resource-manager-1.0.0.jar`。务必核对内嵌生产配置的 SHA-256 与线上包一致，防止误覆盖生产数据源或 OIDC 配置：

```bash
python3 -c "import zipfile,hashlib; z=zipfile.ZipFile('target/resource-manager-1.0.0.jar'); print(hashlib.sha256(z.read('BOOT-INF/classes/application.yml')).hexdigest())"
```

> **NFS / 跨平台挂载目录构建提示**：如果源码目录位于带 ACL 限制的 NFSv4 或跨平台共享挂载下，`maven-resources-plugin` 复制资源时可能因权限同步报错 `FileSystemException: ... Operation not permitted`。此时可先将 `backend/`（排除 `target/`）同步到本地原生 ext4 临时目录执行 `mise exec -- mvn -B clean test package`，再取回打包产物。

### 2.3 前端测试与打包

```bash
cd frontend
npm test
npm run build
```

构建产物输出到 `frontend/dist/`（包含 `index.html` 与带内容哈希的 `assets/*`）。

> **跨平台拷贝 `node_modules` 提示**：如果本地 `frontend/node_modules` 从 Windows 拷贝到 Linux，可能缺少 `@rollup/rollup-linux-x64-gnu` 或 `@esbuild/linux-x64`。在 Linux 下可执行 `npm ci` 重新安装，或在保持 `package.json` / `package-lock.json` 不变的前提下按当前 `rollup` / `esbuild` 版本补装对应平台的原生包。

### 2.4 门禁中间件测试（如有修改）

```bash
cd middleware
python3 -m unittest test_door_events.py test_directory_sync.py -v
```

---

## 3. 标准发布流程（SOP）

### 3.1 发布前检查与打包上传

1. 为本次发布生成唯一批次号，例如 `RELEASE_ID="rel-$(TZ=Asia/Shanghai date +%Y%m%d-%H%M%S)"`。
2. 收集以下产物并生成各文件的 SHA-256 清单 `manifest.json`：
   - 后端：`resource-manager-1.0.0.jar`（确认 `BOOT-INF/classes/application.yml` 哈希与线上 `/root/resource-manager-1.0.0.jar` 完全一致；如有意调整配置，需显式核对变更内容）。
   - 前端：`frontend/dist/` 全部文件。
   - 中间件（仅当有变更时）：`middleware/door_sync_service.py`。
3. 打包为 `incoming.tar.gz`，在服务器创建仅 `root` 可访问的发布目录并上传：

```bash
ssh root@100.68.140.140 "umask 077 && mkdir -p /root/58manager-releases/$RELEASE_ID"
scp incoming.tar.gz root@100.68.140.140:/root/58manager-releases/$RELEASE_ID/
```

### 3.2 服务器端备份（含 TiDB 快照说明）

在切换任何线上文件前，必须先在 `/root/58manager-releases/$RELEASE_ID/backup/`（权限 `0700`）完成全量备份：

1. 备份当前后端包：`/root/resource-manager-1.0.0.jar`
2. 备份当前前端目录：`tar -czf backup/frontend.tar.gz -C /var/www 58manager`
3. 备份配置：`/etc/systemd/system/resource-manager.service`、`/etc/systemd/system/resource-manager.service.d/`、`/etc/nginx/sites-available/58manager`（如更新中间件，一并备份 `/opt/58manager-middleware` 与 `door-sync.service`）
4. **备份数据库（TiDB 专用注意事项）**：
   - 服务器自带的 MariaDB `mysqldump --single-transaction` 在连接 TiDB 时会因保存点语法差异报错：`mysqldump: Couldn't execute 'ROLLBACK TO SAVEPOINT sp': SAVEPOINT sp does not exist (1305)`。
   - 应使用与生产同源的 MySQL JDBC 驱动（如服务器归档中已有的 `backup-mysql-driver.jar`）通过单只读事务导出逻辑快照 `database.sql.gz`，并校验结尾包含 `-- Snapshot complete`。
   - 若脚本临时生成包含数据源凭据的属性文件，必须在 `try ... finally` 中立即删除，不得在磁盘留存明文口令。

### 3.3 数据库变更与 TiDB DDL 注意事项

- 项目配置 `spring.jpa.hibernate.ddl-auto: update` 会在应用启动时自动同步简单新增列；同步脚本保留在 `backend/src/main/resources/db/migration/` 供关闭自动 DDL 或手动核验时使用（项目未引入 Flyway，这些 `.sql` 脚本不会自动执行）。
- **TiDB v8.5 `fast_reorg` 唯一索引注意点**：
  - 线上 TiDB v8.5.7 默认开启全局 `tidb_ddl_enable_fast_reorg = ON` 与 `tidb_enable_dist_task = ON`。对非空表执行 `ALTER TABLE ... ADD CONSTRAINT ... UNIQUE` 时，分布式索引回填阶段可能长时间卡在 `write reorganization`，阻塞依赖 `ddl-auto: update` 的应用启动；且应用账号 `58resource-manager` 不具备 `SUPER` / `SYSTEM_VARIABLES_ADMIN` 权限。
  - 因此 `User.oucId` 在应用事务层通过 `DirectoryMutationLock`（悲观写锁）保证并发唯一，实体类未加 JPA `unique = true` 以免阻塞启动。
  - 若 DBA 需要在数据库层补建唯一索引（对应 [20261130_user_ouc_id.sql](backend/src/main/resources/db/migration/20261130_user_ouc_id.sql)），请使用高权限数据库管理员账号连接 TiDB 后操作：

```sql
-- 1. 查看是否有卡住的旧 DDL 任务
SELECT JOB_ID, TABLE_NAME, JOB_TYPE, SCHEMA_STATE, STATE, ROW_COUNT, QUERY
FROM INFORMATION_SCHEMA.DDL_JOBS
WHERE DB_NAME = '58resource-manager'
ORDER BY JOB_ID DESC LIMIT 10;

-- 2. 如有历史挂起的 add index 任务（例如 JOB_ID 2844），先取消
-- ADMIN CANCEL DDL JOBS <job_id>;

-- 3. 临时关闭 fast_reorg 后再执行唯一约束脚本，完成后恢复
SET GLOBAL tidb_ddl_enable_fast_reorg = OFF;
-- 执行 backend/src/main/resources/db/migration/20261130_user_ouc_id.sql
SET GLOBAL tidb_ddl_enable_fast_reorg = ON;
```

### 3.4 切换顺序与原子替换

> 若同时更新门禁中间件协议，必须先更新中间件文件并协调重启顺序（先更新并验证新后端，再启动新中间件），防止旧中间件按旧协议消费新任务。

1. **后端原子替换与健康等待**：
   - 先复制到同目录临时文件（`chmod 0600`），再用 `mv` / `os.replace` 原子覆盖 `/root/resource-manager-1.0.0.jar`。
   - 执行 `systemctl restart resource-manager.service`，轮询确认新 `MainPID` 状态为 `active` 且 `http://127.0.0.1:8080/api/auth/me` 返回 `401`。
   - 若启动超时或报错，立即用 `backup/resource-manager-1.0.0.jar` 原子回滚并重启服务。
2. **前端无损原子切换**：
   - 先将 `frontend/dist/assets/*` 等带内容哈希的静态文件原子写入 `/var/www/58manager/assets/`（保留旧哈希文件以兼容尚未刷新的用户浏览器标签页）。
   - 最后用临时文件原子替换 `/var/www/58manager/index.html`（权限 `0644`）。
3. **绝对禁止触碰 `/root/uploads`**：不要覆盖或清空该目录。

---

## 4. 上线后验收清单

验证应尽量保持只读，避免向生产库写入测试脏数据：

1. **服务进程与日志**：
   ```bash
   systemctl is-active resource-manager.service nginx.service door-sync.service
   systemctl show resource-manager.service -p MainPID,NRestarts --value
   journalctl -u resource-manager.service --since "5 minutes ago" --no-pager
   ```
   确认三个服务均为 `active`、`NRestarts` 为 `0`、本次启动日志无 `ERROR` 或异常堆栈。

2. **本机回环与权限边界校验**：
   > 注意：Nginx 的 `default` 站点占用了 `default_server`，在本机回环请求前端路由时**必须携带 `Host: 58res.app.itouc.cn`**，否则会命中 `/var/www/html` 返回 `404`；若启用批量照片包上传，请确认站点 Nginx `/api` location 已放开 `client_max_body_size 100m;`。
   ```bash
   curl -fsS -H "Host: 58res.app.itouc.cn" http://127.0.0.1/admin-login -o /dev/null -w "%{http_code}\n"   # 期望 200
   curl -s -o /dev/null -w "%{http_code}\n" http://127.0.0.1:8080/api/auth/me                               # 期望 401
   curl -s -X POST -H "Content-Type: application/json" -d '{}' -o /dev/null -w "%{http_code}\n" http://127.0.0.1:8080/api/users/preprovision-oidc        # 期望 401
   curl -s -o /dev/null -w "%{http_code}\n" http://127.0.0.1:8080/api/users/preprovision-oidc/template      # 期望 401
   curl -s -X POST -o /dev/null -w "%{http_code}\n" http://127.0.0.1:8080/api/users/preprovision-oidc/batch # 期望 401
   ```

3. **公网 HTTPS 与统一认证入口校验**：
   ```bash
   curl -fsS https://58res.app.itouc.cn/admin-login -o /dev/null -w "%{http_code}\n"                        # 期望 200
   curl -s -o /dev/null -w "%{http_code}\n" https://58res.app.itouc.cn/api/auth/me                          # 期望 401
   curl -sI https://58res.app.itouc.cn/api/oauth2/authorization/oidc | grep -iE "^HTTP|^location:"          # 期望 302 且回调地址为 https://58res.app.itouc.cn/api/login/oauth2/code/oidc
   ```

---

## 5. 应急回滚指南

若仅需回退前后端程序版本（未做破坏性结构变更、保留当前数据库与 `/root/uploads`）：

```bash
set -euo pipefail
BACKUP_DIR="/root/58manager-releases/<release-id>/backup"

# 1. 原子回滚后端 JAR
cp "$BACKUP_DIR/resource-manager-1.0.0.jar" /root/resource-manager-1.0.0.jar.rollback
chmod 600 /root/resource-manager-1.0.0.jar.rollback
mv -f /root/resource-manager-1.0.0.jar.rollback /root/resource-manager-1.0.0.jar

# 2. 原子回滚前端入口（旧带哈希 assets 已保留）
tar -xOf "$BACKUP_DIR/frontend.tar.gz" 58manager/index.html > /var/www/58manager/index.html.rollback
chmod 644 /var/www/58manager/index.html.rollback
mv -f /var/www/58manager/index.html.rollback /var/www/58manager/index.html

# 3. 重启后端并核验服务状态
systemctl restart resource-manager.service
systemctl is-active resource-manager.service nginx.service door-sync.service
```

> **回滚边界**：如果新版本上线后门禁中间件已向物理设备下发了人员/人脸变更或已有新业务数据写入，切勿直接将整库回滚到发布前快照，应先暂停 `door-sync.service` 并结合当前库状态与备份逐表评估后再恢复。

---

## 6. 最近发布记录摘要

- **发布批次**：`ouc-id-batch-import-20261201-132210`
- **发布时间**：2026-12-01 13:24（Asia/Shanghai / 05:24 UTC）
- **发布内容**：上线预置统一认证用户**批量导入**功能（后端 `GET /api/users/preprovision-oidc/template` 与 `POST /api/users/preprovision-oidc/batch`，支持 UTF-8/GB18030 CSV 解析、可选多张照片及 `.zip` 配对包、单行独立事务 `SKIPPED`/`FAILED`/`CREATED` 汇总与失败行导出），调整 `spring.servlet.multipart` 为单文件 `50MB`/整包 `100MB`，并在生产 Nginx `/etc/nginx/sites-available/58manager` 的 `location /api/` 中增加 `client_max_body_size 100m;`。
- **构建与测试**：本地通过 `mise`（Temurin JDK 17 + Maven 3.9）在 `/tmp` 原生目录运行后端 99 项测试全部通过；前端 34 项测试全部通过并完成 Vite 生产构建（共 62 个产物）。
- **生产验证**：全量备份 TiDB 快照（22 张表、631 条记录、40,754 bytes，临时凭据文件已自动清理），新后端 PID `25309` 启动零错误、`users.ouc_id` 列就绪、核心表记录数保持一致（`users=50, departments=9, rooms=10, workstations=9, access_controls=10, door_personal_grants=0`），`resource-manager` / `nginx` / `door-sync` 均 `active`；本机回环与公网 HTTPS 路由（`200`）、认证与批量接口权限边界（`401`）、2MB 批量接口请求体透传（本机 Nginx 与公网均为 `401`，无 `413` 拦截）及 OIDC 跳转（`302`）全部验证通过。

- **历史批次**：`ouc-id-preprovision-20261130-214904`
- **发布时间**：2026-11-30 21:50（Asia/Shanghai / 13:50 UTC）
- **发布内容**：新增 `users.ouc_id` 学工号字段、统一认证 `ouc_id` 首次登录原地认领（保留预置本地照片不覆盖）、管理员“预置统一认证用户”一步建号上传照片入口及 `DirectoryMutationLock` 并发唯一性保护。
- **构建与测试**：本地通过 `mise`（Temurin JDK 17.0.21.1 + Maven 3.9.16）运行后端 95 项测试全部通过；前端 30 项测试全部通过并完成 Vite 生产构建（共 62 个产物）。
- **生产验证**：备份 TiDB 快照（22 张表、627 条记录、40,572 bytes），新后端 PID `23879` 启动零错误、`users.ouc_id` 列就绪、核心表记录数保持一致（`users=50, departments=9, rooms=10, workstations=9, access_controls=10, door_personal_grants=0`），`resource-manager` / `nginx` / `door-sync` 均 `active`，公网与回环 `200`/`401`/`302` 边界验证全部通过；未向生产写入任何测试账号，尚待真实师生使用统一认证执行端到端登录验收。
