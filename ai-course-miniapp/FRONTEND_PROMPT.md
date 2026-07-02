# 前端提示词 — AI课程试听与优惠转化小程序

> 供后续 AI 或开发者继续开发/优化时参考

---

## 项目概述

微信小程序，目标是将课程介绍、试听、优惠、购买集中在一个转化页面。
技术栈：uni-app + Vue 3 + Pinia + Sass。

## 已完成工作

### 页面（8个页面全部完成）
- [x] 首页（课程落地页）：卖点展示、老师介绍、适合人群、学习成果、大纲预览、学员反馈、底部CTA
- [x] 试听列表页：试听课卡片列表，支持 video 和 external 两种类型
- [x] 试听详情页：视频播放器 + 计时功能 + 外链跳转小鹅通
- [x] 优惠券领取页：优惠券列表 + 领取 + 弹窗 + 留资引导 + 我的优惠券
- [x] 课程大纲页：章节展开收起 + 小节详情 + 作业说明
- [x] 学员反馈页：评分概览 + 评价卡片 + 项目图片预览
- [x] 购买跳转页：课程信息 + 优惠券选择 + 价格计算 + 跳转小鹅通
- [x] 个人中心：微信登录 + 数据统计 + 功能菜单 + 退出

### 组件（4个）
- [x] CountdownTimer 倒计时（支持天/时/分/秒）
- [x] CouponPopup 优惠弹窗（含留资表单 + 学习目标标签选择）
  - 学习目标：转行求职 / 工作提效 / 兴趣探索 / 备考证书（标签点选）
  - 提交调用 `POST /api/contacts`（独立线索表），同时触发 `submit_contact` 埋点
- [x] StarRating 评分
- [x] Loading 加载（支持 fullscreen/overlay 模式）

### 基础设施
- [x] request.js HTTP封装（自动token注入、401刷新、渠道参数）
- [x] 7个API模块（landing/trial/coupon/user/action/order/contact）
  - `contact.js`：POST `/api/contacts` 留资提交（含 learningGoal，无需登录）
- [x] auth.js 微信登录（获取code、授权、自动登录）
- [x] channel.js 渠道参数解析
- [x] format.js 格式化工具（价格/时长/日期/脱敏）
- [x] user.js Pinia 状态管理
- [x] pages.json 路由 + TabBar 配置

---

## 对接后端时需要注意

1. **BASE_URL**：修改 `api/request.js` 中的 `BASE_URL`
2. **小鹅通appId**：试听详情页 `goExternalLink()` 中的小鹅通小程序 appId
3. **视频源域名**：配置到微信管理后台的白名单
4. **模拟数据**：目前所有 API 调用可能返回空数据，页面有完整的错误处理

---

## 后续可优化方向

### 🔴 高优先级
- [ ] 添加真实 mock 数据或对接真实后端
- [ ] 补充错误边界（Sentry/错误收集）
- [ ] 页面加载骨架屏优化

- [x] 试听记录对接后端API（reserve/watching/completed三步上报）
- [x] 用户留资提交后端（独立 `POST /api/contacts` + `submit_contact` 埋点 + learningGoal 字段）
- [x] 首页倒计时对接真实优惠券数据
- [x] 创建QrCodePopup组件展示二维码（老师微信/微信群）
- [x] 我的订单列表页面
- [x] 补全click_signup/click_group埋点事件
- [x] 领取资料入口（claim_material埋点）
- [x] 学习周期展示（大纲页）
- [x] 试听历史记录页（pages/trial/history.vue）

### 🟡 中优先级
- [ ] 优惠倒计时自动刷新
- [ ] 分享页面配置（自定义分享图片/文案）
- [ ] 页面滚动动画优化
- [ ] 图片懒加载
- [x] 客服咨询页面跳转（QrCodePopup组件 + 企业微信客服/电话）
- [x] 优惠券核销状态展示（已使用/已过期/未使用状态）

### 🟢 低优先级（可选扩展）
- [ ] 渠道二维码生成页面
- [ ] A/B 测试不同落地页文案
- [ ] 订阅消息提醒
- [ ] 倒计时组件在优惠列表页顶部使用
- [ ] 个人中心 - 编辑资料页

---

## 关键页面交互逻辑

### 首页
- Hero 区域展示课程标题/副标题/价格/倒计时
- 卖点区域 2 列网格展示
- 适合人群标签展示
- 老师卡片
- 大纲展示前 3 章，点击"查看全部"跳转大纲页
- 学员反馈横向滚动卡片
- 底部悬浮栏固定"免费试听"+"立即报名"按钮

### 试听模块
- 列表页：图片+标题+摘要的卡片式排列
- 详情页：video 组件播放 + 自动计时（每15s上报一次）
- 外链类型：跳转至小鹅通小程序/复制链接

### 优惠模块
- 顶部 Hero 氛围区 + 倒计时
- 卡片式优惠券列表（左红右白样式）
- 领取后弹窗提示 + 引导留资
- "我的优惠券"显示使用状态

### 下单页
- 课程摘要 → 可选优惠券 → 价格明细 → 联系方式 → 购买按钮
- 选中优惠券动态计算最终价格
- 点击购买调用 createOrder 接口，跳转小鹅通

### 个人中心
- 未登录 → 微信一键登录引导页
- 已登录 → 头像/昵称/来源渠道 + 统计数据 + 功能菜单

---

## 组件通信原则

- 页面间：通过 uni.navigateTo/switchTab 的 query 参数传参
- 数据共享：通过 Pinia store（目前只有 user store）
- 组件间：Props down, Events up
- 跨页面数据：uni.setStorageSync/getStorageSync（渠道参数、token、外链等）

---

## 埋点系统

所有页面使用 `track()` 函数记录用户行为：
```js
import { track } from '@/api/action'
track('click_buy', {
  value: '123',
  extra: { from: 'index' }
})
```

上报地址：`POST /api/actions`

---

## 留资接口说明

留资（联系方式提交）使用独立接口，**不再通过埋点接口上报**：

```js
import { submitContact } from '@/api/contact'

submitContact({
  phone: '13800138000',
  wechatId: 'wxid_xxx',
  learningGoal: '转行求职',   // 标签选项：转行求职/工作提效/兴趣探索/备考证书
  remark: '',
  page: 'coupon',            // 来源页面
  channel: 'bilibili'        // 渠道参数（自动从 channel.js 读取）
})
```

- 接口地址：`POST /api/contacts`（**无需登录**，匿名用户也可提交）
- 内部同时触发 `track('submit_contact', ...)` 埋点
- 数据存入 `lead_contact` 表，管理端可在【线索管理】查看和跟进
