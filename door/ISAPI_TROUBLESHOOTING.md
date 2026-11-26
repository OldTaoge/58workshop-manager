# 192.168.3.8 海康威视 ISAPI 接口指南

> 设备入口：`https://192.168.3.8`  
> 固件：`V5.1.23_R0401 build 230427`

---

## 1. 认证流程

### 1.1 会话方式（推荐）
1. `GET /ISAPI/Security/sessionLogin/capabilities?username=admin&random=<uuid>`
2. `POST /ISAPI/Security/sessionLogin?timeStamp=<unix>`  
   ```json
   {
     "session": {
       "userName": "admin",
       "password": "base64(password)",
       "sessionID": ""
     }
   }
   ```
3. 保存响应头 `Set-Cookie: webSession=<id>`，后续请求携带 `Cookie` 并定时 `PUT /ISAPI/Security/sessionHeartbeat`。

### 1.2 HTTP Digest（兼容）
若无法使用会话方式，可使用 HTTP Digest（`requests.auth.HTTPDigestAuth`）。目前系统默认使用该方式。

### 1.3 Token
`GET /ISAPI/Security/token?format=json` → 返回 `token`，部分需要表单提交接口需要。

---

## 2. 通用系统接口

| 方法 | URL | 描述 |
| --- | --- | --- |
| GET | `/ISAPI/System/deviceInfo` | 型号、序列号、版本 |
| GET | `/ISAPI/System/time` | 系统时间 |
| GET | `/ISAPI/System/capabilities` | 系统能力集 |
| GET | `/ISAPI/Streaming/channels` | 视频通道 |
| GET | `/ISAPI/Image/channels` | 图像配置能力 |
| GET | `/ISAPI/System/IO/inputs` / `/outputs` | 开关量输入/输出 |

---

## 3. 门禁/考勤核心接口

### 3.1 能力查询
| URL | 描述 |
| --- | --- |
| `/ISAPI/AccessControl/capabilities` | 门禁功能集 |
| `/ISAPI/AccessControl/AcsWorkStatus?format=json` | 门状态、设备工作状态 |
| `/ISAPI/AccessControl/UserInfo/capabilities?format=json` | 用户字段限制 |
| `/ISAPI/AccessControl/CardInfo/capabilities?format=json` | 卡片字段限制 |
| `/ISAPI/AccessControl/RemoteControl/door/capabilities` | 远程开门能力 |

### 3.2 统计接口
| URL | 描述 |
| --- | --- |
| `/ISAPI/AccessControl/UserInfo/Count?format=json` | 用户数 |
| `/ISAPI/AccessControl/CardInfo/Count?format=json` | 卡片数 |
| `/ISAPI/Intelligent/FDLib/Count?format=json` | 人脸库数 |
| `/ISAPI/AccessControl/AcsEventTotalNum?format=json` (POST) | 事件数量 |

### 3.3 用户管理

#### JSON 推荐格式
```json
{
  "UserInfo": {
    "employeeNo": "10001",
    "name": "测试用户",
    "userType": "normal",
    "doorRight": "1",
    "Valid": true
  }
}
```

#### 备用格式
- `{"User": {...}}`
- 扁平结构 `{"employeeNo": "...", ...}`
- 字段 `Valid` 可用 `true`/`"true"`/`1`

#### XML 备用
```xml
<?xml version="1.0" encoding="UTF-8"?>
<User>
  <employeeNo>10001</employeeNo>
  <name>测试用户</name>
  <userType>normal</userType>
  <doorRight>1</doorRight>
  <Valid>true</Valid>
</User>
```

#### 常用接口
| 操作 | 方法 + URL | 说明 |
| --- | --- | --- |
| 添加 | `POST /ISAPI/AccessControl/UserInfo/Record?format=json` | 逐一尝试 JSON → XML |
| 更新 | 设备不支持 PUT，使用 “删除 + 添加” |
| 删除 | `DELETE /ISAPI/AccessControl/UserInfo/Delete?format=json&employeeNo=10001` <br>若失败：`POST` 请求体 `{"UserInfoDelCond":{"EmployeeNoList":[{"employeeNo":"10001"}]}}` |

### 3.4 事件查询
`POST /ISAPI/AccessControl/AcsEvent?format=json`
```json
{
  "AcsEventSearchDescription": {
    "searchID": "DoorSync-001",
    "maxResults": 100,
    "searchResultPosition": 0,
    "timeSpanList": [{
      "timeSpan": {
        "startTime": "2025-11-24T12:00:00+08:00",
        "endTime": "2025-11-24T13:00:00+08:00"
      }
    }]
  }
}
```

---

## 4. 常见错误与解决

| 描述 | 典型信息 | 处理方式 |
| --- | --- | --- |
| **badJsonFormat** | `statusCode=5 subStatusCode=badJsonFormat` | 使用 `UserInfo` 包裹的 JSON，或切换 XML |
| **MessageParametersLack(UserInfo)** | `statusCode=6` | JSON 顶层必须包含 `UserInfo` 或 `User`，字段不可缺失 |
| **methodNotAllowed** | `statusCode=4` | 换用 POST/DELETE/先删再加；部分固件仅支持 POST |
| **notSupport** | `statusCode=4 subStatusCode=notSupport` | 设备没有该功能，调用 `/capabilities` 确认 |
| **RemoteDisconnected** | 请求被中断 | 检查网络、禁用证书校验、延长超时 |
| **401 Unauthorized** | 认证失败 | 用户名/密码/认证方式不正确，确认会话 Cookie 或 Digest |

---

## 5. 调试脚本

| 脚本 | 作用 |
| --- | --- |
| `python test_door_service.py <ip> --test all` | 一键测试登录、任务、事件等 |
| `python test_isapi_format.py <ip> admin a1234567` | 穷举 JSON 格式，找到设备接受的结构 |

---

## 6. 使用建议
1. **调用前先获取 `/capabilities`**，动态判断字段长度、可选能力。
2. **统一“先删再加”策略**解决 PUT 不支持问题。
3. **事件拉取使用 POST `/AcsEvent`**，避免 GET 404。
4. **HTTPS 建议 `verify=False`**（默认设备为自签名证书）。
5. **保活**：如果走 sessionLogin，务必定期 `sessionHeartbeat`；否则会返回 401。
6. **日志排查**：所有错误会在设备 Web 界面“维护/日志”中记录，可辅助定位。

---

此文档基于对 192.168.3.8 设备实测的 Web 调用整理，可直接作为 Python 中间件或其他客户端的接口参考。*** End Patch

