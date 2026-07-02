# API 接口文档

> 项目：AI课程试听与优惠转化微信小程序（uni-app）后端服务  
> 文档版本：v1.0  
> 生成时间：2026-06-06  
> 服务地址：`http://localhost:8080`（开发） / `https://shturl.cc`（生产，★替换为实际域名）

---

## 通用说明

### 请求规范

| 项目 | 规范 |
|------|------|
| Content-Type | `application/json` |
| 字符编码 | UTF-8 |
| 时区 | GMT+8 |
| 时间格式 | `yyyy-MM-dd HH:mm:ss` |
| 字段命名 | camelCase（驼峰） |

### 鉴权规范

需要鉴权的接口须在请求头携带 JWT Token：

```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

- Token 有效期：**7天**
- Token 失效时响应 `code=401`，前端自动调用微信重登录刷新
- 渠道参数由前端 `request.js` 自动附加到 **URL Query**：`?channel=xxx`

### 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": { }
}
```

| code | 说明 |
|------|------|
| 200 | 成功 |
| 400 | 请求参数校验失败 |
| 401 | 未登录或 Token 失效 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

### 分页响应格式

```json
{
  "code": 200,
  "data": {
    "records": [],
    "total": 100,
    "page": 1,
    "size": 20
  }
}
```

### 跨域说明

> uni-app **微信小程序原生端**（`uni.request`）不经过浏览器，**不受 CORS 机制约束**，所有接口均可正常调用。  
> 跨域白名单仅对 **H5 网页版构建** 和 **HBuilderX 内置浏览器预览** 生效，详见 `application-{dev/prod}.yml` 中 `cors.allowed-origins` 配置。

---

## 接口白名单（免鉴权）

以下接口**无需携带 Token**，游客可直接访问：

| 接口 | 说明 |
|------|------|
| `POST /api/user/login` | 微信登录 |
| `GET /api/trial-lessons` | 试听课列表 |
| `GET /api/trial-lessons/{id}` | 试听课详情 |
| `GET /api/course/config` | 课程定价 |
| `GET /api/course/syllabus` | 课程大纲 |
| `GET /api/reviews` | 学员评价 |
| `GET /api/qrcodes` | 二维码列表 |

其余所有 `/api/**` 接口均需 `Authorization: Bearer {token}`。

---

## 模块一：用户模块

### 1.1 微信小程序登录

**鉴权**：免 Token（白名单）

```
POST /api/user/login?channel={channel}
```

**请求参数**

| 参数 | 位置 | 类型 | 必填 | 说明 |
|------|------|------|------|------|
| channel | Query | String | 否 | 渠道来源（`request.js` 自动附加） |
| code | Body | String | **是** | `wx.login()` 返回的临时 code |

**请求体示例**

```json
{
  "code": "081abc123xyz456"
}
```

**响应示例（成功）**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.xxx.xxx",
    "userInfo": {
      "id": 1001,
      "nickname": "微信用户",
      "avatarUrl": "https://thirdwx.qlogo.cn/mmopen/xxx/0",
      "phone": null,
      "wechatId": null,
      "channel": "douyin_0601"
    }
  }
}
```

**响应字段说明**

| 字段 | 类型 | 说明 |
|------|------|------|
| token | String | JWT Token，前端存入 Storage |
| userInfo.id | Long | 用户数据库 ID |
| userInfo.nickname | String | 微信昵称 |
| userInfo.avatarUrl | String | 头像 URL |
| userInfo.phone | String | 手机号（首次登录为 null） |
| userInfo.wechatId | String | 微信号（首次登录为 null） |
| userInfo.channel | String | 注册渠道 |

**错误响应示例**

```json
{
  "code": 400,
  "message": "无效的微信登录code，请重新授权",
  "data": null
}
```

---

### 1.2 获取当前用户信息

**鉴权**：需要 Bearer Token

```
GET /api/user/info
```

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1001,
    "nickname": "张同学",
    "avatarUrl": "https://thirdwx.qlogo.cn/mmopen/xxx/0",
    "phone": "138****8888",
    "wechatId": "zhangsan_wx",
    "channel": "douyin_0601"
  }
}
```

---

### 1.3 更新用户信息

**鉴权**：需要 Bearer Token

```
PUT /api/user/info
```

**请求参数**（所有字段均为可选，仅传入字段被更新）

| 字段 | 类型 | 说明 |
|------|------|------|
| nickname | String | 昵称 |
| avatarUrl | String | 头像 URL |
| phone | String | 手机号 |
| wechatId | String | 微信号 |

**请求体示例**

```json
{
  "nickname": "张同学",
  "avatarUrl": "https://thirdwx.qlogo.cn/mmopen/xxx/0"
}
```

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1001,
    "nickname": "张同学",
    "avatarUrl": "https://thirdwx.qlogo.cn/mmopen/xxx/0",
    "phone": "138****8888",
    "wechatId": "zhangsan_wx",
    "channel": "douyin_0601"
  }
}
```

---

## 模块二：试听课程模块

### 2.1 试听课列表（分页）

**鉴权**：免 Token（白名单）

```
GET /api/trial-lessons?page={page}&size={size}
```

**Query 参数**

| 参数 | 类型 | 默认 | 说明 |
|------|------|------|------|
| page | Integer | 1 | 页码 |
| size | Integer | 20 | 每页条数 |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 1,
        "title": "AI入门：大模型原理解析",
        "summary": "从零理解 GPT、Claude 等大模型的工作机制",
        "coverImage": "https://cdn.example.com/covers/lesson1.jpg",
        "videoUrl": null,
        "duration": 1800,
        "sortOrder": 1,
        "lessonType": "video",
        "externalLink": null
      }
    ],
    "total": 5,
    "page": 1,
    "size": 20
  }
}
```

**响应字段说明**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 课程 ID |
| title | String | 课程标题 |
| summary | String | 课程简介 |
| coverImage | String | 封面图 URL |
| videoUrl | String | **列表接口返回 null**（详情接口才返回） |
| duration | Integer | 时长（秒），前端 `formatDuration()` 格式化 |
| sortOrder | Integer | 排序序号，前端显示"课程 N" |
| lessonType | String | video / external |
| externalLink | String | **列表接口返回 null**（详情接口才返回） |

---

### 2.2 试听课详情

**鉴权**：免 Token（白名单）

```
GET /api/trial-lessons/{id}
```

**Path 参数**

| 参数 | 类型 | 说明 |
|------|------|------|
| id | Long | 课程 ID |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "title": "AI入门：大模型原理解析",
    "summary": "从零理解 GPT、Claude 等大模型的工作机制",
    "coverImage": "https://cdn.example.com/covers/lesson1.jpg",
    "videoUrl": "https://cdn.example.com/videos/lesson1.mp4",
    "duration": 1800,
    "sortOrder": 1,
    "lessonType": "video",
    "externalLink": null
  }
}
```

> 详情接口额外返回 `videoUrl`（内嵌视频播放地址）和 `externalLink`（lessonType=external 时的跳转链接）。

---

### 2.3 保存试听记录（预约/进度上报/完成）

**鉴权**：需要 Bearer Token

```
POST /api/trial-records
```

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| lessonId | Long | **是** | 试听课程 ID |
| action | String | **是** | reserve / watching / completed |
| watchDuration | Integer | 否 | 累计观看时长（秒），默认 0 |
| watchPercentage | Integer | 否 | 观看进度百分比（0-100），默认 0 |

**action 说明**

| action 值 | 触发时机 | 说明 |
|-----------|---------|------|
| reserve | 进入试听详情页 | 创建记录（预约） |
| watching | 每15秒进度上报 | 更新时长/进度 |
| completed | 视频播放完毕 | 标记完成 |

**请求体示例**（进度上报）

```json
{
  "lessonId": 1,
  "action": "watching",
  "watchDuration": 360,
  "watchPercentage": 20
}
```

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 501,
    "lessonId": 1,
    "lessonTitle": "AI入门：大模型原理解析",
    "lessonCoverImage": "https://cdn.example.com/covers/lesson1.jpg",
    "lessonDuration": 1800,
    "lessonType": "video",
    "action": "watching",
    "watchDuration": 360,
    "watchPercentage": 20,
    "isCompleted": false,
    "lastWatchAt": "2026-06-06 12:05:30",
    "createdAt": "2026-06-06 12:00:00"
  }
}
```

**设计说明**：
- 同一用户同一课程只有一条记录（Upsert），进度**只升不降**
- 后端取 `MAX(已有 watchDuration, 本次上报值)` 防乱序

---

### 2.4 我的试听记录列表

**鉴权**：需要 Bearer Token

```
GET /api/trial-records/my
```

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 501,
      "lessonId": 1,
      "lessonTitle": "AI入门：大模型原理解析",
      "lessonCoverImage": "https://cdn.example.com/covers/lesson1.jpg",
      "lessonDuration": 1800,
      "lessonType": "video",
      "action": "completed",
      "watchDuration": 1800,
      "watchPercentage": 100,
      "isCompleted": true,
      "lastWatchAt": "2026-06-06 14:30:00",
      "createdAt": "2026-06-06 12:00:00"
    }
  ]
}
```

---

## 模块三：优惠券模块

### 3.1 可用优惠券列表

**鉴权**：需要 Bearer Token

```
GET /api/coupons
```

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 10,
      "name": "新人专享200元券",
      "type": "fixed",
      "value": 200.00,
      "maxAmount": null,
      "description": "限首次购课使用，不与其他优惠叠加",
      "remainCount": 98,
      "startTime": "2026-06-01 00:00:00",
      "endTime": "2026-06-30 23:59:59",
      "claimed": false
    },
    {
      "id": 11,
      "name": "限时8折优惠券",
      "type": "percent",
      "value": 0.80,
      "maxAmount": 500.00,
      "description": "折扣最高优惠500元",
      "remainCount": null,
      "startTime": null,
      "endTime": "2026-12-31 23:59:59",
      "claimed": true
    }
  ]
}
```

**响应字段说明**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 优惠券模板 ID（领取/下单时传入） |
| type | String | fixed=固定减元 / percent=折扣率 |
| value | Decimal | fixed=减免金额（元）；percent=折扣率（0.80=8折） |
| maxAmount | Decimal | percent 类型最高优惠上限，null=不限 |
| remainCount | Integer | 剩余张数，null=不限量 |
| claimed | Boolean | 当前用户是否已领取（控制按钮状态） |

---

### 3.2 领取优惠券

**鉴权**：需要 Bearer Token

```
POST /api/coupons/claim
```

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| couponId | Long | **是** | 优惠券模板 ID |

**请求体示例**

```json
{
  "couponId": 10
}
```

**响应示例（成功）**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "claimId": 2001,
    "id": 10,
    "name": "新人专享200元券",
    "type": "fixed",
    "value": 200.00,
    "maxAmount": null,
    "description": "限首次购课使用，不与其他优惠叠加",
    "useStatus": 0,
    "endTime": "2026-06-30 23:59:59",
    "claimTime": "2026-06-06 12:10:00",
    "useTime": null
  }
}
```

**错误响应示例**

```json
{
  "code": 400,
  "message": "您已领取过该优惠券",
  "data": null
}
```

```json
{
  "code": 400,
  "message": "优惠券已被抢完",
  "data": null
}
```

---

### 3.3 我的优惠券（券包）

**鉴权**：需要 Bearer Token

```
GET /api/coupons/my?status={status}
```

**Query 参数**

| 参数 | 类型 | 默认 | 说明 |
|------|------|------|------|
| status | String | all | all / unused / used / expired |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "claimId": 2001,
      "id": 10,
      "name": "新人专享200元券",
      "type": "fixed",
      "value": 200.00,
      "maxAmount": null,
      "description": "限首次购课使用",
      "useStatus": 0,
      "endTime": "2026-06-30 23:59:59",
      "claimTime": "2026-06-06 12:10:00",
      "useTime": null
    }
  ]
}
```

**响应字段说明**

| 字段 | 类型 | 说明 |
|------|------|------|
| claimId | Long | 领取记录 ID（前端 v-for key / 选券标识） |
| id | Long | 优惠券模板 ID（下单时传入 `couponId`） |
| useStatus | Integer | **0=未使用 / 1=已使用 / 2=已过期** |

> 前端 `buy/index.vue` 下单传入 `couponId: selectedCoupon.value?.id`（模板 ID），  
> 前端 `claim.vue` 列表 key 使用 `coupon.claimId || coupon.id`。

**useStatus 对应前端展示**

| useStatus | 前端 class | 按钮/标签文字 |
|-----------|-----------|-------------|
| 0 | unused | 去使用 |
| 1 | used | 已使用 |
| 2 | expired | 已过期 |

---

## 模块四：订单模块

### 4.1 创建订单

**鉴权**：需要 Bearer Token

```
POST /api/order/create?channel={channel}
```

**Query 参数**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| channel | String | 否 | 渠道（`request.js` 自动附加） |

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| couponId | Long | 否 | 优惠券模板 ID（null=不使用优惠券） |
| channel | String | 否 | 渠道（Body 也可传，和 Query 二取一） |
| remark | String | 否 | 备注，格式：`phone:138xxxx, wechat:zhangsan` |

**请求体示例（使用优惠券）**

```json
{
  "couponId": 10,
  "remark": "phone:13812345678, wechat:zhangsan_wx"
}
```

**请求体示例（不使用优惠券）**

```json
{
  "couponId": null,
  "remark": "phone:13812345678"
}
```

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "orderNo": "2026060612053000011234",
    "targetUrl": "https://example.xiaoe-tech.com/course/xxx?coupon=yyy",
    "finalPrice": 2799.00,
    "discountAmount": 200.00
  }
}
```

**响应字段说明**

| 字段 | 类型 | 说明 |
|------|------|------|
| orderNo | String | 22位订单号（前端埋点用） |
| targetUrl | String | 购买跳转链接（小鹅通等第三方平台） |
| finalPrice | Decimal | 实付金额（元） |
| discountAmount | Decimal | 优惠减免金额（元），不使用券时为 0.00 |

**优惠计算规则**

| type | 计算 |
|------|------|
| fixed | `finalPrice = originalPrice - value` |
| percent | `discount = MIN(originalPrice × (1 - value), maxAmount)`；`finalPrice = originalPrice - discount` |

**错误响应示例**

```json
{
  "code": 400,
  "message": "优惠券不可用或已过期",
  "data": null
}
```

```json
{
  "code": 404,
  "message": "当前无可用课程配置",
  "data": null
}
```

---

### 4.2 我的订单列表

**鉴权**：需要 Bearer Token

```
GET /api/orders/my?page={page}&size={size}
```

**Query 参数**

| 参数 | 类型 | 默认 | 说明 |
|------|------|------|------|
| page | Integer | 1 | 页码 |
| size | Integer | 10 | 每页条数 |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 3001,
        "orderNo": "2026060612053000011234",
        "courseName": "AI实战训练营",
        "originalPrice": 2999.00,
        "discountAmount": 200.00,
        "finalPrice": 2799.00,
        "status": 1,
        "targetUrl": "https://example.xiaoe-tech.com/course/xxx",
        "channel": "douyin_0601",
        "remark": "phone:13812345678, wechat:zhangsan_wx",
        "createdAt": "2026-06-06 12:05:30"
      }
    ],
    "total": 1,
    "page": 1,
    "size": 10
  }
}
```

**响应字段说明**

| 字段 | 类型 | 说明 |
|------|------|------|
| status | Integer | 0=待处理 / 1=已跳转 / 2=已取消 |
| targetUrl | String | 购买跳转链接 |
| remark | String | 原始备注文本 |

---

## 模块五：课程辅助接口

### 5.1 课程定价配置

**鉴权**：免 Token（白名单）

```
GET /api/course/config
```

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "courseName": "AI实战训练营",
    "courseDesc": "系统学习AI核心技能，30天从入门到实战",
    "price": 2999.00,
    "originalPrice": 4999.00,
    "targetUrl": "https://example.xiaoe-tech.com/course/xxx"
  }
}
```

---

### 5.2 课程大纲

**鉴权**：免 Token（白名单）

```
GET /api/course/syllabus
```

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "chapterName": "第一章：AI基础与大模型概览",
      "lessonCount": 6,
      "duration": "2小时30分",
      "sortOrder": 1
    },
    {
      "id": 2,
      "chapterName": "第二章：Prompt工程实战",
      "lessonCount": 8,
      "duration": "3小时",
      "sortOrder": 2
    }
  ]
}
```

---

### 5.3 学员评价

**鉴权**：免 Token（白名单）

```
GET /api/reviews
```

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "studentName": "李同学",
      "avatar": "https://cdn.example.com/avatars/user1.jpg",
      "rating": 5,
      "content": "课程内容很系统，老师讲解清晰，非常适合零基础入门！",
      "tags": ["内容丰富", "讲师专业", "通俗易懂"]
    }
  ]
}
```

**响应字段说明**

| 字段 | 类型 | 说明 |
|------|------|------|
| rating | Integer | 评分 1-5 |
| tags | Array\<String\> | 标签数组（数据库存 JSON 字符串，接口返回反序列化） |

---

### 5.4 二维码列表

**鉴权**：免 Token（白名单）

```
GET /api/qrcodes
```

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "微信客服群",
      "imageUrl": "https://cdn.example.com/qrcodes/wechat_group.jpg",
      "targetUrl": "https://weixin.qq.com/xxx",
      "channel": "",
      "sortOrder": 1
    }
  ]
}
```

---

## 附录：错误码一览

| code | HTTP状态 | 说明 | 前端处理 |
|------|---------|------|---------|
| 200 | 200 | 成功 | 正常消费 `data` |
| 400 | 200 | 参数校验失败 / 业务规则不满足 | 弹出错误提示 |
| 401 | 200 | Token 失效或未登录 | 自动调用 `refreshLogin()` 重新登录 |
| 403 | 200 | 无权限 | 弹出提示 |
| 404 | 200 | 资源不存在 | 弹出提示 |
| 500 | 200 | 服务器内部错误 | 弹出"网络异常"提示 |

> 注意：所有接口 HTTP 状态码均返回 **200**，业务状态通过响应体 `code` 字段区分，与前端 `request.js` 判断逻辑一致。

---

## 附录：接口汇总

| 模块 | 方法 | 路径 | 鉴权 |
|------|------|------|------|
| 用户 | POST | `/api/user/login` | **免Token** |
| 用户 | GET | `/api/user/info` | Bearer Token |
| 用户 | PUT | `/api/user/info` | Bearer Token |
| 试听课 | GET | `/api/trial-lessons` | **免Token** |
| 试听课 | GET | `/api/trial-lessons/{id}` | **免Token** |
| 试听记录 | POST | `/api/trial-records` | Bearer Token |
| 试听记录 | GET | `/api/trial-records/my` | Bearer Token |
| 优惠券 | GET | `/api/coupons` | Bearer Token |
| 优惠券 | POST | `/api/coupons/claim` | Bearer Token |
| 优惠券 | GET | `/api/coupons/my` | Bearer Token |
| 订单 | POST | `/api/order/create` | Bearer Token |
| 订单 | GET | `/api/orders/my` | Bearer Token |
| 课程配置 | GET | `/api/course/config` | **免Token** |
| 课程大纲 | GET | `/api/course/syllabus` | **免Token** |
| 学员评价 | GET | `/api/reviews` | **免Token** |
| 二维码 | GET | `/api/qrcodes` | **免Token** |
