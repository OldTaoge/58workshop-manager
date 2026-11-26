# 资源预约管理系统

一个基于 Spring Boot + Vue3 的前后端分离资源预约管理系统，支持房间预约管理、设备管理和设备使用记录管理。

按账号角色查看用户手册：

- [普通用户手册](docs/用户手册-普通用户.md)：预约房间、使用设备和耗材、查看个人记录。
- [预约管理员手册](docs/用户手册-预约管理员.md)：审核预约、维护负责范围内的房间和设备、发布公告。
- [用户手册入口](docs/系统说明.md)：三种角色、统一认证和刷脸通行简介。

## 项目结构

```
manager/
├── backend/                    # 后端项目 (Spring Boot)
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/club/itstudio/manager/
│   │   │   │   ├── entity/            # 实体类
│   │   │   │   │   ├── Room.java
│   │   │   │   │   ├── RoomReservation.java
│   │   │   │   │   ├── Equipment.java
│   │   │   │   │   └── EquipmentUsageRecord.java
│   │   │   │   ├── repository/        # 数据访问层
│   │   │   │   ├── service/           # 业务逻辑层
│   │   │   │   ├── controller/        # 控制器层
│   │   │   │   ├── config/            # 配置类
│   │   │   │   └── dto/               # 数据传输对象
│   │   │   └── resources/
│   │   │       └── application.yml    # 应用配置
│   │   └── pom.xml                    # Maven 配置
│   └── ResourceManagerApplication.java # 启动类
│
└── frontend/                   # 前端项目 (Vue3)
    ├── src/
    │   ├── api/               # API 接口
    │   ├── components/        # 组件
    │   ├── router/            # 路由配置
    │   ├── views/             # 页面视图
    │   │   ├── Home.vue               # 首页
    │   │   ├── RoomReservation.vue    # 房间预约管理
    │   │   ├── Equipment.vue          # 设备管理
    │   │   └── UsageRecords.vue       # 使用记录管理
    │   ├── App.vue            # 根组件
    │   └── main.js            # 入口文件
    ├── index.html
    ├── package.json
    └── vite.config.js

```

## 功能特性

### 1. 房间预约管理
- 房间信息管理（新增、编辑、删除）
- 房间预约时间片管理
- 预约冲突检测
- 预约状态管理（待确认、已确认、已取消、已完成）

### 2. 设备管理
- 设备信息管理（新增、编辑、删除、查询）
- 设备状态管理（可用、使用中、维护中、损坏、已报废）
- 设备详细信息查看
- 设备搜索功能

### 3. 设备使用记录管理
- 创建设备使用记录
- 使用记录完成功能
- 异常情况记录
- 自动更新设备状态

## 技术栈

### 后端
- Spring Boot 3.2.0
- Spring Data JPA
- MySQL / H2 Database
- Lombok
- Maven

### 前端
- Vue 3
- Element Plus (UI 组件库)
- Vue Router (路由管理)
- Axios (HTTP 客户端)
- Vite (构建工具)

## 快速开始

### 环境要求

- JDK 17+
- Node.js 16+
- Maven 3.6+
- MySQL 8.0+ (可选，默认使用 H2 内存数据库)

### 后端启动

1. 进入后端目录
```bash
cd backend
```

2. (可选) 配置数据库
编辑 `src/main/resources/application.yml`，如果需要使用 MySQL：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/resource_manager?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    driver-class-name: com.mysql.cj.jdbc.Driver
    username: root
    password: your_password
  jpa:
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQL8Dialect
```

3. 运行项目
```bash
# 使用 Maven
mvn spring-boot:run

# 或者先编译再运行
mvn clean package
java -jar target/resource-manager-1.0.0.jar
```

后端服务将在 `http://localhost:8080/api` 启动

### 前端启动

1. 进入前端目录
```bash
cd frontend
```

2. 安装依赖
```bash
npm install
```

3. 启动开发服务器
```bash
npm run dev
```

前端应用将在 `http://localhost:5173` 启动

4. 构建生产版本
```bash
npm run build
```

## API 接口文档

### 房间管理

- `GET /api/rooms` - 获取所有房间
- `GET /api/rooms/{id}` - 获取指定房间
- `POST /api/rooms` - 创建房间
- `PUT /api/rooms/{id}` - 更新房间
- `DELETE /api/rooms/{id}` - 删除房间
- `GET /api/rooms/search?keyword={keyword}` - 搜索房间

### 房间预约管理

- `GET /api/reservations` - 获取所有预约
- `GET /api/reservations/{id}` - 获取指定预约
- `GET /api/reservations/room/{roomId}` - 获取指定房间的预约
- `POST /api/reservations` - 创建预约
- `PUT /api/reservations/{id}` - 更新预约
- `DELETE /api/reservations/{id}` - 删除预约
- `PUT /api/reservations/{id}/confirm` - 确认预约
- `PUT /api/reservations/{id}/cancel` - 取消预约

### 设备管理

- `GET /api/equipment` - 获取所有设备
- `GET /api/equipment/{id}` - 获取指定设备
- `POST /api/equipment` - 创建设备
- `PUT /api/equipment/{id}` - 更新设备
- `DELETE /api/equipment/{id}` - 删除设备
- `PUT /api/equipment/{id}/status?status={status}` - 更新设备状态
- `GET /api/equipment/search?keyword={keyword}` - 搜索设备

### 设备使用记录管理

- `GET /api/usage-records` - 获取所有使用记录
- `GET /api/usage-records/{id}` - 获取指定使用记录
- `GET /api/usage-records/equipment/{equipmentId}` - 获取指定设备的使用记录
- `POST /api/usage-records` - 创建使用记录
- `PUT /api/usage-records/{id}` - 更新使用记录
- `DELETE /api/usage-records/{id}` - 删除使用记录
- `PUT /api/usage-records/{id}/complete?usageNotes={notes}&issues={issues}` - 完成使用记录

## 数据库表结构

### rooms (房间表)
- id: 主键
- room_number: 房间编号（唯一）
- room_name: 房间名称
- description: 描述
- capacity: 容纳人数
- location: 位置
- status: 状态

### room_reservations (房间预约表)
- id: 主键
- room_id: 房间ID（外键）
- reserved_by: 预约人
- contact_info: 联系方式
- start_time: 开始时间
- end_time: 结束时间
- purpose: 用途
- status: 状态
- remarks: 备注

### equipment (设备表)
- id: 主键
- equipment_code: 设备编号（唯一）
- equipment_name: 设备名称
- category: 类别
- model: 型号
- specifications: 规格参数
- manufacturer: 厂商
- purchase_date: 购买日期
- location: 位置
- status: 状态
- description: 描述

### equipment_usage_records (设备使用记录表)
- id: 主键
- equipment_id: 设备ID（外键）
- used_by: 使用人
- department: 部门
- start_time: 开始时间
- end_time: 结束时间
- usage_purpose: 使用目的
- status: 状态
- usage_notes: 使用说明
- issues: 异常情况

## 开发说明

### 后端开发

- 使用 JPA 进行数据库操作
- 使用 Lombok 简化实体类代码
- 统一的 API 响应格式 (ApiResponse)
- 完善的异常处理机制
- 跨域配置已启用

### 前端开发

- 使用 Vue 3 Composition API
- Element Plus 组件库提供 UI 支持
- Axios 统一请求拦截处理
- 响应式布局设计
- 模块化代码组织

## H2 数据库控制台

开发环境默认使用 H2 内存数据库，可通过以下方式访问数据库控制台：

访问: `http://localhost:8080/api/h2-console`

连接信息:
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (留空)

## 许可证

MIT License
