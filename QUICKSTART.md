# 快速启动指南

## 方式一：使用启动脚本（推荐 - Windows）

### 1. 启动后端
双击运行 `start-backend.bat`

或在命令行中执行：
```bash
start-backend.bat
```

### 2. 启动前端
双击运行 `start-frontend.bat`

或在命令行中执行：
```bash
start-frontend.bat
```

## 方式二：手动启动

### 启动后端
```bash
cd backend
mvn spring-boot:run
```

### 启动前端
```bash
cd frontend
npm install    # 首次运行需要安装依赖
npm run dev
```

### 调试独立门禁同步服务

门禁 worker 位于 `middleware/door_sync_service.py`，默认不会对真实设备执行写操作。
首次使用先安装 Python 依赖：

```powershell
python -m pip install -r .\middleware\requirements.txt
```

使用内存 mock 设备验证 UPSERT/DELETE 流程：

```powershell
python .\middleware\door_sync_service.py `
  --mock `
  --task-file .\middleware\debug-task.json `
  --apply `
  --once `
  --no-health
```

真实设备只读检查需要设置 `DOOR_PASSWORD`，并省略 `--apply`。worker 轮询生产后端时，
还需设置 `DOOR_BACKEND_URL` 和 `DOOR_SERVICE_API_KEY`。默认健康检查地址为
`http://127.0.0.1:8766/health`。

需要可视化测试单台门禁时，可启动本地 WebUI：

```powershell
python .\middleware\door_debug_webui.py --mock
```

然后打开 `http://127.0.0.1:8780`。真实设备默认只读；只有启动参数包含
`--allow-writes` 并在页面打开写入开关时才允许写入。

用户测试区域支持选择 JPG/PNG 人脸图片（最大 5 MiB），点击“上传人脸图片”
即可验证上传流程。Mock 模式会在内存中记录图片状态，不会连接真实门禁。
刷新用户列表后填写工号，点击“查看设备人脸”可以读取当前已登记的人脸图片；
真实设备图片由 WebUI 使用设备会话代理返回，浏览器无需直接访问门禁地址。

## 访问系统

- 前端界面: http://localhost:5173
- 后端API: http://localhost:8080/api
- H2数据库控制台: http://localhost:8080/api/h2-console

## OIDC 统一认证配置

系统登录已使用 ITStudio OpenID Connect。OIDC 客户端配置位于
`backend/src/main/resources/application.yml`，请在 SSO 客户端中登记回调地址：

```yaml
spring.security.oauth2.client.registration.oidc.client-id: 58manager
spring.security.oauth2.client.registration.oidc.client-secret: 从 SSO 安全保存的客户端密钥
spring.security.oauth2.client.provider.oidc.issuer-uri: https://sso.itouc.cn/realms/ITStudio
```

本地开发回调地址为 `http://localhost:8080/api/login/oauth2/code/oidc`；生产环境请登记反向代理对外暴露的同一路径。`application.yml` 包含客户端密钥，请限制文件访问权限，避免提交到公开代码仓库。

## 首次使用

1. 启动后端服务（等待服务启动完成）
2. 启动前端服务
3. 在浏览器中访问 http://localhost:5173
4. 开始使用系统

### 建议的使用流程

1. **添加房间**: 在"房间预约"页面的"房间列表"标签中添加房间
2. **创建预约**: 在"房间预约"页面的"预约列表"标签中创建预约
3. **添加设备**: 在"设备管理"页面添加设备
4. **记录使用**: 在"使用记录"页面创建设备使用记录

## 系统功能

### 首页
- 查看系统统计信息
- 快速导航到各功能模块

### 房间预约管理
- 管理房间信息
- 创建和管理房间预约
- 预约时间冲突检测
- 预约状态管理

### 设备管理
- 添加、编辑、删除设备
- 查看设备详细信息
- 设备状态管理
- 设备搜索

### 设备使用记录
- 创建设备使用记录
- 记录使用过程和异常
- 完成使用记录
- 自动更新设备状态

## 注意事项

1. 默认使用 H2 内存数据库，重启后数据会丢失
2. 生产环境建议配置 MySQL 数据库
3. 确保端口 8080 和 5173 未被占用
4. 需要 JDK 17+ 和 Node.js 16+ 环境

## 常见问题

### 后端启动失败
- 检查 JDK 版本是否为 17+
- 检查 8080 端口是否被占用
- 检查 Maven 是否正确安装

### 前端启动失败
- 检查 Node.js 版本是否为 16+
- 删除 node_modules 文件夹后重新安装
- 检查 5173 端口是否被占用

### 数据不显示
- 确保后端服务已启动
- 检查浏览器控制台是否有错误
- 检查后端日志是否有异常
