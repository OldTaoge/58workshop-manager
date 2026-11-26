# 门禁系统集成总结

## 已完成的工作

### 1. Python门禁服务 (`middleware/door_service.py`)

实现了完整的ISAPI协议客户端和服务：

- **ISAPIClient**: ISAPI协议客户端，支持：
  - 添加用户到门禁设备
  - 更新门禁设备中的用户信息
  - 从门禁设备删除用户
  - 查询门禁事件

- **DoorSyncService**: 门禁同步服务，负责：
  - 从后端API获取门禁设备列表
  - 获取门禁允许的用户列表
  - 同步用户到门禁设备
  - 从门禁设备移除用户
  - 上报门禁事件到后端

- **EventCollector**: 事件收集器，定期从门禁设备拉取事件

- **Flask API**: 提供REST接口：
  - `POST /sync/user`: 同步单个用户
  - `POST /sync/users`: 批量同步用户
  - `POST /remove/user`: 移除用户
  - `POST /events/report`: 接收门禁事件

### 2. 后端实体和服务

#### 实体类
- **AccessEvent**: 门禁事件实体，包含：
  - 门禁设备关联
  - 员工编号、姓名
  - 事件时间、类型、结果
  - 门号、备注等

#### 仓库层
- **AccessEventRepository**: 提供多种查询方法：
  - 根据门禁ID查询
  - 根据员工编号查询
  - 根据时间范围查询
  - 根据事件类型查询
  - 统计功能

#### 服务层
- **AccessEventService**: 门禁事件服务
  - 创建和保存事件
  - 多种查询方法
  - 统计功能

- **DoorSyncService**: 门禁同步服务
  - 同步用户到门禁设备
  - 批量同步
  - 移除用户
  - 自动同步功能

#### 控制器
- **AccessEventController**: 门禁事件API
  - 接收事件
  - 查询事件（多种条件）
  - 统计信息

- **DoorSyncController**: 门禁同步API
  - 同步用户
  - 批量同步
  - 移除用户

### 3. 自动同步机制

在 `AccessControlService` 中集成了自动同步功能：
- 当添加用户到门禁时，自动触发同步
- 当从门禁移除用户时，自动触发同步

### 4. 配置文件

- 更新了 `application.yml`，添加门禁服务配置
- 创建了启动脚本 `start-door-service.bat`

## 使用流程

### 1. 配置门禁设备

在管理系统中添加门禁设备，填写：
- 门禁编号
- 门禁名称
- **IP地址**（必需）
- 位置描述

### 2. 配置用户权限

为门禁设备配置允许访问的用户：
- 通过部门关联（自动包含部门下所有用户）
- 通过直接添加用户（临时权限）

### 3. 启动服务

1. 启动后端服务
2. 启动门禁服务：`start-door-service.bat`

### 4. 同步用户

- **自动同步**: 当修改门禁用户权限时自动触发
- **手动同步**: 通过API手动触发同步

### 5. 查看事件

通过API查询门禁事件，支持多种查询条件。

## API接口列表

### 门禁同步接口

- `POST /api/door-sync/user?accessControlId={id}&userId={id}` - 同步单个用户
- `POST /api/door-sync/users?accessControlId={id}` - 批量同步用户
- `POST /api/door-sync/all-users/{accessControlId}` - 同步所有允许用户
- `DELETE /api/door-sync/user?accessControlId={id}&username={username}` - 移除用户

### 门禁事件接口

- `POST /api/access-events` - 接收事件（由Python服务调用）
- `GET /api/access-events` - 查询所有事件
- `GET /api/access-events/{id}` - 查询单个事件
- `GET /api/access-events/access-control/{id}` - 根据门禁查询
- `GET /api/access-events/employee/{employeeNo}` - 根据员工查询
- `GET /api/access-events/time-range` - 根据时间范围查询
- `GET /api/access-events/statistics` - 获取统计信息

## 技术栈

- **Python**: Flask, requests
- **Java**: Spring Boot, JPA
- **协议**: ISAPI (HTTP Digest认证)

## 注意事项

1. 确保门禁设备IP地址正确配置
2. 门禁设备需要支持ISAPI协议
3. 需要配置正确的用户名和密码
4. 事件收集默认间隔60秒，可在环境变量中配置

## 后续优化建议

1. 添加重试机制
2. 添加事件过滤和去重
3. 支持更多门禁设备类型
4. 添加监控和告警
5. 优化批量同步性能

