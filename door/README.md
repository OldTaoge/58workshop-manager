# 门禁系统集成说明

## 概述

本系统实现了与门禁设备的ISAPI协议集成，支持：
1. 用户信息同步到门禁设备
2. 门禁事件收集和上报

## 架构

- **Python门禁服务** (`middleware/door_service.py`): 负责与门禁设备通信
  - **定期轮询后端**: Python服务定期查询后端获取需要同步的任务，避免阻塞后端进程
  - **后台异步处理**: 同步操作在后台线程中执行，不阻塞主流程
- **后端接口**: 提供用户同步标记和事件接收的REST API
  - **标记同步**: 后端只标记需要同步，不直接调用门禁设备
  - **查询接口**: 提供待同步任务查询接口供Python服务轮询

## 配置

### 1. Python门禁服务配置

在 `middleware` 目录下创建 `.env` 文件（或设置环境变量）：

```env
# 后端API地址
BACKEND_API_URL=http://localhost:8080/api
BACKEND_API_KEY=your-api-key-here

# 门禁设备认证信息
DOOR_USERNAME=admin
DOOR_PASSWORD=admin123

# 门禁服务端口
DOOR_SERVICE_PORT=5051

# 同步检查间隔（秒）- Python服务定期查询后端获取需要同步的任务
SYNC_CHECK_INTERVAL=30

# 事件收集间隔（秒）
EVENT_COLLECT_INTERVAL=60
```

### 2. 后端配置

在 `application.yml` 中配置：

```yaml
door:
  service:
    url: http://localhost:5051
    api-key: your-api-key-here
```

### 3. 门禁设备配置

在管理系统中配置门禁设备时，需要填写：
- **门禁编号**: 唯一标识
- **门禁名称**: 显示名称
- **IP地址**: 门禁设备的IP地址（必需）
- **位置**: 门禁位置描述

## 使用说明

### 启动服务

1. 启动后端服务：`start-backend.bat`
2. 启动门禁服务：`start-door-service.bat`

### 用户同步机制

**重要**: 系统采用异步同步机制，Python服务定期轮询后端获取需要同步的任务，避免门禁查询慢导致后端阻塞。

#### 工作流程

1. **标记同步**: 当门禁用户权限变化时，后端标记该门禁需要同步（`needSync=true`）
2. **定期查询**: Python服务每30秒（可配置）查询后端获取待同步任务
3. **后台处理**: Python服务在后台线程中处理同步，不阻塞主流程
4. **完成标记**: 同步完成后，Python服务通知后端标记同步完成

#### 同步任务协议

`GET /api/door-sync/pending` 返回按门禁分组的任务。每个 `users` 条目包含：

```json
{
  "syncRecordId": 42,
  "id": 10001,
  "username": "user001",
  "fullName": "Example User",
  "active": true,
  "operation": "UPSERT",
  "syncStatus": "PENDING",
  "retryCount": 0
}
```

- `operation: UPSERT`：在设备侧新增或更新该用户。
- `operation: DELETE`：从设备侧删除该用户。删除成功后，按原有 `POST /api/door-sync/user-result` 回传 `success: true`；删除失败时回传 `success: false`，后端会保留删除任务供下次轮询重试。

#### 手动触发同步

```http
POST /api/door-sync/trigger/{accessControlId}
```

#### 自动同步

当通过管理系统修改门禁的用户权限（添加/移除用户）时，系统会自动标记需要同步，Python服务会在下次轮询时处理。

#### 兼容性接口（已改为标记同步）

以下接口保留兼容性，但实际只标记需要同步，不直接执行：

```http
POST /api/door-sync/user?accessControlId=1&userId=1
POST /api/door-sync/users?accessControlId=1
POST /api/door-sync/all-users/1
DELETE /api/door-sync/user?accessControlId=1&username=user001
```

### 门禁事件

#### 查看事件列表

```http
GET /api/access-events?page=0&size=20
```

#### 根据门禁查询事件

```http
GET /api/access-events/access-control/1?page=0&size=20
```

#### 根据员工编号查询事件

```http
GET /api/access-events/employee/user001?page=0&size=20
```

#### 根据时间范围查询事件

```http
GET /api/access-events/time-range?startTime=2024-01-01T00:00:00&endTime=2024-01-31T23:59:59
```

## ISAPI协议说明

门禁服务使用ISAPI（Internet Server Application Programming Interface）协议与门禁设备通信。

### 主要接口

1. **添加用户**: `POST /ISAPI/AccessControl/UserInfo/Record`
2. **更新用户**: `PUT /ISAPI/AccessControl/UserInfo/Record?format=json&employeeNo={employeeNo}`
3. **删除用户**: `DELETE /ISAPI/AccessControl/UserInfo/Delete?format=json&employeeNo={employeeNo}`
4. **查询事件**: `GET /ISAPI/AccessControl/AcsEvent?format=json&startTime={startTime}&endTime={endTime}`

### 认证方式

使用HTTP Digest认证，需要在门禁设备上配置用户名和密码。

## 注意事项

1. 确保门禁设备的IP地址正确且网络可达
2. 门禁设备的用户名和密码需要正确配置
3. **同步机制**: Python服务定期轮询后端（默认30秒），避免门禁查询慢导致后端阻塞
4. 事件收集服务会定期从门禁设备拉取事件，默认间隔60秒
5. 如果门禁设备支持事件推送，可以通过 `/events/report` 接口接收事件
6. 同步操作在后台线程中执行，即使门禁设备响应慢也不会影响系统性能

## 调试和测试

### 使用调试脚本

提供了独立的调试脚本用于测试各项功能：

```bash
# Windows
test_door_service.bat [IP地址]

# Linux/Mac
./test_door_service.sh [IP地址]

# 直接使用Python
python test_door_service.py [IP地址] [选项]
```

**测试选项**:
- `--test backend`: 只测试后端连接
- `--test pending`: 只测试获取待同步任务
- `--test isapi`: 只测试ISAPI连接
- `--test sync`: 只测试用户同步
- `--test events`: 只测试事件获取
- `--test report`: 只测试事件上报
- `--test all`: 运行所有测试（默认）

**示例**:
```bash
# 测试所有功能（需要IP地址）
python test_door_service.py 192.168.1.100

# 只测试后端连接（不需要IP地址）
python test_door_service.py --test backend

# 只测试ISAPI连接
python test_door_service.py 192.168.1.100 --test isapi

# 指定用户名和密码
python test_door_service.py 192.168.1.100 --username admin --password your_password
```

## 故障排查

1. **用户同步失败**: 检查门禁设备IP地址、用户名密码是否正确
2. **事件收集失败**: 检查网络连接和ISAPI接口是否可用
3. **后端连接失败**: 检查门禁服务是否启动，端口是否正确
4. **401认证错误**: 检查后端和Python服务的API Key是否一致
5. **使用调试脚本**: 运行 `test_door_service.py` 进行逐步测试

