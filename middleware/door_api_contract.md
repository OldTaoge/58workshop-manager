# 门禁控制器 API 采集文档

- 生成时间：2026-07-20T14:28:34.998860+00:00
- 已采集调用数：21900
- 接口数量：113
- 认证：登录后请求携带 `SessionTag` 请求头和会话 Cookie；两者的实际值不会记录。
- 脱敏：密码、令牌、会话 ID、challenge、salt、Cookie 和认证头均替换为 `[REDACTED]`。
- `{value}` 表示该查询参数存在，但其具体值会随请求变化。

## 接口目录

- `DELETE /ISAPI/AccessControl/LocalAttendance/group/8?format={value}`
- `GET /ISAPI/AccessControl/AcsCfg/capabilities?format={value}`
- `GET /ISAPI/AccessControl/AcsEvent/capabilities?format={value}`
- `GET /ISAPI/AccessControl/AcsEventTotalNum/capabilities?format={value}`
- `GET /ISAPI/AccessControl/AcsWorkStatus?format={value}`
- `GET /ISAPI/AccessControl/CaptureFaceData/capabilities`
- `GET /ISAPI/AccessControl/CaptureFingerPrint/capabilities`
- `GET /ISAPI/AccessControl/CardInfo/Count?format={value}`
- `GET /ISAPI/AccessControl/CardInfo/capabilities?format={value}`
- `GET /ISAPI/AccessControl/CardReaderCfg/1?format={value}`
- `GET /ISAPI/AccessControl/CardReaderCfg/capabilities?format={value}`
- `GET /ISAPI/AccessControl/Door/param/1/capabilities`
- `GET /ISAPI/AccessControl/Door/param/1?security={value}&iv=[REDACTED]`
- `GET /ISAPI/AccessControl/EventCardLinkageCfg/capabilities?format={value}`
- `GET /ISAPI/AccessControl/EventCardNoList?format={value}`
- `GET /ISAPI/AccessControl/FaceCompareCond/capabilities`
- `GET /ISAPI/AccessControl/FaceRecognizeMode?format={value}`
- `GET /ISAPI/AccessControl/FingerPrintCfg/capabilities?format={value}`
- `GET /ISAPI/AccessControl/IDAllowList/Task/capabilities?format={value}`
- `GET /ISAPI/AccessControl/IDBlackListCfg/capabilities`
- `GET /ISAPI/AccessControl/IdentityTerminal`
- `GET /ISAPI/AccessControl/IdentityTerminal/capabilities`
- `GET /ISAPI/AccessControl/IrisInfo/capabilities?format={value}`
- `GET /ISAPI/AccessControl/IrisInfo/count?format={value}`
- `GET /ISAPI/AccessControl/LocalAttendance/group/capabilities?format={value}`
- `GET /ISAPI/AccessControl/LocalAttendance/groupSearch/capabilities?format={value}`
- `GET /ISAPI/AccessControl/PersonnelChannelDeviceInfo?format={value}`
- `GET /ISAPI/AccessControl/RemoteControl/door/capabilities`
- `GET /ISAPI/AccessControl/UserAndRight/GetUserAvailablePw?format={value}&security={value}&iv=[REDACTED]`
- `GET /ISAPI/AccessControl/UserAndRight/PwMgrParams?format={value}`
- `GET /ISAPI/AccessControl/UserAndRight/SearchVPCount?format={value}`
- `GET /ISAPI/AccessControl/UserInfo/Count?format={value}`
- `GET /ISAPI/AccessControl/UserInfo/capabilities?format={value}`
- `GET /ISAPI/AccessControl/capabilities`
- `GET /ISAPI/AccessControl/personnelChannelPicture/capabilities?format={value}`
- `GET /ISAPI/Consume/capabilities?format={value}`
- `GET /ISAPI/Consume/transactionRecordEvent/capabilities?format={value}`
- `GET /ISAPI/ContentMgmt/DeviceMgmt/addDevice/capabilities?format={value}`
- `GET /ISAPI/ContentMgmt/InputProxy/channels/status?security={value}&iv=[REDACTED]`
- `GET /ISAPI/ContentMgmt/ZeroVideo/channels`
- `GET /ISAPI/ContentMgmt/search/capabilities`
- `GET /ISAPI/Event/notification/httpHosts/capabilities`
- `GET /ISAPI/Image/channels`
- `GET /ISAPI/Image/channels/1/capabilities`
- `GET /ISAPI/Intelligent/FDLib/Count?format={value}`
- `GET /ISAPI/Intelligent/FDLib/capabilities?format={value}`
- `GET /ISAPI/InteractivePanel/Meeting/capabilities?format={value}`
- `GET /ISAPI/Publish/ProgramMgr/program/dynamicCap`
- `GET /ISAPI/Publish/ScheduleMgr/capabilities?format={value}`
- `GET /ISAPI/Publish/capabilities`
- `GET /ISAPI/Security/adminAccesses`
- `GET /ISAPI/Security/adminAccesses/capabilities`
- `GET /ISAPI/Security/capabilities?username=[REDACTED]`
- `GET /ISAPI/Security/extern/capabilities`
- `GET /ISAPI/Security/illegalLoginLock`
- `GET /ISAPI/Security/sessionLogin/capabilities?username=[REDACTED]&random=[REDACTED]`
- `GET /ISAPI/Security/token?format={value}`
- `GET /ISAPI/Security/users?security={value}&iv=[REDACTED]`
- `GET /ISAPI/SecurityCP/Configuration/capabilities?format={value}`
- `GET /ISAPI/SecurityCP/capabilities?format={value}`
- `GET /ISAPI/Streaming/channels`
- `GET /ISAPI/Streaming/channels/101/capabilities`
- `GET /ISAPI/Streaming/channels/101/picture/capabilities?format={value}`
- `GET /ISAPI/Streaming/channels/101/picture?token=[REDACTED]`
- `GET /ISAPI/Streaming/channels/101/regionClip/capabilities`
- `GET /ISAPI/System/Audio/capabilities`
- `GET /ISAPI/System/Bluetooth/deviceCfg?format={value}`
- `GET /ISAPI/System/DeviceLanguage`
- `GET /ISAPI/System/DeviceLanguage/capabilities`
- `GET /ISAPI/System/IO/inputs`
- `GET /ISAPI/System/IO/outputs`
- `GET /ISAPI/System/IndicatorLight/capabilities?format={value}`
- `GET /ISAPI/System/Network/Ehome?centerID={value}&security={value}&iv=[REDACTED]`
- `GET /ISAPI/System/Network/PPPoE/1/status`
- `GET /ISAPI/System/Network/UPnP/ports/status`
- `GET /ISAPI/System/Network/capabilities`
- `GET /ISAPI/System/Network/ssh`
- `GET /ISAPI/System/Network/telnetd`
- `GET /ISAPI/System/Video/inputs/channels`
- `GET /ISAPI/System/Video/inputs/channels/1/overlays/capabilities`
- `GET /ISAPI/System/capabilities`
- `GET /ISAPI/System/deviceInfo`
- `GET /ISAPI/System/deviceInfo/capabilities`
- `GET /ISAPI/System/onlineUpgrade/capabilities`
- `GET /ISAPI/System/onlineUpgrade/version?check={value}`
- `GET /ISAPI/System/time`
- `GET /ISAPI/System/time/capabilities`
- `GET /ISAPI/VideoIntercom/DeviceIdAnalysisRuleCfg/capabilities?format={value}`
- `GET /ISAPI/VideoIntercom/SystemSwitchCfg`
- `GET /ISAPI/VideoIntercom/SystemSwitchCfg/capabilities`
- `GET /ISAPI/VideoIntercom/capabilities`
- `GET /ISAPI/VideoIntercom/deviceCommunication/capabilities?format={value}`
- `GET /ISAPI/VideoIntercom/deviceCommunication?format={value}&security={value}&iv=[REDACTED]`
- `GET /ISAPI/VideoIntercom/deviceId/capabilities`
- `GET /ISAPI/VideoIntercom/ringTone/capabilities?format={value}`
- `GET /SDK/activateStatus`
- `GET /SDK/language`
- `POST /ISAPI/AccessControl/AcsEvent?format={value}&security={value}&iv=[REDACTED]`
- `POST /ISAPI/AccessControl/AcsEventTotalNum?format={value}`
- `POST /ISAPI/AccessControl/CardInfo/Search?format={value}&security={value}&iv=[REDACTED]`
- `POST /ISAPI/AccessControl/FingerPrintUpload?format={value}&security={value}&iv=[REDACTED]`
- `POST /ISAPI/AccessControl/LocalAttendance/group?format={value}`
- `POST /ISAPI/AccessControl/LocalAttendance/groupSearch?format={value}`
- `POST /ISAPI/AccessControl/UserInfo/Record?format={value}&security={value}&iv=[REDACTED]`
- `POST /ISAPI/AccessControl/UserInfo/Search?format={value}&security={value}&iv=[REDACTED]`
- `POST /ISAPI/Intelligent/FDLib/FDSearch?format={value}`
- `POST /ISAPI/Security/sessionLogin?timeStamp={value}`
- `PUT /ISAPI/AccessControl/LocalAttendance/group/8?format={value}`
- `PUT /ISAPI/AccessControl/RemoteControl/door/1`
- `PUT /ISAPI/AccessControl/UserInfo/Delete?format={value}&security={value}&iv=[REDACTED]`
- `PUT /ISAPI/AccessControl/UserInfo/Modify?format={value}&security={value}&iv=[REDACTED]`
- `PUT /ISAPI/Intelligent/FDLib/FDSetUp?format={value}&token=[REDACTED]`
- `PUT /ISAPI/Security/sessionHeartbeat`

## 1. `DELETE /ISAPI/AccessControl/LocalAttendance/group/8?format={value}`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	1,
	"statusString":	"OK",
	"subStatusCode":	"ok"
}
```

## 2. `GET /ISAPI/AccessControl/AcsCfg/capabilities?format={value}`

- 观测次数：2
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "AcsCfg": {
    "desensitiseEmployeeNo": {
      "@opt": [
        "bool"
      ]
    },
    "desensitiseName": {
      "@opt": [
        "bool"
      ]
    },
    "protocol": {
      "@opt": "str"
    },
    "saveCapPic": "str",
    "saveFacePic": "str",
    "saveVerificationPic": "str",
    "showEmployeeNo": "str",
    "showName": "str",
    "showPicture": "str",
    "uploadCapPic": "str",
    "uploadVerificationPic": "str",
    "voicePrompt": "str"
  }
}
```

### 响应样例（已脱敏）

```text
{
	"AcsCfg":	{
		"voicePrompt":	"true,false",
		"uploadCapPic":	"true,false",
		"saveCapPic":	"true,false",
		"protocol":	{
			"@opt":	"Private"
		},
		"showPicture":	"true,false",
		"showEmployeeNo":	"true,false",
		"showName":	"true,false",
		"desensitiseEmployeeNo":	{
			"@opt":	[true, false]
		},
		"desensitiseName":	{
			"@opt":	[true, false]
		},
		"saveFacePic":	"true,false",
		"uploadVerificationPic":	"true,false",
		"saveVerificationPic":	"true,false"
	}
}
```

```text
{
	"AcsCfg":	{
		"voicePrompt":	"true,false",
		"uploadCapPic":	"true,false",
		"saveCapPic":	"true,false",
		"protocol":	{
			"@opt":	"Private"
		},
		"showPicture":	"true,false",
		"showEmployeeNo":	"true,false",
		"showName":	"true,false",
		"desensitiseEmployeeNo":	{
			"@opt":	[true, false]
		},
		"desensitiseName":	{
			"@opt":	[true, false]
		},
		"saveFacePic":	"true,false",
		"uploadVerificationPic":	"true,false",
		"saveVerificationPic":	"true,false"
	}
}
```

## 3. `GET /ISAPI/AccessControl/AcsEvent/capabilities?format={value}`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "AcsEvent": {
    "AcsEventCond": {
      "beginSerialNo": {
        "@max": "int",
        "@min": "int"
      },
      "cardNo": {
        "@max": "int",
        "@min": "int"
      },
      "employeeNoString": {
        "@max": "int",
        "@min": "int"
      },
      "endSerialNo": {
        "@max": "int",
        "@min": "int"
      },
      "endTime": {
        "@max": "int",
        "@min": "int"
      },
      "major": {
        "@opt": "str"
      },
      "maxResults": {
        "@max": "int",
        "@min": "int"
      },
      "minorAlarm": {
        "@opt": "str"
      },
      "minorEvent": {
        "@opt": "str"
      },
      "minorException": {
        "@opt": "str"
      },
      "minorOperation": {
        "@opt": "str"
      },
      "name": {
        "@max": "int",
        "@min": "int"
      },
      "picEnable": "str",
      "searchID": {
        "@max": "int",
        "@min": "int"
      },
      "searchResultPosition": {
        "@max": "int",
        "@min": "int"
      },
      "startTime": {
        "@max": "int",
        "@min": "int"
      },
      "timeReverseOrder": "str"
    },
    "InfoList": {
      "FaceRect": {
        "height": {
          "@max": "int",
          "@min": "int"
        },
        "width": {
          "@max": "int",
          "@min": "int"
        },
        "x": {
          "@max": "int",
          "@min": "int"
        },
        "y": {
          "@max": "int",
          "@min": "int"
        }
      },
      "cardNo": {
        "@max": "int",
        "@min": "int"
      },
      "cardReaderNo": {
        "@max": "int",
        "@min": "int"
      },
      "cardType": {
        "@opt": "str"
      },
      "currentVerifyMode": {
        "@opt": "str"
      },
      "doorNo": {
        "@max": "int",
        "@min": "int"
      },
      "employeeNo": {
        "@max": "int",
        "@min": "int"
      },
      "mask": {
        "@opt": [
          "str"
        ]
      },
      "maxSize": "int",
      "netUser": {
        "@max": "int",
        "@min": "int"
      },
      "pictureURL": {
        "@max": "int",
        "@min": "int"
      },
      "remoteHostAddr": {
        "@max": "int",
        "@min": "int"
      },
      "serialNo": {
        "@max": "int",
        "@min": "int"
      },
      "time": {
        "@max": "int",
        "@min": "int"
      },
      "userType": {
        "@opt": "str"
      }
    }
  }
}
```

### 响应样例（已脱敏）

```text
{
	"AcsEvent":	{
		"AcsEventCond":	{
			"searchID":	{
				"@min":	1,
				"@max":	64
			},
			"searchResultPosition":	{
				"@min":	0,
				"@max":	150000
			},
			"maxResults":	{
				"@min":	1,
				"@max":	30
			},
			"major":	{
				"@opt":	"0,1,2,3,5"
			},
			"minorAlarm":	{
				"@opt":	"1028,1029,1034,1035,1036,1037,1038,1030,1031,1039,1040"
			},
			"minorException":	{
				"@opt":	"38,39,1024,1031,1032,1059,1060,1064,1065,1033,1034,1039,1040,1053,1054,1062,1063"
			},
			"minorOperation":	{
				"@opt":	"80,90,93,94,112,113,118,119,121,122,123,126,134,135,240,241,311,312,1024,1025,1026,1027,1028,1029,1030,1031,1034,1035,1036,1038,1049,1050,1057,1058,1071,1072,1073,1074,1075,9729,1055,1056"
			},
			"minorEvent":	{
				"@opt":	"1,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27,28,31,32,33,34,35,36,37,38,39,49,75,76,80,104,116,117,130,132,142,151,152,155,164,193,208,2,3,4,5,40,41,42,43,44,45,46,47,48,54,55,56,57,58,59,60,61,62,63,64,65,66,67,68,153,154,168,37,51,162,169,119,163,170,181"
			},
			"startTime":	{
				"@min":	1,
				"@max":	32
			},
			"endTime":	{
				"@min":	1,
				"@max":	32
			},
			"cardNo":	{
				"@min":	1,
				"@max":	20
			},
			"name":	{
				"@min":	1,
				"@max":	128
			},
			"picEnable":	"true,false",
			"beginSerialNo":	{
				"@min":	1,
				"@max":	3000000000
			},
			"endSerialNo":	{
				"@min":	1,
				"@max":	3000000000
			},
			"employeeNoString":	{
				"@min":	1,
				"@max":	32
			},
			"timeReverseOrder":	"true"
		},
		"InfoList":	{
			"maxSize":	30,
			"time":	{
				"@min":	1,
				"@max":	32
			},
			"netUser":	{
				"@min":	1,
				"@max":	16
			},
			"remoteHostAddr":	{
				"@min":	1,
				"@max":	15
			},
			"cardNo":	{
				"@min":	1,
				"@max":	20
			},
			"cardType":	{
				"@opt":	"1,4,5,6"
			},
			"cardReaderNo":	{
				"@min":	1,
				"@max":	2
			},
			"doorNo":	{
				"@min":	1,
				"@max":	1
			},
			"employeeNo":	{
				"@min":	1,
				"@max":	32
			},
			"serialNo":	{
				"@min":	1,
				"@max":	3000000000
			},
			"userType":	{
				"@opt":	"normal,visitor,blackList,administrators"
			},
			"currentVerifyMode":	{
				"@opt":	"cardAndPw,card,fp,fpOrCard,fpAndCard,faceAndPw,faceAndCard,face,cardOrfaceOrPw,cardOrFace,cardOrFpOrPw"
			},
			"mask":	{
				"@opt":	["unknown", "yes", "no"]
			},
			"pictureURL":	{
				"@min":	1,
				"@max":	256
			},
			"FaceRect":	{
				"height":	{
					"@min":	0,
					"@max":	1
				},
				"width":	{
					"@min":	0,
					"@max":	1
				},
				"x":	{
					"@min":	0,
					"@max":	1
				},
				"y":	{
					"@min":	0,
					"@max":	1
				}
			}
		}
	}
}
```

## 4. `GET /ISAPI/AccessControl/AcsEventTotalNum/capabilities?format={value}`

- 观测次数：8
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "AcsEvent": {
    "AcsEventTotalNumCond": {
      "beginSerialNo": {
        "@max": "int",
        "@min": "int"
      },
      "cardNo": {
        "@max": "int",
        "@min": "int"
      },
      "employeeNoString": {
        "@max": "int",
        "@min": "int"
      },
      "endSerialNo": {
        "@max": "int",
        "@min": "int"
      },
      "endTime": {
        "@max": "int",
        "@min": "int"
      },
      "major": {
        "@opt": "str"
      },
      "minorAlarm": {
        "@opt": "str"
      },
      "minorEvent": {
        "@opt": "str"
      },
      "minorException": {
        "@opt": "str"
      },
      "minorOperation": {
        "@opt": "str"
      },
      "name": {
        "@max": "int",
        "@min": "int"
      },
      "startTime": {
        "@max": "int",
        "@min": "int"
      }
    },
    "totalNum": {
      "@max": "int",
      "@min": "int"
    }
  }
}
```

### 响应样例（已脱敏）

```text
{
	"AcsEvent":	{
		"AcsEventTotalNumCond":	{
			"major":	{
				"@opt":	"0,1,2,3,5"
			},
			"minorAlarm":	{
				"@opt":	"1028,1029,1034,1035,1036,1037,1038,1030,1031,1039,1040"
			},
			"minorException":	{
				"@opt":	"38,39,1024,1031,1032,1059,1060,1064,1065,1033,1034,1039,1040,1053,1054,1062,1063"
			},
			"minorOperation":	{
				"@opt":	"80,90,93,94,112,113,118,119,121,122,123,126,134,135,240,241,311,312,1024,1025,1026,1027,1028,1029,1030,1031,1034,1035,1036,1038,1049,1050,1057,1058,1071,1072,1073,1074,1075,9729,1055,1056"
			},
			"minorEvent":	{
				"@opt":	"1,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27,28,31,32,33,34,35,36,37,38,39,49,75,76,80,104,116,117,130,132,142,151,152,155,164,193,208,2,3,4,5,40,41,42,43,44,45,46,47,48,54,55,56,57,58,59,60,61,62,63,64,65,66,67,68,153,154,168,37,51,162,169,119,163,170,181"
			},
			"startTime":	{
				"@min":	1,
				"@max":	32
			},
			"endTime":	{
				"@min":	1,
				"@max":	32
			},
			"cardNo":	{
				"@min":	1,
				"@max":	20
			},
			"name":	{
				"@min":	0,
				"@max":	128
			},
			"beginSerialNo":	{
				"@min":	1,
				"@max":	3000000000
			},
			"endSerialNo":	{
				"@min":	1,
				"@max":	3000000000
			},
			"employeeNoString":	{
				"@min":	1,
				"@max":	32
			}
		},
		"totalNum":	{
			"@min":	0,
			"@max":	150000
		}
	}
}
```

```text
{
	"AcsEvent":	{
		"AcsEventTotalNumCond":	{
			"major":	{
				"@opt":	"0,1,2,3,5"
			},
			"minorAlarm":	{
				"@opt":	"1028,1029,1034,1035,1036,1037,1038,1030,1031,1039,1040"
			},
			"minorException":	{
				"@opt":	"38,39,1024,1031,1032,1059,1060,1064,1065,1033,1034,1039,1040,1053,1054,1062,1063"
			},
			"minorOperation":	{
				"@opt":	"80,90,93,94,112,113,118,119,121,122,123,126,134,135,240,241,311,312,1024,1025,1026,1027,1028,1029,1030,1031,1034,1035,1036,1038,1049,1050,1057,1058,1071,1072,1073,1074,1075,9729,1055,1056"
			},
			"minorEvent":	{
				"@opt":	"1,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27,28,31,32,33,34,35,36,37,38,39,49,75,76,80,104,116,117,130,132,142,151,152,155,164,193,208,2,3,4,5,40,41,42,43,44,45,46,47,48,54,55,56,57,58,59,60,61,62,63,64,65,66,67,68,153,154,168,37,51,162,169,119,163,170,181"
			},
			"startTime":	{
				"@min":	1,
				"@max":	32
			},
			"endTime":	{
				"@min":	1,
				"@max":	32
			},
			"cardNo":	{
				"@min":	1,
				"@max":	20
			},
			"name":	{
				"@min":	0,
				"@max":	128
			},
			"beginSerialNo":	{
				"@min":	1,
				"@max":	3000000000
			},
			"endSerialNo":	{
				"@min":	1,
				"@max":	3000000000
			},
			"employeeNoString":	{
				"@min":	1,
				"@max":	32
			}
		},
		"totalNum":	{
			"@min":	0,
			"@max":	150000
		}
	}
}
```

```text
{
	"AcsEvent":	{
		"AcsEventTotalNumCond":	{
			"major":	{
				"@opt":	"0,1,2,3,5"
			},
			"minorAlarm":	{
				"@opt":	"1028,1029,1034,1035,1036,1037,1038,1030,1031,1039,1040"
			},
			"minorException":	{
				"@opt":	"38,39,1024,1031,1032,1059,1060,1064,1065,1033,1034,1039,1040,1053,1054,1062,1063"
			},
			"minorOperation":	{
				"@opt":	"80,90,93,94,112,113,118,119,121,122,123,126,134,135,240,241,311,312,1024,1025,1026,1027,1028,1029,1030,1031,1034,1035,1036,1038,1049,1050,1057,1058,1071,1072,1073,1074,1075,9729,1055,1056"
			},
			"minorEvent":	{
				"@opt":	"1,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27,28,31,32,33,34,35,36,37,38,39,49,75,76,80,104,116,117,130,132,142,151,152,155,164,193,208,2,3,4,5,40,41,42,43,44,45,46,47,48,54,55,56,57,58,59,60,61,62,63,64,65,66,67,68,153,154,168,37,51,162,169,119,163,170,181"
			},
			"startTime":	{
				"@min":	1,
				"@max":	32
			},
			"endTime":	{
				"@min":	1,
				"@max":	32
			},
			"cardNo":	{
				"@min":	1,
				"@max":	20
			},
			"name":	{
				"@min":	0,
				"@max":	128
			},
			"beginSerialNo":	{
				"@min":	1,
				"@max":	3000000000
			},
			"endSerialNo":	{
				"@min":	1,
				"@max":	3000000000
			},
			"employeeNoString":	{
				"@min":	1,
				"@max":	32
			}
		},
		"totalNum":	{
			"@min":	0,
			"@max":	150000
		}
	}
}
```

```text
{
	"AcsEvent":	{
		"AcsEventTotalNumCond":	{
			"major":	{
				"@opt":	"0,1,2,3,5"
			},
			"minorAlarm":	{
				"@opt":	"1028,1029,1034,1035,1036,1037,1038,1030,1031,1039,1040"
			},
			"minorException":	{
				"@opt":	"38,39,1024,1031,1032,1059,1060,1064,1065,1033,1034,1039,1040,1053,1054,1062,1063"
			},
			"minorOperation":	{
				"@opt":	"80,90,93,94,112,113,118,119,121,122,123,126,134,135,240,241,311,312,1024,1025,1026,1027,1028,1029,1030,1031,1034,1035,1036,1038,1049,1050,1057,1058,1071,1072,1073,1074,1075,9729,1055,1056"
			},
			"minorEvent":	{
				"@opt":	"1,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27,28,31,32,33,34,35,36,37,38,39,49,75,76,80,104,116,117,130,132,142,151,152,155,164,193,208,2,3,4,5,40,41,42,43,44,45,46,47,48,54,55,56,57,58,59,60,61,62,63,64,65,66,67,68,153,154,168,37,51,162,169,119,163,170,181"
			},
			"startTime":	{
				"@min":	1,
				"@max":	32
			},
			"endTime":	{
				"@min":	1,
				"@max":	32
			},
			"cardNo":	{
				"@min":	1,
				"@max":	20
			},
			"name":	{
				"@min":	0,
				"@max":	128
			},
			"beginSerialNo":	{
				"@min":	1,
				"@max":	3000000000
			},
			"endSerialNo":	{
				"@min":	1,
				"@max":	3000000000
			},
			"employeeNoString":	{
				"@min":	1,
				"@max":	32
			}
		},
		"totalNum":	{
			"@min":	0,
			"@max":	150000
		}
	}
}
```

## 5. `GET /ISAPI/AccessControl/AcsWorkStatus?format={value}`

- 观测次数：18
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "AcsWorkStatus": {
    "antiSneakStatus": "str",
    "cardNum": "int",
    "cardReaderOnlineStatus": [
      "int"
    ],
    "cardReaderVerifyMode": [
      "int"
    ],
    "doorLockStatus": [
      "int"
    ],
    "doorStatus": [
      "int"
    ],
    "ezvizStatus": "str",
    "hostAntiDismantleStatus": "str",
    "magneticStatus": [
      "int"
    ],
    "netStatus": "str"
  }
}
```

### 响应样例（已脱敏）

```text
{
	"AcsWorkStatus":	{
		"doorLockStatus":	[0],
		"doorStatus":	[4],
		"magneticStatus":	[0],
		"antiSneakStatus":	"close",
		"hostAntiDismantleStatus":	"close",
		"cardReaderOnlineStatus":	[1],
		"cardReaderVerifyMode":	[24, 3],
		"cardNum":	1,
		"netStatus":	"connect",
		"ezvizStatus":	"unregistered"
	}
}
```

```text
{
	"AcsWorkStatus":	{
		"doorLockStatus":	[0],
		"doorStatus":	[4],
		"magneticStatus":	[0],
		"antiSneakStatus":	"close",
		"hostAntiDismantleStatus":	"close",
		"cardReaderOnlineStatus":	[1],
		"cardReaderVerifyMode":	[24, 3],
		"cardNum":	1,
		"netStatus":	"connect",
		"ezvizStatus":	"unregistered"
	}
}
```

```text
{
	"AcsWorkStatus":	{
		"doorLockStatus":	[0],
		"doorStatus":	[4],
		"magneticStatus":	[0],
		"antiSneakStatus":	"close",
		"hostAntiDismantleStatus":	"close",
		"cardReaderOnlineStatus":	[1],
		"cardReaderVerifyMode":	[24, 3],
		"cardNum":	1,
		"netStatus":	"connect",
		"ezvizStatus":	"unregistered"
	}
}
```

```text
{
	"AcsWorkStatus":	{
		"doorLockStatus":	[0],
		"doorStatus":	[4],
		"magneticStatus":	[0],
		"antiSneakStatus":	"close",
		"hostAntiDismantleStatus":	"close",
		"cardReaderOnlineStatus":	[1],
		"cardReaderVerifyMode":	[24, 3],
		"cardNum":	1,
		"netStatus":	"connect",
		"ezvizStatus":	"unregistered"
	}
}
```

## 6. `GET /ISAPI/AccessControl/CaptureFaceData/capabilities`

- 观测次数：2
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}CaptureFaceData": {
    "{http://www.isapi.org/ver20/XMLSchema}CaptureFaceDataCond": {
      "{http://www.isapi.org/ver20/XMLSchema}captureInfrared": "string",
      "{http://www.isapi.org/ver20/XMLSchema}dataType": "string"
    },
    "{http://www.isapi.org/ver20/XMLSchema}faceDataUrl": "string",
    "{http://www.isapi.org/ver20/XMLSchema}captureProgress": "string",
    "{http://www.isapi.org/ver20/XMLSchema}infraredFaceDataUrl": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<CaptureFaceData version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema"><CaptureFaceDataCond><captureInfrared opt="true,false"></captureInfrared><dataType opt="binary"></dataType></CaptureFaceDataCond><faceDataUrl min="1" max="512"></faceDataUrl><captureProgress min="0" max="100"></captureProgress><infraredFaceDataUrl min="1" max="512"></infraredFaceDataUrl></CaptureFaceData>

```

```text
<CaptureFaceData version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema"><CaptureFaceDataCond><captureInfrared opt="true,false"></captureInfrared><dataType opt="binary"></dataType></CaptureFaceDataCond><faceDataUrl min="1" max="512"></faceDataUrl><captureProgress min="0" max="100"></captureProgress><infraredFaceDataUrl min="1" max="512"></infraredFaceDataUrl></CaptureFaceData>

```

## 7. `GET /ISAPI/AccessControl/CaptureFingerPrint/capabilities`

- 观测次数：2
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.hikvision.com/ver10/XMLSchema}ResponseStatus": {
    "{http://www.hikvision.com/ver10/XMLSchema}requestURL": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusString": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}subStatusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorMsg": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

## 8. `GET /ISAPI/AccessControl/CardInfo/Count?format={value}`

- 观测次数：8
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "CardInfoCount": {
    "cardNumber": "int"
  }
}
```

### 响应样例（已脱敏）

```text
{
	"CardInfoCount":	{
		"cardNumber":	1
	}
}
```

```text
{
	"CardInfoCount":	{
		"cardNumber":	1
	}
}
```

```text
{
	"CardInfoCount":	{
		"cardNumber":	1
	}
}
```

```text
{
	"CardInfoCount":	{
		"cardNumber":	1
	}
}
```

## 9. `GET /ISAPI/AccessControl/CardInfo/capabilities?format={value}`

- 观测次数：10
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "CardInfo": {
    "CardInfoDelCond": {
      "CardNoList": {
        "cardNo": {
          "@max": "int",
          "@min": "int"
        },
        "maxSize": "int"
      },
      "EmployeeNoList": {
        "employeeNo": {
          "@max": "int",
          "@min": "int"
        },
        "maxSize": "int"
      }
    },
    "CardInfoSearchCond": {
      "CardNoList": {
        "cardNo": {
          "@max": "int",
          "@min": "int"
        },
        "maxSize": "int"
      },
      "EmployeeNoList": {
        "employeeNo": {
          "@max": "int",
          "@min": "int"
        },
        "maxSize": "int"
      },
      "maxResults": {
        "@max": "int",
        "@min": "int"
      },
      "searchID": {
        "@max": "int",
        "@min": "int"
      }
    },
    "cardNo": {
      "@max": "int",
      "@min": "int"
    },
    "cardType": {
      "@opt": "str"
    },
    "employeeNo": {
      "@max": "int",
      "@min": "int"
    },
    "leaderCard": {
      "@max": "int",
      "@min": "int"
    },
    "maxRecordNum": "int",
    "numberPerPerson": "int",
    "supportFunction": {
      "@opt": "str"
    }
  }
}
```

### 响应样例（已脱敏）

```text
{
	"CardInfo":	{
		"supportFunction":	{
			"@opt":	"post,delete,put,get,setUp"
		},
		"CardInfoSearchCond":	{
			"searchID":	{
				"@min":	1,
				"@max":	64
			},
			"maxResults":	{
				"@min":	1,
				"@max":	30
			},
			"EmployeeNoList":	{
				"maxSize":	30,
				"employeeNo":	{
					"@min":	1,
					"@max":	32
				}
			},
			"CardNoList":	{
				"maxSize":	30,
				"cardNo":	{
					"@min":	1,
					"@max":	20
				}
			}
		},
		"CardInfoDelCond":	{
			"EmployeeNoList":	{
				"maxSize":	30,
				"employeeNo":	{
					"@min":	1,
					"@max":	32
				}
			},
			"CardNoList":	{
				"maxSize":	30,
				"cardNo":	{
					"@min":	1,
					"@max":	20
				}
			}
		},
		"cardNo":	{
			"@min":	1,
			"@max":	20
		},
		"employeeNo":	{
			"@min":	1,
			"@max":	32
		},
		"cardType":	{
			"@opt":	"normalCard,patrolCard,hijackCard,superCard"
		},
		"leaderCard":	{
			"@min":	1,
			"@max":	1
		},
		"maxRecordNum":	3000,
		"numberPerPerson":	50
	}
}
```

```text
{
	"CardInfo":	{
		"supportFunction":	{
			"@opt":	"post,delete,put,get,setUp"
		},
		"CardInfoSearchCond":	{
			"searchID":	{
				"@min":	1,
				"@max":	64
			},
			"maxResults":	{
				"@min":	1,
				"@max":	30
			},
			"EmployeeNoList":	{
				"maxSize":	30,
				"employeeNo":	{
					"@min":	1,
					"@max":	32
				}
			},
			"CardNoList":	{
				"maxSize":	30,
				"cardNo":	{
					"@min":	1,
					"@max":	20
				}
			}
		},
		"CardInfoDelCond":	{
			"EmployeeNoList":	{
				"maxSize":	30,
				"employeeNo":	{
					"@min":	1,
					"@max":	32
				}
			},
			"CardNoList":	{
				"maxSize":	30,
				"cardNo":	{
					"@min":	1,
					"@max":	20
				}
			}
		},
		"cardNo":	{
			"@min":	1,
			"@max":	20
		},
		"employeeNo":	{
			"@min":	1,
			"@max":	32
		},
		"cardType":	{
			"@opt":	"normalCard,patrolCard,hijackCard,superCard"
		},
		"leaderCard":	{
			"@min":	1,
			"@max":	1
		},
		"maxRecordNum":	3000,
		"numberPerPerson":	50
	}
}
```

```text
{
	"CardInfo":	{
		"supportFunction":	{
			"@opt":	"post,delete,put,get,setUp"
		},
		"CardInfoSearchCond":	{
			"searchID":	{
				"@min":	1,
				"@max":	64
			},
			"maxResults":	{
				"@min":	1,
				"@max":	30
			},
			"EmployeeNoList":	{
				"maxSize":	30,
				"employeeNo":	{
					"@min":	1,
					"@max":	32
				}
			},
			"CardNoList":	{
				"maxSize":	30,
				"cardNo":	{
					"@min":	1,
					"@max":	20
				}
			}
		},
		"CardInfoDelCond":	{
			"EmployeeNoList":	{
				"maxSize":	30,
				"employeeNo":	{
					"@min":	1,
					"@max":	32
				}
			},
			"CardNoList":	{
				"maxSize":	30,
				"cardNo":	{
					"@min":	1,
					"@max":	20
				}
			}
		},
		"cardNo":	{
			"@min":	1,
			"@max":	20
		},
		"employeeNo":	{
			"@min":	1,
			"@max":	32
		},
		"cardType":	{
			"@opt":	"normalCard,patrolCard,hijackCard,superCard"
		},
		"leaderCard":	{
			"@min":	1,
			"@max":	1
		},
		"maxRecordNum":	3000,
		"numberPerPerson":	50
	}
}
```

```text
{
	"CardInfo":	{
		"supportFunction":	{
			"@opt":	"post,delete,put,get,setUp"
		},
		"CardInfoSearchCond":	{
			"searchID":	{
				"@min":	1,
				"@max":	64
			},
			"maxResults":	{
				"@min":	1,
				"@max":	30
			},
			"EmployeeNoList":	{
				"maxSize":	30,
				"employeeNo":	{
					"@min":	1,
					"@max":	32
				}
			},
			"CardNoList":	{
				"maxSize":	30,
				"cardNo":	{
					"@min":	1,
					"@max":	20
				}
			}
		},
		"CardInfoDelCond":	{
			"EmployeeNoList":	{
				"maxSize":	30,
				"employeeNo":	{
					"@min":	1,
					"@max":	32
				}
			},
			"CardNoList":	{
				"maxSize":	30,
				"cardNo":	{
					"@min":	1,
					"@max":	20
				}
			}
		},
		"cardNo":	{
			"@min":	1,
			"@max":	20
		},
		"employeeNo":	{
			"@min":	1,
			"@max":	32
		},
		"cardType":	{
			"@opt":	"normalCard,patrolCard,hijackCard,superCard"
		},
		"leaderCard":	{
			"@min":	1,
			"@max":	1
		},
		"maxRecordNum":	3000,
		"numberPerPerson":	50
	}
}
```

## 10. `GET /ISAPI/AccessControl/CardReaderCfg/1?format={value}`

- 观测次数：8
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "CardReaderCfg": {
    "cardReaderDescription": "str",
    "cardReaderFunction": [
      "str"
    ],
    "defaultVerifyMode": "str",
    "enable": "bool",
    "enableFailAlarm": "bool",
    "enableLiveDetAntiAttack": "bool",
    "enableReverseCardNo": "bool",
    "enableTamperCheck": "bool",
    "errorLedPolarity": "str",
    "faceMatchThreshold1": "int",
    "faceMatchThresholdN": "int",
    "faceRecogizeEnable": "int",
    "faceRecogizeInterval": "int",
    "faceRecogizeTimeOut": "int",
    "independSwipeIntervals": "int",
    "liveDetAntiAttackCntLimit": "int",
    "liveDetLevelSet": "str",
    "livingBodyDetect": "bool",
    "maskFaceMatchThreshold1": "int",
    "maskFaceMatchThresholdN": "int",
    "maxReadCardFailNum": "int",
    "offlineCheckTime": "int",
    "okLedPolarity": "str",
    "pressTimeout": "int",
    "swipeInterval": "int"
  }
}
```

### 响应样例（已脱敏）

```text
{
	"CardReaderCfg":	{
		"enable":	true,
		"okLedPolarity":	"anode",
		"errorLedPolarity":	"anode",
		"swipeInterval":	0,
		"enableFailAlarm":	false,
		"maxReadCardFailNum":	5,
		"pressTimeout":	10,
		"enableTamperCheck":	true,
		"offlineCheckTime":	0,
		"faceMatchThresholdN":	92,
		"faceRecogizeTimeOut":	3,
		"faceRecogizeInterval":	3,
		"cardReaderFunction":	["face"],
		"cardReaderDescription":	"DS-K1T342M",
		"livingBodyDetect":	true,
		"faceMatchThreshold1":	92,
		"liveDetLevelSet":	"general",
		"liveDetAntiAttackCntLimit":	100,
		"enableLiveDetAntiAttack":	true,
		"defaultVerifyMode":	"cardOrFace",
		"faceRecogizeEnable":	1,
		"enableReverseCardNo":	false,
		"independSwipeIntervals":	0,
		"maskFaceMatchThresholdN":	88,
		"maskFaceMatchThreshold1":	88
	}
}
```

```text
{
	"CardReaderCfg":	{
		"enable":	true,
		"okLedPolarity":	"anode",
		"errorLedPolarity":	"anode",
		"swipeInterval":	0,
		"enableFailAlarm":	false,
		"maxReadCardFailNum":	5,
		"pressTimeout":	10,
		"enableTamperCheck":	true,
		"offlineCheckTime":	0,
		"faceMatchThresholdN":	92,
		"faceRecogizeTimeOut":	3,
		"faceRecogizeInterval":	3,
		"cardReaderFunction":	["face"],
		"cardReaderDescription":	"DS-K1T342M",
		"livingBodyDetect":	true,
		"faceMatchThreshold1":	92,
		"liveDetLevelSet":	"general",
		"liveDetAntiAttackCntLimit":	100,
		"enableLiveDetAntiAttack":	true,
		"defaultVerifyMode":	"cardOrFace",
		"faceRecogizeEnable":	1,
		"enableReverseCardNo":	false,
		"independSwipeIntervals":	0,
		"maskFaceMatchThresholdN":	88,
		"maskFaceMatchThreshold1":	88
	}
}
```

```text
{
	"CardReaderCfg":	{
		"enable":	true,
		"okLedPolarity":	"anode",
		"errorLedPolarity":	"anode",
		"swipeInterval":	0,
		"enableFailAlarm":	false,
		"maxReadCardFailNum":	5,
		"pressTimeout":	10,
		"enableTamperCheck":	true,
		"offlineCheckTime":	0,
		"faceMatchThresholdN":	92,
		"faceRecogizeTimeOut":	3,
		"faceRecogizeInterval":	3,
		"cardReaderFunction":	["face"],
		"cardReaderDescription":	"DS-K1T342M",
		"livingBodyDetect":	true,
		"faceMatchThreshold1":	92,
		"liveDetLevelSet":	"general",
		"liveDetAntiAttackCntLimit":	100,
		"enableLiveDetAntiAttack":	true,
		"defaultVerifyMode":	"cardOrFace",
		"faceRecogizeEnable":	1,
		"enableReverseCardNo":	false,
		"independSwipeIntervals":	0,
		"maskFaceMatchThresholdN":	88,
		"maskFaceMatchThreshold1":	88
	}
}
```

```text
{
	"CardReaderCfg":	{
		"enable":	true,
		"okLedPolarity":	"anode",
		"errorLedPolarity":	"anode",
		"swipeInterval":	0,
		"enableFailAlarm":	false,
		"maxReadCardFailNum":	5,
		"pressTimeout":	10,
		"enableTamperCheck":	true,
		"offlineCheckTime":	0,
		"faceMatchThresholdN":	92,
		"faceRecogizeTimeOut":	3,
		"faceRecogizeInterval":	3,
		"cardReaderFunction":	["face"],
		"cardReaderDescription":	"DS-K1T342M",
		"livingBodyDetect":	true,
		"faceMatchThreshold1":	92,
		"liveDetLevelSet":	"general",
		"liveDetAntiAttackCntLimit":	100,
		"enableLiveDetAntiAttack":	true,
		"defaultVerifyMode":	"cardOrFace",
		"faceRecogizeEnable":	1,
		"enableReverseCardNo":	false,
		"independSwipeIntervals":	0,
		"maskFaceMatchThresholdN":	88,
		"maskFaceMatchThreshold1":	88
	}
}
```

## 11. `GET /ISAPI/AccessControl/CardReaderCfg/capabilities?format={value}`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "CardReaderCfg": {
    "cardReaderDescription": {
      "@max": "int",
      "@min": "int"
    },
    "cardReaderFunction": {
      "@opt": "str"
    },
    "cardReaderNo": {
      "@max": "int",
      "@min": "int"
    },
    "enable": "str",
    "enableFailAlarm": "str",
    "enableLiveDetAntiAttack": "str",
    "enableReverseCardNo": "str",
    "enableTamperCheck": "str",
    "errorLedPolarity": {
      "@opt": "str"
    },
    "faceMatchThreshold1": {
      "@max": "int",
      "@min": "int"
    },
    "faceMatchThresholdN": {
      "@max": "int",
      "@min": "int"
    },
    "faceRecogizeEnable": {
      "@opt": "str"
    },
    "faceRecogizeInterval": {
      "@max": "int",
      "@min": "int"
    },
    "faceRecogizeTimeOut": {
      "@max": "int",
      "@min": "int"
    },
    "independSwipeIntervals": {
      "@max": "int",
      "@min": "int"
    },
    "liveDetAntiAttackCntLimit": {
      "@max": "int",
      "@min": "int"
    },
    "liveDetLevelSet": {
      "@opt": "str"
    },
    "livingBodyDetect": "str",
    "maskFaceMatchThreshold1": {
      "@max": "int",
      "@min": "int"
    },
    "maskFaceMatchThresholdN": {
      "@max": "int",
      "@min": "int"
    },
    "maxReadCardFailNum": {
      "@max": "int",
      "@min": "int"
    },
    "offlineCheckTime": {
      "@max": "int",
      "@min": "int"
    },
    "okLedPolarity": {
      "@opt": "str"
    },
    "pressTimeout": {
      "@max": "int",
      "@min": "int"
    },
    "swipeInterval": {
      "@max": "int",
      "@min": "int"
    }
  }
}
```

### 响应样例（已脱敏）

```text
{
	"CardReaderCfg":	{
		"cardReaderNo":	{
			"@min":	1,
			"@max":	2
		},
		"enable":	"true,false",
		"okLedPolarity":	{
			"@opt":	"cathode,anode"
		},
		"errorLedPolarity":	{
			"@opt":	"cathode,anode"
		},
		"swipeInterval":	{
			"@min":	0,
			"@max":	255
		},
		"pressTimeout":	{
			"@min":	1,
			"@max":	255
		},
		"enableFailAlarm":	"true,false",
		"maxReadCardFailNum":	{
			"@min":	1,
			"@max":	10
		},
		"enableTamperCheck":	"true,false",
		"offlineCheckTime":	{
			"@min":	0,
			"@max":	255
		},
		"faceMatchThresholdN":	{
			"@min":	0,
			"@max":	100
		},
		"faceRecogizeTimeOut":	{
			"@min":	1,
			"@max":	20
		},
		"faceRecogizeInterval":	{
			"@min":	1,
			"@max":	10
		},
		"cardReaderFunction":	{
			"@opt":	"face"
		},
		"cardReaderDescription":	{
			"@min":	1,
			"@max":	16
		},
		"livingBodyDetect":	"true,false",
		"faceMatchThreshold1":	{
			"@min":	0,
			"@max":	100
		},
		"liveDetLevelSet":	{
			"@opt":	"general,enhancive"
		},
		"liveDetAntiAttackCntLimit":	{
			"@min":	1,
			"@max":	255
		},
		"enableLiveDetAntiAttack":	"true,false",
		"faceRecogizeEnable":	{
			"@opt":	"1"
		},
		"enableReverseCardNo":	"true,false",
		"independSwipeIntervals":	{
			"@min":	0,
			"@max":	65535
		},
		"maskFaceMatchThresholdN":	{
			"@min":	0,
			"@max":	100
		},
		"maskFaceMatchThreshold1":	{
			"@min":	0,
			"@max":	100
		}
	}
}
```

## 12. `GET /ISAPI/AccessControl/Door/param/1/capabilities`

- 观测次数：2
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}DoorParam": {
    "{http://www.isapi.org/ver20/XMLSchema}doorNo": "string",
    "{http://www.isapi.org/ver20/XMLSchema}doorName": "string",
    "{http://www.isapi.org/ver20/XMLSchema}magneticType": "string",
    "{http://www.isapi.org/ver20/XMLSchema}openButtonType": "string",
    "{http://www.isapi.org/ver20/XMLSchema}openDuration": "string",
    "{http://www.isapi.org/ver20/XMLSchema}disabledOpenDuration": "string",
    "{http://www.isapi.org/ver20/XMLSchema}magneticAlarmTimeout": "string",
    "{http://www.isapi.org/ver20/XMLSchema}enableLeaderCard": "string",
    "{http://www.isapi.org/ver20/XMLSchema}leaderCardOpenDuration": "string",
    "{http://www.isapi.org/ver20/XMLSchema}stressPassword": "string",
    "{http://www.isapi.org/ver20/XMLSchema}superPassword": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<DoorParam version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<doorNo min="1" max="1"/>
<doorName min="0" max="32"/>
<magneticType opt="alwaysClose,alwaysOpen"/>
<openButtonType opt="alwaysClose,alwaysOpen"/>
<openDuration min="1" max="255"/>
<disabledOpenDuration min="1" max="255"/>
<magneticAlarmTimeout min="0" max="255"/>
<enableLeaderCard opt="true,false"/>
<leaderCardOpenDuration min="1" max="1440"/>
<stressPassword min="0" max="8"/>
<superPassword min="0" max="8"/>
</DoorParam>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<DoorParam version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<doorNo min="1" max="1"/>
<doorName min="0" max="32"/>
<magneticType opt="alwaysClose,alwaysOpen"/>
<openButtonType opt="alwaysClose,alwaysOpen"/>
<openDuration min="1" max="255"/>
<disabledOpenDuration min="1" max="255"/>
<magneticAlarmTimeout min="0" max="255"/>
<enableLeaderCard opt="true,false"/>
<leaderCardOpenDuration min="1" max="1440"/>
<stressPassword min="0" max="8"/>
<superPassword min="0" max="8"/>
</DoorParam>

```

## 13. `GET /ISAPI/AccessControl/Door/param/1?security={value}&iv=[REDACTED]`

- 观测次数：7
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}DoorParam": {
    "{http://www.isapi.org/ver20/XMLSchema}doorName": "string",
    "{http://www.isapi.org/ver20/XMLSchema}magneticType": "string",
    "{http://www.isapi.org/ver20/XMLSchema}openButtonType": "string",
    "{http://www.isapi.org/ver20/XMLSchema}openDuration": "string",
    "{http://www.isapi.org/ver20/XMLSchema}disabledOpenDuration": "string",
    "{http://www.isapi.org/ver20/XMLSchema}magneticAlarmTimeout": "string",
    "{http://www.isapi.org/ver20/XMLSchema}enableLeaderCard": "string",
    "{http://www.isapi.org/ver20/XMLSchema}leaderCardOpenDuration": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<DoorParam version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<doorName></doorName>
<magneticType>alwaysClose</magneticType>
<openButtonType>alwaysOpen</openButtonType>
<openDuration>5</openDuration>
<disabledOpenDuration>15</disabledOpenDuration>
<magneticAlarmTimeout>30</magneticAlarmTimeout>
<enableLeaderCard>false</enableLeaderCard>
<leaderCardOpenDuration>10</leaderCardOpenDuration>
</DoorParam>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<DoorParam version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<doorName></doorName>
<magneticType>alwaysClose</magneticType>
<openButtonType>alwaysOpen</openButtonType>
<openDuration>5</openDuration>
<disabledOpenDuration>15</disabledOpenDuration>
<magneticAlarmTimeout>30</magneticAlarmTimeout>
<enableLeaderCard>false</enableLeaderCard>
<leaderCardOpenDuration>10</leaderCardOpenDuration>
</DoorParam>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<DoorParam version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<doorName></doorName>
<magneticType>alwaysClose</magneticType>
<openButtonType>alwaysOpen</openButtonType>
<openDuration>5</openDuration>
<disabledOpenDuration>15</disabledOpenDuration>
<magneticAlarmTimeout>30</magneticAlarmTimeout>
<enableLeaderCard>false</enableLeaderCard>
<leaderCardOpenDuration>10</leaderCardOpenDuration>
</DoorParam>

```

## 14. `GET /ISAPI/AccessControl/EventCardLinkageCfg/capabilities?format={value}`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "EventCardLinkageCfg": {
    "CardNoLinkageInfo": {
      "cardNo": {
        "@max": "int",
        "@min": "int"
      }
    },
    "EmployeeInfo": {
      "employeeNo": {
        "@max": "int",
        "@min": "int"
      }
    },
    "EventLinkageInfo": {
      "alarmSubEventType": {
        "@opt": "str"
      },
      "cardReaderSubEventType": {
        "@opt": "str"
      },
      "devSubEventType": {
        "@opt": "str"
      },
      "doorSubEventType": {
        "@opt": "str"
      },
      "mainEventType": {
        "@opt": "str"
      }
    },
    "alwaysClose": {
      "@max": "int",
      "@min": "int"
    },
    "alwaysOpen": {
      "@max": "int",
      "@min": "int"
    },
    "capturePic": "str",
    "closeDoor": {
      "@max": "int",
      "@min": "int"
    },
    "eventID": {
      "@max": "int",
      "@min": "int"
    },
    "eventSourceID": {
      "@max": "int",
      "@min": "int"
    },
    "openDoor": {
      "@max": "int",
      "@min": "int"
    },
    "proMode": {
      "@opt": "str"
    },
    "purePwdVerifyEnable": "bool"
  }
}
```

### 响应样例（已脱敏）

```text
{
	"EventCardLinkageCfg":	{
		"eventID":	{
			"@min":	1,
			"@max":	50
		},
		"proMode":	{
			"@opt":	"event,card,employee"
		},
		"EventLinkageInfo":	{
			"mainEventType":	{
				"@opt":	"0,2,3"
			},
			"devSubEventType":	{
				"@opt":	"0,1,2,3,34,35"
			},
			"alarmSubEventType":	{
				"@opt":	""
			},
			"doorSubEventType":	{
				"@opt":	"0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,28,29,30"
			},
			"cardReaderSubEventType":	{
				"@opt":	"0,1,6,7,8,9,2,10,13,14,25,26,55,62,64,65,66,68,60,77,78,75,79,80,76,3,4,5,15,16,17,30,31,32,33,34,35,11"
			}
		},
		"CardNoLinkageInfo":	{
			"cardNo":	{
				"@min":	1,
				"@max":	20
			}
		},
		"EmployeeInfo":	{
			"employeeNo":	{
				"@min":	1,
				"@max":	32
			}
		},
		"eventSourceID":	{
			"@min":	0,
			"@max":	65535
		},
		"openDoor":	{
			"@min":	1,
			"@max":	1
		},
		"closeDoor":	{
			"@min":	1,
			"@max":	1
		},
		"alwaysOpen":	{
			"@min":	1,
			"@max":	1
		},
		"alwaysClose":	{
			"@min":	1,
			"@max":	1
		},
		"capturePic":	"true,false",
		"purePwdVerifyEnable":	true
	}
}
```

## 15. `GET /ISAPI/AccessControl/EventCardNoList?format={value}`

- 观测次数：1
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "errorCode": "int",
  "errorMsg": "str",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

## 16. `GET /ISAPI/AccessControl/FaceCompareCond/capabilities`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}FaceCompareCond": {
    "{http://www.isapi.org/ver20/XMLSchema}pitch": "string",
    "{http://www.isapi.org/ver20/XMLSchema}yaw": "string",
    "{http://www.isapi.org/ver20/XMLSchema}leftBorder": "string",
    "{http://www.isapi.org/ver20/XMLSchema}rightBorder": "string",
    "{http://www.isapi.org/ver20/XMLSchema}upBorder": "string",
    "{http://www.isapi.org/ver20/XMLSchema}bottomBorder": "string",
    "{http://www.isapi.org/ver20/XMLSchema}faceScore": "string",
    "{http://www.isapi.org/ver20/XMLSchema}maxDistance": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<FaceCompareCond version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema"><pitch min="0" max="90"></pitch><yaw min="0" max="90"></yaw><leftBorder min="0" max="35"></leftBorder><rightBorder min="0" max="35"></rightBorder><upBorder min="0" max="4"></upBorder><bottomBorder min="0" max="4"></bottomBorder><faceScore min="0" max="50"></faceScore><maxDistance opt="auto,0.5,1,1.5,2"></maxDistance></FaceCompareCond>

```

## 17. `GET /ISAPI/AccessControl/FaceRecognizeMode?format={value}`

- 观测次数：10
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "FaceRecognizeMode": {
    "mode": "str"
  }
}
```

### 响应样例（已脱敏）

```text
{
	"FaceRecognizeMode":	{
		"mode":	"normalMode"
	}
}
```

```text
{
	"FaceRecognizeMode":	{
		"mode":	"normalMode"
	}
}
```

```text
{
	"FaceRecognizeMode":	{
		"mode":	"normalMode"
	}
}
```

```text
{
	"FaceRecognizeMode":	{
		"mode":	"normalMode"
	}
}
```

## 18. `GET /ISAPI/AccessControl/FingerPrintCfg/capabilities?format={value}`

- 观测次数：10
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "FingerPrintCfg": {
    "StatusList": {
      "cardReaderRecvStatus": {
        "@opt": "str"
      },
      "errorMsg": {
        "@max": "str",
        "@min": "str"
      },
      "id": {}
    },
    "employeeNo": {
      "@max": "int",
      "@min": "int"
    },
    "enableCardReader": {},
    "fingerPrintID": {
      "@max": "int",
      "@min": "int"
    },
    "fingerType": {
      "@opt": "str"
    },
    "isSupportSetUp": "str",
    "leaderFP": {
      "@max": "int",
      "@min": "int"
    },
    "totalStatus": {
      "@opt": "str"
    }
  }
}
```

### 响应样例（已脱敏）

```text
{
	"FingerPrintCfg":	{
		"employeeNo":	{
			"@min":	1,
			"@max":	32
		},
		"enableCardReader":	{
		},
		"fingerPrintID":	{
			"@min":	1,
			"@max":	10
		},
		"fingerType":	{
			"@opt":	"normalFP,hijackFP,patrolFP,superFP"
		},
		"leaderFP":	{
			"@min":	1,
			"@max":	1
		},
		"StatusList":	{
			"id":	{
			},
			"cardReaderRecvStatus":	{
				"@opt":	"0,1,2,3,4,5,6,7,8"
			},
			"errorMsg":	{
				"@min":	"0",
				"@max":	"32"
			}
		},
		"totalStatus":	{
			"@opt":	"0,1"
		},
		"isSupportSetUp":	"true"
	}
}
```

```text
{
	"FingerPrintCfg":	{
		"employeeNo":	{
			"@min":	1,
			"@max":	32
		},
		"enableCardReader":	{
		},
		"fingerPrintID":	{
			"@min":	1,
			"@max":	10
		},
		"fingerType":	{
			"@opt":	"normalFP,hijackFP,patrolFP,superFP"
		},
		"leaderFP":	{
			"@min":	1,
			"@max":	1
		},
		"StatusList":	{
			"id":	{
			},
			"cardReaderRecvStatus":	{
				"@opt":	"0,1,2,3,4,5,6,7,8"
			},
			"errorMsg":	{
				"@min":	"0",
				"@max":	"32"
			}
		},
		"totalStatus":	{
			"@opt":	"0,1"
		},
		"isSupportSetUp":	"true"
	}
}
```

```text
{
	"FingerPrintCfg":	{
		"employeeNo":	{
			"@min":	1,
			"@max":	32
		},
		"enableCardReader":	{
		},
		"fingerPrintID":	{
			"@min":	1,
			"@max":	10
		},
		"fingerType":	{
			"@opt":	"normalFP,hijackFP,patrolFP,superFP"
		},
		"leaderFP":	{
			"@min":	1,
			"@max":	1
		},
		"StatusList":	{
			"id":	{
			},
			"cardReaderRecvStatus":	{
				"@opt":	"0,1,2,3,4,5,6,7,8"
			},
			"errorMsg":	{
				"@min":	"0",
				"@max":	"32"
			}
		},
		"totalStatus":	{
			"@opt":	"0,1"
		},
		"isSupportSetUp":	"true"
	}
}
```

```text
{
	"FingerPrintCfg":	{
		"employeeNo":	{
			"@min":	1,
			"@max":	32
		},
		"enableCardReader":	{
		},
		"fingerPrintID":	{
			"@min":	1,
			"@max":	10
		},
		"fingerType":	{
			"@opt":	"normalFP,hijackFP,patrolFP,superFP"
		},
		"leaderFP":	{
			"@min":	1,
			"@max":	1
		},
		"StatusList":	{
			"id":	{
			},
			"cardReaderRecvStatus":	{
				"@opt":	"0,1,2,3,4,5,6,7,8"
			},
			"errorMsg":	{
				"@min":	"0",
				"@max":	"32"
			}
		},
		"totalStatus":	{
			"@opt":	"0,1"
		},
		"isSupportSetUp":	"true"
	}
}
```

## 19. `GET /ISAPI/AccessControl/IDAllowList/Task/capabilities?format={value}`

- 观测次数：3
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "errorCode": "int",
  "errorMsg": "str",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

## 20. `GET /ISAPI/AccessControl/IDBlackListCfg/capabilities`

- 观测次数：3
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.hikvision.com/ver10/XMLSchema}ResponseStatus": {
    "{http://www.hikvision.com/ver10/XMLSchema}requestURL": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusString": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}subStatusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorMsg": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

## 21. `GET /ISAPI/AccessControl/IdentityTerminal`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}IdentityTerminal": {
    "{http://www.isapi.org/ver20/XMLSchema}faceAlgorithm": "string",
    "{http://www.isapi.org/ver20/XMLSchema}comNo": "string",
    "{http://www.isapi.org/ver20/XMLSchema}memoryLearning": "string",
    "{http://www.isapi.org/ver20/XMLSchema}saveCertifiedImage": "string",
    "{http://www.isapi.org/ver20/XMLSchema}readInfoOfCard": "string",
    "{http://www.isapi.org/ver20/XMLSchema}workMode": "string",
    "{http://www.isapi.org/ver20/XMLSchema}ecoMode": {
      "{http://www.isapi.org/ver20/XMLSchema}eco": "string",
      "{http://www.isapi.org/ver20/XMLSchema}faceMatchThreshold1": "string",
      "{http://www.isapi.org/ver20/XMLSchema}faceMatchThresholdN": "string",
      "{http://www.isapi.org/ver20/XMLSchema}changeThreshold": "string",
      "{http://www.isapi.org/ver20/XMLSchema}maskFaceMatchThresholdN": "string",
      "{http://www.isapi.org/ver20/XMLSchema}maskFaceMatchThreshold1": "string"
    },
    "{http://www.isapi.org/ver20/XMLSchema}enableScreenOff": "string",
    "{http://www.isapi.org/ver20/XMLSchema}screenOffTimeout": "string",
    "{http://www.isapi.org/ver20/XMLSchema}showMode": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<IdentityTerminal version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<faceAlgorithm>DeepLearn</faceAlgorithm>
<comNo/>
<memoryLearning/>
<saveCertifiedImage>disable</saveCertifiedImage>
<readInfoOfCard>serialNo</readInfoOfCard>
<workMode>accessControlMode</workMode>
<ecoMode>
<eco>enable</eco>
<faceMatchThreshold1>86</faceMatchThreshold1>
<faceMatchThresholdN>86</faceMatchThresholdN>
<changeThreshold>4</changeThreshold>
<maskFaceMatchThresholdN>86</maskFaceMatchThresholdN>
<maskFaceMatchThreshold1>86</maskFaceMatchThreshold1>
</ecoMode>
<enableScreenOff>true</enableScreenOff>
<screenOffTimeout>60</screenOffTimeout>
<showMode>normal</showMode>
</IdentityTerminal>

```

## 22. `GET /ISAPI/AccessControl/IdentityTerminal/capabilities`

- 观测次数：4
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}IdentityTerminal": {
    "{http://www.isapi.org/ver20/XMLSchema}faceAlgorithm": "string",
    "{http://www.isapi.org/ver20/XMLSchema}saveCertifiedImage": "string",
    "{http://www.isapi.org/ver20/XMLSchema}readInfoOfCard": "string",
    "{http://www.isapi.org/ver20/XMLSchema}workMode": "string",
    "{http://www.isapi.org/ver20/XMLSchema}ecoMode": {
      "{http://www.isapi.org/ver20/XMLSchema}eco": "string",
      "{http://www.isapi.org/ver20/XMLSchema}faceMatchThreshold1": "string",
      "{http://www.isapi.org/ver20/XMLSchema}faceMatchThresholdN": "string",
      "{http://www.isapi.org/ver20/XMLSchema}changeThreshold": "string",
      "{http://www.isapi.org/ver20/XMLSchema}maskFaceMatchThresholdN": "string",
      "{http://www.isapi.org/ver20/XMLSchema}maskFaceMatchThreshold1": "string"
    },
    "{http://www.isapi.org/ver20/XMLSchema}enableScreenOff": "string",
    "{http://www.isapi.org/ver20/XMLSchema}screenOffTimeout": "string",
    "{http://www.isapi.org/ver20/XMLSchema}showMode": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<IdentityTerminal version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<faceAlgorithm opt="DeepLearn"/>
<saveCertifiedImage opt="enable,disable"/>
<readInfoOfCard opt="serialNo,file"/>
<workMode opt="accessControlMode"/>
<ecoMode>
<eco opt="enable,disable"/>
<faceMatchThreshold1 min="0" max="100"/>
<faceMatchThresholdN min="0" max="100"/>
<changeThreshold min="0" max="8"/>
<maskFaceMatchThresholdN min="0" max="100"/>
<maskFaceMatchThreshold1 min="0" max="100"/>
</ecoMode>
<enableScreenOff opt="true,false"/>
<screenOffTimeout min="20" max="999"/>
<showMode opt="normal,concise"/>
</IdentityTerminal>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<IdentityTerminal version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<faceAlgorithm opt="DeepLearn"/>
<saveCertifiedImage opt="enable,disable"/>
<readInfoOfCard opt="serialNo,file"/>
<workMode opt="accessControlMode"/>
<ecoMode>
<eco opt="enable,disable"/>
<faceMatchThreshold1 min="0" max="100"/>
<faceMatchThresholdN min="0" max="100"/>
<changeThreshold min="0" max="8"/>
<maskFaceMatchThresholdN min="0" max="100"/>
<maskFaceMatchThreshold1 min="0" max="100"/>
</ecoMode>
<enableScreenOff opt="true,false"/>
<screenOffTimeout min="20" max="999"/>
<showMode opt="normal,concise"/>
</IdentityTerminal>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<IdentityTerminal version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<faceAlgorithm opt="DeepLearn"/>
<saveCertifiedImage opt="enable,disable"/>
<readInfoOfCard opt="serialNo,file"/>
<workMode opt="accessControlMode"/>
<ecoMode>
<eco opt="enable,disable"/>
<faceMatchThreshold1 min="0" max="100"/>
<faceMatchThresholdN min="0" max="100"/>
<changeThreshold min="0" max="8"/>
<maskFaceMatchThresholdN min="0" max="100"/>
<maskFaceMatchThreshold1 min="0" max="100"/>
</ecoMode>
<enableScreenOff opt="true,false"/>
<screenOffTimeout min="20" max="999"/>
<showMode opt="normal,concise"/>
</IdentityTerminal>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<IdentityTerminal version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<faceAlgorithm opt="DeepLearn"/>
<saveCertifiedImage opt="enable,disable"/>
<readInfoOfCard opt="serialNo,file"/>
<workMode opt="accessControlMode"/>
<ecoMode>
<eco opt="enable,disable"/>
<faceMatchThreshold1 min="0" max="100"/>
<faceMatchThresholdN min="0" max="100"/>
<changeThreshold min="0" max="8"/>
<maskFaceMatchThresholdN min="0" max="100"/>
<maskFaceMatchThreshold1 min="0" max="100"/>
</ecoMode>
<enableScreenOff opt="true,false"/>
<screenOffTimeout min="20" max="999"/>
<showMode opt="normal,concise"/>
</IdentityTerminal>

```

## 23. `GET /ISAPI/AccessControl/IrisInfo/capabilities?format={value}`

- 观测次数：8
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "errorCode": "int",
  "errorMsg": "str",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

## 24. `GET /ISAPI/AccessControl/IrisInfo/count?format={value}`

- 观测次数：7
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "errorCode": "int",
  "errorMsg": "str",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

## 25. `GET /ISAPI/AccessControl/LocalAttendance/group/capabilities?format={value}`

- 观测次数：2
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "GroupCap": {
    "groupId": {
      "@max": "int",
      "@min": "int"
    },
    "groupName": {
      "@max": "int",
      "@min": "int"
    },
    "supportedMethods": [
      "str"
    ]
  }
}
```

### 响应样例（已脱敏）

```text
{
	"GroupCap":	{
		"groupId":	{
			"@min":	1,
			"@max":	128
		},
		"groupName":	{
			"@min":	1,
			"@max":	32
		},
		"supportedMethods":	["post", "put", "delete"]
	}
}
```

```text
{
	"GroupCap":	{
		"groupId":	{
			"@min":	1,
			"@max":	128
		},
		"groupName":	{
			"@min":	1,
			"@max":	32
		},
		"supportedMethods":	["post", "put", "delete"]
	}
}
```

## 26. `GET /ISAPI/AccessControl/LocalAttendance/groupSearch/capabilities?format={value}`

- 观测次数：5
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "GroupSearchCap": {
    "GroupSearchCond": {
      "groupName": {
        "@max": "int",
        "@min": "int"
      },
      "maxResults": {
        "@max": "int",
        "@min": "int"
      },
      "searchID": {
        "@max": "int",
        "@min": "int"
      },
      "searchType": {
        "@opt": [
          "str"
        ]
      }
    },
    "GroupSearchResult": {
      "GroupInfo": {
        "groupId": {
          "@max": "int",
          "@min": "int"
        },
        "groupName": {
          "@max": "int",
          "@min": "int"
        },
        "hasPersonNumber": {
          "@opt": [
            "bool"
          ]
        },
        "hasShiftInfo": {
          "@opt": [
            "bool"
          ]
        },
        "personNumber": {
          "@max": "int",
          "@min": "int"
        },
        "shiftId": {
          "@max": "int",
          "@min": "int"
        },
        "shiftName": {
          "@max": "int",
          "@min": "int"
        },
        "shiftType": {
          "@opt": [
            "str"
          ]
        }
      },
      "numOfMatches": {
        "@max": "int",
        "@min": "int"
      },
      "totalMatches": {
        "@max": "int",
        "@min": "int"
      }
    }
  }
}
```

### 响应样例（已脱敏）

```text
{
	"GroupSearchCap":	{
		"GroupSearchCond":	{
			"searchID":	{
				"@min":	1,
				"@max":	40
			},
			"maxResults":	{
				"@min":	1,
				"@max":	15
			},
			"searchType":	{
				"@opt":	["name", "all", "id"]
			},
			"groupName":	{
				"@min":	1,
				"@max":	32
			}
		},
		"GroupSearchResult":	{
			"numOfMatches":	{
				"@min":	0,
				"@max":	15
			},
			"totalMatches":	{
				"@min":	0,
				"@max":	128
			},
			"GroupInfo":	{
				"groupId":	{
					"@min":	1,
					"@max":	128
				},
				"groupName":	{
					"@min":	1,
					"@max":	32
				},
				"hasPersonNumber":	{
					"@opt":	[true, false]
				},
				"hasShiftInfo":	{
					"@opt":	[true, false]
				},
				"personNumber":	{
					"@min":	0,
					"@max":	1500
				},
				"shiftId":	{
					"@min":	1,
					"@max":	256
				},
				"shiftName":	{
					"@min":	1,
					"@max":	32
				},
				"shiftType":	{
					"@opt":	["normal", "manHours"]
				}
			}
		}
	}
}
```

```text
{
	"GroupSearchCap":	{
		"GroupSearchCond":	{
			"searchID":	{
				"@min":	1,
				"@max":	40
			},
			"maxResults":	{
				"@min":	1,
				"@max":	15
			},
			"searchType":	{
				"@opt":	["name", "all", "id"]
			},
			"groupName":	{
				"@min":	1,
				"@max":	32
			}
		},
		"GroupSearchResult":	{
			"numOfMatches":	{
				"@min":	0,
				"@max":	15
			},
			"totalMatches":	{
				"@min":	0,
				"@max":	128
			},
			"GroupInfo":	{
				"groupId":	{
					"@min":	1,
					"@max":	128
				},
				"groupName":	{
					"@min":	1,
					"@max":	32
				},
				"hasPersonNumber":	{
					"@opt":	[true, false]
				},
				"hasShiftInfo":	{
					"@opt":	[true, false]
				},
				"personNumber":	{
					"@min":	0,
					"@max":	1500
				},
				"shiftId":	{
					"@min":	1,
					"@max":	256
				},
				"shiftName":	{
					"@min":	1,
					"@max":	32
				},
				"shiftType":	{
					"@opt":	["normal", "manHours"]
				}
			}
		}
	}
}
```

```text
{
	"GroupSearchCap":	{
		"GroupSearchCond":	{
			"searchID":	{
				"@min":	1,
				"@max":	40
			},
			"maxResults":	{
				"@min":	1,
				"@max":	15
			},
			"searchType":	{
				"@opt":	["name", "all", "id"]
			},
			"groupName":	{
				"@min":	1,
				"@max":	32
			}
		},
		"GroupSearchResult":	{
			"numOfMatches":	{
				"@min":	0,
				"@max":	15
			},
			"totalMatches":	{
				"@min":	0,
				"@max":	128
			},
			"GroupInfo":	{
				"groupId":	{
					"@min":	1,
					"@max":	128
				},
				"groupName":	{
					"@min":	1,
					"@max":	32
				},
				"hasPersonNumber":	{
					"@opt":	[true, false]
				},
				"hasShiftInfo":	{
					"@opt":	[true, false]
				},
				"personNumber":	{
					"@min":	0,
					"@max":	1500
				},
				"shiftId":	{
					"@min":	1,
					"@max":	256
				},
				"shiftName":	{
					"@min":	1,
					"@max":	32
				},
				"shiftType":	{
					"@opt":	["normal", "manHours"]
				}
			}
		}
	}
}
```

```text
{
	"GroupSearchCap":	{
		"GroupSearchCond":	{
			"searchID":	{
				"@min":	1,
				"@max":	40
			},
			"maxResults":	{
				"@min":	1,
				"@max":	15
			},
			"searchType":	{
				"@opt":	["name", "all", "id"]
			},
			"groupName":	{
				"@min":	1,
				"@max":	32
			}
		},
		"GroupSearchResult":	{
			"numOfMatches":	{
				"@min":	0,
				"@max":	15
			},
			"totalMatches":	{
				"@min":	0,
				"@max":	128
			},
			"GroupInfo":	{
				"groupId":	{
					"@min":	1,
					"@max":	128
				},
				"groupName":	{
					"@min":	1,
					"@max":	32
				},
				"hasPersonNumber":	{
					"@opt":	[true, false]
				},
				"hasShiftInfo":	{
					"@opt":	[true, false]
				},
				"personNumber":	{
					"@min":	0,
					"@max":	1500
				},
				"shiftId":	{
					"@min":	1,
					"@max":	256
				},
				"shiftName":	{
					"@min":	1,
					"@max":	32
				},
				"shiftType":	{
					"@opt":	["normal", "manHours"]
				}
			}
		}
	}
}
```

## 27. `GET /ISAPI/AccessControl/PersonnelChannelDeviceInfo?format={value}`

- 观测次数：1
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "errorCode": "int",
  "errorMsg": "str",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

## 28. `GET /ISAPI/AccessControl/RemoteControl/door/capabilities`

- 观测次数：21
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}RemoteControlDoor": {
    "{http://www.isapi.org/ver20/XMLSchema}doorNo": "string",
    "{http://www.isapi.org/ver20/XMLSchema}cmd": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<RemoteControlDoor version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<doorNo min="1" max="1">
</doorNo>
<cmd opt="open,close,alwaysOpen,alwaysClose">
</cmd>
</RemoteControlDoor>

```

```text
<RemoteControlDoor version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<doorNo min="1" max="1">
</doorNo>
<cmd opt="open,close,alwaysOpen,alwaysClose">
</cmd>
</RemoteControlDoor>

```

```text
<RemoteControlDoor version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<doorNo min="1" max="1">
</doorNo>
<cmd opt="open,close,alwaysOpen,alwaysClose">
</cmd>
</RemoteControlDoor>

```

```text
<RemoteControlDoor version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<doorNo min="1" max="1">
</doorNo>
<cmd opt="open,close,alwaysOpen,alwaysClose">
</cmd>
</RemoteControlDoor>

```

## 29. `GET /ISAPI/AccessControl/UserAndRight/GetUserAvailablePw?format={value}&security={value}&iv=[REDACTED]`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "availablePw": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"availablePw":	"dd760cfe860b01b76a8eb1924734fdae"
}
```

## 30. `GET /ISAPI/AccessControl/UserAndRight/PwMgrParams?format={value}`

- 观测次数：2
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "pwMgrMode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"pwMgrMode":	"local"
}
```

```text
{
	"pwMgrMode":	"local"
}
```

## 31. `GET /ISAPI/AccessControl/UserAndRight/SearchVPCount?format={value}`

- 观测次数：7
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "errorCode": "int",
  "errorMsg": "str",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

## 32. `GET /ISAPI/AccessControl/UserInfo/Count?format={value}`

- 观测次数：12
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "UserInfoCount": {
    "bindCardUserNumber": "int",
    "bindFaceUserNumber": "int",
    "userNumber": "int"
  }
}
```

### 响应样例（已脱敏）

```text
{
	"UserInfoCount":	{
		"userNumber":	25,
		"bindFaceUserNumber":	25,
		"bindCardUserNumber":	1
	}
}
```

```text
{
	"UserInfoCount":	{
		"userNumber":	25,
		"bindFaceUserNumber":	25,
		"bindCardUserNumber":	1
	}
}
```

```text
{
	"UserInfoCount":	{
		"userNumber":	25,
		"bindFaceUserNumber":	25,
		"bindCardUserNumber":	1
	}
}
```

```text
{
	"UserInfoCount":	{
		"userNumber":	26,
		"bindFaceUserNumber":	25,
		"bindCardUserNumber":	1
	}
}
```

## 33. `GET /ISAPI/AccessControl/UserInfo/capabilities?format={value}`

- 观测次数：35
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "UserInfo": {
    "PersonInfoExtends": {
      "maxSize": "int",
      "value": {
        "@max": "int",
        "@min": "int"
      }
    },
    "RightPlan": {
      "doorNo": {
        "@max": "int",
        "@min": "int"
      },
      "maxPlanTemplate": "int",
      "maxSize": "int",
      "planTemplateNo": {
        "@max": "int",
        "@min": "int"
      }
    },
    "UserInfoDelCond": {
      "EmployeeNoList": {
        "employeeNo": {
          "@max": "int",
          "@min": "int"
        },
        "maxSize": "int"
      }
    },
    "UserInfoSearchCond": {
      "EmployeeNoList": {
        "employeeNo": {
          "@max": "int",
          "@min": "int"
        },
        "maxSize": "int"
      },
      "fuzzySearch": {
        "@max": "int",
        "@min": "int"
      },
      "groupIdList": {
        "@max": "int",
        "@min": "int",
        "@size": "int"
      },
      "hasCard": {
        "@opt": [
          "bool"
        ]
      },
      "hasFace": {
        "@opt": [
          "bool"
        ]
      },
      "isSupportNumOfCard": "bool",
      "isSupportNumOfFace": "bool",
      "maxResults": {
        "@max": "int",
        "@min": "int"
      }
    },
    "Valid": {
      "beginTime": {
        "@max": "int",
        "@min": "int"
      },
      "enable": "str",
      "endTime": {
        "@max": "int",
        "@min": "int"
      },
      "timeRangeBegin": "str",
      "timeRangeEnd": "str",
      "timeType": {
        "@opt": "str"
      }
    },
    "belongGroup": {
      "@max": "int",
      "@min": "int"
    },
    "closeDelayEnabled": "str",
    "doorRight": {
      "@max": "int",
      "@min": "int"
    },
    "employeeNo": {
      "@max": "int",
      "@min": "int"
    },
    "floorNumber": {
      "@max": "int",
      "@min": "int"
    },
    "gender": {
      "@opt": "str"
    },
    "groupId": {
      "@max": "int",
      "@min": "int"
    },
    "localAtndPlanTemplateId": {
      "@max": "int",
      "@min": "int"
    },
    "localPassword": {
      "@max": "int",
      "@min": "int"
    },
    "localUIRight": "str",
    "maxBelongGroup": "int",
    "maxOpenDoorTime": {
      "@max": "int",
      "@min": "int"
    },
    "maxRecordNum": "int",
    "maxRecordNumByLocalAttendance": "int",
    "name": {
      "@max": "int",
      "@min": "int"
    },
    "openDoorTime": {
      "@max": "int",
      "@min": "int"
    },
    "password": {
      "@max": "int",
      "@min": "int"
    },
    "purePwdVerifyEnable": "bool",
    "roomNumber": {
      "@max": "int",
      "@min": "int"
    },
    "supportFunction": {
      "@opt": "str"
    },
    "userType": {
      "@opt": "str"
    },
    "userVerifyMode": {
      "@opt": "str"
    }
  }
}
```

### 响应样例（已脱敏）

```text
{
	"UserInfo":	{
		"supportFunction":	{
			"@opt":	"post,delete,put,get,setUp"
		},
		"UserInfoSearchCond":	{
			"maxResults":	{
				"@min":	1,
				"@max":	30
			},
			"EmployeeNoList":	{
				"maxSize":	30,
				"employeeNo":	{
					"@min":	1,
					"@max":	32
				}
			},
			"fuzzySearch":	{
				"@min":	0,
				"@max":	128
			},
			"isSupportNumOfFace":	true,
			"isSupportNumOfCard":	true,
			"groupIdList":	{
				"@size":	1,
				"@min":	1,
				"@max":	128
			},
			"hasFace":	{
				"@opt":	[true, false]
			},
			"hasCard":	{
				"@opt":	[true, false]
			}
		},
		"UserInfoDelCond":	{
			"EmployeeNoList":	{
				"maxSize":	30,
				"employeeNo":	{
					"@min":	1,
					"@max":	32
				}
			}
		},
		"employeeNo":	{
			"@min":	1,
			"@max":	32
		},
		"name":	{
			"@min":	0,
			"@max":	128
		},
		"userType":	{
			"@opt":	"normal,visitor,blackList"
		},
		"closeDelayEnabled":	"true,false",
		"Valid":	{
			"enable":	"true,false",
			"beginTime":	{
				"@min":	1,
				"@max":	32
			},
			"endTime":	{
				"@min":	1,
				"@max":	32
			},
			"timeRangeBegin":	"2000-01-01T00:00:00",
			"timeRangeEnd":	"2037-12-31T23:59:59",
			"timeType":	{
				"@opt":	"local"
			}
		},
		"maxBelongGroup":	4,
		"belongGroup":	{
			"@min":	1,
			"@max":	32
		},
		"password":	{
			"@min":	4,
			"@max":	8
		},
		"localPassword":	{
			"@min":	4,
			"@max":	8
		},
		"doorRight":	{
			"@min":	1,
			"@max":	1
		},
		"RightPlan":	{
			"maxSize":	1,
			"doorNo":	{
				"@min":	1,
				"@max":	1
			},
			"maxPlanTemplate":	4,
			"planTemplateNo":	{
				"@min":	1,
				"@max":	255
			}
		},
		"maxOpenDoorTime":	{
			"@min":	0,
			"@max":	255
		},
		"openDoorTime":	{
			"@min":	0,
			"@max":	255
		},
		"roomNumber":	{
			"@min":	0,
			"@max":	99
		},
		"floorNumber":	{
			"@min":	0,
			"@max":	999
		},
		"localUIRight":	"true,false",
		"userVerifyMode":	{
			"@opt":	"cardAndPw,card,faceAndPw,faceAndCard,face,cardOrfaceOrPw,cardOrFace"
		},
		"maxRecordNum":	1500,
		"maxRecordNumByLocalAttendance":	1500,
		"gender":	{
			"@opt":	"male,female,unknown"
		},
		"purePwdVerifyEnable":	true,
		"PersonInfoExtends":	{
			"maxSize":	1,
			"value":	{
				"@min":	0,
				"@max":	64
			}
		},
		"groupId":	{
			"@min":	1,
			"@max":	128
		},
		"localAtndPlanTemplateId":	{
			"@min":	1,
			"@max":	128
		}
	}
}
```

```text
{
	"UserInfo":	{
		"supportFunction":	{
			"@opt":	"post,delete,put,get,setUp"
		},
		"UserInfoSearchCond":	{
			"maxResults":	{
				"@min":	1,
				"@max":	30
			},
			"EmployeeNoList":	{
				"maxSize":	30,
				"employeeNo":	{
					"@min":	1,
					"@max":	32
				}
			},
			"fuzzySearch":	{
				"@min":	0,
				"@max":	128
			},
			"isSupportNumOfFace":	true,
			"isSupportNumOfCard":	true,
			"groupIdList":	{
				"@size":	1,
				"@min":	1,
				"@max":	128
			},
			"hasFace":	{
				"@opt":	[true, false]
			},
			"hasCard":	{
				"@opt":	[true, false]
			}
		},
		"UserInfoDelCond":	{
			"EmployeeNoList":	{
				"maxSize":	30,
				"employeeNo":	{
					"@min":	1,
					"@max":	32
				}
			}
		},
		"employeeNo":	{
			"@min":	1,
			"@max":	32
		},
		"name":	{
			"@min":	0,
			"@max":	128
		},
		"userType":	{
			"@opt":	"normal,visitor,blackList"
		},
		"closeDelayEnabled":	"true,false",
		"Valid":	{
			"enable":	"true,false",
			"beginTime":	{
				"@min":	1,
				"@max":	32
			},
			"endTime":	{
				"@min":	1,
				"@max":	32
			},
			"timeRangeBegin":	"2000-01-01T00:00:00",
			"timeRangeEnd":	"2037-12-31T23:59:59",
			"timeType":	{
				"@opt":	"local"
			}
		},
		"maxBelongGroup":	4,
		"belongGroup":	{
			"@min":	1,
			"@max":	32
		},
		"password":	{
			"@min":	4,
			"@max":	8
		},
		"localPassword":	{
			"@min":	4,
			"@max":	8
		},
		"doorRight":	{
			"@min":	1,
			"@max":	1
		},
		"RightPlan":	{
			"maxSize":	1,
			"doorNo":	{
				"@min":	1,
				"@max":	1
			},
			"maxPlanTemplate":	4,
			"planTemplateNo":	{
				"@min":	1,
				"@max":	255
			}
		},
		"maxOpenDoorTime":	{
			"@min":	0,
			"@max":	255
		},
		"openDoorTime":	{
			"@min":	0,
			"@max":	255
		},
		"roomNumber":	{
			"@min":	0,
			"@max":	99
		},
		"floorNumber":	{
			"@min":	0,
			"@max":	999
		},
		"localUIRight":	"true,false",
		"userVerifyMode":	{
			"@opt":	"cardAndPw,card,faceAndPw,faceAndCard,face,cardOrfaceOrPw,cardOrFace"
		},
		"maxRecordNum":	1500,
		"maxRecordNumByLocalAttendance":	1500,
		"gender":	{
			"@opt":	"male,female,unknown"
		},
		"purePwdVerifyEnable":	true,
		"PersonInfoExtends":	{
			"maxSize":	1,
			"value":	{
				"@min":	0,
				"@max":	64
			}
		},
		"groupId":	{
			"@min":	1,
			"@max":	128
		},
		"localAtndPlanTemplateId":	{
			"@min":	1,
			"@max":	128
		}
	}
}
```

```text
{
	"UserInfo":	{
		"supportFunction":	{
			"@opt":	"post,delete,put,get,setUp"
		},
		"UserInfoSearchCond":	{
			"maxResults":	{
				"@min":	1,
				"@max":	30
			},
			"EmployeeNoList":	{
				"maxSize":	30,
				"employeeNo":	{
					"@min":	1,
					"@max":	32
				}
			},
			"fuzzySearch":	{
				"@min":	0,
				"@max":	128
			},
			"isSupportNumOfFace":	true,
			"isSupportNumOfCard":	true,
			"groupIdList":	{
				"@size":	1,
				"@min":	1,
				"@max":	128
			},
			"hasFace":	{
				"@opt":	[true, false]
			},
			"hasCard":	{
				"@opt":	[true, false]
			}
		},
		"UserInfoDelCond":	{
			"EmployeeNoList":	{
				"maxSize":	30,
				"employeeNo":	{
					"@min":	1,
					"@max":	32
				}
			}
		},
		"employeeNo":	{
			"@min":	1,
			"@max":	32
		},
		"name":	{
			"@min":	0,
			"@max":	128
		},
		"userType":	{
			"@opt":	"normal,visitor,blackList"
		},
		"closeDelayEnabled":	"true,false",
		"Valid":	{
			"enable":	"true,false",
			"beginTime":	{
				"@min":	1,
				"@max":	32
			},
			"endTime":	{
				"@min":	1,
				"@max":	32
			},
			"timeRangeBegin":	"2000-01-01T00:00:00",
			"timeRangeEnd":	"2037-12-31T23:59:59",
			"timeType":	{
				"@opt":	"local"
			}
		},
		"maxBelongGroup":	4,
		"belongGroup":	{
			"@min":	1,
			"@max":	32
		},
		"password":	{
			"@min":	4,
			"@max":	8
		},
		"localPassword":	{
			"@min":	4,
			"@max":	8
		},
		"doorRight":	{
			"@min":	1,
			"@max":	1
		},
		"RightPlan":	{
			"maxSize":	1,
			"doorNo":	{
				"@min":	1,
				"@max":	1
			},
			"maxPlanTemplate":	4,
			"planTemplateNo":	{
				"@min":	1,
				"@max":	255
			}
		},
		"maxOpenDoorTime":	{
			"@min":	0,
			"@max":	255
		},
		"openDoorTime":	{
			"@min":	0,
			"@max":	255
		},
		"roomNumber":	{
			"@min":	0,
			"@max":	99
		},
		"floorNumber":	{
			"@min":	0,
			"@max":	999
		},
		"localUIRight":	"true,false",
		"userVerifyMode":	{
			"@opt":	"cardAndPw,card,faceAndPw,faceAndCard,face,cardOrfaceOrPw,cardOrFace"
		},
		"maxRecordNum":	1500,
		"maxRecordNumByLocalAttendance":	1500,
		"gender":	{
			"@opt":	"male,female,unknown"
		},
		"purePwdVerifyEnable":	true,
		"PersonInfoExtends":	{
			"maxSize":	1,
			"value":	{
				"@min":	0,
				"@max":	64
			}
		},
		"groupId":	{
			"@min":	1,
			"@max":	128
		},
		"localAtndPlanTemplateId":	{
			"@min":	1,
			"@max":	128
		}
	}
}
```

```text
{
	"UserInfo":	{
		"supportFunction":	{
			"@opt":	"post,delete,put,get,setUp"
		},
		"UserInfoSearchCond":	{
			"maxResults":	{
				"@min":	1,
				"@max":	30
			},
			"EmployeeNoList":	{
				"maxSize":	30,
				"employeeNo":	{
					"@min":	1,
					"@max":	32
				}
			},
			"fuzzySearch":	{
				"@min":	0,
				"@max":	128
			},
			"isSupportNumOfFace":	true,
			"isSupportNumOfCard":	true,
			"groupIdList":	{
				"@size":	1,
				"@min":	1,
				"@max":	128
			},
			"hasFace":	{
				"@opt":	[true, false]
			},
			"hasCard":	{
				"@opt":	[true, false]
			}
		},
		"UserInfoDelCond":	{
			"EmployeeNoList":	{
				"maxSize":	30,
				"employeeNo":	{
					"@min":	1,
					"@max":	32
				}
			}
		},
		"employeeNo":	{
			"@min":	1,
			"@max":	32
		},
		"name":	{
			"@min":	0,
			"@max":	128
		},
		"userType":	{
			"@opt":	"normal,visitor,blackList"
		},
		"closeDelayEnabled":	"true,false",
		"Valid":	{
			"enable":	"true,false",
			"beginTime":	{
				"@min":	1,
				"@max":	32
			},
			"endTime":	{
				"@min":	1,
				"@max":	32
			},
			"timeRangeBegin":	"2000-01-01T00:00:00",
			"timeRangeEnd":	"2037-12-31T23:59:59",
			"timeType":	{
				"@opt":	"local"
			}
		},
		"maxBelongGroup":	4,
		"belongGroup":	{
			"@min":	1,
			"@max":	32
		},
		"password":	{
			"@min":	4,
			"@max":	8
		},
		"localPassword":	{
			"@min":	4,
			"@max":	8
		},
		"doorRight":	{
			"@min":	1,
			"@max":	1
		},
		"RightPlan":	{
			"maxSize":	1,
			"doorNo":	{
				"@min":	1,
				"@max":	1
			},
			"maxPlanTemplate":	4,
			"planTemplateNo":	{
				"@min":	1,
				"@max":	255
			}
		},
		"maxOpenDoorTime":	{
			"@min":	0,
			"@max":	255
		},
		"openDoorTime":	{
			"@min":	0,
			"@max":	255
		},
		"roomNumber":	{
			"@min":	0,
			"@max":	99
		},
		"floorNumber":	{
			"@min":	0,
			"@max":	999
		},
		"localUIRight":	"true,false",
		"userVerifyMode":	{
			"@opt":	"cardAndPw,card,faceAndPw,faceAndCard,face,cardOrfaceOrPw,cardOrFace"
		},
		"maxRecordNum":	1500,
		"maxRecordNumByLocalAttendance":	1500,
		"gender":	{
			"@opt":	"male,female,unknown"
		},
		"purePwdVerifyEnable":	true,
		"PersonInfoExtends":	{
			"maxSize":	1,
			"value":	{
				"@min":	0,
				"@max":	64
			}
		},
		"groupId":	{
			"@min":	1,
			"@max":	128
		},
		"localAtndPlanTemplateId":	{
			"@min":	1,
			"@max":	128
		}
	}
}
```

## 34. `GET /ISAPI/AccessControl/capabilities`

- 观测次数：27
- 响应状态码：200, 401
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}AccessControl": {
    "{http://www.isapi.org/ver20/XMLSchema}isSupportWiegandCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportModuleStatus": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportSNAPConfig": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportIdentityTerminal": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportM1CardEncryptCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportDeployInfo": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportSupplementLight": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportFaceCompareCond": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportRemoteControlDoor": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportUserInfo": "string",
    "{http://www.isapi.org/ver20/XMLSchema}EmployeeNoInfo": {
      "{http://www.isapi.org/ver20/XMLSchema}employeeNo": "string",
      "{http://www.isapi.org/ver20/XMLSchema}characterType": "string"
    },
    "{http://www.isapi.org/ver20/XMLSchema}isSupportCardInfo": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportFDLib": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportUserInfoDetailDelete": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportFingerPrintCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportFingerPrintDelete": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportDoorStatusWeekPlanCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportVerifyWeekPlanCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportCardRightWeekPlanCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportDoorStatusHolidayPlanCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportVerifyHolidayPlanCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportCardRightHolidayPlanCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportDoorStatusHolidayGroupCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportVerifyHolidayGroupCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportUserRightHolidayGroupCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportDoorStatusPlanTemplate": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportVerifyPlanTemplate": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportUserRightPlanTemplate": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportDoorStatusPlan": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportCardReaderPlan": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportClearPlansCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportEventCardLinkageCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportClearEventCardLinkageCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportAcsEvent": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportAcsEventTotalNum": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportEventOptimizationCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportAcsWorkStatus": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportDoorCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportCardReaderCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportAcsCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportMaskDetection": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportGroupCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportClearGroupCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportMultiCardCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportAntiSneakCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportCardReaderAntiSneakCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportClearAntiSneakCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportClearAntiSneak": "string",
    "{http://www.isapi.org/ver20/XMLSchema}FactoryReset": {
      "{http://www.isapi.org/ver20/XMLSchema}isSupportFactoryReset": "string",
      "{http://www.isapi.org/ver20/XMLSchema}mode": "string"
    },
    "{http://www.isapi.org/ver20/XMLSchema}isSupportCaptureFace": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportCaptureInfraredFace": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportFaceRecognizeMode": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportCaptureCardInfo": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportNFCCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportRFCardCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportTTSText": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportMaintenanceDataExport": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportLockTypeCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportAsyncImportDatas": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportAsyncImportPic": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportEncryption": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportFingerDataEncryption": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportClearPictureCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportEventStorageCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportCardVerificationRule": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportUserAndRightShow": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportAddCustomAudio": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportDeleteCustomAudio": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportSearchCustomAudio": "string",
    "{http://www.isapi.org/ver20/XMLSchema}LocalAttendanceCap": {
      "{http://www.isapi.org/ver20/XMLSchema}isSupportGroupSearch": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportGroup": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportRule": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportShiftSearch": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportShift": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportHolidayPlanSearch": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportHolidayPlan": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportHolidayGroupSearch": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportHolidayGroup": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportWeekPlanSearch": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportWeekPlan": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportPlanTemplateSearch": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportPlanTemplate": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportGroupShiftSearch": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportGroupShift": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportLocalAttendanceRule": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportPersonalStatisticalData": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportPersonalAttendanceDetails": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportSearchSummarySheet": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportSearchAbnormallySheet": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportSearchCardSheet": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportSearchRecordSheet": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportGroupStatisticalData": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportUserBasicData": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportGroupAttendanceDetails": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportSearchPersonShiftOverview": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportEmployeeRecordOverview": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportShowInfo": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportSynExportReport": "string",
      "{http://www.isapi.org/ver20/XMLSchema}dataTimeRange": "string"
    },
    "{http://www.isapi.org/ver20/XMLSchema}isSupportCustomPrompt": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportSearchModelFailRecord": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportCheckEngineeringModeSecurityCode": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportReaderEngineeringModeParams": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportLocalAttendanceBasicParam": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportPwMgrParams": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportGetUserAvailablePw": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportUserAvailablePwQueryAcknowledgment": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportUnlockAntiAttack": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<AccessControl version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema"><isSupportWiegandCfg>true</isSupportWiegandCfg><isSupportModuleStatus>true</isSupportModuleStatus><isSupportSNAPConfig>true</isSupportSNAPConfig><isSupportIdentityTerminal>true</isSupportIdentityTerminal><isSupportM1CardEncryptCfg>true</isSupportM1CardEncryptCfg><isSupportDeployInfo>true</isSupportDeployInfo><isSupportSupplementLight>true</isSupportSupplementLight><isSupportFaceCompareCond>true</isSupportFaceCompareCond><isSupportRemoteControlDoor>true</isSupportRemoteControlDoor><isSupportUserInfo>true</isSupportUserInfo><EmployeeNoInfo><employeeNo min="1" max="32"></employeeNo><characterType opt="any"></characterType></EmployeeNoInfo><isSupportCardInfo>true</isSupportCardInfo><isSupportFDLib>true</isSupportFDLib><isSupportUserInfoDetailDelete>true</isSupportUserInfoDetailDelete><isSupportFingerPrintCfg>true</isSupportFingerPrintCfg><isSupportFingerPrintDelete>true</isSupportFingerPrintDelete><isSupportDoorStatusWeekPlanCfg>true</isSupportDoorStatusWeekPlanCfg><isSupportVerifyWeekPlanCfg>true</isSupportVerifyWeekPlanCfg><isSupportCardRightWeekPlanCfg>true</isSupportCardRightWeekPlanCfg><isSupportDoorStatusHolidayPlanCfg>true</isSupportDoorStatusHolidayPlanCfg><isSupportVerifyHolidayPlanCfg>true</isSupportVerifyHolidayPlanCfg><isSupportCardRightHolidayPlanCfg>true</isSupportCardRightHolidayPlanCfg><isSupportDoorStatusHolidayGroupCfg>true</isSupportDoorStatusHolidayGroupCfg><isSupportVerifyHolidayGroupCfg>true</isSupportVerifyHolidayGroupCfg><isSupportUserRightHolidayGroupCfg>true</isSupportUserRightHolidayGroupCfg><isSupportDoorStatusPlanTemplate>true</isSupportDoorStatusPlanTemplate><isSupportVerifyPlanTemplate>true</isSupportVerifyPlanTemplate><isSupportUserRightPlanTemplate>true</isSupportUserRightPlanTemplate><isSupportDoorStatusPlan>true</isSupportDoorStatusPlan><isSupportCardReaderPlan>true</isSupportCardReaderPlan><isSupportClearPlansCfg>true</isSupportClearPlansCfg><isSupportEventCardLinkageCfg>true</isSupportEventCardLinkageCfg><isSupportClearEventCardLinkageCfg>true</isSupportClearEventCardLinkageCfg><isSupportAcsEvent>true</isSupportAcsEvent><isSupportAcsEventTotalNum>true</isSupportAcsEventTotalNum><isSupportEventOptimizationCfg>true</isSupportEventOptimizationCfg><isSupportAcsWorkStatus>true</isSupportAcsWorkStatus><isSupportDoorCfg>true</isSupportDoorCfg><isSupportCardReaderCfg>true</isSupportCardReaderCfg><isSupportAcsCfg>true</isSupportAcsCfg><isSupportMaskDetection>true</isSupportMaskDetection><isSupportGroupCfg>true</isSupportGroupCfg><isSupportClearGroupCfg>true</isSupportClearGroupCfg><isSupportMultiCardCfg>true</isSupportMultiCardCfg><isSupportAntiSneakCfg>true</isSupportAntiSneakCfg><isSupportCardReaderAntiSneakCfg>true</isSupportCardReaderAntiSneakCfg><isSupportClearAntiSneakCfg>true</isSupportClearAntiSneakCfg><isSupportClearAntiSneak>true</isSupportClearAntiSneak><FactoryReset><isSupportFactoryReset>true</isSupportFactoryReset><mode opt="full,basic,part"></mode></FactoryReset><isSupportCaptureFace>true</isSupportCaptureFace><isSupportCaptureInfraredFace>true</isSupportCaptureInfraredFace><isSupportFaceRecognizeMode>true</isSupportFaceRecognizeMode><isSupportCaptureCardInfo>true</isSupportCaptureCardInfo><isSupportNFCCfg>true</isSupportNFCCfg><isSupportRFCardCfg>true</isSupportRFCardCfg><isSupportTTSText>true</isSupportTTSText><isSupportMaintenanceDataExport>true</isSupportMaintenanceDataExport><isSupportLockTypeCfg>true</isSupportLockTypeCfg><isSupportAsyncImportDatas>true</isSupportAsyncImportDatas><isSupportAsyncImportPic>true</isSupportAsyncImportPic><isSupportEncryption>true</isSupportEncryption><isSupportFingerDataEncryption>true</isSupportFingerDataEncryption><isSupportClearPictureCfg>true</isSupportClearPictureCfg><isSupportEventStorageCfg>true</isSupportEventStorageCfg><isSupportCardVerificationRule>true</isSupportCardVerificationRule><isSupportUserAndRightShow>true</isSupportUserAndRightShow><isSupportAddCustomAudio>true</isSupportAddCustomAudio><isSupportDeleteCustomAudio>true</isSupportDeleteCustomAudio><isSupportSearchCustomAudio>true</isSupportSearchCustomAudio><LocalAttendanceCap><isSupportGroupSearch>true</isSupportGroupSearch><isSupportGroup>true</isSupportGroup><isSupportRule>true</isSupportRule><isSupportShiftSearch>true</isSupportShiftSearch><isSupportShift>true</isSupportShift><isSupportHolidayPlanSearch>true</isSupportHolidayPlanSearch><isSupportHolidayPlan>true</isSupportHolidayPlan><isSupportHolidayGroupSearch>true</isSupportHolidayGroupSearch><isSupportHolidayGroup>true</isSupportHolidayGroup><isSupportWeekPlanSearch>true</isSupportWeekPlanSearch><isSupportWeekPlan>true</isSupportWeekPlan><isSupportPlanTemplateSearch>true</isSupportPlanTemplateSearch><isSupportPlanTemplate>true</isSupportPlanTemplate><isSupportGroupShiftSearch>true</isSupportGroupShiftSearch><isSupportGroupShift>true</isSupportGroupShift><isSupportLocalAttendanceRule>true</isSupportLocalAttendanceRule><isSupportPersonalStatisticalData>true</isSupportPersonalStatisticalData><isSupportPersonalAttendanceDetails>true</isSupportPersonalAttendanceDetails><isSupportSearchSummarySheet>true</isSupportSearchSummarySheet><isSupportSearchAbnormallySheet>true</isSupportSearchAbnormallySheet><isSupportSearchCardSheet>true</isSupportSearchCardSheet><isSupportSearchRecordSheet>true</isSupportSearchRecordSheet><isSupportGroupStatisticalData>true</isSupportGroupStatisticalData><isSupportUserBasicData>false</isSupportUserBasicData><isSupportGroupAttendanceDetails>true</isSupportGroupAttendanceDetails><isSupportSearchPersonShiftOverview>true</isSupportSearchPersonShiftOverview><isSupportEmployeeRecordOverview>true</isSupportEmployeeRecordOverview><isSupportShowInfo>true</isSupportShowInfo><isSupportSynExportReport>true</isSupportSynExportReport><dataTimeRange>62</dataTimeRange></LocalAttendanceCap><isSupportCustomPrompt>true</isSupportCustomPrompt><isSupportSearchModelFailRecord>true</isSupportSearchModelFailRecord><isSupportCheckEngineeringModeSecurityCode>true</isSupportCheckEngineeringModeSecurityCode><isSupportReaderEngineeringModeParams>true</isSupportReaderEngineeringModeParams><isSupportLocalAttendanceBasicParam>true</isSupportLocalAttendanceBasicParam><isSupportPwMgrParams>true</isSupportPwMgrParams><isSupportGetUserAvailablePw>true</isSupportGetUserAvailablePw><isSupportUserAvailablePwQueryAcknowledgment>true</isSupportUserAvailablePwQueryAcknowledgment><isSupportUnlockAntiAttack>true</isSupportUnlockAntiAttack></AccessControl>

```

```text
<AccessControl version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema"><isSupportWiegandCfg>true</isSupportWiegandCfg><isSupportModuleStatus>true</isSupportModuleStatus><isSupportSNAPConfig>true</isSupportSNAPConfig><isSupportIdentityTerminal>true</isSupportIdentityTerminal><isSupportM1CardEncryptCfg>true</isSupportM1CardEncryptCfg><isSupportDeployInfo>true</isSupportDeployInfo><isSupportSupplementLight>true</isSupportSupplementLight><isSupportFaceCompareCond>true</isSupportFaceCompareCond><isSupportRemoteControlDoor>true</isSupportRemoteControlDoor><isSupportUserInfo>true</isSupportUserInfo><EmployeeNoInfo><employeeNo min="1" max="32"></employeeNo><characterType opt="any"></characterType></EmployeeNoInfo><isSupportCardInfo>true</isSupportCardInfo><isSupportFDLib>true</isSupportFDLib><isSupportUserInfoDetailDelete>true</isSupportUserInfoDetailDelete><isSupportFingerPrintCfg>true</isSupportFingerPrintCfg><isSupportFingerPrintDelete>true</isSupportFingerPrintDelete><isSupportDoorStatusWeekPlanCfg>true</isSupportDoorStatusWeekPlanCfg><isSupportVerifyWeekPlanCfg>true</isSupportVerifyWeekPlanCfg><isSupportCardRightWeekPlanCfg>true</isSupportCardRightWeekPlanCfg><isSupportDoorStatusHolidayPlanCfg>true</isSupportDoorStatusHolidayPlanCfg><isSupportVerifyHolidayPlanCfg>true</isSupportVerifyHolidayPlanCfg><isSupportCardRightHolidayPlanCfg>true</isSupportCardRightHolidayPlanCfg><isSupportDoorStatusHolidayGroupCfg>true</isSupportDoorStatusHolidayGroupCfg><isSupportVerifyHolidayGroupCfg>true</isSupportVerifyHolidayGroupCfg><isSupportUserRightHolidayGroupCfg>true</isSupportUserRightHolidayGroupCfg><isSupportDoorStatusPlanTemplate>true</isSupportDoorStatusPlanTemplate><isSupportVerifyPlanTemplate>true</isSupportVerifyPlanTemplate><isSupportUserRightPlanTemplate>true</isSupportUserRightPlanTemplate><isSupportDoorStatusPlan>true</isSupportDoorStatusPlan><isSupportCardReaderPlan>true</isSupportCardReaderPlan><isSupportClearPlansCfg>true</isSupportClearPlansCfg><isSupportEventCardLinkageCfg>true</isSupportEventCardLinkageCfg><isSupportClearEventCardLinkageCfg>true</isSupportClearEventCardLinkageCfg><isSupportAcsEvent>true</isSupportAcsEvent><isSupportAcsEventTotalNum>true</isSupportAcsEventTotalNum><isSupportEventOptimizationCfg>true</isSupportEventOptimizationCfg><isSupportAcsWorkStatus>true</isSupportAcsWorkStatus><isSupportDoorCfg>true</isSupportDoorCfg><isSupportCardReaderCfg>true</isSupportCardReaderCfg><isSupportAcsCfg>true</isSupportAcsCfg><isSupportMaskDetection>true</isSupportMaskDetection><isSupportGroupCfg>true</isSupportGroupCfg><isSupportClearGroupCfg>true</isSupportClearGroupCfg><isSupportMultiCardCfg>true</isSupportMultiCardCfg><isSupportAntiSneakCfg>true</isSupportAntiSneakCfg><isSupportCardReaderAntiSneakCfg>true</isSupportCardReaderAntiSneakCfg><isSupportClearAntiSneakCfg>true</isSupportClearAntiSneakCfg><isSupportClearAntiSneak>true</isSupportClearAntiSneak><FactoryReset><isSupportFactoryReset>true</isSupportFactoryReset><mode opt="full,basic,part"></mode></FactoryReset><isSupportCaptureFace>true</isSupportCaptureFace><isSupportCaptureInfraredFace>true</isSupportCaptureInfraredFace><isSupportFaceRecognizeMode>true</isSupportFaceRecognizeMode><isSupportCaptureCardInfo>true</isSupportCaptureCardInfo><isSupportNFCCfg>true</isSupportNFCCfg><isSupportRFCardCfg>true</isSupportRFCardCfg><isSupportTTSText>true</isSupportTTSText><isSupportMaintenanceDataExport>true</isSupportMaintenanceDataExport><isSupportLockTypeCfg>true</isSupportLockTypeCfg><isSupportAsyncImportDatas>true</isSupportAsyncImportDatas><isSupportAsyncImportPic>true</isSupportAsyncImportPic><isSupportEncryption>true</isSupportEncryption><isSupportFingerDataEncryption>true</isSupportFingerDataEncryption><isSupportClearPictureCfg>true</isSupportClearPictureCfg><isSupportEventStorageCfg>true</isSupportEventStorageCfg><isSupportCardVerificationRule>true</isSupportCardVerificationRule><isSupportUserAndRightShow>true</isSupportUserAndRightShow><isSupportAddCustomAudio>true</isSupportAddCustomAudio><isSupportDeleteCustomAudio>true</isSupportDeleteCustomAudio><isSupportSearchCustomAudio>true</isSupportSearchCustomAudio><LocalAttendanceCap><isSupportGroupSearch>true</isSupportGroupSearch><isSupportGroup>true</isSupportGroup><isSupportRule>true</isSupportRule><isSupportShiftSearch>true</isSupportShiftSearch><isSupportShift>true</isSupportShift><isSupportHolidayPlanSearch>true</isSupportHolidayPlanSearch><isSupportHolidayPlan>true</isSupportHolidayPlan><isSupportHolidayGroupSearch>true</isSupportHolidayGroupSearch><isSupportHolidayGroup>true</isSupportHolidayGroup><isSupportWeekPlanSearch>true</isSupportWeekPlanSearch><isSupportWeekPlan>true</isSupportWeekPlan><isSupportPlanTemplateSearch>true</isSupportPlanTemplateSearch><isSupportPlanTemplate>true</isSupportPlanTemplate><isSupportGroupShiftSearch>true</isSupportGroupShiftSearch><isSupportGroupShift>true</isSupportGroupShift><isSupportLocalAttendanceRule>true</isSupportLocalAttendanceRule><isSupportPersonalStatisticalData>true</isSupportPersonalStatisticalData><isSupportPersonalAttendanceDetails>true</isSupportPersonalAttendanceDetails><isSupportSearchSummarySheet>true</isSupportSearchSummarySheet><isSupportSearchAbnormallySheet>true</isSupportSearchAbnormallySheet><isSupportSearchCardSheet>true</isSupportSearchCardSheet><isSupportSearchRecordSheet>true</isSupportSearchRecordSheet><isSupportGroupStatisticalData>true</isSupportGroupStatisticalData><isSupportUserBasicData>false</isSupportUserBasicData><isSupportGroupAttendanceDetails>true</isSupportGroupAttendanceDetails><isSupportSearchPersonShiftOverview>true</isSupportSearchPersonShiftOverview><isSupportEmployeeRecordOverview>true</isSupportEmployeeRecordOverview><isSupportShowInfo>true</isSupportShowInfo><isSupportSynExportReport>true</isSupportSynExportReport><dataTimeRange>62</dataTimeRange></LocalAttendanceCap><isSupportCustomPrompt>true</isSupportCustomPrompt><isSupportSearchModelFailRecord>true</isSupportSearchModelFailRecord><isSupportCheckEngineeringModeSecurityCode>true</isSupportCheckEngineeringModeSecurityCode><isSupportReaderEngineeringModeParams>true</isSupportReaderEngineeringModeParams><isSupportLocalAttendanceBasicParam>true</isSupportLocalAttendanceBasicParam><isSupportPwMgrParams>true</isSupportPwMgrParams><isSupportGetUserAvailablePw>true</isSupportGetUserAvailablePw><isSupportUserAvailablePwQueryAcknowledgment>true</isSupportUserAvailablePwQueryAcknowledgment><isSupportUnlockAntiAttack>true</isSupportUnlockAntiAttack></AccessControl>

```

```text
<AccessControl version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema"><isSupportWiegandCfg>true</isSupportWiegandCfg><isSupportModuleStatus>true</isSupportModuleStatus><isSupportSNAPConfig>true</isSupportSNAPConfig><isSupportIdentityTerminal>true</isSupportIdentityTerminal><isSupportM1CardEncryptCfg>true</isSupportM1CardEncryptCfg><isSupportDeployInfo>true</isSupportDeployInfo><isSupportSupplementLight>true</isSupportSupplementLight><isSupportFaceCompareCond>true</isSupportFaceCompareCond><isSupportRemoteControlDoor>true</isSupportRemoteControlDoor><isSupportUserInfo>true</isSupportUserInfo><EmployeeNoInfo><employeeNo min="1" max="32"></employeeNo><characterType opt="any"></characterType></EmployeeNoInfo><isSupportCardInfo>true</isSupportCardInfo><isSupportFDLib>true</isSupportFDLib><isSupportUserInfoDetailDelete>true</isSupportUserInfoDetailDelete><isSupportFingerPrintCfg>true</isSupportFingerPrintCfg><isSupportFingerPrintDelete>true</isSupportFingerPrintDelete><isSupportDoorStatusWeekPlanCfg>true</isSupportDoorStatusWeekPlanCfg><isSupportVerifyWeekPlanCfg>true</isSupportVerifyWeekPlanCfg><isSupportCardRightWeekPlanCfg>true</isSupportCardRightWeekPlanCfg><isSupportDoorStatusHolidayPlanCfg>true</isSupportDoorStatusHolidayPlanCfg><isSupportVerifyHolidayPlanCfg>true</isSupportVerifyHolidayPlanCfg><isSupportCardRightHolidayPlanCfg>true</isSupportCardRightHolidayPlanCfg><isSupportDoorStatusHolidayGroupCfg>true</isSupportDoorStatusHolidayGroupCfg><isSupportVerifyHolidayGroupCfg>true</isSupportVerifyHolidayGroupCfg><isSupportUserRightHolidayGroupCfg>true</isSupportUserRightHolidayGroupCfg><isSupportDoorStatusPlanTemplate>true</isSupportDoorStatusPlanTemplate><isSupportVerifyPlanTemplate>true</isSupportVerifyPlanTemplate><isSupportUserRightPlanTemplate>true</isSupportUserRightPlanTemplate><isSupportDoorStatusPlan>true</isSupportDoorStatusPlan><isSupportCardReaderPlan>true</isSupportCardReaderPlan><isSupportClearPlansCfg>true</isSupportClearPlansCfg><isSupportEventCardLinkageCfg>true</isSupportEventCardLinkageCfg><isSupportClearEventCardLinkageCfg>true</isSupportClearEventCardLinkageCfg><isSupportAcsEvent>true</isSupportAcsEvent><isSupportAcsEventTotalNum>true</isSupportAcsEventTotalNum><isSupportEventOptimizationCfg>true</isSupportEventOptimizationCfg><isSupportAcsWorkStatus>true</isSupportAcsWorkStatus><isSupportDoorCfg>true</isSupportDoorCfg><isSupportCardReaderCfg>true</isSupportCardReaderCfg><isSupportAcsCfg>true</isSupportAcsCfg><isSupportMaskDetection>true</isSupportMaskDetection><isSupportGroupCfg>true</isSupportGroupCfg><isSupportClearGroupCfg>true</isSupportClearGroupCfg><isSupportMultiCardCfg>true</isSupportMultiCardCfg><isSupportAntiSneakCfg>true</isSupportAntiSneakCfg><isSupportCardReaderAntiSneakCfg>true</isSupportCardReaderAntiSneakCfg><isSupportClearAntiSneakCfg>true</isSupportClearAntiSneakCfg><isSupportClearAntiSneak>true</isSupportClearAntiSneak><FactoryReset><isSupportFactoryReset>true</isSupportFactoryReset><mode opt="full,basic,part"></mode></FactoryReset><isSupportCaptureFace>true</isSupportCaptureFace><isSupportCaptureInfraredFace>true</isSupportCaptureInfraredFace><isSupportFaceRecognizeMode>true</isSupportFaceRecognizeMode><isSupportCaptureCardInfo>true</isSupportCaptureCardInfo><isSupportNFCCfg>true</isSupportNFCCfg><isSupportRFCardCfg>true</isSupportRFCardCfg><isSupportTTSText>true</isSupportTTSText><isSupportMaintenanceDataExport>true</isSupportMaintenanceDataExport><isSupportLockTypeCfg>true</isSupportLockTypeCfg><isSupportAsyncImportDatas>true</isSupportAsyncImportDatas><isSupportAsyncImportPic>true</isSupportAsyncImportPic><isSupportEncryption>true</isSupportEncryption><isSupportFingerDataEncryption>true</isSupportFingerDataEncryption><isSupportClearPictureCfg>true</isSupportClearPictureCfg><isSupportEventStorageCfg>true</isSupportEventStorageCfg><isSupportCardVerificationRule>true</isSupportCardVerificationRule><isSupportUserAndRightShow>true</isSupportUserAndRightShow><isSupportAddCustomAudio>true</isSupportAddCustomAudio><isSupportDeleteCustomAudio>true</isSupportDeleteCustomAudio><isSupportSearchCustomAudio>true</isSupportSearchCustomAudio><LocalAttendanceCap><isSupportGroupSearch>true</isSupportGroupSearch><isSupportGroup>true</isSupportGroup><isSupportRule>true</isSupportRule><isSupportShiftSearch>true</isSupportShiftSearch><isSupportShift>true</isSupportShift><isSupportHolidayPlanSearch>true</isSupportHolidayPlanSearch><isSupportHolidayPlan>true</isSupportHolidayPlan><isSupportHolidayGroupSearch>true</isSupportHolidayGroupSearch><isSupportHolidayGroup>true</isSupportHolidayGroup><isSupportWeekPlanSearch>true</isSupportWeekPlanSearch><isSupportWeekPlan>true</isSupportWeekPlan><isSupportPlanTemplateSearch>true</isSupportPlanTemplateSearch><isSupportPlanTemplate>true</isSupportPlanTemplate><isSupportGroupShiftSearch>true</isSupportGroupShiftSearch><isSupportGroupShift>true</isSupportGroupShift><isSupportLocalAttendanceRule>true</isSupportLocalAttendanceRule><isSupportPersonalStatisticalData>true</isSupportPersonalStatisticalData><isSupportPersonalAttendanceDetails>true</isSupportPersonalAttendanceDetails><isSupportSearchSummarySheet>true</isSupportSearchSummarySheet><isSupportSearchAbnormallySheet>true</isSupportSearchAbnormallySheet><isSupportSearchCardSheet>true</isSupportSearchCardSheet><isSupportSearchRecordSheet>true</isSupportSearchRecordSheet><isSupportGroupStatisticalData>true</isSupportGroupStatisticalData><isSupportUserBasicData>false</isSupportUserBasicData><isSupportGroupAttendanceDetails>true</isSupportGroupAttendanceDetails><isSupportSearchPersonShiftOverview>true</isSupportSearchPersonShiftOverview><isSupportEmployeeRecordOverview>true</isSupportEmployeeRecordOverview><isSupportShowInfo>true</isSupportShowInfo><isSupportSynExportReport>true</isSupportSynExportReport><dataTimeRange>62</dataTimeRange></LocalAttendanceCap><isSupportCustomPrompt>true</isSupportCustomPrompt><isSupportSearchModelFailRecord>true</isSupportSearchModelFailRecord><isSupportCheckEngineeringModeSecurityCode>true</isSupportCheckEngineeringModeSecurityCode><isSupportReaderEngineeringModeParams>true</isSupportReaderEngineeringModeParams><isSupportLocalAttendanceBasicParam>true</isSupportLocalAttendanceBasicParam><isSupportPwMgrParams>true</isSupportPwMgrParams><isSupportGetUserAvailablePw>true</isSupportGetUserAvailablePw><isSupportUserAvailablePwQueryAcknowledgment>true</isSupportUserAvailablePwQueryAcknowledgment><isSupportUnlockAntiAttack>true</isSupportUnlockAntiAttack></AccessControl>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>invalidOperation</subStatusCode>
<errorCode>1073741830</errorCode>
<errorMsg>invalidOperation</errorMsg>
</ResponseStatus>

```

## 35. `GET /ISAPI/AccessControl/personnelChannelPicture/capabilities?format={value}`

- 观测次数：1
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "errorCode": "int",
  "errorMsg": "str",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

## 36. `GET /ISAPI/Consume/capabilities?format={value}`

- 观测次数：14
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "errorCode": "int",
  "errorMsg": "str",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

## 37. `GET /ISAPI/Consume/transactionRecordEvent/capabilities?format={value}`

- 观测次数：1
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "errorCode": "int",
  "errorMsg": "str",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

## 38. `GET /ISAPI/ContentMgmt/DeviceMgmt/addDevice/capabilities?format={value}`

- 观测次数：7
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "errorCode": "int",
  "errorMsg": "str",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

## 39. `GET /ISAPI/ContentMgmt/InputProxy/channels/status?security={value}&iv=[REDACTED]`

- 观测次数：22
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.hikvision.com/ver10/XMLSchema}ResponseStatus": {
    "{http://www.hikvision.com/ver10/XMLSchema}requestURL": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusString": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}subStatusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorMsg": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

## 40. `GET /ISAPI/ContentMgmt/ZeroVideo/channels`

- 观测次数：16
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.hikvision.com/ver10/XMLSchema}ResponseStatus": {
    "{http://www.hikvision.com/ver10/XMLSchema}requestURL": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusString": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}subStatusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorMsg": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

## 41. `GET /ISAPI/ContentMgmt/search/capabilities`

- 观测次数：6
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.hikvision.com/ver10/XMLSchema}ResponseStatus": {
    "{http://www.hikvision.com/ver10/XMLSchema}requestURL": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusString": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}subStatusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorMsg": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

## 42. `GET /ISAPI/Event/notification/httpHosts/capabilities`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}HttpHostNotificationCap": {
    "{http://www.isapi.org/ver20/XMLSchema}hostNumber": "string",
    "{http://www.isapi.org/ver20/XMLSchema}urlLen": "string",
    "{http://www.isapi.org/ver20/XMLSchema}protocolType": "string",
    "{http://www.isapi.org/ver20/XMLSchema}addressingFormatType": "string",
    "{http://www.isapi.org/ver20/XMLSchema}hostName": "string",
    "{http://www.isapi.org/ver20/XMLSchema}ipAddress": "string",
    "{http://www.isapi.org/ver20/XMLSchema}portNo": "string",
    "{http://www.isapi.org/ver20/XMLSchema}userNameLen": "string",
    "{http://www.isapi.org/ver20/XMLSchema}passwordLen": "string",
    "{http://www.isapi.org/ver20/XMLSchema}httpAuthenticationMethod": "string",
    "{http://www.isapi.org/ver20/XMLSchema}SubscribeEventCap": {
      "{http://www.isapi.org/ver20/XMLSchema}heartbeat": "string",
      "{http://www.isapi.org/ver20/XMLSchema}eventMode": "string",
      "{http://www.isapi.org/ver20/XMLSchema}EventList": {
        "{http://www.isapi.org/ver20/XMLSchema}Event": {
          "{http://www.isapi.org/ver20/XMLSchema}type": "string",
          "{http://www.isapi.org/ver20/XMLSchema}minorAlarm": "string",
          "{http://www.isapi.org/ver20/XMLSchema}minorException": "string",
          "{http://www.isapi.org/ver20/XMLSchema}minorOperation": "string",
          "{http://www.isapi.org/ver20/XMLSchema}minorEvent": "string"
        }
      }
    }
  }
}
```

### 响应样例（已脱敏）

```text
<HttpHostNotificationCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<hostNumber>2</hostNumber>
<urlLen max="128"/>
<protocolType opt="HTTP,HTTPS,EHome"/>
<addressingFormatType opt="ipaddress,hostname"/>
<hostName/>
<ipAddress opt="ipv4"/>
<portNo min="0" max="65535"/>
<userNameLen min="1" max="32"/>
<passwordLen min="8" max="16"/>
<httpAuthenticationMethod opt="MD5digest,none,basic"/>
<SubscribeEventCap>
<heartbeat min="1" max="30"/>
<eventMode opt="all,list"/>
<EventList>
<Event>
<type>AccessControllerEvent</type>
<minorAlarm opt="0x404,0x405,0x40a,0x40b,0x40c,0x40d,0x40e,0x406,0x407,0x40f,0x410"/>
<minorException opt="0x26,0x27,0x400,0x407,0x408,0x423,0x424,0x428,0x429,0x409,0x40a,0x40f,0x410,0x41d,0x41e,0x426,0x427"/>
<minorOperation opt="0x50,0x5a,0x5d,0x5e,0x70,0x71,0x76,0x77,0x79,0x7a,0x7b,0x7e,0x86,0x87,0xf0,0xf1,0x137,0x138,0x400,0x401,0x402,0x403,0x404,0x405,0x406,0x407,0x40a,0x40b,0x40c,0x40e,0x419,0x41a,0x421,0x422,0x42f,0x430,0x431,0x432,0x433,0x2601,0x41f,0x420"/>
<minorEvent opt="0x1,0x6,0x7,0x8,0x9,0xa,0xb,0xc,0xd,0xe,0xf,0x10,0x11,0x12,0x13,0x14,0x15,0x16,0x17,0x18,0x19,0x1a,0x1b,0x1c,0x1f,0x20,0x21,0x22,0x23,0x24,0x25,0x26,0x27,0x31,0x4b,0x4c,0x50,0x68,0x74,0x75,0x82,0x84,0x8e,0x97,0x98,0x9b,0xa4,0xc1,0xd0,0x2,0x3,0x4,0x5,0x28,0x29,0x2a,0x2b,0x2c,0x2d,0x2e,0x2f,0x30,0x36,0x37,0x38,0x39,0x3a,0x3b,0x3c,0x3d,0x3e,0x3f,0x40,0x41,0x42,0x43,0x44,0x99,0x9a,0xa8,0x25,0x33,0xa2,0xa9,0x77,0xa3,0xaa,0xb5"/>
</Event>
</EventList>
</SubscribeEventCap>
</HttpHostNotificationCap>

```

## 43. `GET /ISAPI/Image/channels`

- 观测次数：26
- 响应状态码：200, 401
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}ImageChannellist": {
    "{http://www.isapi.org/ver20/XMLSchema}ImageChannel": [
      {
        "{http://www.isapi.org/ver20/XMLSchema}id": "string",
        "{http://www.isapi.org/ver20/XMLSchema}enabled": "string",
        "{http://www.isapi.org/ver20/XMLSchema}videoInputID": "string",
        "{http://www.isapi.org/ver20/XMLSchema}WDR": {
          "{http://www.isapi.org/ver20/XMLSchema}mode": "string"
        },
        "{http://www.isapi.org/ver20/XMLSchema}Sharpness": {
          "{http://www.isapi.org/ver20/XMLSchema}SharpnessLevel": "string"
        },
        "{http://www.isapi.org/ver20/XMLSchema}powerLineFrequency": {
          "{http://www.isapi.org/ver20/XMLSchema}powerLineFrequencyMode": "string"
        },
        "{http://www.isapi.org/ver20/XMLSchema}Color": {
          "{http://www.isapi.org/ver20/XMLSchema}brightnessLevel": "string",
          "{http://www.isapi.org/ver20/XMLSchema}contrastLevel": "string",
          "{http://www.isapi.org/ver20/XMLSchema}saturationLevel": "string"
        }
      }
    ]
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<ImageChannellist version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<ImageChannel>
<id>1</id>
<enabled>true</enabled>
<videoInputID>1</videoInputID>
<WDR>
<mode>close</mode>
</WDR>
<Sharpness>
<SharpnessLevel>50</SharpnessLevel>
</Sharpness>
<powerLineFrequency>
<powerLineFrequencyMode>50hz</powerLineFrequencyMode>
</powerLineFrequency>
<Color>
<brightnessLevel>50</brightnessLevel>
<contrastLevel>50</contrastLevel>
<saturationLevel>50</saturationLevel>
</Color>
</ImageChannel>
<ImageChannel>
<id>2</id>
<enabled>true</enabled>
<videoInputID>2</videoInputID>
<SupplementLight version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<mode>on</mode>
<brightnessLimit>50</brightnessLimit>
</SupplementLight>
</ImageChannel>
</ImageChannellist>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<ImageChannellist version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<ImageChannel>
<id>1</id>
<enabled>true</enabled>
<videoInputID>1</videoInputID>
<WDR>
<mode>close</mode>
</WDR>
<Sharpness>
<SharpnessLevel>50</SharpnessLevel>
</Sharpness>
<powerLineFrequency>
<powerLineFrequencyMode>50hz</powerLineFrequencyMode>
</powerLineFrequency>
<Color>
<brightnessLevel>50</brightnessLevel>
<contrastLevel>50</contrastLevel>
<saturationLevel>50</saturationLevel>
</Color>
</ImageChannel>
<ImageChannel>
<id>2</id>
<enabled>true</enabled>
<videoInputID>2</videoInputID>
<SupplementLight version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<mode>on</mode>
<brightnessLimit>50</brightnessLimit>
</SupplementLight>
</ImageChannel>
</ImageChannellist>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<ImageChannellist version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<ImageChannel>
<id>1</id>
<enabled>true</enabled>
<videoInputID>1</videoInputID>
<WDR>
<mode>close</mode>
</WDR>
<Sharpness>
<SharpnessLevel>50</SharpnessLevel>
</Sharpness>
<powerLineFrequency>
<powerLineFrequencyMode>50hz</powerLineFrequencyMode>
</powerLineFrequency>
<Color>
<brightnessLevel>50</brightnessLevel>
<contrastLevel>50</contrastLevel>
<saturationLevel>50</saturationLevel>
</Color>
</ImageChannel>
<ImageChannel>
<id>2</id>
<enabled>true</enabled>
<videoInputID>2</videoInputID>
<SupplementLight version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<mode>on</mode>
<brightnessLimit>50</brightnessLimit>
</SupplementLight>
</ImageChannel>
</ImageChannellist>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>invalidOperation</subStatusCode>
<errorCode>1073741830</errorCode>
<errorMsg>invalidOperation</errorMsg>
</ResponseStatus>

```

## 44. `GET /ISAPI/Image/channels/1/capabilities`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}ImageChannel": {
    "{http://www.isapi.org/ver20/XMLSchema}id": "string",
    "{http://www.isapi.org/ver20/XMLSchema}enabled": "string",
    "{http://www.isapi.org/ver20/XMLSchema}videoInputID": "string",
    "{http://www.isapi.org/ver20/XMLSchema}Sharpness": {
      "{http://www.isapi.org/ver20/XMLSchema}SharpnessLevel": "string"
    },
    "{http://www.isapi.org/ver20/XMLSchema}powerLineFrequency": {
      "{http://www.isapi.org/ver20/XMLSchema}powerLineFrequencyMode": "string"
    },
    "{http://www.isapi.org/ver20/XMLSchema}Color": {
      "{http://www.isapi.org/ver20/XMLSchema}brightnessLevel": "string",
      "{http://www.isapi.org/ver20/XMLSchema}contrastLevel": "string",
      "{http://www.isapi.org/ver20/XMLSchema}saturationLevel": "string"
    }
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<ImageChannel version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<id>1</id>
<enabled>true</enabled>
<videoInputID>1</videoInputID>
<Sharpness>
<SharpnessLevel min="0" max="100">50</SharpnessLevel>
</Sharpness>
<powerLineFrequency>
<powerLineFrequencyMode opt="50hz,60hz">50hz</powerLineFrequencyMode>
</powerLineFrequency>
<Color>
<brightnessLevel min="0" max="100">50</brightnessLevel>
<contrastLevel min="0" max="100">50</contrastLevel>
<saturationLevel min="0" max="100">50</saturationLevel>
</Color>
</ImageChannel>

```

## 45. `GET /ISAPI/Intelligent/FDLib/Count?format={value}`

- 观测次数：8
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "FDRecordDataInfo": [
    {
      "FDID": "str",
      "faceLibType": "str",
      "name": "str",
      "recordDataNumber": "int"
    }
  ],
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	1,
	"statusString":	"OK",
	"subStatusCode":	"ok",
	"FDRecordDataInfo":	[{
			"FDID":	"1",
			"faceLibType":	"blackFD",
			"name":	"",
			"recordDataNumber":	25
		}, {
			"FDID":	"2",
			"faceLibType":	"infraredFD",
			"name":	"",
			"recordDataNumber":	0
		}]
}
```

```text
{
	"statusCode":	1,
	"statusString":	"OK",
	"subStatusCode":	"ok",
	"FDRecordDataInfo":	[{
			"FDID":	"1",
			"faceLibType":	"blackFD",
			"name":	"",
			"recordDataNumber":	25
		}, {
			"FDID":	"2",
			"faceLibType":	"infraredFD",
			"name":	"",
			"recordDataNumber":	0
		}]
}
```

```text
{
	"statusCode":	1,
	"statusString":	"OK",
	"subStatusCode":	"ok",
	"FDRecordDataInfo":	[{
			"FDID":	"1",
			"faceLibType":	"blackFD",
			"name":	"",
			"recordDataNumber":	25
		}, {
			"FDID":	"2",
			"faceLibType":	"infraredFD",
			"name":	"",
			"recordDataNumber":	0
		}]
}
```

```text
{
	"statusCode":	1,
	"statusString":	"OK",
	"subStatusCode":	"ok",
	"FDRecordDataInfo":	[{
			"FDID":	"1",
			"faceLibType":	"blackFD",
			"name":	"",
			"recordDataNumber":	25
		}, {
			"FDID":	"2",
			"faceLibType":	"infraredFD",
			"name":	"",
			"recordDataNumber":	0
		}]
}
```

## 46. `GET /ISAPI/Intelligent/FDLib/capabilities?format={value}`

- 观测次数：13
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "FDMaxNum": "int",
  "FDNameMaxLen": "int",
  "FDRecordDataMaxNum": "int",
  "customInfoMaxLen": "int",
  "faceLibType": "str",
  "facePicFormat": [
    "str"
  ],
  "faceURLLen": "int",
  "featurePointTypeList": [
    "str"
  ],
  "generateMaxNum": "int",
  "isSuportFCSearch": "bool",
  "isSuportFDSearch": "bool",
  "isSuportFDSearchDuplicate": "bool",
  "isSuportFDSearchDuplicateGenerate": "bool",
  "isSuportFSsearchByPic": "bool",
  "isSuportFSsearchByPicGenerate": "bool",
  "isSupportFCSearchDataPackage": "bool",
  "isSupportFDExecuteControl": "bool",
  "isSupportFDSearchDataPackage": "bool",
  "isSupportModelData": "bool",
  "modelMaxNum": "int",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str",
  "supportFDFunction": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	1,
	"statusString":	"OK",
	"subStatusCode":	"ok",
	"FDNameMaxLen":	48,
	"customInfoMaxLen":	0,
	"FDMaxNum":	2,
	"FDRecordDataMaxNum":	1500,
	"supportFDFunction":	"post,delete,put,get,setUp",
	"faceLibType":	"blackFD",
	"modelMaxNum":	1,
	"isSuportFDSearch":	true,
	"isSupportFDSearchDataPackage":	false,
	"isSuportFSsearchByPic":	false,
	"isSuportFSsearchByPicGenerate":	false,
	"isSuportFDSearchDuplicate":	false,
	"isSuportFDSearchDuplicateGenerate":	false,
	"isSuportFCSearch":	false,
	"isSupportFCSearchDataPackage":	false,
	"isSupportFDExecuteControl":	false,
	"generateMaxNum":	0,
	"isSupportModelData":	true,
	"faceURLLen":	1024,
	"featurePointTypeList":	["face", "leftEye", "rightEye", "leftMouthCorner", "rightMouthCorner", "nose"],
	"facePicFormat":	["jpg", "png"]
}
```

```text
{
	"statusCode":	1,
	"statusString":	"OK",
	"subStatusCode":	"ok",
	"FDNameMaxLen":	48,
	"customInfoMaxLen":	0,
	"FDMaxNum":	2,
	"FDRecordDataMaxNum":	1500,
	"supportFDFunction":	"post,delete,put,get,setUp",
	"faceLibType":	"blackFD",
	"modelMaxNum":	1,
	"isSuportFDSearch":	true,
	"isSupportFDSearchDataPackage":	false,
	"isSuportFSsearchByPic":	false,
	"isSuportFSsearchByPicGenerate":	false,
	"isSuportFDSearchDuplicate":	false,
	"isSuportFDSearchDuplicateGenerate":	false,
	"isSuportFCSearch":	false,
	"isSupportFCSearchDataPackage":	false,
	"isSupportFDExecuteControl":	false,
	"generateMaxNum":	0,
	"isSupportModelData":	true,
	"faceURLLen":	1024,
	"featurePointTypeList":	["face", "leftEye", "rightEye", "leftMouthCorner", "rightMouthCorner", "nose"],
	"facePicFormat":	["jpg", "png"]
}
```

```text
{
	"statusCode":	1,
	"statusString":	"OK",
	"subStatusCode":	"ok",
	"FDNameMaxLen":	48,
	"customInfoMaxLen":	0,
	"FDMaxNum":	2,
	"FDRecordDataMaxNum":	1500,
	"supportFDFunction":	"post,delete,put,get,setUp",
	"faceLibType":	"blackFD",
	"modelMaxNum":	1,
	"isSuportFDSearch":	true,
	"isSupportFDSearchDataPackage":	false,
	"isSuportFSsearchByPic":	false,
	"isSuportFSsearchByPicGenerate":	false,
	"isSuportFDSearchDuplicate":	false,
	"isSuportFDSearchDuplicateGenerate":	false,
	"isSuportFCSearch":	false,
	"isSupportFCSearchDataPackage":	false,
	"isSupportFDExecuteControl":	false,
	"generateMaxNum":	0,
	"isSupportModelData":	true,
	"faceURLLen":	1024,
	"featurePointTypeList":	["face", "leftEye", "rightEye", "leftMouthCorner", "rightMouthCorner", "nose"],
	"facePicFormat":	["jpg", "png"]
}
```

```text
{
	"statusCode":	1,
	"statusString":	"OK",
	"subStatusCode":	"ok",
	"FDNameMaxLen":	48,
	"customInfoMaxLen":	0,
	"FDMaxNum":	2,
	"FDRecordDataMaxNum":	1500,
	"supportFDFunction":	"post,delete,put,get,setUp",
	"faceLibType":	"blackFD",
	"modelMaxNum":	1,
	"isSuportFDSearch":	true,
	"isSupportFDSearchDataPackage":	false,
	"isSuportFSsearchByPic":	false,
	"isSuportFSsearchByPicGenerate":	false,
	"isSuportFDSearchDuplicate":	false,
	"isSuportFDSearchDuplicateGenerate":	false,
	"isSuportFCSearch":	false,
	"isSupportFCSearchDataPackage":	false,
	"isSupportFDExecuteControl":	false,
	"generateMaxNum":	0,
	"isSupportModelData":	true,
	"faceURLLen":	1024,
	"featurePointTypeList":	["face", "leftEye", "rightEye", "leftMouthCorner", "rightMouthCorner", "nose"],
	"facePicFormat":	["jpg", "png"]
}
```

## 47. `GET /ISAPI/InteractivePanel/Meeting/capabilities?format={value}`

- 观测次数：1
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "errorCode": "int",
  "errorMsg": "str",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

## 48. `GET /ISAPI/Publish/ProgramMgr/program/dynamicCap`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}ProgramDynamicCap": {
    "{http://www.isapi.org/ver20/XMLSchema}ProgramCapList": {
      "{http://www.isapi.org/ver20/XMLSchema}ProgramCap": {
        "{http://www.isapi.org/ver20/XMLSchema}id": "string",
        "{http://www.isapi.org/ver20/XMLSchema}programType": "string",
        "{http://www.isapi.org/ver20/XMLSchema}maxPageNum": "string",
        "{http://www.isapi.org/ver20/XMLSchema}maxWinNum": "string",
        "{http://www.isapi.org/ver20/XMLSchema}maxMaterialNum": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportTouch": "string",
        "{http://www.isapi.org/ver20/XMLSchema}WinCapList": {
          "{http://www.isapi.org/ver20/XMLSchema}WinCap": {
            "{http://www.isapi.org/ver20/XMLSchema}id": "string",
            "{http://www.isapi.org/ver20/XMLSchema}BaseRes": {
              "{http://www.isapi.org/ver20/XMLSchema}resWidth": "string",
              "{http://www.isapi.org/ver20/XMLSchema}resHeight": "string"
            },
            "{http://www.isapi.org/ver20/XMLSchema}WinSizeList": {
              "{http://www.isapi.org/ver20/XMLSchema}WinSize": {
                "{http://www.isapi.org/ver20/XMLSchema}id": "string",
                "{http://www.isapi.org/ver20/XMLSchema}WinMaterialInfo": {
                  "{http://www.isapi.org/ver20/XMLSchema}materialType": "string",
                  "{http://www.isapi.org/ver20/XMLSchema}staticMaterialType": "string"
                },
                "{http://www.isapi.org/ver20/XMLSchema}maxWinNum": "string",
                "{http://www.isapi.org/ver20/XMLSchema}width": "string",
                "{http://www.isapi.org/ver20/XMLSchema}height": "string",
                "{http://www.isapi.org/ver20/XMLSchema}DefaultSize": {
                  "{http://www.isapi.org/ver20/XMLSchema}defaultWidth": "string",
                  "{http://www.isapi.org/ver20/XMLSchema}defaultHeight": "string"
                },
                "{http://www.isapi.org/ver20/XMLSchema}x": "string",
                "{http://www.isapi.org/ver20/XMLSchema}y": "string"
              }
            }
          }
        }
      }
    }
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<ProgramDynamicCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<ProgramCapList>
<ProgramCap>
<id>1</id>
<programType opt="screensaver"/>
<maxPageNum>1</maxPageNum>
<maxWinNum>1</maxWinNum>
<maxMaterialNum>8</maxMaterialNum>
<isSupportTouch>false</isSupportTouch>
<WinCapList>
<WinCap>
<id>1</id>
<BaseRes>
<resWidth>600</resWidth>
<resHeight>704</resHeight>
</BaseRes>
<WinSizeList>
<WinSize>
<id>1</id>
<WinMaterialInfo>
<materialType>static</materialType>
<staticMaterialType opt="picture"/>
</WinMaterialInfo>
<maxWinNum>1</maxWinNum>
<width min="1920" max="1920"/>
<height min="1920" max="1920"/>
<DefaultSize>
<defaultWidth>1920</defaultWidth>
<defaultHeight>1920</defaultHeight>
</DefaultSize>
<x min="0" max="0"/>
<y min="0" max="0"/>
</WinSize>
</WinSizeList>
</WinCap>
</WinCapList>
</ProgramCap>
</ProgramCapList>
</ProgramDynamicCap>

```

## 49. `GET /ISAPI/Publish/ScheduleMgr/capabilities?format={value}`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "ScheduleMgrCap": {
    "isSupportPostSchedule": "bool"
  }
}
```

### 响应样例（已脱敏）

```text
{
	"ScheduleMgrCap":	{
		"isSupportPostSchedule":	true
	}
}
```

## 50. `GET /ISAPI/Publish/capabilities`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}PublishServerCap": {
    "{http://www.isapi.org/ver20/XMLSchema}maxStaticMaterialNum": "string",
    "{http://www.isapi.org/ver20/XMLSchema}maxPictureNum": "string",
    "{http://www.isapi.org/ver20/XMLSchema}maxProgramNum": "string",
    "{http://www.isapi.org/ver20/XMLSchema}maxScheduleNum": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportMaterialMgr": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportProgramMgr": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportScheduleMgr": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportImportCustomPageConfigFile": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportExportCustomPageConfigFile": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportCustomPageLinkRule": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportCustomPage": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportCustomPageParams": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<PublishServerCap  version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<maxStaticMaterialNum>8</maxStaticMaterialNum>
<maxPictureNum>8</maxPictureNum>
<maxProgramNum>1</maxProgramNum>
<maxScheduleNum>1</maxScheduleNum>
<isSupportMaterialMgr>true</isSupportMaterialMgr>
<isSupportProgramMgr>true</isSupportProgramMgr>
<isSupportScheduleMgr>true</isSupportScheduleMgr>
<isSupportImportCustomPageConfigFile>true</isSupportImportCustomPageConfigFile>
<isSupportExportCustomPageConfigFile>true</isSupportExportCustomPageConfigFile>
<isSupportCustomPageLinkRule>true</isSupportCustomPageLinkRule>
<isSupportCustomPage>true</isSupportCustomPage>
<isSupportCustomPageParams>true</isSupportCustomPageParams>
</PublishServerCap>

```

## 51. `GET /ISAPI/Security/adminAccesses`

- 观测次数：6
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}AdminAccessProtocolList": {
    "{http://www.isapi.org/ver20/XMLSchema}AdminAccessProtocol": [
      {
        "{http://www.isapi.org/ver20/XMLSchema}id": "string",
        "{http://www.isapi.org/ver20/XMLSchema}enabled": "string",
        "{http://www.isapi.org/ver20/XMLSchema}protocol": "string",
        "{http://www.isapi.org/ver20/XMLSchema}portNo": "string"
      }
    ]
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<AdminAccessProtocolList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<AdminAccessProtocol>
<id>1</id>
<enabled>true</enabled>
<protocol>HTTP</protocol>
<portNo>80</portNo>
</AdminAccessProtocol>
<AdminAccessProtocol>
<id>2</id>
<protocol>DEV_MANAGE</protocol>
<portNo>8000</portNo>
</AdminAccessProtocol>
<AdminAccessProtocol>
<id>3</id>
<protocol>RTSP</protocol>
<portNo>554</portNo>
</AdminAccessProtocol>
<AdminAccessProtocol>
<id>4</id>
<enabled>true</enabled>
<protocol>HTTPS</protocol>
<portNo>443</portNo>
</AdminAccessProtocol>
</AdminAccessProtocolList>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<AdminAccessProtocolList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<AdminAccessProtocol>
<id>1</id>
<enabled>true</enabled>
<protocol>HTTP</protocol>
<portNo>80</portNo>
</AdminAccessProtocol>
<AdminAccessProtocol>
<id>2</id>
<protocol>DEV_MANAGE</protocol>
<portNo>8000</portNo>
</AdminAccessProtocol>
<AdminAccessProtocol>
<id>3</id>
<protocol>RTSP</protocol>
<portNo>554</portNo>
</AdminAccessProtocol>
<AdminAccessProtocol>
<id>4</id>
<enabled>true</enabled>
<protocol>HTTPS</protocol>
<portNo>443</portNo>
</AdminAccessProtocol>
</AdminAccessProtocolList>

```

## 52. `GET /ISAPI/Security/adminAccesses/capabilities`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}AdminAccessProtocolList": {
    "{http://www.isapi.org/ver20/XMLSchema}AdminAccessProtocol": [
      {
        "{http://www.isapi.org/ver20/XMLSchema}id": "string",
        "{http://www.isapi.org/ver20/XMLSchema}enabled": "string",
        "{http://www.isapi.org/ver20/XMLSchema}protocol": "string",
        "{http://www.isapi.org/ver20/XMLSchema}portNo": "string"
      }
    ]
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<AdminAccessProtocolList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<AdminAccessProtocol>
<id>1</id>
<enabled opt="true,false"/>
<protocol opt="HTTP,DEV_MANAGE,RTSP,HTTPS">HTTP</protocol>
<portNo min="1" max="65535"/>
</AdminAccessProtocol>
<AdminAccessProtocol>
<id>2</id>
<protocol opt="HTTP,DEV_MANAGE,RTSP,HTTPS">DEV_MANAGE</protocol>
<portNo min="2000" max="65535"/>
</AdminAccessProtocol>
<AdminAccessProtocol>
<id>3</id>
<protocol opt="HTTP,DEV_MANAGE,RTSP,HTTPS">RTSP</protocol>
<portNo min="554" max="554"/>
</AdminAccessProtocol>
<AdminAccessProtocol>
<id>4</id>
<enabled opt="true"/>
<protocol opt="HTTP,DEV_MANAGE,RTSP,HTTPS">HTTPS</protocol>
<portNo min="443" max="443"/>
</AdminAccessProtocol>
</AdminAccessProtocolList>

```

## 53. `GET /ISAPI/Security/capabilities?username=[REDACTED]`

- 观测次数：18
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}SecurityCap": {
    "{http://www.isapi.org/ver20/XMLSchema}supportUserNums": "string",
    "{http://www.isapi.org/ver20/XMLSchema}userBondIpNums": "string",
    "{http://www.isapi.org/ver20/XMLSchema}userBondMacNums": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupCertificate": "string",
    "{http://www.isapi.org/ver20/XMLSchema}issupIllegalLoginLock": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportOnlineUser": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportAnonymous": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportStreamEncryption": "string",
    "{http://www.isapi.org/ver20/XMLSchema}securityVersion": "string",
    "{http://www.isapi.org/ver20/XMLSchema}keyIterateNum": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportUserCheck": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportGUIDFileDataExport": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportSecurityQuestionConfig": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportGetOnlineUserListSC": "string",
    "{http://www.isapi.org/ver20/XMLSchema}SecurityLimits": {
      "{http://www.isapi.org/ver20/XMLSchema}LoginPasswordLenLimit": "string"
    },
    "{http://www.isapi.org/ver20/XMLSchema}RSAKeyLength": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportONVIFUserManagement": "string",
    "{http://www.isapi.org/ver20/XMLSchema}WebCertificateCap": {
      "{http://www.isapi.org/ver20/XMLSchema}CertificateType": "string"
    },
    "{http://www.isapi.org/ver20/XMLSchema}isSupportConfigFileImport": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportConfigFileExport": "string",
    "{http://www.isapi.org/ver20/XMLSchema}cfgFileSecretKeyLenLimit": "string",
    "{http://www.isapi.org/ver20/XMLSchema}salt": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportDeviceCertificatesManagement": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportSecurityEmail": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportEncryptCertificate": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportCertificateCustomID": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportResetPasswordBySecurityPhoneNo": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<SecurityCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<supportUserNums>1</supportUserNums>
<userBondIpNums>1</userBondIpNums>
<userBondMacNums>1</userBondMacNums>
<isSupCertificate>false</isSupCertificate>
<issupIllegalLoginLock>true</issupIllegalLoginLock>
<isSupportOnlineUser>false</isSupportOnlineUser>
<isSupportAnonymous>false</isSupportAnonymous>
<isSupportStreamEncryption>false</isSupportStreamEncryption>
<securityVersion opt="1,2"/>
<keyIterateNum>100</keyIterateNum>
<isSupportUserCheck>true</isSupportUserCheck>
<isSupportGUIDFileDataExport>false</isSupportGUIDFileDataExport>
<isSupportSecurityQuestionConfig>false</isSupportSecurityQuestionConfig>
<isSupportGetOnlineUserListSC>false</isSupportGetOnlineUserListSC>
<SecurityLimits>
<LoginPasswordLenLimit min="8" max="16"/>
</SecurityLimits>
<RSAKeyLength opt="512,1024,2048"/>
<isSupportONVIFUserManagement>false</isSupportONVIFUserManagement>
<WebCertificateCap>
<CertificateType  opt="basic"/>
</WebCertificateCap>
<isSupportConfigFileImport>true</isSupportConfigFileImport>
<isSupportConfigFileExport>true</isSupportConfigFileExport>
<cfgFileSecretKeyLenLimit min="0" max="32"/>
<salt/>
<isSupportDeviceCertificatesManagement>true</isSupportDeviceCertificatesManagement>
<isSupportSecurityEmail>false</isSupportSecurityEmail>
<isSupportEncryptCertificate>true</isSupportEncryptCertificate>
<isSupportCertificateCustomID>true</isSupportCertificateCustomID>
<isSupportResetPasswordBySecurityPhoneNo>false</isSupportResetPasswordBySecurityPhoneNo>
</SecurityCap>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<SecurityCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<supportUserNums>1</supportUserNums>
<userBondIpNums>1</userBondIpNums>
<userBondMacNums>1</userBondMacNums>
<isSupCertificate>false</isSupCertificate>
<issupIllegalLoginLock>true</issupIllegalLoginLock>
<isSupportOnlineUser>false</isSupportOnlineUser>
<isSupportAnonymous>false</isSupportAnonymous>
<isSupportStreamEncryption>false</isSupportStreamEncryption>
<securityVersion opt="1,2"/>
<keyIterateNum>100</keyIterateNum>
<isSupportUserCheck>true</isSupportUserCheck>
<isSupportGUIDFileDataExport>false</isSupportGUIDFileDataExport>
<isSupportSecurityQuestionConfig>false</isSupportSecurityQuestionConfig>
<isSupportGetOnlineUserListSC>false</isSupportGetOnlineUserListSC>
<SecurityLimits>
<LoginPasswordLenLimit min="8" max="16"/>
</SecurityLimits>
<RSAKeyLength opt="512,1024,2048"/>
<isSupportONVIFUserManagement>false</isSupportONVIFUserManagement>
<WebCertificateCap>
<CertificateType  opt="basic"/>
</WebCertificateCap>
<isSupportConfigFileImport>true</isSupportConfigFileImport>
<isSupportConfigFileExport>true</isSupportConfigFileExport>
<cfgFileSecretKeyLenLimit min="0" max="32"/>
<salt/>
<isSupportDeviceCertificatesManagement>true</isSupportDeviceCertificatesManagement>
<isSupportSecurityEmail>false</isSupportSecurityEmail>
<isSupportEncryptCertificate>true</isSupportEncryptCertificate>
<isSupportCertificateCustomID>true</isSupportCertificateCustomID>
<isSupportResetPasswordBySecurityPhoneNo>false</isSupportResetPasswordBySecurityPhoneNo>
</SecurityCap>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<SecurityCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<supportUserNums>1</supportUserNums>
<userBondIpNums>1</userBondIpNums>
<userBondMacNums>1</userBondMacNums>
<isSupCertificate>false</isSupCertificate>
<issupIllegalLoginLock>true</issupIllegalLoginLock>
<isSupportOnlineUser>false</isSupportOnlineUser>
<isSupportAnonymous>false</isSupportAnonymous>
<isSupportStreamEncryption>false</isSupportStreamEncryption>
<securityVersion opt="1,2"/>
<keyIterateNum>100</keyIterateNum>
<isSupportUserCheck>true</isSupportUserCheck>
<isSupportGUIDFileDataExport>false</isSupportGUIDFileDataExport>
<isSupportSecurityQuestionConfig>false</isSupportSecurityQuestionConfig>
<isSupportGetOnlineUserListSC>false</isSupportGetOnlineUserListSC>
<SecurityLimits>
<LoginPasswordLenLimit min="8" max="16"/>
</SecurityLimits>
<RSAKeyLength opt="512,1024,2048"/>
<isSupportONVIFUserManagement>false</isSupportONVIFUserManagement>
<WebCertificateCap>
<CertificateType  opt="basic"/>
</WebCertificateCap>
<isSupportConfigFileImport>true</isSupportConfigFileImport>
<isSupportConfigFileExport>true</isSupportConfigFileExport>
<cfgFileSecretKeyLenLimit min="0" max="32"/>
<salt/>
<isSupportDeviceCertificatesManagement>true</isSupportDeviceCertificatesManagement>
<isSupportSecurityEmail>false</isSupportSecurityEmail>
<isSupportEncryptCertificate>true</isSupportEncryptCertificate>
<isSupportCertificateCustomID>true</isSupportCertificateCustomID>
<isSupportResetPasswordBySecurityPhoneNo>false</isSupportResetPasswordBySecurityPhoneNo>
</SecurityCap>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<SecurityCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<supportUserNums>1</supportUserNums>
<userBondIpNums>1</userBondIpNums>
<userBondMacNums>1</userBondMacNums>
<isSupCertificate>false</isSupCertificate>
<issupIllegalLoginLock>true</issupIllegalLoginLock>
<isSupportOnlineUser>false</isSupportOnlineUser>
<isSupportAnonymous>false</isSupportAnonymous>
<isSupportStreamEncryption>false</isSupportStreamEncryption>
<securityVersion opt="1,2"/>
<keyIterateNum>100</keyIterateNum>
<isSupportUserCheck>true</isSupportUserCheck>
<isSupportGUIDFileDataExport>false</isSupportGUIDFileDataExport>
<isSupportSecurityQuestionConfig>false</isSupportSecurityQuestionConfig>
<isSupportGetOnlineUserListSC>false</isSupportGetOnlineUserListSC>
<SecurityLimits>
<LoginPasswordLenLimit min="8" max="16"/>
</SecurityLimits>
<RSAKeyLength opt="512,1024,2048"/>
<isSupportONVIFUserManagement>false</isSupportONVIFUserManagement>
<WebCertificateCap>
<CertificateType  opt="basic"/>
</WebCertificateCap>
<isSupportConfigFileImport>true</isSupportConfigFileImport>
<isSupportConfigFileExport>true</isSupportConfigFileExport>
<cfgFileSecretKeyLenLimit min="0" max="32"/>
<salt/>
<isSupportDeviceCertificatesManagement>true</isSupportDeviceCertificatesManagement>
<isSupportSecurityEmail>false</isSupportSecurityEmail>
<isSupportEncryptCertificate>true</isSupportEncryptCertificate>
<isSupportCertificateCustomID>true</isSupportCertificateCustomID>
<isSupportResetPasswordBySecurityPhoneNo>false</isSupportResetPasswordBySecurityPhoneNo>
</SecurityCap>

```

## 54. `GET /ISAPI/Security/extern/capabilities`

- 观测次数：3
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.hikvision.com/ver10/XMLSchema}ResponseStatus": {
    "{http://www.hikvision.com/ver10/XMLSchema}requestURL": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusString": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}subStatusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorMsg": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>6</statusCode>
<statusString>Invalid Content</statusString>
<subStatusCode>badHostAddress</subStatusCode>
<errorCode>1610612738</errorCode>
<errorMsg>badHostAddress</errorMsg>
</ResponseStatus>

```

## 55. `GET /ISAPI/Security/illegalLoginLock`

- 观测次数：1
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.hikvision.com/ver10/XMLSchema}ResponseStatus": {
    "{http://www.hikvision.com/ver10/XMLSchema}requestURL": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusString": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}subStatusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorMsg": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

## 56. `GET /ISAPI/Security/sessionLogin/capabilities?username=[REDACTED]&random=[REDACTED]`

- 观测次数：2
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}SessionLoginCap": {
    "{http://www.isapi.org/ver20/XMLSchema}sessionID": "string",
    "{http://www.isapi.org/ver20/XMLSchema}challenge": "string",
    "{http://www.isapi.org/ver20/XMLSchema}iterations": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isIrreversible": "string",
    "{http://www.isapi.org/ver20/XMLSchema}salt": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportSessionTag": "string",
    "{http://www.isapi.org/ver20/XMLSchema}sessionIDVersion": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<SessionLoginCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<sessionID>[REDACTED]</sessionID>
<challenge>[REDACTED]</challenge>
<iterations>100</iterations>
<isIrreversible>true</isIrreversible>
<salt>[REDACTED]</salt>
<isSupportSessionTag>true</isSupportSessionTag>
<sessionIDVersion>2</sessionIDVersion>
</SessionLoginCap>

```

## 57. `GET /ISAPI/Security/token?format={value}`

- 观测次数：21
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "Token": {
    "value": "str"
  }
}
```

### 响应样例（已脱敏）

```text
{
	"Token":	{
		"value":	"rhwZXrHlNkli5UG2LmpSTSwh9PHX6PQY"
	}
}
```

```text
{
	"Token":	{
		"value":	"mVOgYzA8KaArEihr5Awy7zZQ0ifWWcMj"
	}
}
```

```text
{
	"Token":	{
		"value":	"u9F4p09ffwmQpUlWpPtRMEmDo0M1N2tD"
	}
}
```

```text
{
	"Token":	{
		"value":	"oiBKhWclH2fcV3hgDqM2J2de2aGiA26k"
	}
}
```

## 58. `GET /ISAPI/Security/users?security={value}&iv=[REDACTED]`

- 观测次数：13
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}UserList": {
    "{http://www.isapi.org/ver20/XMLSchema}User": {
      "{http://www.isapi.org/ver20/XMLSchema}id": "string",
      "{http://www.isapi.org/ver20/XMLSchema}userName": "string",
      "{http://www.isapi.org/ver20/XMLSchema}userLevel": "string"
    }
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<UserList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<User>
<id>1</id>
<userName>[REDACTED]</userName>
<userLevel>Administrator</userLevel>
</User>
</UserList>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<UserList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<User>
<id>1</id>
<userName>[REDACTED]</userName>
<userLevel>Administrator</userLevel>
</User>
</UserList>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<UserList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<User>
<id>1</id>
<userName>[REDACTED]</userName>
<userLevel>Administrator</userLevel>
</User>
</UserList>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<UserList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<User>
<id>1</id>
<userName>[REDACTED]</userName>
<userLevel>Administrator</userLevel>
</User>
</UserList>

```

## 59. `GET /ISAPI/SecurityCP/Configuration/capabilities?format={value}`

- 观测次数：2
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "HostConfigCap": {
    "ExDevice": {
      "isSptOutput": "bool"
    },
    "isSptAlarmOutCfg": "bool",
    "isSptReportCenterCfg": "bool",
    "isSptSetAlarmHostOut": "bool"
  }
}
```

### 响应样例（已脱敏）

```text
{
	"HostConfigCap":	{
		"ExDevice":	{
			"isSptOutput":	false
		},
		"isSptReportCenterCfg":	true,
		"isSptAlarmOutCfg":	false,
		"isSptSetAlarmHostOut":	false
	}
}
```

```text
{
	"HostConfigCap":	{
		"ExDevice":	{
			"isSptOutput":	false
		},
		"isSptReportCenterCfg":	true,
		"isSptAlarmOutCfg":	false,
		"isSptSetAlarmHostOut":	false
	}
}
```

## 60. `GET /ISAPI/SecurityCP/capabilities?format={value}`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "SecurityCPCap": {
    "isSptConfiguration": "bool",
    "localRelayNum": "int",
    "localZoneNum": "int",
    "userNum": "int"
  }
}
```

### 响应样例（已脱敏）

```text
{
	"SecurityCPCap":	{
		"localZoneNum":	0,
		"localRelayNum":	0,
		"userNum":	1,
		"isSptConfiguration":	true
	}
}
```

## 61. `GET /ISAPI/Streaming/channels`

- 观测次数：24
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}StreamingChannelList": {
    "{http://www.isapi.org/ver20/XMLSchema}StreamingChannel": [
      {
        "{http://www.isapi.org/ver20/XMLSchema}id": "string",
        "{http://www.isapi.org/ver20/XMLSchema}channelName": "string",
        "{http://www.isapi.org/ver20/XMLSchema}enabled": "string",
        "{http://www.isapi.org/ver20/XMLSchema}Transport": {
          "{http://www.isapi.org/ver20/XMLSchema}ControlProtocolList": {
            "{http://www.isapi.org/ver20/XMLSchema}ControlProtocol": {
              "{http://www.isapi.org/ver20/XMLSchema}streamingTransport": "string"
            }
          }
        },
        "{http://www.isapi.org/ver20/XMLSchema}Video": {
          "{http://www.isapi.org/ver20/XMLSchema}enabled": "string",
          "{http://www.isapi.org/ver20/XMLSchema}videoInputChannelID": "string",
          "{http://www.isapi.org/ver20/XMLSchema}videoCodecType": "string",
          "{http://www.isapi.org/ver20/XMLSchema}videoResolutionWidth": "string",
          "{http://www.isapi.org/ver20/XMLSchema}videoResolutionHeight": "string",
          "{http://www.isapi.org/ver20/XMLSchema}videoQualityControlType": "string",
          "{http://www.isapi.org/ver20/XMLSchema}constantBitRate": "string",
          "{http://www.isapi.org/ver20/XMLSchema}fixedQuality": "string",
          "{http://www.isapi.org/ver20/XMLSchema}maxFrameRate": "string",
          "{http://www.isapi.org/ver20/XMLSchema}keyFrameInterval": "string",
          "{http://www.isapi.org/ver20/XMLSchema}GovLength": "string"
        },
        "{http://www.isapi.org/ver20/XMLSchema}Audio": {
          "{http://www.isapi.org/ver20/XMLSchema}enabled": "string",
          "{http://www.isapi.org/ver20/XMLSchema}audioInputChannelID": "string",
          "{http://www.isapi.org/ver20/XMLSchema}audioCompressionType": "string"
        }
      }
    ]
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<StreamingChannelList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<StreamingChannel version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<id>101</id>
<channelName>AE8588487</channelName>
<enabled>true</enabled>
<Transport>
<ControlProtocolList>
<ControlProtocol>
<streamingTransport>RTSP</streamingTransport>
</ControlProtocol>
</ControlProtocolList>
</Transport>
<Video>
<enabled>true</enabled>
<videoInputChannelID>1</videoInputChannelID>
<videoCodecType>H.264</videoCodecType>
<videoResolutionWidth>1920</videoResolutionWidth>
<videoResolutionHeight>1080</videoResolutionHeight>
<videoQualityControlType>CBR</videoQualityControlType>
<constantBitRate>2048</constantBitRate>
<fixedQuality>45</fixedQuality>
<maxFrameRate>2500</maxFrameRate>
<keyFrameInterval>2000</keyFrameInterval>
<GovLength>50</GovLength>
</Video>
<Audio>
<enabled>true</enabled>
<audioInputChannelID>1</audioInputChannelID>
<audioCompressionType>G.711ulaw</audioCompressionType>
</Audio>
</StreamingChannel>
<StreamingChannel version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<id>102</id>
<channelName>AE8588487</channelName>
<enabled>true</enabled>
<Transport>
<ControlProtocolList>
<ControlProtocol>
<streamingTransport>RTSP</streamingTransport>
</ControlProtocol>
</ControlProtocolList>
</Transport>
<Video>
<enabled>true</enabled>
<videoInputChannelID>1</videoInputChannelID>
<videoCodecType>H.264</videoCodecType>
<videoResolutionWidth>1280</videoResolutionWidth>
<videoResolutionHeight>720</videoResolutionHeight>
<videoQualityControlType>CBR</videoQualityControlType>
<constantBitRate>1024</constantBitRate>
<fixedQuality>45</fixedQuality>
<maxFrameRate>2500</maxFrameRate>
<keyFrameInterval>2000</keyFrameInterval>
<GovLength>50</GovLength>
</Video>
<Audio>
<enabled>true</enabled>
<audioInputChannelID>1</audioInputChannelID>
<audioCompressionType>G.711ulaw</audioCompressionType>
</Audio>
</StreamingChannel>
</StreamingChannelList>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<StreamingChannelList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<StreamingChannel version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<id>101</id>
<channelName>AE8588487</channelName>
<enabled>true</enabled>
<Transport>
<ControlProtocolList>
<ControlProtocol>
<streamingTransport>RTSP</streamingTransport>
</ControlProtocol>
</ControlProtocolList>
</Transport>
<Video>
<enabled>true</enabled>
<videoInputChannelID>1</videoInputChannelID>
<videoCodecType>H.264</videoCodecType>
<videoResolutionWidth>1920</videoResolutionWidth>
<videoResolutionHeight>1080</videoResolutionHeight>
<videoQualityControlType>CBR</videoQualityControlType>
<constantBitRate>2048</constantBitRate>
<fixedQuality>45</fixedQuality>
<maxFrameRate>2500</maxFrameRate>
<keyFrameInterval>2000</keyFrameInterval>
<GovLength>50</GovLength>
</Video>
<Audio>
<enabled>true</enabled>
<audioInputChannelID>1</audioInputChannelID>
<audioCompressionType>G.711ulaw</audioCompressionType>
</Audio>
</StreamingChannel>
<StreamingChannel version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<id>102</id>
<channelName>AE8588487</channelName>
<enabled>true</enabled>
<Transport>
<ControlProtocolList>
<ControlProtocol>
<streamingTransport>RTSP</streamingTransport>
</ControlProtocol>
</ControlProtocolList>
</Transport>
<Video>
<enabled>true</enabled>
<videoInputChannelID>1</videoInputChannelID>
<videoCodecType>H.264</videoCodecType>
<videoResolutionWidth>1280</videoResolutionWidth>
<videoResolutionHeight>720</videoResolutionHeight>
<videoQualityControlType>CBR</videoQualityControlType>
<constantBitRate>1024</constantBitRate>
<fixedQuality>45</fixedQuality>
<maxFrameRate>2500</maxFrameRate>
<keyFrameInterval>2000</keyFrameInterval>
<GovLength>50</GovLength>
</Video>
<Audio>
<enabled>true</enabled>
<audioInputChannelID>1</audioInputChannelID>
<audioCompressionType>G.711ulaw</audioCompressionType>
</Audio>
</StreamingChannel>
</StreamingChannelList>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<StreamingChannelList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<StreamingChannel version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<id>101</id>
<channelName>AE8588487</channelName>
<enabled>true</enabled>
<Transport>
<ControlProtocolList>
<ControlProtocol>
<streamingTransport>RTSP</streamingTransport>
</ControlProtocol>
</ControlProtocolList>
</Transport>
<Video>
<enabled>true</enabled>
<videoInputChannelID>1</videoInputChannelID>
<videoCodecType>H.264</videoCodecType>
<videoResolutionWidth>1920</videoResolutionWidth>
<videoResolutionHeight>1080</videoResolutionHeight>
<videoQualityControlType>CBR</videoQualityControlType>
<constantBitRate>2048</constantBitRate>
<fixedQuality>45</fixedQuality>
<maxFrameRate>2500</maxFrameRate>
<keyFrameInterval>2000</keyFrameInterval>
<GovLength>50</GovLength>
</Video>
<Audio>
<enabled>true</enabled>
<audioInputChannelID>1</audioInputChannelID>
<audioCompressionType>G.711ulaw</audioCompressionType>
</Audio>
</StreamingChannel>
<StreamingChannel version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<id>102</id>
<channelName>AE8588487</channelName>
<enabled>true</enabled>
<Transport>
<ControlProtocolList>
<ControlProtocol>
<streamingTransport>RTSP</streamingTransport>
</ControlProtocol>
</ControlProtocolList>
</Transport>
<Video>
<enabled>true</enabled>
<videoInputChannelID>1</videoInputChannelID>
<videoCodecType>H.264</videoCodecType>
<videoResolutionWidth>1280</videoResolutionWidth>
<videoResolutionHeight>720</videoResolutionHeight>
<videoQualityControlType>CBR</videoQualityControlType>
<constantBitRate>1024</constantBitRate>
<fixedQuality>45</fixedQuality>
<maxFrameRate>2500</maxFrameRate>
<keyFrameInterval>2000</keyFrameInterval>
<GovLength>50</GovLength>
</Video>
<Audio>
<enabled>true</enabled>
<audioInputChannelID>1</audioInputChannelID>
<audioCompressionType>G.711ulaw</audioCompressionType>
</Audio>
</StreamingChannel>
</StreamingChannelList>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<StreamingChannelList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<StreamingChannel version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<id>101</id>
<channelName>AE8588487</channelName>
<enabled>true</enabled>
<Transport>
<ControlProtocolList>
<ControlProtocol>
<streamingTransport>RTSP</streamingTransport>
</ControlProtocol>
</ControlProtocolList>
</Transport>
<Video>
<enabled>true</enabled>
<videoInputChannelID>1</videoInputChannelID>
<videoCodecType>H.264</videoCodecType>
<videoResolutionWidth>1920</videoResolutionWidth>
<videoResolutionHeight>1080</videoResolutionHeight>
<videoQualityControlType>CBR</videoQualityControlType>
<constantBitRate>2048</constantBitRate>
<fixedQuality>45</fixedQuality>
<maxFrameRate>2500</maxFrameRate>
<keyFrameInterval>2000</keyFrameInterval>
<GovLength>50</GovLength>
</Video>
<Audio>
<enabled>true</enabled>
<audioInputChannelID>1</audioInputChannelID>
<audioCompressionType>G.711ulaw</audioCompressionType>
</Audio>
</StreamingChannel>
<StreamingChannel version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<id>102</id>
<channelName>AE8588487</channelName>
<enabled>true</enabled>
<Transport>
<ControlProtocolList>
<ControlProtocol>
<streamingTransport>RTSP</streamingTransport>
</ControlProtocol>
</ControlProtocolList>
</Transport>
<Video>
<enabled>true</enabled>
<videoInputChannelID>1</videoInputChannelID>
<videoCodecType>H.264</videoCodecType>
<videoResolutionWidth>1280</videoResolutionWidth>
<videoResolutionHeight>720</videoResolutionHeight>
<videoQualityControlType>CBR</videoQualityControlType>
<constantBitRate>1024</constantBitRate>
<fixedQuality>45</fixedQuality>
<maxFrameRate>2500</maxFrameRate>
<keyFrameInterval>2000</keyFrameInterval>
<GovLength>50</GovLength>
</Video>
<Audio>
<enabled>true</enabled>
<audioInputChannelID>1</audioInputChannelID>
<audioCompressionType>G.711ulaw</audioCompressionType>
</Audio>
</StreamingChannel>
</StreamingChannelList>

```

## 62. `GET /ISAPI/Streaming/channels/101/capabilities`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}StreamingChannel": {
    "{http://www.isapi.org/ver20/XMLSchema}id": "string",
    "{http://www.isapi.org/ver20/XMLSchema}channelName": "string",
    "{http://www.isapi.org/ver20/XMLSchema}enabled": "string",
    "{http://www.isapi.org/ver20/XMLSchema}Transport": {
      "{http://www.isapi.org/ver20/XMLSchema}ControlProtocolList": {
        "{http://www.isapi.org/ver20/XMLSchema}ControlProtocol": {
          "{http://www.isapi.org/ver20/XMLSchema}streamingTransport": "string"
        }
      }
    },
    "{http://www.isapi.org/ver20/XMLSchema}Video": {
      "{http://www.isapi.org/ver20/XMLSchema}enabled": "string",
      "{http://www.isapi.org/ver20/XMLSchema}videoInputChannelID": "string",
      "{http://www.isapi.org/ver20/XMLSchema}videoCodecType": "string",
      "{http://www.isapi.org/ver20/XMLSchema}videoResolutionWidth": "string",
      "{http://www.isapi.org/ver20/XMLSchema}videoResolutionHeight": "string",
      "{http://www.isapi.org/ver20/XMLSchema}videoQualityControlType": "string",
      "{http://www.isapi.org/ver20/XMLSchema}constantBitRate": "string",
      "{http://www.isapi.org/ver20/XMLSchema}fixedQuality": "string",
      "{http://www.isapi.org/ver20/XMLSchema}vbrUpperCap": "string",
      "{http://www.isapi.org/ver20/XMLSchema}vbrLowerCap": "string",
      "{http://www.isapi.org/ver20/XMLSchema}maxFrameRate": "string",
      "{http://www.isapi.org/ver20/XMLSchema}keyFrameInterval": "string",
      "{http://www.isapi.org/ver20/XMLSchema}GovLength": "string"
    },
    "{http://www.isapi.org/ver20/XMLSchema}Audio": {
      "{http://www.isapi.org/ver20/XMLSchema}enabled": "string",
      "{http://www.isapi.org/ver20/XMLSchema}audioInputChannelID": "string",
      "{http://www.isapi.org/ver20/XMLSchema}audioCompressionType": "string"
    }
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<StreamingChannel version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<id>101</id>
<channelName min="0" max="32"></channelName>
<enabled opt="true"></enabled>
<Transport>
<ControlProtocolList>
<ControlProtocol>
<streamingTransport opt="RTSP"></streamingTransport>
</ControlProtocol>
</ControlProtocolList>
</Transport>
<Video>
<enabled opt="true"></enabled>
<videoInputChannelID opt="1"></videoInputChannelID>
<videoCodecType opt="H.264"></videoCodecType>
<videoResolutionWidth opt="1920,1280"></videoResolutionWidth>
<videoResolutionHeight opt="1080,720"></videoResolutionHeight>
<videoQualityControlType opt="CBR,VBR"></videoQualityControlType>
<constantBitRate min="1024" max="4096"></constantBitRate>
<fixedQuality opt="45"></fixedQuality>
<vbrUpperCap min="1024" max="4096"></vbrUpperCap>
<vbrLowerCap opt="32"></vbrLowerCap>
<maxFrameRate opt="2500"></maxFrameRate>
<keyFrameInterval min="1000" max="2000">2000</keyFrameInterval>
<GovLength min="25" max="50">50</GovLength>
</Video>
<Audio>
<enabled opt="true,false"></enabled>
<audioInputChannelID opt="1"></audioInputChannelID>
<audioCompressionType opt="G.711ulaw"></audioCompressionType>
</Audio>
</StreamingChannel>

```

## 63. `GET /ISAPI/Streaming/channels/101/picture/capabilities?format={value}`

- 观测次数：9
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "snapShotImageType": {
    "@opt": [
      "str"
    ]
  },
  "videoResolutionHeight": {
    "@def": "int",
    "@opt": [
      "int"
    ]
  },
  "videoResolutionWidth": {
    "@def": "int",
    "@opt": [
      "int"
    ]
  }
}
```

### 响应样例（已脱敏）

```text
{
	"snapShotImageType":	{
		"@opt":	["JPEG"]
	},
	"videoResolutionWidth":	{
		"@opt":	[768],
		"@def":	768
	},
	"videoResolutionHeight":	{
		"@opt":	[432],
		"@def":	432
	}
}
```

```text
{
	"snapShotImageType":	{
		"@opt":	["JPEG"]
	},
	"videoResolutionWidth":	{
		"@opt":	[768],
		"@def":	768
	},
	"videoResolutionHeight":	{
		"@opt":	[432],
		"@def":	432
	}
}
```

```text
{
	"snapShotImageType":	{
		"@opt":	["JPEG"]
	},
	"videoResolutionWidth":	{
		"@opt":	[768],
		"@def":	768
	},
	"videoResolutionHeight":	{
		"@opt":	[432],
		"@def":	432
	}
}
```

```text
{
	"snapShotImageType":	{
		"@opt":	["JPEG"]
	},
	"videoResolutionWidth":	{
		"@opt":	[768],
		"@def":	768
	},
	"videoResolutionHeight":	{
		"@opt":	[432],
		"@def":	432
	}
}
```

## 64. `GET /ISAPI/Streaming/channels/101/picture?token=[REDACTED]`

- 观测次数：7
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：image/jpeg

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

未观测到请求体或响应体。

### 响应样例（已脱敏）

未观测到请求体或响应体。

## 65. `GET /ISAPI/Streaming/channels/101/regionClip/capabilities`

- 观测次数：1
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.hikvision.com/ver10/XMLSchema}ResponseStatus": {
    "{http://www.hikvision.com/ver10/XMLSchema}requestURL": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusString": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}subStatusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorMsg": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

## 66. `GET /ISAPI/System/Audio/capabilities`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}AudioCap": {
    "{http://www.isapi.org/ver20/XMLSchema}audioInputNums": "string",
    "{http://www.isapi.org/ver20/XMLSchema}audioOutputNums": "string",
    "{http://www.isapi.org/ver20/XMLSchema}mixAudioInSet": "string",
    "{http://www.isapi.org/ver20/XMLSchema}mixAudioOutSet": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportAudioMixing": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportAudioInConfig": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportAudioOutConfig": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<AudioCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<audioInputNums>1</audioInputNums>
<audioOutputNums>1</audioOutputNums>
<mixAudioInSet>false</mixAudioInSet>
<mixAudioOutSet>false</mixAudioOutSet>
<isSupportAudioMixing>false</isSupportAudioMixing>
<isSupportAudioInConfig>true</isSupportAudioInConfig>
<isSupportAudioOutConfig>true</isSupportAudioOutConfig>
</AudioCap>

```

## 67. `GET /ISAPI/System/Bluetooth/deviceCfg?format={value}`

- 观测次数：7
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "errorCode": "int",
  "errorMsg": "str",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

## 68. `GET /ISAPI/System/DeviceLanguage`

- 观测次数：4
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}DeviceLanguage": {
    "{http://www.isapi.org/ver20/XMLSchema}language": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<DeviceLanguage version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<language>SimChinese</language>
</DeviceLanguage>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<DeviceLanguage version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<language>SimChinese</language>
</DeviceLanguage>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<DeviceLanguage version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<language>SimChinese</language>
</DeviceLanguage>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<DeviceLanguage version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<language>SimChinese</language>
</DeviceLanguage>

```

## 69. `GET /ISAPI/System/DeviceLanguage/capabilities`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}DeviceLanguage": {
    "{http://www.isapi.org/ver20/XMLSchema}language": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<DeviceLanguage version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<language opt="SimChinese"/>
</DeviceLanguage>

```

## 70. `GET /ISAPI/System/IO/inputs`

- 观测次数：17
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}IOInputPortList": "string"
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<IOInputPortList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
</IOInputPortList>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<IOInputPortList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
</IOInputPortList>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<IOInputPortList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
</IOInputPortList>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<IOInputPortList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
</IOInputPortList>

```

## 71. `GET /ISAPI/System/IO/outputs`

- 观测次数：17
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}IOOutputPortList": "string"
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<IOOutputPortList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
</IOOutputPortList>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<IOOutputPortList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
</IOOutputPortList>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<IOOutputPortList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
</IOOutputPortList>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<IOOutputPortList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
</IOOutputPortList>

```

## 72. `GET /ISAPI/System/IndicatorLight/capabilities?format={value}`

- 观测次数：1
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "errorCode": "int",
  "errorMsg": "str",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

## 73. `GET /ISAPI/System/Network/Ehome?centerID={value}&security={value}&iv=[REDACTED]`

- 观测次数：7
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}Ehome": {
    "{http://www.isapi.org/ver20/XMLSchema}enabled": "string",
    "{http://www.isapi.org/ver20/XMLSchema}addressingFormatType": "string",
    "{http://www.isapi.org/ver20/XMLSchema}ipAddress": "string",
    "{http://www.isapi.org/ver20/XMLSchema}portNo": "string",
    "{http://www.isapi.org/ver20/XMLSchema}deviceID": "string",
    "{http://www.isapi.org/ver20/XMLSchema}registerStatus": "string",
    "{http://www.isapi.org/ver20/XMLSchema}protocolVersion": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<Ehome version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<enabled>false</enabled>
<addressingFormatType>ipaddress</addressingFormatType>
<ipAddress>0.0.0.0</ipAddress>
<portNo>7660</portNo>
<deviceID></deviceID>
<registerStatus>false</registerStatus>
<protocolVersion>v5.0</protocolVersion>
</Ehome>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<Ehome version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<enabled>false</enabled>
<addressingFormatType>ipaddress</addressingFormatType>
<ipAddress>0.0.0.0</ipAddress>
<portNo>7660</portNo>
<deviceID></deviceID>
<registerStatus>false</registerStatus>
<protocolVersion>v5.0</protocolVersion>
</Ehome>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<Ehome version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<enabled>false</enabled>
<addressingFormatType>ipaddress</addressingFormatType>
<ipAddress>0.0.0.0</ipAddress>
<portNo>7660</portNo>
<deviceID></deviceID>
<registerStatus>false</registerStatus>
<protocolVersion>v5.0</protocolVersion>
</Ehome>

```

## 74. `GET /ISAPI/System/Network/PPPoE/1/status`

- 观测次数：6
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.hikvision.com/ver10/XMLSchema}ResponseStatus": {
    "{http://www.hikvision.com/ver10/XMLSchema}requestURL": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusString": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}subStatusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorMsg": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

## 75. `GET /ISAPI/System/Network/UPnP/ports/status`

- 观测次数：6
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.hikvision.com/ver10/XMLSchema}ResponseStatus": {
    "{http://www.hikvision.com/ver10/XMLSchema}requestURL": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusString": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}subStatusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorMsg": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

## 76. `GET /ISAPI/System/Network/capabilities`

- 观测次数：2
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}NetworkCap": {
    "{http://www.isapi.org/ver20/XMLSchema}isSupportWireless": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportWired": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportPPPoE": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportBond": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupport802_1x": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportNtp": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportFtp": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportUpnp": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportDdns": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportHttps": "string",
    "{http://www.isapi.org/ver20/XMLSchema}SnmpCap": {
      "{http://www.isapi.org/ver20/XMLSchema}isSupport": "string"
    },
    "{http://www.isapi.org/ver20/XMLSchema}isSupportExtNetCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportSSH": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportEZVIZ": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportEhome": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportWirelessDial": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportWirelessServer": "string",
    "{http://www.isapi.org/ver20/XMLSchema}VerificationCodeModification": {
      "{http://www.isapi.org/ver20/XMLSchema}verificationCodeType": "string",
      "{http://www.isapi.org/ver20/XMLSchema}verificationCodeModify": "string"
    },
    "{http://www.isapi.org/ver20/XMLSchema}isSupportEZVIZQRcode": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportEZVIZUnbind": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<NetworkCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<isSupportWireless>false</isSupportWireless>
<isSupportWired>true</isSupportWired>
<isSupportPPPoE>false</isSupportPPPoE>
<isSupportBond>false</isSupportBond>
<isSupport802_1x>false</isSupport802_1x>
<isSupportNtp>true</isSupportNtp>
<isSupportFtp>false</isSupportFtp>
<isSupportUpnp>false</isSupportUpnp>
<isSupportDdns>false</isSupportDdns>
<isSupportHttps>true</isSupportHttps>
<SnmpCap>
<isSupport>false</isSupport>
</SnmpCap>
<isSupportExtNetCfg>false</isSupportExtNetCfg>
<isSupportSSH>true</isSupportSSH>
<isSupportEZVIZ>true</isSupportEZVIZ>
<isSupportEhome>true</isSupportEhome>
<isSupportWirelessDial>false</isSupportWirelessDial>
<isSupportWirelessServer>false</isSupportWirelessServer>
<VerificationCodeModification>
<verificationCodeType opt="normal,empty">empty</verificationCodeType>
<verificationCodeModify opt="true,false">false</verificationCodeModify>
</VerificationCodeModification>
<isSupportEZVIZQRcode>true</isSupportEZVIZQRcode>
<isSupportEZVIZUnbind>true</isSupportEZVIZUnbind>
</NetworkCap>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<NetworkCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<isSupportWireless>false</isSupportWireless>
<isSupportWired>true</isSupportWired>
<isSupportPPPoE>false</isSupportPPPoE>
<isSupportBond>false</isSupportBond>
<isSupport802_1x>false</isSupport802_1x>
<isSupportNtp>true</isSupportNtp>
<isSupportFtp>false</isSupportFtp>
<isSupportUpnp>false</isSupportUpnp>
<isSupportDdns>false</isSupportDdns>
<isSupportHttps>true</isSupportHttps>
<SnmpCap>
<isSupport>false</isSupport>
</SnmpCap>
<isSupportExtNetCfg>false</isSupportExtNetCfg>
<isSupportSSH>true</isSupportSSH>
<isSupportEZVIZ>true</isSupportEZVIZ>
<isSupportEhome>true</isSupportEhome>
<isSupportWirelessDial>false</isSupportWirelessDial>
<isSupportWirelessServer>false</isSupportWirelessServer>
<VerificationCodeModification>
<verificationCodeType opt="normal,empty">empty</verificationCodeType>
<verificationCodeModify opt="true,false">false</verificationCodeModify>
</VerificationCodeModification>
<isSupportEZVIZQRcode>true</isSupportEZVIZQRcode>
<isSupportEZVIZUnbind>true</isSupportEZVIZUnbind>
</NetworkCap>

```

## 77. `GET /ISAPI/System/Network/ssh`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}SSH": {
    "{http://www.isapi.org/ver20/XMLSchema}enabled": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<SSH version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema"><enabled>false</enabled></SSH>

```

## 78. `GET /ISAPI/System/Network/telnetd`

- 观测次数：1
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.hikvision.com/ver10/XMLSchema}ResponseStatus": {
    "{http://www.hikvision.com/ver10/XMLSchema}requestURL": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusString": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}subStatusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorMsg": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

## 79. `GET /ISAPI/System/Video/inputs/channels`

- 观测次数：35
- 响应状态码：200, 401
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}VideoInputChannelList": {
    "{http://www.isapi.org/ver20/XMLSchema}VideoInputChannel": {
      "{http://www.isapi.org/ver20/XMLSchema}id": "string",
      "{http://www.isapi.org/ver20/XMLSchema}inputPort": "string",
      "{http://www.isapi.org/ver20/XMLSchema}videoInputEnabled": "string",
      "{http://www.isapi.org/ver20/XMLSchema}name": "string",
      "{http://www.isapi.org/ver20/XMLSchema}videoFormat": "string"
    }
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<VideoInputChannelList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<VideoInputChannel>
<id>1</id>
<inputPort>1</inputPort>
<videoInputEnabled>true</videoInputEnabled>
<name>AE8588487</name>
<videoFormat>PAL</videoFormat>
</VideoInputChannel>
</VideoInputChannelList>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<VideoInputChannelList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<VideoInputChannel>
<id>1</id>
<inputPort>1</inputPort>
<videoInputEnabled>true</videoInputEnabled>
<name>AE8588487</name>
<videoFormat>PAL</videoFormat>
</VideoInputChannel>
</VideoInputChannelList>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<VideoInputChannelList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<VideoInputChannel>
<id>1</id>
<inputPort>1</inputPort>
<videoInputEnabled>true</videoInputEnabled>
<name>AE8588487</name>
<videoFormat>PAL</videoFormat>
</VideoInputChannel>
</VideoInputChannelList>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<VideoInputChannelList version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<VideoInputChannel>
<id>1</id>
<inputPort>1</inputPort>
<videoInputEnabled>true</videoInputEnabled>
<name>AE8588487</name>
<videoFormat>PAL</videoFormat>
</VideoInputChannel>
</VideoInputChannelList>

```

## 80. `GET /ISAPI/System/Video/inputs/channels/1/overlays/capabilities`

- 观测次数：2
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.hikvision.com/ver10/XMLSchema}ResponseStatus": {
    "{http://www.hikvision.com/ver10/XMLSchema}requestURL": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusString": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}subStatusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorMsg": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

## 81. `GET /ISAPI/System/capabilities`

- 观测次数：8
- 响应状态码：200, 401
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}DeviceCap": {
    "{http://www.isapi.org/ver20/XMLSchema}isSupportReboot": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportFactoryReset": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportUpdatefirmware": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportDeviceInfo": "string",
    "{http://www.isapi.org/ver20/XMLSchema}SysCap": {
      "{http://www.isapi.org/ver20/XMLSchema}isSupportDst": "string",
      "{http://www.isapi.org/ver20/XMLSchema}NetworkCap": {
        "{http://www.isapi.org/ver20/XMLSchema}isSupportWireless": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportWired": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportPPPoE": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportBond": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupport802_1x": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportNtp": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportFtp": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportUpnp": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportDdns": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportHttps": "string",
        "{http://www.isapi.org/ver20/XMLSchema}SnmpCap": {
          "{http://www.isapi.org/ver20/XMLSchema}isSupport": "string"
        },
        "{http://www.isapi.org/ver20/XMLSchema}isSupportExtNetCfg": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportSSH": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportEZVIZ": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportEhome": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportWirelessDial": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportWirelessServer": "string",
        "{http://www.isapi.org/ver20/XMLSchema}VerificationCodeModification": {
          "{http://www.isapi.org/ver20/XMLSchema}verificationCodeType": "string",
          "{http://www.isapi.org/ver20/XMLSchema}verificationCodeModify": "string"
        },
        "{http://www.isapi.org/ver20/XMLSchema}isSupportEZVIZQRcode": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportEZVIZUnbind": "string"
      },
      "{http://www.isapi.org/ver20/XMLSchema}SerialCap": {
        "{http://www.isapi.org/ver20/XMLSchema}rs485PortNums": "string"
      },
      "{http://www.isapi.org/ver20/XMLSchema}VideoCap": {
        "{http://www.isapi.org/ver20/XMLSchema}videoInputPortNums": "string",
        "{http://www.isapi.org/ver20/XMLSchema}videoOutputPortNums": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportHeatmap": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportCounting": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportPreviewSwitch": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportRecodStatus": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportPrivacyMask": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportBinocularPreviewSwitch": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportCalibCheck": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportPIP": "string"
      },
      "{http://www.isapi.org/ver20/XMLSchema}AudioCap": {
        "{http://www.isapi.org/ver20/XMLSchema}audioInputNums": "string",
        "{http://www.isapi.org/ver20/XMLSchema}audioOutputNums": "string",
        "{http://www.isapi.org/ver20/XMLSchema}mixAudioInSet": "string",
        "{http://www.isapi.org/ver20/XMLSchema}mixAudioOutSet": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportAudioMixing": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportAudioInConfig": "string",
        "{http://www.isapi.org/ver20/XMLSchema}isSupportAudioOutConfig": "string"
      },
      "{http://www.isapi.org/ver20/XMLSchema}isSupportSubscribeEvent": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportTimeCap": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportPostUpdateFirmware": "string"
    },
    "{http://www.isapi.org/ver20/XMLSchema}voicetalkNums": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportSnapshot": "string",
    "{http://www.isapi.org/ver20/XMLSchema}SecurityCap": {
      "{http://www.isapi.org/ver20/XMLSchema}supportUserNums": "string",
      "{http://www.isapi.org/ver20/XMLSchema}userBondIpNums": "string",
      "{http://www.isapi.org/ver20/XMLSchema}userBondMacNums": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupCertificate": "string",
      "{http://www.isapi.org/ver20/XMLSchema}issupIllegalLoginLock": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportOnlineUser": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportAnonymous": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportStreamEncryption": "string",
      "{http://www.isapi.org/ver20/XMLSchema}securityVersion": "string",
      "{http://www.isapi.org/ver20/XMLSchema}keyIterateNum": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportUserCheck": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportGUIDFileDataExport": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportSecurityQuestionConfig": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportGetOnlineUserListSC": "string",
      "{http://www.isapi.org/ver20/XMLSchema}SecurityLimits": {
        "{http://www.isapi.org/ver20/XMLSchema}LoginPasswordLenLimit": "string"
      },
      "{http://www.isapi.org/ver20/XMLSchema}RSAKeyLength": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportONVIFUserManagement": "string",
      "{http://www.isapi.org/ver20/XMLSchema}WebCertificateCap": {
        "{http://www.isapi.org/ver20/XMLSchema}CertificateType": "string"
      },
      "{http://www.isapi.org/ver20/XMLSchema}isSupportConfigFileImport": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportConfigFileExport": "string",
      "{http://www.isapi.org/ver20/XMLSchema}cfgFileSecretKeyLenLimit": "string",
      "{http://www.isapi.org/ver20/XMLSchema}salt": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportDeviceCertificatesManagement": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportSecurityEmail": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportEncryptCertificate": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportCertificateCustomID": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportResetPasswordBySecurityPhoneNo": "string"
    },
    "{http://www.isapi.org/ver20/XMLSchema}EventCap": "string",
    "{http://www.isapi.org/ver20/XMLSchema}RacmCap": {
      "{http://www.isapi.org/ver20/XMLSchema}SecurityLog": {
        "{http://www.isapi.org/ver20/XMLSchema}isSupportLogServer": "string"
      }
    },
    "{http://www.isapi.org/ver20/XMLSchema}isSupportEhome": "string",
    "{http://www.isapi.org/ver20/XMLSchema}VideoIntercomCap": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportAcsUpdate": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportEncryption": "string",
    "{http://www.isapi.org/ver20/XMLSchema}supportImageChannel": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportImageCap": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportPictureServer": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportAlgorithmsInfo": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportAccessControlCap": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportClientProxyWEB": "string",
    "{http://www.isapi.org/ver20/XMLSchema}WEBLocation": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportUserManualQRCode": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportEZVIZParameterTest": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportResetPasswordPhoneNo": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportGetPhoneNoQRCode": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportResetPasswordByPhoneNoSecurityCode": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportCheckPhoneNoSecurityCode": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<DeviceCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<isSupportReboot>true</isSupportReboot>
<isSupportFactoryReset>true</isSupportFactoryReset>
<isSupportUpdatefirmware>true</isSupportUpdatefirmware>
<isSupportDeviceInfo>true</isSupportDeviceInfo>
<SysCap>
<isSupportDst>false</isSupportDst>
<NetworkCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<isSupportWireless>false</isSupportWireless>
<isSupportWired>true</isSupportWired>
<isSupportPPPoE>false</isSupportPPPoE>
<isSupportBond>false</isSupportBond>
<isSupport802_1x>false</isSupport802_1x>
<isSupportNtp>true</isSupportNtp>
<isSupportFtp>false</isSupportFtp>
<isSupportUpnp>false</isSupportUpnp>
<isSupportDdns>false</isSupportDdns>
<isSupportHttps>true</isSupportHttps>
<SnmpCap>
<isSupport>false</isSupport>
</SnmpCap>
<isSupportExtNetCfg>false</isSupportExtNetCfg>
<isSupportSSH>true</isSupportSSH>
<isSupportEZVIZ>true</isSupportEZVIZ>
<isSupportEhome>true</isSupportEhome>
<isSupportWirelessDial>false</isSupportWirelessDial>
<isSupportWirelessServer>false</isSupportWirelessServer>
<VerificationCodeModification>
<verificationCodeType opt="normal,empty">empty</verificationCodeType>
<verificationCodeModify opt="true,false">false</verificationCodeModify>
</VerificationCodeModification>
<isSupportEZVIZQRcode>true</isSupportEZVIZQRcode>
<isSupportEZVIZUnbind>true</isSupportEZVIZUnbind>
</NetworkCap>
<SerialCap>
<rs485PortNums>1</rs485PortNums>
</SerialCap>
<VideoCap  version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<videoInputPortNums>1</videoInputPortNums>
<videoOutputPortNums>0</videoOutputPortNums>
<isSupportHeatmap>false</isSupportHeatmap>
<isSupportCounting>false</isSupportCounting>
<isSupportPreviewSwitch>false</isSupportPreviewSwitch>
<isSupportRecodStatus>false</isSupportRecodStatus>
<isSupportPrivacyMask>false</isSupportPrivacyMask>
<isSupportBinocularPreviewSwitch>false</isSupportBinocularPreviewSwitch>
<isSupportCalibCheck>false</isSupportCalibCheck>
<isSupportPIP>false</isSupportPIP>
</VideoCap>
<AudioCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<audioInputNums>1</audioInputNums>
<audioOutputNums>1</audioOutputNums>
<mixAudioInSet>false</mixAudioInSet>
<mixAudioOutSet>false</mixAudioOutSet>
<isSupportAudioMixing>false</isSupportAudioMixing>
<isSupportAudioInConfig>true</isSupportAudioInConfig>
<isSupportAudioOutConfig>true</isSupportAudioOutConfig>
</AudioCap>
<isSupportSubscribeEvent>true</isSupportSubscribeEvent>
<isSupportTimeCap>true</isSupportTimeCap>
<isSupportPostUpdateFirmware>true</isSupportPostUpdateFirmware>
</SysCap>
<voicetalkNums>1</voicetalkNums>
<isSupportSnapshot>true</isSupportSnapshot>
<SecurityCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<supportUserNums>1</supportUserNums>
<userBondIpNums>1</userBondIpNums>
<userBondMacNums>1</userBondMacNums>
<isSupCertificate>false</isSupCertificate>
<issupIllegalLoginLock>true</issupIllegalLoginLock>
<isSupportOnlineUser>false</isSupportOnlineUser>
<isSupportAnonymous>false</isSupportAnonymous>
<isSupportStreamEncryption>false</isSupportStreamEncryption>
<securityVersion opt="1,2"/>
<keyIterateNum>100</keyIterateNum>
<isSupportUserCheck>true</isSupportUserCheck>
<isSupportGUIDFileDataExport>false</isSupportGUIDFileDataExport>
<isSupportSecurityQuestionConfig>false</isSupportSecurityQuestionConfig>
<isSupportGetOnlineUserListSC>false</isSupportGetOnlineUserListSC>
<SecurityLimits>
<LoginPasswordLenLimit min="8" max="16"/>
</SecurityLimits>
<RSAKeyLength opt="512,1024,2048"/>
<isSupportONVIFUserManagement>false</isSupportONVIFUserManagement>
<WebCertificateCap>
<CertificateType  opt="basic"/>
</WebCertificateCap>
<isSupportConfigFileImport>true</isSupportConfigFileImport>
<isSupportConfigFileExport>true</isSupportConfigFileExport>
<cfgFileSecretKeyLenLimit min="0" max="32"/>
<salt/>
<isSupportDeviceCertificatesManagement>true</isSupportDeviceCertificatesManagement>
<isSupportSecurityEmail>false</isSupportSecurityEmail>
<isSupportEncryptCertificate>true</isSupportEncryptCertificate>
<isSupportCertificateCustomID>true</isSupportCertificateCustomID>
<isSupportResetPasswordBySecurityPhoneNo>false</isSupportResetPasswordBySecurityPhoneNo>
</SecurityCap>
<EventCap/>
<RacmCap>
<SecurityLog>
<isSupportLogServer>true</isSupportLogServer>
</SecurityLog>
</RacmCap>
<isSupportEhome>true</isSupportEhome>
<VideoIntercomCap/>
<isSupportAcsUpdate>true</isSupportAcsUpdate>
<isSupportEncryption>true</isSupportEncryption>
<supportImageChannel>true</supportImageChannel>
<isSupportImageCap>true</isSupportImageCap>
<isSupportPictureServer>true</isSupportPictureServer>
<isSupportAlgorithmsInfo>true</isSupportAlgorithmsInfo>
<isSupportAccessControlCap>true</isSupportAccessControlCap>
<isSupportClientProxyWEB>true</isSupportClientProxyWEB>
<WEBLocation>local</WEBLocation>
<isSupportUserManualQRCode>true</isSupportUserManualQRCode>
<isSupportEZVIZParameterTest>true</isSupportEZVIZParameterTest>
<isSupportResetPasswordPhoneNo>true</isSupportResetPasswordPhoneNo>
<isSupportGetPhoneNoQRCode>true</isSupportGetPhoneNoQRCode>
<isSupportResetPasswordByPhoneNoSecurityCode>true</isSupportResetPasswordByPhoneNoSecurityCode>
<isSupportCheckPhoneNoSecurityCode>true</isSupportCheckPhoneNoSecurityCode>
</DeviceCap>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>invalidOperation</subStatusCode>
<errorCode>1073741830</errorCode>
<errorMsg>invalidOperation</errorMsg>
</ResponseStatus>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<DeviceCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<isSupportReboot>true</isSupportReboot>
<isSupportFactoryReset>true</isSupportFactoryReset>
<isSupportUpdatefirmware>true</isSupportUpdatefirmware>
<isSupportDeviceInfo>true</isSupportDeviceInfo>
<SysCap>
<isSupportDst>false</isSupportDst>
<NetworkCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<isSupportWireless>false</isSupportWireless>
<isSupportWired>true</isSupportWired>
<isSupportPPPoE>false</isSupportPPPoE>
<isSupportBond>false</isSupportBond>
<isSupport802_1x>false</isSupport802_1x>
<isSupportNtp>true</isSupportNtp>
<isSupportFtp>false</isSupportFtp>
<isSupportUpnp>false</isSupportUpnp>
<isSupportDdns>false</isSupportDdns>
<isSupportHttps>true</isSupportHttps>
<SnmpCap>
<isSupport>false</isSupport>
</SnmpCap>
<isSupportExtNetCfg>false</isSupportExtNetCfg>
<isSupportSSH>true</isSupportSSH>
<isSupportEZVIZ>true</isSupportEZVIZ>
<isSupportEhome>true</isSupportEhome>
<isSupportWirelessDial>false</isSupportWirelessDial>
<isSupportWirelessServer>false</isSupportWirelessServer>
<VerificationCodeModification>
<verificationCodeType opt="normal,empty">empty</verificationCodeType>
<verificationCodeModify opt="true,false">false</verificationCodeModify>
</VerificationCodeModification>
<isSupportEZVIZQRcode>true</isSupportEZVIZQRcode>
<isSupportEZVIZUnbind>true</isSupportEZVIZUnbind>
</NetworkCap>
<SerialCap>
<rs485PortNums>1</rs485PortNums>
</SerialCap>
<VideoCap  version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<videoInputPortNums>1</videoInputPortNums>
<videoOutputPortNums>0</videoOutputPortNums>
<isSupportHeatmap>false</isSupportHeatmap>
<isSupportCounting>false</isSupportCounting>
<isSupportPreviewSwitch>false</isSupportPreviewSwitch>
<isSupportRecodStatus>false</isSupportRecodStatus>
<isSupportPrivacyMask>false</isSupportPrivacyMask>
<isSupportBinocularPreviewSwitch>false</isSupportBinocularPreviewSwitch>
<isSupportCalibCheck>false</isSupportCalibCheck>
<isSupportPIP>false</isSupportPIP>
</VideoCap>
<AudioCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<audioInputNums>1</audioInputNums>
<audioOutputNums>1</audioOutputNums>
<mixAudioInSet>false</mixAudioInSet>
<mixAudioOutSet>false</mixAudioOutSet>
<isSupportAudioMixing>false</isSupportAudioMixing>
<isSupportAudioInConfig>true</isSupportAudioInConfig>
<isSupportAudioOutConfig>true</isSupportAudioOutConfig>
</AudioCap>
<isSupportSubscribeEvent>true</isSupportSubscribeEvent>
<isSupportTimeCap>true</isSupportTimeCap>
<isSupportPostUpdateFirmware>true</isSupportPostUpdateFirmware>
</SysCap>
<voicetalkNums>1</voicetalkNums>
<isSupportSnapshot>true</isSupportSnapshot>
<SecurityCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<supportUserNums>1</supportUserNums>
<userBondIpNums>1</userBondIpNums>
<userBondMacNums>1</userBondMacNums>
<isSupCertificate>false</isSupCertificate>
<issupIllegalLoginLock>true</issupIllegalLoginLock>
<isSupportOnlineUser>false</isSupportOnlineUser>
<isSupportAnonymous>false</isSupportAnonymous>
<isSupportStreamEncryption>false</isSupportStreamEncryption>
<securityVersion opt="1,2"/>
<keyIterateNum>100</keyIterateNum>
<isSupportUserCheck>true</isSupportUserCheck>
<isSupportGUIDFileDataExport>false</isSupportGUIDFileDataExport>
<isSupportSecurityQuestionConfig>false</isSupportSecurityQuestionConfig>
<isSupportGetOnlineUserListSC>false</isSupportGetOnlineUserListSC>
<SecurityLimits>
<LoginPasswordLenLimit min="8" max="16"/>
</SecurityLimits>
<RSAKeyLength opt="512,1024,2048"/>
<isSupportONVIFUserManagement>false</isSupportONVIFUserManagement>
<WebCertificateCap>
<CertificateType  opt="basic"/>
</WebCertificateCap>
<isSupportConfigFileImport>true</isSupportConfigFileImport>
<isSupportConfigFileExport>true</isSupportConfigFileExport>
<cfgFileSecretKeyLenLimit min="0" max="32"/>
<salt/>
<isSupportDeviceCertificatesManagement>true</isSupportDeviceCertificatesManagement>
<isSupportSecurityEmail>false</isSupportSecurityEmail>
<isSupportEncryptCertificate>true</isSupportEncryptCertificate>
<isSupportCertificateCustomID>true</isSupportCertificateCustomID>
<isSupportResetPasswordBySecurityPhoneNo>false</isSupportResetPasswordBySecurityPhoneNo>
</SecurityCap>
<EventCap/>
<RacmCap>
<SecurityLog>
<isSupportLogServer>true</isSupportLogServer>
</SecurityLog>
</RacmCap>
<isSupportEhome>true</isSupportEhome>
<VideoIntercomCap/>
<isSupportAcsUpdate>true</isSupportAcsUpdate>
<isSupportEncryption>true</isSupportEncryption>
<supportImageChannel>true</supportImageChannel>
<isSupportImageCap>true</isSupportImageCap>
<isSupportPictureServer>true</isSupportPictureServer>
<isSupportAlgorithmsInfo>true</isSupportAlgorithmsInfo>
<isSupportAccessControlCap>true</isSupportAccessControlCap>
<isSupportClientProxyWEB>true</isSupportClientProxyWEB>
<WEBLocation>local</WEBLocation>
<isSupportUserManualQRCode>true</isSupportUserManualQRCode>
<isSupportEZVIZParameterTest>true</isSupportEZVIZParameterTest>
<isSupportResetPasswordPhoneNo>true</isSupportResetPasswordPhoneNo>
<isSupportGetPhoneNoQRCode>true</isSupportGetPhoneNoQRCode>
<isSupportResetPasswordByPhoneNoSecurityCode>true</isSupportResetPasswordByPhoneNoSecurityCode>
<isSupportCheckPhoneNoSecurityCode>true</isSupportCheckPhoneNoSecurityCode>
</DeviceCap>

```

## 82. `GET /ISAPI/System/deviceInfo`

- 观测次数：11
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}DeviceInfo": {
    "{http://www.isapi.org/ver20/XMLSchema}deviceName": "string",
    "{http://www.isapi.org/ver20/XMLSchema}deviceID": "string",
    "{http://www.isapi.org/ver20/XMLSchema}model": "string",
    "{http://www.isapi.org/ver20/XMLSchema}serialNumber": "string",
    "{http://www.isapi.org/ver20/XMLSchema}macAddress": "string",
    "{http://www.isapi.org/ver20/XMLSchema}firmwareVersion": "string",
    "{http://www.isapi.org/ver20/XMLSchema}firmwareReleasedDate": "string",
    "{http://www.isapi.org/ver20/XMLSchema}encoderVersion": "string",
    "{http://www.isapi.org/ver20/XMLSchema}encoderReleasedDate": "string",
    "{http://www.isapi.org/ver20/XMLSchema}deviceType": "string",
    "{http://www.isapi.org/ver20/XMLSchema}subDeviceType": "string",
    "{http://www.isapi.org/ver20/XMLSchema}telecontrolID": "string",
    "{http://www.isapi.org/ver20/XMLSchema}localZoneNum": "string",
    "{http://www.isapi.org/ver20/XMLSchema}alarmOutNum": "string",
    "{http://www.isapi.org/ver20/XMLSchema}electroLockNum": "string",
    "{http://www.isapi.org/ver20/XMLSchema}RS485Num": "string",
    "{http://www.isapi.org/ver20/XMLSchema}manufacturer": "string",
    "{http://www.isapi.org/ver20/XMLSchema}OEMCode": "string",
    "{http://www.isapi.org/ver20/XMLSchema}bspVersion": "string",
    "{http://www.isapi.org/ver20/XMLSchema}dspVersion": "string",
    "{http://www.isapi.org/ver20/XMLSchema}marketType": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<DeviceInfo version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<deviceName>Access Controller</deviceName>
<deviceID>255</deviceID>
<model>DS-K1T342M</model>
<serialNumber>DS-K1T342M20230510V031600CHAE8588487</serialNumber>
<macAddress>E0:CA:3C:FA:6D:50</macAddress>
<firmwareVersion>V3.16.0</firmwareVersion>
<firmwareReleasedDate>build 230510</firmwareReleasedDate>
<encoderVersion>V2.7</encoderVersion>
<encoderReleasedDate>build 230425</encoderReleasedDate>
<deviceType>ACS</deviceType>
<subDeviceType>accessControlTerminal</subDeviceType>
<telecontrolID>1</telecontrolID>
<localZoneNum>0</localZoneNum>
<alarmOutNum>0</alarmOutNum>
<electroLockNum>1</electroLockNum>
<RS485Num>1</RS485Num>
<manufacturer>hikvision</manufacturer>
<OEMCode>1</OEMCode>
<bspVersion>V1.6.1.568953 build 2023-4-13</bspVersion>
<dspVersion>V2.7</dspVersion>
<marketType>1</marketType>
</DeviceInfo>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<DeviceInfo version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<deviceName>Access Controller</deviceName>
<deviceID>255</deviceID>
<model>DS-K1T342M</model>
<serialNumber>DS-K1T342M20230510V031600CHAE8588487</serialNumber>
<macAddress>E0:CA:3C:FA:6D:50</macAddress>
<firmwareVersion>V3.16.0</firmwareVersion>
<firmwareReleasedDate>build 230510</firmwareReleasedDate>
<encoderVersion>V2.7</encoderVersion>
<encoderReleasedDate>build 230425</encoderReleasedDate>
<deviceType>ACS</deviceType>
<subDeviceType>accessControlTerminal</subDeviceType>
<telecontrolID>1</telecontrolID>
<localZoneNum>0</localZoneNum>
<alarmOutNum>0</alarmOutNum>
<electroLockNum>1</electroLockNum>
<RS485Num>1</RS485Num>
<manufacturer>hikvision</manufacturer>
<OEMCode>1</OEMCode>
<bspVersion>V1.6.1.568953 build 2023-4-13</bspVersion>
<dspVersion>V2.7</dspVersion>
<marketType>1</marketType>
</DeviceInfo>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<DeviceInfo version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<deviceName>Access Controller</deviceName>
<deviceID>255</deviceID>
<model>DS-K1T342M</model>
<serialNumber>DS-K1T342M20230510V031600CHAE8588487</serialNumber>
<macAddress>E0:CA:3C:FA:6D:50</macAddress>
<firmwareVersion>V3.16.0</firmwareVersion>
<firmwareReleasedDate>build 230510</firmwareReleasedDate>
<encoderVersion>V2.7</encoderVersion>
<encoderReleasedDate>build 230425</encoderReleasedDate>
<deviceType>ACS</deviceType>
<subDeviceType>accessControlTerminal</subDeviceType>
<telecontrolID>1</telecontrolID>
<localZoneNum>0</localZoneNum>
<alarmOutNum>0</alarmOutNum>
<electroLockNum>1</electroLockNum>
<RS485Num>1</RS485Num>
<manufacturer>hikvision</manufacturer>
<OEMCode>1</OEMCode>
<bspVersion>V1.6.1.568953 build 2023-4-13</bspVersion>
<dspVersion>V2.7</dspVersion>
<marketType>1</marketType>
</DeviceInfo>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<DeviceInfo version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<deviceName>Access Controller</deviceName>
<deviceID>255</deviceID>
<model>DS-K1T342M</model>
<serialNumber>DS-K1T342M20230510V031600CHAE8588487</serialNumber>
<macAddress>E0:CA:3C:FA:6D:50</macAddress>
<firmwareVersion>V3.16.0</firmwareVersion>
<firmwareReleasedDate>build 230510</firmwareReleasedDate>
<encoderVersion>V2.7</encoderVersion>
<encoderReleasedDate>build 230425</encoderReleasedDate>
<deviceType>ACS</deviceType>
<subDeviceType>accessControlTerminal</subDeviceType>
<telecontrolID>1</telecontrolID>
<localZoneNum>0</localZoneNum>
<alarmOutNum>0</alarmOutNum>
<electroLockNum>1</electroLockNum>
<RS485Num>1</RS485Num>
<manufacturer>hikvision</manufacturer>
<OEMCode>1</OEMCode>
<bspVersion>V1.6.1.568953 build 2023-4-13</bspVersion>
<dspVersion>V2.7</dspVersion>
<marketType>1</marketType>
</DeviceInfo>

```

## 83. `GET /ISAPI/System/deviceInfo/capabilities`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}DeviceInfo": {
    "{http://www.isapi.org/ver20/XMLSchema}deviceName": "string",
    "{http://www.isapi.org/ver20/XMLSchema}deviceID": "string",
    "{http://www.isapi.org/ver20/XMLSchema}model": "string",
    "{http://www.isapi.org/ver20/XMLSchema}serialNumber": "string",
    "{http://www.isapi.org/ver20/XMLSchema}macAddress": "string",
    "{http://www.isapi.org/ver20/XMLSchema}firmwareVersion": "string",
    "{http://www.isapi.org/ver20/XMLSchema}firmwareReleasedDate": "string",
    "{http://www.isapi.org/ver20/XMLSchema}encoderVersion": "string",
    "{http://www.isapi.org/ver20/XMLSchema}encoderReleasedDate": "string",
    "{http://www.isapi.org/ver20/XMLSchema}hardwareVersion": "string",
    "{http://www.isapi.org/ver20/XMLSchema}deviceType": "string",
    "{http://www.isapi.org/ver20/XMLSchema}subDeviceType": "string",
    "{http://www.isapi.org/ver20/XMLSchema}electroLockNum": "string",
    "{http://www.isapi.org/ver20/XMLSchema}RS485Num": "string",
    "{http://www.isapi.org/ver20/XMLSchema}marketType": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<DeviceInfo version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<deviceName min="0" max="32"/>
<deviceID min="1" max="7"/>
<model min="1" max="48"/>
<serialNumber min="1" max="48"/>
<macAddress min="1" max="64"/>
<firmwareVersion min="1" max="64"/>
<firmwareReleasedDate min="1" max="64"/>
<encoderVersion min="1" max="64"/>
<encoderReleasedDate min="1" max="64"/>
<hardwareVersion min="1" max="64"/>
<deviceType opt="ACS">ACS</deviceType>
<subDeviceType opt="accessControlTerminal">accessControlTerminal</subDeviceType>
<electroLockNum min="0" max="16"/>
<RS485Num min="1" max="1"/>
<marketType min="0" max="2"/>
</DeviceInfo>

```

## 84. `GET /ISAPI/System/onlineUpgrade/capabilities`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}OnlineUpgradeCap": {
    "{http://www.isapi.org/ver20/XMLSchema}OnlineUpgradeCap": "string",
    "{http://www.isapi.org/ver20/XMLSchema}firmwareNum": "string",
    "{http://www.isapi.org/ver20/XMLSchema}firmwareCode": "string",
    "{http://www.isapi.org/ver20/XMLSchema}firmwareVersion": "string",
    "{http://www.isapi.org/ver20/XMLSchema}firmwareCodeNumOnce": "string",
    "{http://www.isapi.org/ver20/XMLSchema}upgradePercent": "string",
    "{http://www.isapi.org/ver20/XMLSchema}Version": {
      "{http://www.isapi.org/ver20/XMLSchema}newVersion": "string",
      "{http://www.isapi.org/ver20/XMLSchema}changeLog": "string"
    },
    "{http://www.isapi.org/ver20/XMLSchema}rebootAfterUpgrade": "string",
    "{http://www.isapi.org/ver20/XMLSchema}DeviceParameter": {
      "{http://www.isapi.org/ver20/XMLSchema}isSupportAutoDownloadPackage": "string",
      "{http://www.isapi.org/ver20/XMLSchema}notSupportAutoUpgrade": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportTimingUpgrade": "string"
    },
    "{http://www.isapi.org/ver20/XMLSchema}ManualDownloadPackage": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportIgnoreCurrentVersion": "string",
    "{http://www.isapi.org/ver20/XMLSchema}UpgradePackageTask": {
      "{http://www.isapi.org/ver20/XMLSchema}isSupportUpgradeModules": "string",
      "{http://www.isapi.org/ver20/XMLSchema}isSupportUpgradeChannels": "string"
    }
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<OnlineUpgradeCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema"><OnlineUpgradeCap max="1"></OnlineUpgradeCap><firmwareNum max="128"></firmwareNum><firmwareCode max="1"></firmwareCode><firmwareVersion max="64"></firmwareVersion><firmwareCodeNumOnce max="1"></firmwareCodeNumOnce><upgradePercent min="0" max="100"></upgradePercent><Version><newVersion max="64"></newVersion><changeLog max="2048"></changeLog></Version><rebootAfterUpgrade opt="auto,manual"></rebootAfterUpgrade><DeviceParameter><isSupportAutoDownloadPackage>true</isSupportAutoDownloadPackage><notSupportAutoUpgrade>true</notSupportAutoUpgrade><isSupportTimingUpgrade>true</isSupportTimingUpgrade></DeviceParameter><ManualDownloadPackage opt="start,cancel,pause,resume"/><isSupportIgnoreCurrentVersion>true</isSupportIgnoreCurrentVersion><UpgradePackageTask><isSupportUpgradeModules>true</isSupportUpgradeModules><isSupportUpgradeChannels>true</isSupportUpgradeChannels></UpgradePackageTask></OnlineUpgradeCap>

```

## 85. `GET /ISAPI/System/onlineUpgrade/version?check={value}`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}OnlineUpgradeVersion": {
    "{http://www.isapi.org/ver20/XMLSchema}newVersionAvailable": "string",
    "{http://www.isapi.org/ver20/XMLSchema}newVersion": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<OnlineUpgradeVersion version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<newVersionAvailable>false</newVersionAvailable>
<newVersion>V3.16.0build 230510</newVersion>
</OnlineUpgradeVersion>

```

## 86. `GET /ISAPI/System/time`

- 观测次数：8
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}Time": {
    "{http://www.isapi.org/ver20/XMLSchema}timeMode": "string",
    "{http://www.isapi.org/ver20/XMLSchema}localTime": "string",
    "{http://www.isapi.org/ver20/XMLSchema}timeZone": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<Time version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<timeMode>manual</timeMode>
<localTime>2026-07-20T16:38:07+08:00</localTime>
<timeZone>CST-8:00:00</timeZone>
</Time>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<Time version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<timeMode>manual</timeMode>
<localTime>2026-07-20T17:53:55+08:00</localTime>
<timeZone>CST-8:00:00</timeZone>
</Time>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<Time version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<timeMode>manual</timeMode>
<localTime>2026-07-20T22:39:08+08:00</localTime>
<timeZone>CST-8:00:00</timeZone>
</Time>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<Time version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<timeMode>manual</timeMode>
<localTime>2026-07-20T22:52:34+08:00</localTime>
<timeZone>CST-8:00:00</timeZone>
</Time>

```

## 87. `GET /ISAPI/System/time/capabilities`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}Time": {
    "{http://www.isapi.org/ver20/XMLSchema}timeMode": "string",
    "{http://www.isapi.org/ver20/XMLSchema}localTime": "string",
    "{http://www.isapi.org/ver20/XMLSchema}timeZone": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<Time version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema"><timeMode opt="NTP,manual"></timeMode><localTime min="1" max="256"></localTime><timeZone min="1" max="256"></timeZone></Time>

```

## 88. `GET /ISAPI/VideoIntercom/DeviceIdAnalysisRuleCfg/capabilities?format={value}`

- 观测次数：1
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "errorCode": "int",
  "errorMsg": "str",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

## 89. `GET /ISAPI/VideoIntercom/SystemSwitchCfg`

- 观测次数：1
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.hikvision.com/ver10/XMLSchema}ResponseStatus": {
    "{http://www.hikvision.com/ver10/XMLSchema}requestURL": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusString": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}subStatusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorMsg": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

## 90. `GET /ISAPI/VideoIntercom/SystemSwitchCfg/capabilities`

- 观测次数：1
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.hikvision.com/ver10/XMLSchema}ResponseStatus": {
    "{http://www.hikvision.com/ver10/XMLSchema}requestURL": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusString": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}subStatusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}errorMsg": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>4</statusCode>
<statusString>Invalid Operation</statusString>
<subStatusCode>notSupport</subStatusCode>
<errorCode>1073741825</errorCode>
<errorMsg>notSupport</errorMsg>
</ResponseStatus>

```

## 91. `GET /ISAPI/VideoIntercom/capabilities`

- 观测次数：7
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}VideoIntercomCap": {
    "{http://www.isapi.org/ver20/XMLSchema}isSupportDeviceId": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportRelatedDeviceAdress": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportCallSignal": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportCallStatus": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportCallerInfo": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportKeyCfg": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportVoiceConfiguration": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isSupportBroadcastRealtime": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<VideoIntercomCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<isSupportDeviceId>true</isSupportDeviceId>
<isSupportRelatedDeviceAdress>true</isSupportRelatedDeviceAdress>
<isSupportCallSignal>true</isSupportCallSignal>
<isSupportCallStatus>true</isSupportCallStatus>
<isSupportCallerInfo>true</isSupportCallerInfo>
<isSupportKeyCfg>true</isSupportKeyCfg>
<isSupportVoiceConfiguration>false</isSupportVoiceConfiguration>
<isSupportBroadcastRealtime>false</isSupportBroadcastRealtime>
</VideoIntercomCap>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<VideoIntercomCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<isSupportDeviceId>true</isSupportDeviceId>
<isSupportRelatedDeviceAdress>true</isSupportRelatedDeviceAdress>
<isSupportCallSignal>true</isSupportCallSignal>
<isSupportCallStatus>true</isSupportCallStatus>
<isSupportCallerInfo>true</isSupportCallerInfo>
<isSupportKeyCfg>true</isSupportKeyCfg>
<isSupportVoiceConfiguration>false</isSupportVoiceConfiguration>
<isSupportBroadcastRealtime>false</isSupportBroadcastRealtime>
</VideoIntercomCap>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<VideoIntercomCap version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<isSupportDeviceId>true</isSupportDeviceId>
<isSupportRelatedDeviceAdress>true</isSupportRelatedDeviceAdress>
<isSupportCallSignal>true</isSupportCallSignal>
<isSupportCallStatus>true</isSupportCallStatus>
<isSupportCallerInfo>true</isSupportCallerInfo>
<isSupportKeyCfg>true</isSupportKeyCfg>
<isSupportVoiceConfiguration>false</isSupportVoiceConfiguration>
<isSupportBroadcastRealtime>false</isSupportBroadcastRealtime>
</VideoIntercomCap>

```

## 92. `GET /ISAPI/VideoIntercom/deviceCommunication/capabilities?format={value}`

- 观测次数：1
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "errorCode": "int",
  "errorMsg": "str",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

## 93. `GET /ISAPI/VideoIntercom/deviceCommunication?format={value}&security={value}&iv=[REDACTED]`

- 观测次数：1
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "errorCode": "int",
  "errorMsg": "str",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

## 94. `GET /ISAPI/VideoIntercom/deviceId/capabilities`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}DeviceId": {
    "{http://www.isapi.org/ver20/XMLSchema}unitType": "string",
    "{http://www.isapi.org/ver20/XMLSchema}periodNumber": "string",
    "{http://www.isapi.org/ver20/XMLSchema}buildingNumber": "string",
    "{http://www.isapi.org/ver20/XMLSchema}unitNumber": "string",
    "{http://www.isapi.org/ver20/XMLSchema}floorNumber": "string",
    "{http://www.isapi.org/ver20/XMLSchema}deviceIndex": "string",
    "{http://www.isapi.org/ver20/XMLSchema}communityNumber": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<DeviceId version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<unitType opt="outdoor,fence,acs">acs</unitType>
<periodNumber min="1" max="9">1</periodNumber>
<buildingNumber min="1" max="999">1</buildingNumber>
<unitNumber min="1" max="99">1</unitNumber>
<floorNumber min="-10" max="10">1</floorNumber>
<deviceIndex min="0" max="99">0</deviceIndex>
<communityNumber min="0" max="16">0</communityNumber>
</DeviceId>

```

## 95. `GET /ISAPI/VideoIntercom/ringTone/capabilities?format={value}`

- 观测次数：2
- 响应状态码：404
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "errorCode": "int",
  "errorMsg": "str",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

```text
{
	"statusCode":	4,
	"statusString":	"Invalid Operation",
	"subStatusCode":	"notSupport",
	"errorCode":	1073741825,
	"errorMsg":	"notSupport"
}
```

## 96. `GET /SDK/activateStatus`

- 观测次数：3
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}ActivateStatus": {
    "{http://www.isapi.org/ver20/XMLSchema}Activated": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<ActivateStatus  version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<Activated>true</Activated>
</ActivateStatus >

```

## 97. `GET /SDK/language`

- 观测次数：7
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}Language": {
    "{http://www.isapi.org/ver20/XMLSchema}type": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<Language version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<type>chinese</type>
</Language>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<Language version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<type>chinese</type>
</Language>

```

## 98. `POST /ISAPI/AccessControl/AcsEvent?format={value}&security={value}&iv=[REDACTED]`

- 观测次数：4358
- 响应状态码：200
- 请求 Content-Type：application/x-www-form-urlencoded; charset=UTF-8
- 响应 Content-Type：application/json

### 请求参数结构

```text
text
```

### 请求样例（已脱敏）

```text
{"AcsEventCond":{"searchID":"6b7faa99c5404b308e73e07f3a018534","searchResultPosition":0,"maxResults":20,"major":0,"minor":0,"startTime":"2026-07-17T00:00:00+08:00","endTime":"2026-07-17T23:59:59+08:00","timeReverseOrder":true}}
```

```text
{"AcsEventCond":{"searchID":"d909672d1c5548e2ac8ec6307f5385bc","searchResultPosition":0,"maxResults":20,"major":0,"minor":0,"startTime":"2026-07-17T00:00:00+08:00","endTime":"2026-07-17T23:59:59+08:00","timeReverseOrder":true}}
```

```text
{"AcsEventCond":{"searchID":"53f1ed44d1664d5ca30c9d168c799a9d","searchResultPosition":0,"maxResults":20,"major":0,"minor":0,"startTime":"2026-07-17T00:00:00+08:00","endTime":"2026-07-17T23:59:59+08:00","timeReverseOrder":true}}
```

```text
{"AcsEventCond":{"searchID":"56dac97090314a3c9ddbd0774767c83b","searchResultPosition":0,"maxResults":20,"major":0,"minor":0,"startTime":"2026-07-17T00:00:00+08:00","endTime":"2026-07-17T23:59:59+08:00","timeReverseOrder":true}}
```

### 响应参数结构

```json
{
  "AcsEvent": {
    "numOfMatches": "int",
    "responseStatusStrg": "str",
    "searchID": "str",
    "totalMatches": "int"
  }
}
```

### 响应样例（已脱敏）

```text
{
	"AcsEvent":	{
		"searchID":	"a712f43e1c99491596a05e68e8b77bbf",
		"totalMatches":	0,
		"responseStatusStrg":	"NO MATCH",
		"numOfMatches":	0
	}
}
```

```text
{
	"AcsEvent":	{
		"searchID":	"1fa02e8db4894ac08cdfe4bf9fae5d85",
		"totalMatches":	0,
		"responseStatusStrg":	"NO MATCH",
		"numOfMatches":	0
	}
}
```

```text
{
	"AcsEvent":	{
		"searchID":	"35e34df1a9f04bdeaa6a0a69450e1e9e",
		"totalMatches":	0,
		"responseStatusStrg":	"NO MATCH",
		"numOfMatches":	0
	}
}
```

```text
{
	"AcsEvent":	{
		"searchID":	"b9c183118cdf46619afea76967bc03ba",
		"totalMatches":	0,
		"responseStatusStrg":	"NO MATCH",
		"numOfMatches":	0
	}
}
```

## 99. `POST /ISAPI/AccessControl/AcsEventTotalNum?format={value}`

- 观测次数：8
- 响应状态码：200
- 请求 Content-Type：application/x-www-form-urlencoded; charset=UTF-8
- 响应 Content-Type：application/json

### 请求参数结构

```text
text
```

### 请求样例（已脱敏）

```text
{"AcsEventTotalNumCond":{"major":0,"minor":0}}
```

```text
{"AcsEventTotalNumCond":{"major":0,"minor":0}}
```

```text
{"AcsEventTotalNumCond":{"major":0,"minor":0}}
```

```text
{"AcsEventTotalNumCond":{"major":0,"minor":0}}
```

### 响应参数结构

```json
{
  "AcsEventTotalNum": {
    "totalNum": "int"
  }
}
```

### 响应样例（已脱敏）

```text
{
	"AcsEventTotalNum":	{
		"totalNum":	4516
	}
}
```

```text
{
	"AcsEventTotalNum":	{
		"totalNum":	4517
	}
}
```

```text
{
	"AcsEventTotalNum":	{
		"totalNum":	4517
	}
}
```

```text
{
	"AcsEventTotalNum":	{
		"totalNum":	4517
	}
}
```

## 100. `POST /ISAPI/AccessControl/CardInfo/Search?format={value}&security={value}&iv=[REDACTED]`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：application/x-www-form-urlencoded; charset=UTF-8
- 响应 Content-Type：application/json

### 请求参数结构

```text
text
```

### 请求样例（已脱敏）

```text
{"CardInfoSearchCond":{"searchID":"479c72b767f1468a97cddad36a25cef2","maxResults":30,"searchResultPosition":0,"EmployeeNoList":[{"employeeNo":"8007cff8f2395d0bfb47ee3b50457e969db2ba65257bea45cfef85f24b535401"}]}}
```

### 响应参数结构

```json
{
  "CardInfoSearch": {
    "numOfMatches": "int",
    "responseStatusStrg": "str",
    "searchID": "str",
    "totalMatches": "int"
  }
}
```

### 响应样例（已脱敏）

```text
{
	"CardInfoSearch":	{
		"searchID":	"479c72b767f1468a97cddad36a25cef2",
		"responseStatusStrg":	"NO MATCH",
		"numOfMatches":	0,
		"totalMatches":	0
	}
}
```

## 101. `POST /ISAPI/AccessControl/FingerPrintUpload?format={value}&security={value}&iv=[REDACTED]`

- 观测次数：1
- 响应状态码：400
- 请求 Content-Type：application/x-www-form-urlencoded; charset=UTF-8
- 响应 Content-Type：application/json

### 请求参数结构

```text
text
```

### 请求样例（已脱敏）

```text
{"FingerPrintCond":{"searchID":"7d31970b27a048ffae9db0eec129b0c5","employeeNo":"22cc0b5360542e75c1bb73b86ce0d71a9fae54d7abaa4d2977e2716bfd2622cc","cardReaderNo":1}}
```

### 响应参数结构

```json
{
  "errorCode": "int",
  "errorMsg": "str",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	6,
	"statusString":	"Invalid Content",
	"subStatusCode":	"badJsonContent",
	"errorCode":	1610612759,
	"errorMsg":	"cardReaderNo"
}
```

## 102. `POST /ISAPI/AccessControl/LocalAttendance/group?format={value}`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：application/x-www-form-urlencoded; charset=UTF-8
- 响应 Content-Type：application/json

### 请求参数结构

```text
text
```

### 请求样例（已脱敏）

```text
{"Group":{"groupName":"部门20260720192734"}}
```

### 响应参数结构

```json
{
  "id": "int",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	1,
	"statusString":	"OK",
	"subStatusCode":	"ok",
	"id":	8
}
```

## 103. `POST /ISAPI/AccessControl/LocalAttendance/groupSearch?format={value}`

- 观测次数：16
- 响应状态码：200
- 请求 Content-Type：application/x-www-form-urlencoded; charset=UTF-8
- 响应 Content-Type：application/json

### 请求参数结构

```text
text
```

### 请求样例（已脱敏）

```text
{"GroupSearchCond":{"searchID":"271644abc9fd4104bac26c52496780b2","searchResultPosition":0,"maxResults":10,"searchType":"all"}}
```

```text
{"GroupSearchCond":{"searchID":"4b870aba5ec14f638cbfbd428c8eb136","searchResultPosition":0,"maxResults":10,"searchType":"all"}}
```

```text
{"GroupSearchCond":{"searchID":"e2b0324760b24f2dbc55c5a090bef879","searchResultPosition":0,"maxResults":1,"searchType":"all"}}
```

```text
{"GroupSearchCond":{"searchID":"2c696be6ab484b21819e722eb878ec51","searchResultPosition":0,"maxResults":1,"groupId":1,"searchType":"id"}}
```

### 响应参数结构

```json
{
  "GroupSearchResult": {
    "GroupInfo": [
      {
        "groupId": "int",
        "groupName": "str",
        "personNumber": "int",
        "shiftId": "int",
        "shiftName": "str",
        "shiftType": "str"
      }
    ],
    "numOfMatches": "int",
    "responseStatusStrg": "str",
    "searchID": "str",
    "totalMatches": "int"
  }
}
```

### 响应样例（已脱敏）

```text
{
	"GroupSearchResult":	{
		"searchID":	"271644abc9fd4104bac26c52496780b2",
		"responseStatusStrg":	"OK",
		"numOfMatches":	7,
		"totalMatches":	7,
		"GroupInfo":	[{
				"groupId":	1,
				"groupName":	"公司",
				"personNumber":	25,
				"shiftId":	1,
				"shiftName":	"普通班次1",
				"shiftType":	"normal"
			}, {
				"groupId":	2,
				"groupName":	"行政部",
				"personNumber":	0,
				"shiftId":	1,
				"shiftName":	"普通班次1",
				"shiftType":	"normal"
			}, {
				"groupId":	3,
				"groupName":	"销售部",
				"personNumber":	0,
				"shiftId":	1,
				"shiftName":	"普通班次1",
				"shiftType":	"normal"
			}, {
				"groupId":	4,
				"groupName":	"财务部",
				"personNumber":	0,
				"shiftId":	1,
				"shiftName":	"普通班次1",
				"shiftType":	"normal"
			}, {
				"groupId":	5,
				"groupName":	"生产部",
				"personNumber":	0,
				"shiftId":	1,
				"shiftName":	"普通班次1",
				"shiftType":	"normal"
			}, {
				"groupId":	6,
				"groupName":	"采购部",
				"personNumber":	0,
				"shiftId":	1,
				"shiftName":	"普通班次1",
				"shiftType":	"normal"
			}, {
				"groupId":	7,
				"groupName":	"研发部",
				"personNumber":	0,
				"shiftId":	1,
				"shiftName":	"普通班次1",
				"shiftType":	"normal"
			}]
	}
}
```

```text
{
	"GroupSearchResult":	{
		"searchID":	"4b870aba5ec14f638cbfbd428c8eb136",
		"responseStatusStrg":	"OK",
		"numOfMatches":	7,
		"totalMatches":	7,
		"GroupInfo":	[{
				"groupId":	1,
				"groupName":	"公司",
				"personNumber":	25,
				"shiftId":	1,
				"shiftName":	"普通班次1",
				"shiftType":	"normal"
			}, {
				"groupId":	2,
				"groupName":	"行政部",
				"personNumber":	0,
				"shiftId":	1,
				"shiftName":	"普通班次1",
				"shiftType":	"normal"
			}, {
				"groupId":	3,
				"groupName":	"销售部",
				"personNumber":	0,
				"shiftId":	1,
				"shiftName":	"普通班次1",
				"shiftType":	"normal"
			}, {
				"groupId":	4,
				"groupName":	"财务部",
				"personNumber":	0,
				"shiftId":	1,
				"shiftName":	"普通班次1",
				"shiftType":	"normal"
			}, {
				"groupId":	5,
				"groupName":	"生产部",
				"personNumber":	0,
				"shiftId":	1,
				"shiftName":	"普通班次1",
				"shiftType":	"normal"
			}, {
				"groupId":	6,
				"groupName":	"采购部",
				"personNumber":	0,
				"shiftId":	1,
				"shiftName":	"普通班次1",
				"shiftType":	"normal"
			}, {
				"groupId":	7,
				"groupName":	"研发部",
				"personNumber":	0,
				"shiftId":	1,
				"shiftName":	"普通班次1",
				"shiftType":	"normal"
			}]
	}
}
```

```text
{
	"GroupSearchResult":	{
		"searchID":	"e2b0324760b24f2dbc55c5a090bef879",
		"responseStatusStrg":	"MORE",
		"numOfMatches":	1,
		"totalMatches":	7,
		"GroupInfo":	[{
				"groupId":	1,
				"groupName":	"公司",
				"personNumber":	25,
				"shiftId":	1,
				"shiftName":	"普通班次1",
				"shiftType":	"normal"
			}]
	}
}
```

```text
{
	"GroupSearchResult":	{
		"searchID":	"2c696be6ab484b21819e722eb878ec51",
		"responseStatusStrg":	"OK",
		"numOfMatches":	1,
		"totalMatches":	1,
		"GroupInfo":	[{
				"groupId":	1,
				"groupName":	"公司",
				"personNumber":	25,
				"shiftId":	1,
				"shiftName":	"普通班次1",
				"shiftType":	"normal"
			}]
	}
}
```

## 104. `POST /ISAPI/AccessControl/UserInfo/Record?format={value}&security={value}&iv=[REDACTED]`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：application/x-www-form-urlencoded; charset=UTF-8
- 响应 Content-Type：application/json

### 请求参数结构

```text
text
```

### 请求样例（已脱敏）

```text
{"UserInfo":{"employeeNo":"4441432f6930f7452ef99ef923a02be74ce86db879f95f822d739a555b20929e","name":"9f6d1639dcc333a974a7c272f9e55a278086e289ff32647ab9819cf95f3dd6ef","userType":"normal","Valid":{"enable":true,"beginTime":"2026-07-20T00:00:00","endTime":"2036-07-19T23:59:59","timeType":"local"},"doorRight":"1","RightPlan":[{"doorNo":1,"planTemplateNo":"1"}],"gender":"male","localUIRight":false,"maxOpenDoorTime":0,"userVerifyMode":"","groupId":2,"userLevel":"Employee","roomNumber":23,"floorNumber":12,"localPassword":"[REDACTED]"}}
```

### 响应参数结构

```json
{
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	1,
	"statusString":	"OK",
	"subStatusCode":	"ok"
}
```

## 105. `POST /ISAPI/AccessControl/UserInfo/Search?format={value}&security={value}&iv=[REDACTED]`

- 观测次数：8
- 响应状态码：200
- 请求 Content-Type：application/x-www-form-urlencoded; charset=UTF-8
- 响应 Content-Type：application/json

### 请求参数结构

```text
text
```

### 请求样例（已脱敏）

```text
{"UserInfoSearchCond":{"searchID":"3aa4dbf2e1c94b4486045c40905b1830","maxResults":20,"searchResultPosition":0}}
```

```text
{"UserInfoSearchCond":{"searchID":"bf148a1b86084905845b136e84cb5e0b","maxResults":20,"searchResultPosition":0}}
```

```text
{"UserInfoSearchCond":{"searchID":"066587cc16ca4d6493c18e922571998b","maxResults":20,"searchResultPosition":20}}
```

```text
{"UserInfoSearchCond":{"searchID":"7496415eee7141df87652185efc793cd","maxResults":20,"searchResultPosition":0,"EmployeeNoList":[{"employeeNo":"22ff0740e777499631bddf8c3cdf013507b952b8f909371d913e4a68f7a00872"}]}}
```

### 响应参数结构

```json
{
  "UserInfoSearch": {
    "UserInfo": [
      {
        "PersonInfoExtends": [
          {
            "value": "str"
          }
        ],
        "RightPlan": [
          {
            "doorNo": "int",
            "planTemplateNo": "str"
          }
        ],
        "Valid": {
          "beginTime": "str",
          "enable": "bool",
          "endTime": "str",
          "timeType": "str"
        },
        "belongGroup": "str",
        "closeDelayEnabled": "bool",
        "doorRight": "str",
        "employeeNo": "str",
        "faceURL": "str",
        "floorNumber": "int",
        "gender": "str",
        "groupId": "int",
        "localAtndPlanTemplateId": "int",
        "localPassword": "str",
        "localUIRight": "bool",
        "maxOpenDoorTime": "int",
        "name": "str",
        "numOfCard": "int",
        "numOfFace": "int",
        "openDoorTime": "int",
        "roomNumber": "int",
        "sortByNameFlag": "str",
        "sortByNamePosition": "int",
        "userType": "str"
      }
    ],
    "numOfMatches": "int",
    "responseStatusStrg": "str",
    "searchID": "str",
    "totalMatches": "int"
  }
}
```

### 响应样例（已脱敏）

```text
{
	"UserInfoSearch":	{
		"searchID":	"3aa4dbf2e1c94b4486045c40905b1830",
		"responseStatusStrg":	"MORE",
		"numOfMatches":	20,
		"totalMatches":	25,
		"UserInfo":	[{
				"employeeNo":	"5cf7d3266d4f4bdf3a7831cafd87f45c",
				"name":	"6d59d59a81b891137cea01e60332dba5",
				"userType":	"normal",
				"sortByNamePosition":	0,
				"sortByNameFlag":	"S",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2023-10-26T00:00:00",
					"endTime":	"2033-10-26T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000001.jpg@WEB000000000027"
			}, {
				"employeeNo":	"a54df54fc0e77798b8676d3f22c42821",
				"name":	"4850f53490faea93b314838ec8d589a5",
				"userType":	"normal",
				"sortByNamePosition":	1,
				"sortByNameFlag":	"X",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2023-11-03T00:00:00",
					"endTime":	"2033-11-02T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"female",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000002.jpg@WEB000000000028"
			}, {
				"employeeNo":	"d3ad3bd6db4a8439a4e21a553a0af1df",
				"name":	"fcd218bec04b96aaf2d28ef42aa56c5e",
				"userType":	"normal",
				"sortByNamePosition":	2,
				"sortByNameFlag":	"W",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2023-11-07T00:00:00",
					"endTime":	"2033-11-06T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000003.jpg@WEB000000000029"
			}, {
				"employeeNo":	"ab79fb16717de97b14e306c8a8bbeb1c",
				"name":	"d67772d6a3414dc61f316bf40103e258",
				"userType":	"normal",
				"sortByNamePosition":	3,
				"sortByNameFlag":	"C",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-05-13T00:00:00",
					"endTime":	"2035-05-12T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"female",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000004.jpg@WEB000000000030"
			}, {
				"employeeNo":	"29e3836c458852490b6724566f1ebc6b",
				"name":	"5f6c11e05897a1ce7a0c1cfc3108c2ef",
				"userType":	"normal",
				"sortByNamePosition":	4,
				"sortByNameFlag":	"G",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-08-19T00:00:00",
					"endTime":	"2035-08-18T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000005.jpg@WEB000000000031"
			}, {
				"employeeNo":	"fbfd6dc00bca5f1b2dce340720322b26",
				"name":	"201a913efcacb312a3a0ed0cde43bd04",
				"userType":	"normal",
				"sortByNamePosition":	5,
				"sortByNameFlag":	"D",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-08-19T00:00:00",
					"endTime":	"2035-08-18T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	1,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000006.jpg@WEB000000000032"
			}, {
				"employeeNo":	"87bf46617467665176b0130f64d94670",
				"name":	"dc02c66d06d6a94d2f3c86157cd58051",
				"userType":	"normal",
				"sortByNamePosition":	6,
				"sortByNameFlag":	"L",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-08-19T00:00:00",
					"endTime":	"2035-08-18T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000007.jpg@WEB000000000033"
			}, {
				"employeeNo":	"a9259a1d901e6b075c7245a5809555a5",
				"name":	"b45aecd20341adb9f3415ea4efaecd7a",
				"userType":	"normal",
				"sortByNamePosition":	7,
				"sortByNameFlag":	"L",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-08-19T00:00:00",
					"endTime":	"2035-08-18T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000008.jpg@WEB000000000034"
			}, {
				"employeeNo":	"ed3435941c835abfcde873801e55c444",
				"name":	"49b7ce47c9c4ed3c09e64c3f046205a0",
				"userType":	"normal",
				"sortByNamePosition":	8,
				"sortByNameFlag":	"S",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-08-27T00:00:00",
					"endTime":	"2035-08-26T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000009.jpg@WEB000000000035"
			}, {
				"employeeNo":	"6e1a851d9c536a84e7015b95dfc7e310",
				"name":	"313477f2384cf49a7f2af0bbd89bc481",
				"userType":	"normal",
				"sortByNamePosition":	9,
				"sortByNameFlag":	"D",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-10-23T00:00:00",
					"endTime":	"2035-10-22T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"female",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000010.jpg@WEB000000000036"
			}, {
				"employeeNo":	"26dffa0b57d27609da49cda70a8e95a3",
				"name":	"3e7d326fd721b0e93cae99bbdf62aa11",
				"userType":	"normal",
				"sortByNamePosition":	10,
				"sortByNameFlag":	"L",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-11-13T00:00:00",
					"endTime":	"2035-11-12T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"female",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000011.jpg@WEB000000000037"
			}, {
				"employeeNo":	"ea88106ffa05735a0793c4dc967c6083",
				"name":	"853d061c85ddf05ece11ff98f7f03bfd",
				"userType":	"normal",
				"sortByNamePosition":	11,
				"sortByNameFlag":	"D",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-11-20T00:00:00",
					"endTime":	"2035-11-19T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000012.jpg@WEB000000000038"
			}, {
				"employeeNo":	"c04ca39178aa59bab4739a7161b67825",
				"name":	"b9254f536b49526f762da4bb2720b486",
				"userType":	"normal",
				"sortByNamePosition":	12,
				"sortByNameFlag":	"S",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-11-20T00:00:00",
					"endTime":	"2035-11-19T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000013.jpg@WEB000000000039"
			}, {
				"employeeNo":	"9e760058b9863486c8dc44a2088bada4",
				"name":	"693f7177c3ae89476282fe333a8e3119",
				"userType":	"normal",
				"sortByNamePosition":	13,
				"sortByNameFlag":	"Z",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-11-20T00:00:00",
					"endTime":	"2035-11-19T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000014.jpg@WEB000000000040"
			}, {
				"employeeNo":	"f549e2abaaabb69bb168b4d818087fec",
				"name":	"72b2d5d1b61c39562766b2b276d6ec16",
				"userType":	"normal",
				"sortByNamePosition":	14,
				"sortByNameFlag":	"Z",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-11-21T00:00:00",
					"endTime":	"2035-11-20T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000015.jpg@WEB000000000041"
			}, {
				"employeeNo":	"819981de4ed681ec1771c78106ae5126",
				"name":	"72cb0d673dabb5791710ed671029201d",
				"userType":	"normal",
				"sortByNamePosition":	15,
				"sortByNameFlag":	"X",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-11-24T00:00:00",
					"endTime":	"2035-11-23T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"female",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000016.jpg@WEB000000000042"
			}, {
				"employeeNo":	"1239a4e373d38599aad2738fb5153af5",
				"name":	"dc791042a0b6cc033992ea89f0c89922",
				"userType":	"normal",
				"sortByNamePosition":	16,
				"sortByNameFlag":	"Z",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-12-09T00:00:00",
					"endTime":	"2035-12-08T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"female",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000017.jpg@WEB000000000043"
			}, {
				"employeeNo":	"5532f145400ce5f531943a094ccf7f64",
				"name":	"baa0bbbadaaaea172f6f6ab45cf4df7c",
				"userType":	"normal",
				"sortByNamePosition":	17,
				"sortByNameFlag":	"F",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-12-15T00:00:00",
					"endTime":	"2035-12-14T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000018.jpg@WEB000000000044"
			}, {
				"employeeNo":	"d61f145e80d0ba0e76333b85986b6100",
				"name":	"bd5f23b0ba14572e7225b0b31fefc4aa",
				"userType":	"normal",
				"sortByNamePosition":	18,
				"sortByNameFlag":	"Z",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-12-17T00:00:00",
					"endTime":	"2035-12-16T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000019.jpg@WEB000000000045"
			}, {
				"employeeNo":	"5a89e85e805ebdf9897e5b41b95f9afe",
				"name":	"05bcdab674c1dfa6ec65aa8d0e60a3e4",
				"userType":	"normal",
				"sortByNamePosition":	19,
				"sortByNameFlag":	"T",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-12-20T00:00:00",
					"endTime":	"2035-12-19T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000020.jpg@WEB000000000046"
			}]
	}
}
```

```text
{
	"UserInfoSearch":	{
		"searchID":	"bf148a1b86084905845b136e84cb5e0b",
		"responseStatusStrg":	"MORE",
		"numOfMatches":	20,
		"totalMatches":	26,
		"UserInfo":	[{
				"employeeNo":	"148958f817cfe5f2e44d31c468e9973f",
				"name":	"fe7d8adf8e3ce0632d249de695a89d15",
				"userType":	"normal",
				"sortByNamePosition":	0,
				"sortByNameFlag":	"S",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2023-10-26T00:00:00",
					"endTime":	"2033-10-26T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000001.jpg@WEB000000000047"
			}, {
				"employeeNo":	"db83d951b163208f7a42c30002da97e7",
				"name":	"667ca6b2b1284b287415ce59ec8d4695",
				"userType":	"normal",
				"sortByNamePosition":	1,
				"sortByNameFlag":	"X",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2023-11-03T00:00:00",
					"endTime":	"2033-11-02T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"female",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000002.jpg@WEB000000000048"
			}, {
				"employeeNo":	"d5597b5195a3ef006f111c1b076ec160",
				"name":	"6d76977eb20b0dc3c0bd7e7b063df47b",
				"userType":	"normal",
				"sortByNamePosition":	2,
				"sortByNameFlag":	"W",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2023-11-07T00:00:00",
					"endTime":	"2033-11-06T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000003.jpg@WEB000000000049"
			}, {
				"employeeNo":	"53b0ff03095383969f4faf942297667f",
				"name":	"f926bafa6ed188acc829156a9913d1ab",
				"userType":	"normal",
				"sortByNamePosition":	3,
				"sortByNameFlag":	"C",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-05-13T00:00:00",
					"endTime":	"2035-05-12T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"female",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000004.jpg@WEB000000000050"
			}, {
				"employeeNo":	"db8e298fab5ce6a496d79e2a0fb6225f",
				"name":	"8e56a6cbe29e6d1e5fbf4fe8a3535bad",
				"userType":	"normal",
				"sortByNamePosition":	4,
				"sortByNameFlag":	"G",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-08-19T00:00:00",
					"endTime":	"2035-08-18T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000005.jpg@WEB000000000051"
			}, {
				"employeeNo":	"4dfb10f21d466938e5126bfdb5f7db58",
				"name":	"f7bcb214657daf065b87561b2c4541aa",
				"userType":	"normal",
				"sortByNamePosition":	5,
				"sortByNameFlag":	"D",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-08-19T00:00:00",
					"endTime":	"2035-08-18T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	1,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000006.jpg@WEB000000000052"
			}, {
				"employeeNo":	"c8afc8ce32df35191400091f4eda040b",
				"name":	"049c9277f9793095165cd5163b8137b5",
				"userType":	"normal",
				"sortByNamePosition":	6,
				"sortByNameFlag":	"L",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-08-19T00:00:00",
					"endTime":	"2035-08-18T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000007.jpg@WEB000000000053"
			}, {
				"employeeNo":	"fd6ca7e9059e26cb89d73cd755985f85",
				"name":	"65e6bded37d81f65471e8b5ef1400429",
				"userType":	"normal",
				"sortByNamePosition":	7,
				"sortByNameFlag":	"L",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-08-19T00:00:00",
					"endTime":	"2035-08-18T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000008.jpg@WEB000000000054"
			}, {
				"employeeNo":	"165f37405f7db76d1fcee5c799274cd0",
				"name":	"68518dddd892ab8d90e1864cc7b48fee",
				"userType":	"normal",
				"sortByNamePosition":	8,
				"sortByNameFlag":	"S",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-08-27T00:00:00",
					"endTime":	"2035-08-26T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000009.jpg@WEB000000000055"
			}, {
				"employeeNo":	"157c2b07a8bec4bbc71af0c5dfa9a5fa",
				"name":	"5575e17f1026192bfe19c2790fb68a72",
				"userType":	"normal",
				"sortByNamePosition":	9,
				"sortByNameFlag":	"D",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-10-23T00:00:00",
					"endTime":	"2035-10-22T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"female",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000010.jpg@WEB000000000056"
			}, {
				"employeeNo":	"a13575cba6c253df9e9d1e29765fad3f",
				"name":	"27da071222cf4f652a75faa4e952fe37",
				"userType":	"normal",
				"sortByNamePosition":	10,
				"sortByNameFlag":	"L",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-11-13T00:00:00",
					"endTime":	"2035-11-12T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"female",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000011.jpg@WEB000000000057"
			}, {
				"employeeNo":	"f939121f455b8bf165f8f329f3bf19d9",
				"name":	"f2ef72c395722481fd9efa8c2f960210",
				"userType":	"normal",
				"sortByNamePosition":	11,
				"sortByNameFlag":	"D",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-11-20T00:00:00",
					"endTime":	"2035-11-19T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000012.jpg@WEB000000000058"
			}, {
				"employeeNo":	"5e3dbb58be51027386d3f39b066b5ffa",
				"name":	"4df665203b6434ae47062257144f53fc",
				"userType":	"normal",
				"sortByNamePosition":	12,
				"sortByNameFlag":	"S",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-11-20T00:00:00",
					"endTime":	"2035-11-19T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000013.jpg@WEB000000000059"
			}, {
				"employeeNo":	"8a6a71b494def42a28dc6786a3f82b6a",
				"name":	"899d25e4e0a53fffdda0517b4a027d38",
				"userType":	"normal",
				"sortByNamePosition":	13,
				"sortByNameFlag":	"Z",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-11-20T00:00:00",
					"endTime":	"2035-11-19T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000014.jpg@WEB000000000060"
			}, {
				"employeeNo":	"a5242c75622bac2754a53eab1f518c7d",
				"name":	"6950037dc8f95a0e16b01ba78d7d298e",
				"userType":	"normal",
				"sortByNamePosition":	14,
				"sortByNameFlag":	"Z",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-11-21T00:00:00",
					"endTime":	"2035-11-20T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000015.jpg@WEB000000000061"
			}, {
				"employeeNo":	"2d51a961900f6785992fcf4010d1cd2f",
				"name":	"a3a5b5849c9145bd13a47cbe30c21c70",
				"userType":	"normal",
				"sortByNamePosition":	15,
				"sortByNameFlag":	"X",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-11-24T00:00:00",
					"endTime":	"2035-11-23T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"female",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000016.jpg@WEB000000000062"
			}, {
				"employeeNo":	"0907dd8779d563dd40973994be12c9cc",
				"name":	"be309470c08da432df48f13a96c099d7",
				"userType":	"normal",
				"sortByNamePosition":	16,
				"sortByNameFlag":	"Z",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-12-09T00:00:00",
					"endTime":	"2035-12-08T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"female",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000017.jpg@WEB000000000063"
			}, {
				"employeeNo":	"d9bcced11f3330c726084e752b75f864",
				"name":	"1aab272c2b8f2ddf4ee428c4994eb788",
				"userType":	"normal",
				"sortByNamePosition":	17,
				"sortByNameFlag":	"F",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-12-15T00:00:00",
					"endTime":	"2035-12-14T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000018.jpg@WEB000000000064"
			}, {
				"employeeNo":	"99b35fe8f21b045a85ef60256cd71ce5",
				"name":	"1cbb6d19bd71a1763ba98e1124b3f365",
				"userType":	"normal",
				"sortByNamePosition":	18,
				"sortByNameFlag":	"Z",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-12-17T00:00:00",
					"endTime":	"2035-12-16T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000019.jpg@WEB000000000065"
			}, {
				"employeeNo":	"711e857305b456b4fa1653a3d17821b2",
				"name":	"2cf87533a748a2e5cb3a9c2581cbcf50",
				"userType":	"normal",
				"sortByNamePosition":	19,
				"sortByNameFlag":	"T",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-12-20T00:00:00",
					"endTime":	"2035-12-19T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000020.jpg@WEB000000000066"
			}]
	}
}
```

```text
{
	"UserInfoSearch":	{
		"searchID":	"066587cc16ca4d6493c18e922571998b",
		"responseStatusStrg":	"OK",
		"numOfMatches":	6,
		"totalMatches":	26,
		"UserInfo":	[{
				"employeeNo":	"b879a5f8ce2266471ed24f7a256c2950",
				"name":	"b607ff81b9c4ea42f77e8fb5861f3a77",
				"userType":	"normal",
				"sortByNamePosition":	20,
				"sortByNameFlag":	"H",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-06-26T00:00:00",
					"endTime":	"2035-06-25T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000021.jpg@WEB000000000067"
			}, {
				"employeeNo":	"0f7e8c56398b7150a34bb26eccd10543",
				"name":	"ae69af7b7329ff29d93cbfa824126e35",
				"userType":	"normal",
				"sortByNamePosition":	21,
				"sortByNameFlag":	"C",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2025-10-23T00:00:00",
					"endTime":	"2035-10-22T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"female",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000022.jpg@WEB000000000068"
			}, {
				"employeeNo":	"c5b764b529809c6054e26f12856664f7",
				"name":	"cacf33f4dbe70e44bc547ec94d65501e",
				"userType":	"normal",
				"sortByNamePosition":	22,
				"sortByNameFlag":	"Z",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2026-02-10T00:00:00",
					"endTime":	"2036-02-09T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000023.jpg@WEB000000000069"
			}, {
				"employeeNo":	"a8f51b3296f905928def6f03f4e7736f",
				"name":	"aff0fe72c07a81e69bb3f961307f7a80",
				"userType":	"normal",
				"sortByNamePosition":	23,
				"sortByNameFlag":	"Q",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2026-03-19T00:00:00",
					"endTime":	"2036-03-18T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"female",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000024.jpg@WEB000000000070"
			}, {
				"employeeNo":	"b97ab0335e2922769c7d8ac2abd68721",
				"name":	"f8ebfbe99ac2a514673414a6f6607062",
				"userType":	"normal",
				"sortByNamePosition":	24,
				"sortByNameFlag":	"L",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2026-05-15T00:00:00",
					"endTime":	"2036-05-14T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	0,
				"floorNumber":	0,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	1,
				"groupId":	1,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}],
				"faceURL":	"http://127.0.0.1:5051/LOCALS/pic/enrlFace/0/0000000025.jpg@WEB000000000071"
			}, {
				"employeeNo":	"e1b27410435e1bdc68e95c4dd1772157a4ce27beb9c0e4be9e8cf03d7abb4a24",
				"name":	"eb72aadaf8c493f86b76e467bcfbcabf06441bda72d29103f2cacba046d0aa4b",
				"userType":	"normal",
				"sortByNamePosition":	25,
				"sortByNameFlag":	"C",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2026-07-20T00:00:00",
					"endTime":	"2036-07-19T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	23,
				"floorNumber":	12,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	0,
				"groupId":	2,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}]
			}]
	}
}
```

```text
{
	"UserInfoSearch":	{
		"searchID":	"7496415eee7141df87652185efc793cd",
		"responseStatusStrg":	"OK",
		"numOfMatches":	1,
		"totalMatches":	1,
		"UserInfo":	[{
				"employeeNo":	"22ff0740e777499631bddf8c3cdf013507b952b8f909371d913e4a68f7a00872",
				"name":	"5edbc3ccff50788d8588850795d0355989c917fdd92df3703eced394ea38b583",
				"userType":	"normal",
				"sortByNamePosition":	0,
				"sortByNameFlag":	"C",
				"closeDelayEnabled":	false,
				"Valid":	{
					"enable":	true,
					"beginTime":	"2026-07-20T00:00:00",
					"endTime":	"2036-07-19T23:59:59",
					"timeType":	"local"
				},
				"belongGroup":	"",
				"localPassword":	"[REDACTED]",
				"doorRight":	"1",
				"RightPlan":	[{
						"doorNo":	1,
						"planTemplateNo":	"1"
					}],
				"maxOpenDoorTime":	0,
				"openDoorTime":	0,
				"roomNumber":	23,
				"floorNumber":	12,
				"localUIRight":	false,
				"gender":	"male",
				"numOfCard":	0,
				"numOfFace":	0,
				"groupId":	2,
				"localAtndPlanTemplateId":	0,
				"PersonInfoExtends":	[{
						"value":	""
					}]
			}]
	}
}
```

## 106. `POST /ISAPI/Intelligent/FDLib/FDSearch?format={value}`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：application/x-www-form-urlencoded; charset=UTF-8
- 响应 Content-Type：application/json

### 请求参数结构

```text
text
```

### 请求样例（已脱敏）

```text
{"searchResultPosition":0,"maxResults":1,"faceLibType":"blackFD","FDID":"1","FPID":"gonghao123"}
```

### 响应参数结构

```json
{
  "numOfMatches": "int",
  "responseStatusStrg": "str",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str",
  "totalMatches": "int"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	1,
	"statusString":	"OK",
	"subStatusCode":	"ok",
	"responseStatusStrg":	"NO MATCH",
	"numOfMatches":	0,
	"totalMatches":	0
}
```

## 107. `POST /ISAPI/Security/sessionLogin?timeStamp={value}`

- 观测次数：2
- 响应状态码：200
- 请求 Content-Type：application/x-www-form-urlencoded; charset=UTF-8
- 响应 Content-Type：application/xml

### 请求参数结构

```text
text
```

### 请求样例（已脱敏）

```text
<SessionLogin><userName>[REDACTED]</userName><password>[REDACTED]</password><sessionID>[REDACTED]</sessionID><isSessionIDValidLongTerm>false</isSessionIDValidLongTerm><sessionIDVersion>2</sessionIDVersion><isNeedSessionTag>true</isNeedSessionTag></SessionLogin>
```

```text
<SessionLogin><userName>[REDACTED]</userName><password>[REDACTED]</password><sessionID>[REDACTED]</sessionID><isSessionIDValidLongTerm>false</isSessionIDValidLongTerm><sessionIDVersion>2</sessionIDVersion><isNeedSessionTag>true</isNeedSessionTag></SessionLogin>
```

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}SessionLogin": {
    "{http://www.isapi.org/ver20/XMLSchema}statusValue": "string",
    "{http://www.isapi.org/ver20/XMLSchema}statusString": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isDefaultPassword": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isRiskPassword": "string",
    "{http://www.isapi.org/ver20/XMLSchema}isActivated": "string",
    "{http://www.isapi.org/ver20/XMLSchema}sessionTag": "string",
    "{http://www.isapi.org/ver20/XMLSchema}sessionIDVersion": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<SessionLogin version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<statusValue>200</statusValue>
<statusString>OK</statusString>
<isDefaultPassword>false</isDefaultPassword>
<isRiskPassword>false</isRiskPassword>
<isActivated>true</isActivated>
<sessionTag>[REDACTED]</sessionTag>
<sessionIDVersion>2</sessionIDVersion>
</SessionLogin>

```

## 108. `PUT /ISAPI/AccessControl/LocalAttendance/group/8?format={value}`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：application/x-www-form-urlencoded; charset=UTF-8
- 响应 Content-Type：application/json

### 请求参数结构

```text
text
```

### 请求样例（已脱敏）

```text
{"Group":{"groupName":"部门修改"}}
```

### 响应参数结构

```json
{
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	1,
	"statusString":	"OK",
	"subStatusCode":	"ok"
}
```

## 109. `PUT /ISAPI/AccessControl/RemoteControl/door/1`

- 观测次数：4
- 响应状态码：200
- 请求 Content-Type：application/x-www-form-urlencoded; charset=UTF-8
- 响应 Content-Type：application/xml

### 请求参数结构

```text
text
```

### 请求样例（已脱敏）

```text
<RemoteControlDoor xmlns="http://www.isapi.org/ver20/XMLSchema" version="2.0"><cmd>open</cmd></RemoteControlDoor>
```

```text
<RemoteControlDoor xmlns="http://www.isapi.org/ver20/XMLSchema" version="2.0"><cmd>close</cmd></RemoteControlDoor>
```

```text
<RemoteControlDoor xmlns="http://www.isapi.org/ver20/XMLSchema" version="2.0"><cmd>alwaysOpen</cmd></RemoteControlDoor>
```

```text
<RemoteControlDoor xmlns="http://www.isapi.org/ver20/XMLSchema" version="2.0"><cmd>alwaysClose</cmd></RemoteControlDoor>
```

### 响应参数结构

```json
{
  "{http://www.hikvision.com/ver10/XMLSchema}ResponseStatus": {
    "{http://www.hikvision.com/ver10/XMLSchema}requestURL": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusCode": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}statusString": "string",
    "{http://www.hikvision.com/ver10/XMLSchema}subStatusCode": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>1</statusCode>
<statusString>OK</statusString>
<subStatusCode>ok</subStatusCode>
</ResponseStatus>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>1</statusCode>
<statusString>OK</statusString>
<subStatusCode>ok</subStatusCode>
</ResponseStatus>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>1</statusCode>
<statusString>OK</statusString>
<subStatusCode>ok</subStatusCode>
</ResponseStatus>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="1.0" xmlns="http://www.hikvision.com/ver10/XMLSchema">
<requestURL></requestURL>
<statusCode>1</statusCode>
<statusString>OK</statusString>
<subStatusCode>ok</subStatusCode>
</ResponseStatus>

```

## 110. `PUT /ISAPI/AccessControl/UserInfo/Delete?format={value}&security={value}&iv=[REDACTED]`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：application/x-www-form-urlencoded; charset=UTF-8
- 响应 Content-Type：application/json

### 请求参数结构

```text
text
```

### 请求样例（已脱敏）

```text
{"UserInfoDelCond":{"EmployeeNoList":[{"employeeNo":"10df8e687dc0446ebffb61e9904dfa7f0362b27c0475387ec6ce729c0b26483d"}]}}
```

### 响应参数结构

```json
{
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	1,
	"statusString":	"OK",
	"subStatusCode":	"ok"
}
```

## 111. `PUT /ISAPI/AccessControl/UserInfo/Modify?format={value}&security={value}&iv=[REDACTED]`

- 观测次数：1
- 响应状态码：200
- 请求 Content-Type：application/x-www-form-urlencoded; charset=UTF-8
- 响应 Content-Type：application/json

### 请求参数结构

```text
text
```

### 请求样例（已脱敏）

```text
{"UserInfo":{"employeeNo":"a3850bd9fb3cb093b52b067fa48330193748bc18b35661ef9f7e6bd419c47667","name":"6771f26d8972c11472793307e6cd9256738b426bafc73e7730ac5a9cdae287b5","userType":"normal","Valid":{"enable":true,"beginTime":"2026-07-21T00:00:00","endTime":"2036-07-20T23:59:59","timeType":"local"},"doorRight":"1","RightPlan":[{"doorNo":1,"planTemplateNo":"1"}],"gender":"female","localUIRight":false,"maxOpenDoorTime":0,"userVerifyMode":"","groupId":3,"userLevel":"Employee","roomNumber":34,"floorNumber":23,"localPassword":"[REDACTED]"}}
```

### 响应参数结构

```json
{
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	1,
	"statusString":	"OK",
	"subStatusCode":	"ok"
}
```

## 112. `PUT /ISAPI/Intelligent/FDLib/FDSetUp?format={value}&token=[REDACTED]`

- 观测次数：2
- 响应状态码：400
- 请求 Content-Type：multipart/form-data; boundary=----WebKitFormBoundary2gO3gBxB50SxtDTJ, multipart/form-data; boundary=----WebKitFormBoundaryJ6ez8vdulrgN7jYE
- 响应 Content-Type：application/json

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "errorCode": "int",
  "errorMsg": "str",
  "statusCode": "int",
  "statusString": "str",
  "subStatusCode": "str"
}
```

### 响应样例（已脱敏）

```text
{
	"statusCode":	6,
	"statusString":	"Invalid Content",
	"subStatusCode":	"SubpicAnalysisModelingError",
	"errorCode":	1610612791,
	"errorMsg":	"saveFacePic"
}
```

```text
{
	"statusCode":	6,
	"statusString":	"Invalid Content",
	"subStatusCode":	"SubpicAnalysisModelingError",
	"errorCode":	1610612791,
	"errorMsg":	"saveFacePic"
}
```

## 113. `PUT /ISAPI/Security/sessionHeartbeat`

- 观测次数：16868
- 响应状态码：200
- 请求 Content-Type：无请求体
- 响应 Content-Type：application/xml

### 请求参数结构

未观测到请求体或响应体。

### 请求样例（已脱敏）

未观测到请求体或响应体。

### 响应参数结构

```json
{
  "{http://www.isapi.org/ver20/XMLSchema}RequestStatus": {
    "{http://www.isapi.org/ver20/XMLSchema}RequestURL": "string",
    "{http://www.isapi.org/ver20/XMLSchema}statusCode": "string",
    "{http://www.isapi.org/ver20/XMLSchema}statusString": "string",
    "{http://www.isapi.org/ver20/XMLSchema}subStatusCode": "string"
  }
}
```

### 响应样例（已脱敏）

```text
<?xml version="1.0" encoding="UTF-8"?>
<RequestStatus version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<RequestURL>/ISAPI/Security/sessionHeartbeat</RequestURL>
<statusCode>1</statusCode>
<statusString>OK</statusString>
<subStatusCode>ok</subStatusCode>
</RequestStatus>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<RequestStatus version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<RequestURL>/ISAPI/Security/sessionHeartbeat</RequestURL>
<statusCode>1</statusCode>
<statusString>OK</statusString>
<subStatusCode>ok</subStatusCode>
</RequestStatus>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<RequestStatus version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<RequestURL>/ISAPI/Security/sessionHeartbeat</RequestURL>
<statusCode>1</statusCode>
<statusString>OK</statusString>
<subStatusCode>ok</subStatusCode>
</RequestStatus>

```

```text
<?xml version="1.0" encoding="UTF-8"?>
<RequestStatus version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">
<RequestURL>/ISAPI/Security/sessionHeartbeat</RequestURL>
<statusCode>1</statusCode>
<statusString>OK</statusString>
<subStatusCode>ok</subStatusCode>
</RequestStatus>

```
