# 智能剃须刀 IoT 小程序接口文档

本文档是智能剃须刀（Smart Shaver）IoT 设备管理小程序后端的完整接口规范，描述用户、设备、录音、用户素材四类接口。

后端项目基于 Spring Boot 2.7 + MyBatis-Plus + MySQL 8，参考 `elebike` 项目架构。

---

## 一、通用约定

### Base URL

- 本地开发：`http://localhost:8080`
- 外网透传：`https://1664aplb7536.vicp.fun`（开发期 ngrok/vicp 内网穿透地址，按实际为准）

### 超时

- 默认请求超时：`15000ms`

### 鉴权

- 登录成功后，前端从响应体 `data.token` 取得 token，缓存到本地 `shaver.login`。
- 后续请求在请求头中携带：

```http
Authorization: <token>
```

> 注意：**裸 token，不带 `Bearer ` 前缀**。后端签发的是无前缀的 JWT。

- 除 `POST /api/user/login` 外，所有 `/api/**` 接口都需要鉴权；未登录或 token 失效返回 `2000` / `2001`。

### 请求头

- 普通请求默认：

```http
Content-Type: application/json
```

- 上传接口（录音、素材）使用：

```http
Content-Type: multipart/form-data
```

文件字段名固定为 `file`。

### 统一响应格式

所有接口统一返回如下结构，HTTP 状态码始终为 `200`（业务错误通过 `code` 区分）：

```json
{
  "code": "200",
  "message": "success",
  "data": {}
}
```

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| code | string | 业务状态码。`"200"` 表示成功，其它为错误码（见错误码表） |
| message | string | 文案，错误时前端可直接展示 |
| data | object/array/null | 业务数据，无数据时为 `null` |

> 上传接口的响应体也是上述 JSON。前端对上传响应会尝试 `JSON.parse(response.data)`，因此后端**必须**显式设置 `Content-Type: application/json`（不要让 multipart 响应变成字符串）。

### 错误码表

| code | 含义 | 触发场景 |
| --- | --- | --- |
| `200` | 成功 | — |
| `1000` | 参数错误 | 必填项缺失、格式不合法 |
| `1001` | 文件格式不支持 | 上传文件后缀/类型不在白名单 |
| `1002` | 文件超过大小限制 | 超出单文件限制（录音 10MB / 图片 5MB） |
| `1003` | 微信登录失败 | `code` 无效或微信接口异常 |
| `2000` | 未登录 / token 无效 | 缺失或无法解析 token |
| `2001` | Token 已过期 | JWT 过期 |
| `3001` | 设备已绑定他人 | 绑定时设备归属他人 |
| `3002` | 设备绑定失败 | 绑定异常 |
| `3003` | 设备未绑定 | 操作的设备不存在或不属于当前用户 |
| `3004` | 设备不属于当前用户 | 越权操作他人设备 |
| `3005` | 设备不存在 | deviceId 无对应记录 |
| `3006` | 设备名称不能为空 | 改名为空 |
| `3007` | 设备数量超限 | 单用户最多 6 台设备 |
| `3101` | 录音上传失败 | 录音文件存储异常 |
| `3102` | 录音不存在 | 删除时 recordId 找不到 |
| `3201` | 素材数量超限 | 单个 tab 最多 4 个素材 |
| `3202` | 素材不存在 | imageId 找不到或不属于当前用户 |
| `3203` | 素材类型不合法 | type 非 `animation` / `image` |
| `3204` | 素材上传失败 | 文件存储异常 |
| `5000` | 系统未知异常 | 兜底 |
| `5001` | 数据库操作失败 | — |

### 文件约束

- 录音文件：建议 `mp3` / `m4a` / `aac`，单文件 ≤ **10MB**
- 图片 / 动画素材：建议 `png` / `jpg` / `jpeg` / `gif` / `webp`，单文件 ≤ **5MB**

### 文件访问

- 接口返回的 `url` 字段为**相对路径**，例如 `/uploads/record/2024/xxx.mp3`。
- 前端拼接 Base URL 访问，如 `http://localhost:8080/uploads/record/xxx.mp3`。
- 后端通过静态资源映射把 `/uploads/**` 指向本地磁盘目录。

---

## 二、用户接口

### 1. 微信登录

小程序首次进入通过 `wx.login()` 拿到 `code`，换取 openid 与后端 token。本接口**不需要**鉴权。

- URL：`/api/user/login`
- Method：`POST`
- Content-Type：`application/json`

请求参数：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| code | string | 是 | `wx.login()` 返回的 code |
| nickname | string | 否 | 用户昵称，首次登录用于初始化用户名 |

请求示例：

```json
{
  "code": "0a3xxx...",
  "nickname": "张三"
}
```

响应示例：

```json
{
  "code": "200",
  "message": "success",
  "data": {
    "token": "eyJhbGciOi...",
    "openid": "oXXXXXXXXXXX",
    "name": "张三"
  }
}
```

> **dev mock 模式**：当 `wechat.appid` / `wechat.secret` 未配置，或请求头携带 `X-Mock-Openid` 时，后端跳过微信调用，直接用该 openid 发放 token，方便本地调试。生产环境应配置真实 appid/secret。

### 2. 获取当前用户信息

- URL：`/api/user/info`
- Method：`GET`

请求参数：无

响应示例：

```json
{
  "code": "200",
  "message": "success",
  "data": {
    "openid": "oXXXXXXXXXXX",
    "name": "张三",
    "avatar": "/uploads/avatar/xxx.png"
  }
}
```

### 3. 修改用户名

- URL：`/api/user/change_name`
- Method：`POST`
- Content-Type：`application/json`

请求参数：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| name | string | 是 | 新用户名 |

请求示例：

```json
{
  "name": "张三"
}
```

响应示例：

```json
{
  "code": "200",
  "message": "success",
  "data": "用户名修改成功"
}
```

---

## 三、设备接口

### 4. 绑定设备

将设备绑定到当前登录用户。同一设备同时只能归属一个用户。

- URL：`/api/device/bind`
- Method：`POST`
- Content-Type：`application/json`

请求参数：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| deviceId | string | 是 | 设备 ID（设备出厂唯一编号） |
| type | string | 否 | 设备类型，不传默认 `shaver`（剃须刀） |
| name | string | 否 | 设备名称，不传则使用默认名 |
| model | string | 否 | 设备型号 |
| serialNumber | string | 否 | 序列号 |
| macAddress | string | 否 | MAC 地址 |

请求示例：

```json
{
  "deviceId": "SHA-2024-0001",
  "type": "shaver",
  "name": "我的剃须刀",
  "model": "Pro-X1"
}
```

业务规则：

- 若设备已被他人绑定，返回 `3001`。
- 若设备已被本人绑定，视为重复绑定，直接返回成功。
- 单个用户最多绑定 6 台设备，超过返回 `3007`。

响应示例：

```json
{
  "code": "200",
  "message": "success",
  "data": "绑定成功"
}
```

### 5. 解绑设备

解除当前用户与设备的绑定关系。删除设备的同时会级联清理该设备下的录音。

- URL：`/api/device/unbind`
- Method：`POST`
- Content-Type：`application/json`

请求参数：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| deviceId | string | 是 | 设备 ID |

请求示例：

```json
{
  "deviceId": "SHA-2024-0001"
}
```

响应示例：

```json
{
  "code": "200",
  "message": "success",
  "data": "解绑成功"
}
```

### 6. 获取当前用户设备列表

查询当前登录用户绑定的设备列表。前端基于该接口返回数据实例化设备对象；列表中每台设备会内联其当前唯一录音。

- URL：`/api/device/list`
- Method：`GET`

请求参数：无

响应示例：

```json
{
  "code": "200",
  "message": "success",
  "data": [
    {
      "deviceId": "SHA-2024-0001",
      "type": "shaver",
      "name": "我的剃须刀",
      "model": "Pro-X1",
      "serialNumber": "SN20240001",
      "macAddress": "AA:BB:CC:DD:EE:FF",
      "firmwareVersion": "1.2.0",
      "hardwareVersion": "V2",
      "batteryLevel": 86,
      "status": 1,
      "lastOnlineTime": "2024-06-01 12:00:00",
      "bindTime": "2024-05-20 09:30:00",
      "detailPage": "/pages/device/detail",
      "recording": {
        "recordId": "rec-001",
        "url": "/uploads/record/2024/rec-001.mp3",
        "waveform": [4, 8, 12, 6],
        "duration": 3200
      }
    }
  ]
}
```

设备字段：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| deviceId | string | 是 | 设备 ID。前端兼容 `bluetoothId`、`id` |
| type | string | 是 | 设备类型，剃须刀固定 `shaver`。前端兼容 `deviceType` |
| name | string | 否 | 设备名称。前端兼容 `deviceName` |
| model | string | 否 | 设备型号 |
| serialNumber | string | 否 | 序列号 |
| macAddress | string | 否 | MAC 地址 |
| firmwareVersion | string | 否 | 固件版本 |
| hardwareVersion | string | 否 | 硬件版本 |
| batteryLevel | int | 否 | 电量百分比 0–100 |
| status | int | 否 | 在线状态：0 离线 / 1 在线 |
| lastOnlineTime | string | 否 | 最后在线时间 |
| bindTime | string | 否 | 绑定时间 |
| detailPage | string | 否 | 设备详情页路径 |
| recording | object/null | 否 | 当前唯一录音，无录音时为 `null`。前端兼容 `record` |

> 前端兼容说明：若后端返回了 `recordings` / `records` / `recordList` / `recordingList` 数组，前端只会取第一条。推荐后端直接返回 `recording` 单对象。

### 7. 获取设备详情

查询指定设备详情。返回结构同设备列表中的单个设备对象。

- URL：`/api/device/detail`
- Method：`GET`

Query 参数：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| deviceId | string | 是 | 设备 ID |

请求示例：

```http
GET /api/device/detail?deviceId=SHA-2024-0001
```

### 8. 上报/更新设备信息

设备或小程序上报最新的设备状态（电量、固件、在线状态等），IoT 场景必需。

- URL：`/api/device/update`
- Method：`POST`
- Content-Type：`application/json`

请求参数：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| deviceId | string | 是 | 设备 ID |
| name | string | 否 | 修改设备名称 |
| macAddress | string | 否 | MAC 地址 |
| firmwareVersion | string | 否 | 固件版本 |
| hardwareVersion | string | 否 | 硬件版本 |
| batteryLevel | int | 否 | 电量百分比 0–100 |
| status | int | 否 | 在线状态：0 离线 / 1 在线 |

请求示例：

```json
{
  "deviceId": "SHA-2024-0001",
  "batteryLevel": 86,
  "firmwareVersion": "1.2.1",
  "status": 1
}
```

响应示例：

```json
{
  "code": "200",
  "message": "success",
  "data": "更新成功"
}
```

---

## 四、录音接口

> **业务规则**：一个设备最多一条录音。重复上传时覆盖该设备当前录音（旧文件一并删除）。录音归属于设备，需要传 `deviceId`。

### 9. 上传录音

- URL：`/api/record/upload`
- Method：`POST`
- Content-Type：`multipart/form-data`

FormData 参数：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| file | file | 是 | 录音文件，字段名固定 `file` |
| deviceId | string | 是 | 设备 ID |
| waveform | string | 是 | 音波数据，前端会 `JSON.stringify(waveform)` 传入 |

请求示例：

```text
file=<录音文件>
deviceId=SHA-2024-0001
waveform=[4,8,12,6]
```

响应示例：

```json
{
  "code": "200",
  "message": "success",
  "data": {
    "recordId": "rec-001",
    "url": "/uploads/record/2024/rec-001.mp3",
    "waveform": [4, 8, 12, 6],
    "duration": 3200
  }
}
```

录音字段：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| recordId | string | 是 | 录音记录 ID。前端兼容 `id` |
| url | string | 是 | 录音地址。前端兼容 `fileUrl`/`audioUrl`/`recordUrl`/`path` |
| waveform | array/string | 否 | 音波数据。前端兼容 `waveformBars`/`wave`/`audioWave` |
| duration | int | 否 | 录音时长（毫秒） |

### 10. 删除录音

删除指定设备下的唯一录音。删除成功后该设备 `recording` 为 `null`。

- URL：`/api/record/delete`
- Method：`POST`
- Content-Type：`application/json`

请求参数：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| recordId | string | 是 | 录音记录 ID |
| deviceId | string | 是 | 设备 ID |

请求示例：

```json
{
  "recordId": "rec-001",
  "deviceId": "SHA-2024-0001"
}
```

响应示例：

```json
{
  "code": "200",
  "message": "success",
  "data": {
    "recording": null
  }
}
```

---

## 五、用户素材接口

> **业务规则**：素材（动画 / 图片）与设备无关，**只与当前用户有关**，按用户隔离。动画 tab 和图片 tab 共用这组接口，通过 `type` 区分。**每个 tab 最多 4 个素材**，后端会强制校验。`type` 取值：`animation`（动画）/ `image`（图片）。

### 11. 获取当前用户素材列表

- URL：`/api/image/list`
- Method：`GET`

Query 参数：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| type | string | 否 | `animation` 只取动画；`image` 只取图片；不传则返回两类分组 |

不传 `type` 时返回分组对象：

```json
{
  "code": "200",
  "message": "success",
  "data": {
    "animations": [],
    "images": []
  }
}
```

传 `type` 时返回数组：

```json
{
  "code": "200",
  "message": "success",
  "data": [
    {
      "imageId": "asset-001",
      "url": "/uploads/image/2024/asset-001.png",
      "type": "image"
    }
  ]
}
```

素材字段：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| imageId | string | 是 | 素材 ID。前端兼容 `id`/`fileId`/`pictureId` |
| url | string | 是 | 素材地址。前端兼容 `imageUrl`/`fileUrl`/`path`/`src` |
| type | string | 建议 | `animation` 或 `image`，统一数组返回时必须提供 |

### 12. 新增当前用户素材

新增当前用户素材。超过每 tab 4 个上限返回 `3201`。

- URL：`/api/image/upload`
- Method：`POST`
- Content-Type：`multipart/form-data`

FormData 参数：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| file | file | 是 | 素材文件，字段名固定 `file` |
| type | string | 是 | `animation` 或 `image` |

响应示例：

```json
{
  "code": "200",
  "message": "success",
  "data": {
    "imageId": "asset-001",
    "url": "/uploads/image/2024/asset-001.png",
    "type": "image"
  }
}
```

### 13. 替换当前用户素材

替换当前用户指定素材（删除旧文件、上传新文件）。

- URL：`/api/image/replace`
- Method：`POST`
- Content-Type：`multipart/form-data`

FormData 参数：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| file | file | 是 | 新素材文件，字段名固定 `file` |
| imageId | string | 是 | 被替换的素材 ID |
| type | string | 是 | `animation` 或 `image` |

响应示例：

```json
{
  "code": "200",
  "message": "success",
  "data": {
    "imageId": "asset-001",
    "url": "/uploads/image/2024/asset-001-new.png",
    "type": "image"
  }
}
```

### 14. 删除当前用户素材

删除当前用户指定素材。

- URL：`/api/image/delete`
- Method：`POST`
- Content-Type：`application/json`

请求参数：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| imageId | string | 是 | 被删除的素材 ID |
| type | string | 是 | `animation` 或 `image` |

请求示例：

```json
{
  "imageId": "asset-001",
  "type": "image"
}
```

响应示例：

```json
{
  "code": "200",
  "message": "success",
  "data": "删除成功"
}
```

---

## 六、前端调用对照

| 前端函数 | 接口 |
| --- | --- |
| `login(code)` | `POST /api/user/login` |
| `getUserInfo()` | `GET /api/user/info` |
| `bindDevice(payload)` | `POST /api/device/bind` |
| `unbindDevice(deviceId)` | `POST /api/device/unbind` |
| `getUserDevices()` | `GET /api/device/list` |
| `getDeviceDetail(deviceId)` | `GET /api/device/detail` |
| `updateDevice(payload)` | `POST /api/device/update` |
| `uploadRecording(deviceId, filePath, waveform)` | `POST /api/record/upload` |
| `deleteRecording(recordId, deviceId)` | `POST /api/record/delete` |
| `getUserMaterials(type)` | `GET /api/image/list` |
| `uploadUserMaterial(filePath, type)` | `POST /api/image/upload` |
| `replaceUserMaterial(imageId, filePath, type)` | `POST /api/image/replace` |
| `deleteUserMaterial(imageId, type)` | `POST /api/image/delete` |
