# 192.168.3.8 门禁系统 API 文档

> 设备类型：Hikvision DS-K1T342M  
> 固件版本：V5.1.23_R0401 build 230427  
> 访问入口：`https://192.168.3.8`

---

## 1. 基本说明
- 所有接口均为 HTTPS，默认使用自签名证书，可在开发阶段设置 `verify=False`。
- 认证方式：会话登录（推荐）或 HTTP Digest（兼容）。
- 成功登录后需要：
  - 保存 `Set-Cookie: webSession=<id>`。
  - 每 30 秒 `PUT /ISAPI/Security/sessionHeartbeat`。
  - 退出时调用 `DELETE /ISAPI/Security/sessionLogout`（可选）。

### 1.1 会话登录流程
1. `GET /ISAPI/Security/sessionLogin/capabilities?username=admin&random=<uuid>`  
   了解是否启用加密、salt 等。
2. `POST /ISAPI/Security/sessionLogin?timeStamp=<unix>`  
   ```json
   {
     "session": {
       "userName": "admin",
       "password": "base64(admin_password)",
       "sessionID": ""
     }
   }
   ```
3. 记录 `webSession` Cookie；之后所有请求携带该 Cookie。若采用 Digest，可跳过上述步骤。

---

## 2. 通用系统接口

| 方法 | URL | 描述 | 备注 |
| --- | --- | --- | --- |
| GET | `/ISAPI/System/deviceInfo` | 设备型号、序列号、版本 | 用于资产盘点 |
| GET | `/ISAPI/System/time` | 系统时钟 | 用于对齐事件时间 |
| GET | `/ISAPI/System/capabilities` | 系统能力集 | 判断功能可用性 |
| GET | `/ISAPI/Streaming/channels` | 码流通道 | 视频预览 / 快照 |
| GET | `/ISAPI/Streaming/channels/{id}/picture?token=...` | 通道抓图 | 需要 token |
| GET | `/ISAPI/System/IO/inputs` | 开关量输入状态 | 门磁检测 |
| GET | `/ISAPI/System/IO/outputs` | 开关量输出状态 | |

---

## 3. 门禁核心接口

### 3.1 能力查询
| URL | 描述 |
| --- | --- |
| `/ISAPI/AccessControl/capabilities` | 门禁功能总览 |
| `/ISAPI/AccessControl/AcsWorkStatus?format=json` | 门状态、锁状态、读卡器状态 |
| `/ISAPI/AccessControl/UserInfo/capabilities?format=json` | 用户信息字段限制 |
| `/ISAPI/AccessControl/CardInfo/capabilities?format=json` | 卡片参数 |
| `/ISAPI/AccessControl/FingerPrintCfg/capabilities?format=json` | 指纹能力 |
| `/ISAPI/AccessControl/RemoteControl/door/capabilities` | 远程开门支持情况 |

### 3.2 统计接口
| 方法 | URL | 描述 |
| --- | --- | --- |
| GET | `/ISAPI/AccessControl/UserInfo/Count?format=json` | 用户数量 |
| GET | `/ISAPI/AccessControl/CardInfo/Count?format=json` | 卡片数量 |
| GET | `/ISAPI/Intelligent/FDLib/Count?format=json` | 人脸库数量 |
| POST | `/ISAPI/AccessControl/AcsEventTotalNum?format=json` | 事件数量统计 |

### 3.3 用户管理

#### 请求体（JSON）
```json
{
  "UserInfo": {
    "employeeNo": "10001",
    "name": "张三",
    "userType": "normal",
    "doorRight": "1",
    "Valid": true
  }
}
```
其他可选格式：
1. `{"User": {...}}`
2. 扁平结构 `{"employeeNo": "...", "name": "...", ...}`
3. `Valid` 字段可用 `true` / `"true"` / `1`

#### 备用 XML
```xml
<?xml version="1.0" encoding="UTF-8"?>
<User>
  <employeeNo>10001</employeeNo>
  <name>张三</name>
  <userType>normal</userType>
  <doorRight>1</doorRight>
  <Valid>true</Valid>
</User>
```

| 操作 | 方法 + URL | 说明 |
| --- | --- | --- |
| 添加 | `POST /ISAPI/AccessControl/UserInfo/Record?format=json` | 若返回 `badJsonFormat`，切换 JSON 结构或 XML |
| 更新 | **先删除再添加**（设备 PUT 返回 `methodNotAllowed`） | |
| 删除 | `DELETE /ISAPI/AccessControl/UserInfo/Delete?format=json&employeeNo=10001` | 若失败使用 `POST`，体为 `{"UserInfoDelCond":{"EmployeeNoList":[{"employeeNo":"10001"}]}}` |

### 3.4 卡/指纹/人脸
- 卡片：`/ISAPI/AccessControl/CardInfo/Record`
- 指纹：`/ISAPI/AccessControl/FingerPrintCfg/Record`
- 人脸：`/ISAPI/Intelligent/FDLib/FDRecord`
> 结构与用户类似，务必先读取 `capabilities`。

### 3.5 事件查询
`POST /ISAPI/AccessControl/AcsEvent?format=json`
```json
{
  "AcsEventSearchDescription": {
    "searchID": "DoorSync-20231124",
    "timeSpanList": [{
      "timeSpan": {
        "startTime": "2025-11-24T12:00:00+08:00",
        "endTime": "2025-11-24T13:00:00+08:00"
      }
    }],
    "maxResults": 200,
    "searchResultPosition": 0
  }
}
```
响应字段：
- `AcsEvent`：事件数组
- `employeeNo`、`name`、`doorNo`、`eventType`、`time` 等可直接同步到管理系统。

---

## 4. 错误码与排查

| 状态 | 典型返回 | 说明 | 处理方案 |
| --- | --- | --- | --- |
| `badJsonFormat` | `statusCode=5` | JSON 根节点不符合要求 | 切换到 `UserInfo` 格式或 XML |
| `MessageParametersLack` | `statusCode=6` | 缺少 `UserInfo` 或 `employeeNo` | 补全字段 |
| `methodNotAllowed` | `statusCode=4` | HTTP 方法不支持（PUT/DELETE） | 改用 POST 或“先删再加” |
| `notSupport` | `statusCode=4` | 设备无该功能 | 调用 `/capabilities` 确认功能是否开放 |
| 404 | `statusCode=4` | URL 不存在或路径错误 | 使用 `/ISAPI/...` 完整路径 |
| `RemoteDisconnected` | - | SSL/TCP 断开 | 关闭证书校验、增加超时 |
| 401 | - | 认证失败 | 检查用户名/密码/会话是否过期 |

---

## 5. 调试脚本
| 脚本 | 说明 |
| --- | --- |
| `python test_door_service.py 192.168.3.8 --test sync` | 一键测试后端、任务、ISAPI |
| `python test_isapi_format.py 192.168.3.8 admin a1234567` | 穷举 JSON 格式，找到设备真正接受的 payload |

---

## 6. 实施建议
1. **始终调用 `/capabilities`** 获取字段长度与开关。
2. **会话模式优先**，Digest 作为兼容方案。
3. **批量同步** 建议走中台 `DoorSyncService`，后端会记录每个 `syncRecordId` 的状态。
4. **事件采集** 需按时间窗口调用 `POST /AcsEvent`。
5. **HTTPS** 建议 `verify=False` 并禁用 `InsecureRequestWarning`，否则自签名证书会导致错误。

该文档基于真实 Web 调用抓包整理，可直接指导 Python 中间件或第三方系统接入上述设备。


