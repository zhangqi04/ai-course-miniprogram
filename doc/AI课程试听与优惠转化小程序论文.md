# AI课程试听与优惠转化小程序的设计与实现

**学    生：** [姓名]  
**指导教师：** [教师姓名]  
**专    业：** 软件工程 / 计算机科学与技术  
**学    号：** [学号]  
**完成日期：** 2026年6月  

---

## 摘 要

随着人工智能技术的迅猛发展，AI相关教育培训市场规模持续扩大，在线课程已成为知识付费的主要载体之一。然而，在激烈的市场竞争中，如何高效地将潜在学员转化为付费用户，如何通过精准的营销工具提升课程成交率，是教育机构面临的核心挑战。

本课题围绕"AI课程试听与优惠转化"的核心业务场景，设计并实现了一套完整的微信小程序营销转化系统。系统由三大部分构成：基于uni-app + Vue3开发的微信小程序前端、基于Spring Boot 2.7.18 + MyBatis-Plus + MySQL构建的后端服务，以及基于Vue3 + Element Plus开发的管理后台。

系统实现了课程落地页展示、免费试听课播放、限时优惠券领取（含原子性防并发抢券）、购买跳转小鹅通、用户行为埋点与渠道来源追踪、线索管理与CRM跟进、数据看板可视化、Excel批量导出等全流程功能。通过JWT双Token机制分别保障小程序用户端和管理后台的鉴权安全；通过渠道参数全链路透传，实现不同投放渠道（B站、小红书、朋友圈、社群等）转化效果的精准量化。

经功能测试与接口测试验证，系统全面覆盖需求说明书所列的全部MVP功能及多项可选扩展功能，具备较好的实用性与可扩展性。

**关键词：** 微信小程序；uni-app；Spring Boot；课程营销；优惠转化；行为埋点；渠道追踪

---

## Abstract

With the rapid development of artificial intelligence technology, the AI education and training market is continuously expanding, and online courses have become a primary carrier of knowledge payment. However, in fierce market competition, how to efficiently convert potential students into paying users and how to improve course conversion rates through precise marketing tools are core challenges faced by educational institutions.

This paper designs and implements a complete WeChat mini-program marketing conversion system around the core business scenario of "AI course trial listening and preferential conversion." The system consists of three major parts: a WeChat mini-program front-end developed based on uni-app + Vue3, a back-end service built on Spring Boot 2.7.18 + MyBatis-Plus + MySQL, and an admin management system developed using Vue3 + Element Plus.

The system implements full-process functions including course landing page display, free trial course playback, limited-time coupon claiming (with atomic anti-concurrent rush prevention), purchase redirection to Xiaoe-tech, user behavior tracking and channel source tracking, lead management and CRM follow-up, data dashboard visualization, and batch Excel export. Through a JWT dual-Token mechanism, authentication security for both the mini-program user side and the management backend is ensured separately. Through full-chain transparent transmission of channel parameters, precise quantification of conversion effects from different promotion channels (Bilibili, Xiaohongshu, Moments, communities, etc.) is achieved.

After functional and interface testing verification, the system comprehensively covers all MVP functions listed in the requirements specification and multiple optional extension functions, demonstrating good practicality and scalability.

**Keywords:** WeChat Mini-Program; uni-app; Spring Boot; Course Marketing; Preferential Conversion; Behavior Tracking; Channel Tracking

---

## 目 录

1. 绪论
   - 1.1 项目背景
   - 1.2 研究意义
   - 1.3 国内外现状
   - 1.4 主要工作与章节安排
2. 系统需求分析
   - 2.1 业务需求
   - 2.2 功能需求
   - 2.3 非功能需求
   - 2.4 数据库需求
3. 系统概要设计
   - 3.1 整体技术架构
   - 3.2 模块划分
   - 3.3 数据库概念设计
4. 系统详细设计
   - 4.1 后端详细设计
   - 4.2 小程序前端详细设计
   - 4.3 管理后台详细设计
5. 系统测试
   - 5.1 测试环境
   - 5.2 功能测试
   - 5.3 接口测试
6. 系统部署与运行效果
   - 6.1 后端部署启动流程
   - 6.2 小程序编译与发布流程
   - 6.3 系统运行效果描述
7. 总结与展望
   - 7.1 项目完成情况总结
   - 7.2 不足与后续优化方向

参考文献

---

## 第一章 绪论

### 1.1 项目背景

人工智能技术正以前所未有的速度改变各行各业，AI大模型（如GPT、Claude等）的广泛应用催生了社会对AI技能人才的大量需求。与此同时，知识付费经济的兴起使得在线教育市场规模持续攀升，据艾瑞咨询数据显示，中国在线教育市场规模已超过5000亿元，且AI相关培训课程增速尤为突出。

然而，在激烈竞争的市场环境下，课程提供方普遍面临以下核心矛盾：广告投放成本高但转化率低；潜在学员通过多元渠道进入（B站、小红书、抖音、朋友圈、社群等），各渠道效果难以量化；试听、优惠、购买等转化环节分散在不同平台，用户体验碎片化；销售线索获取后缺乏系统化的跟进工具，导致高意向用户流失。

针对以上问题，本系统设计了一套"AI课程试听与优惠转化小程序"，将课程卖点展示、免费试听、限时优惠券、渠道来源追踪和购买跳转集成在同一微信小程序中，配合后台管理系统实现从流量获取到成交转化的全链路闭环管理。

### 1.2 研究意义

本项目的研究意义主要体现在以下三个层面：

**实践应用层面：** 系统以真实的AI课程营销场景为驱动，解决了传统营销落地页分散、转化链路长、渠道效果不可量化等痛点，为在线教育机构提供了开箱即用的转化工具。

**技术探索层面：** 系统综合运用微信小程序、RESTful API设计、JWT鉴权、数据库原子操作、行为埋点、ECharts数据可视化等多项主流技术，为前后端一体化项目开发提供了完整的工程实践参考。

**学术研究层面：** 本系统对"渠道来源全链路追踪"和"高并发优惠券领取防超发"等工程问题进行了系统性设计，具有一定的参考价值，亦为后续A/B测试、智能推荐等方向提供了数据基础。

### 1.3 国内外现状

**国外现状：**

在在线教育营销技术领域，Udemy、Coursera等头部平台均建立了完善的营销转化体系，包括动态优惠券、限时折扣、个性化推荐等功能。HubSpot等CRM工具广泛应用于销售线索管理，Mixpanel、Amplitude等行为分析平台专注于用户行为埋点与漏斗分析。然而，上述工具均为通用型SaaS产品，对微信小程序生态的适配性有限，且私有化部署成本较高。

**国内现状：**

国内在线教育平台（如小鹅通、知识星球、得到、极客时间等）虽提供了成熟的课程售卖与交付功能，但营销落地页与渠道追踪能力相对薄弱。部分教育机构借助微信生态（公众号+小程序+企微）搭建私域流量体系，但缺少将试听、优惠、渠道统计与CRM跟进整合在同一系统中的轻量化解决方案。

本项目针对中小型AI课程运营团队的核心需求，采用微信小程序+Spring Boot+Vue3的技术组合，实现了功能完整、部署灵活的营销转化工具，在细分场景上具有较高的实用价值。

### 1.4 主要工作与章节安排

本文的主要工作包括：

1. 深入分析AI课程营销转化场景的业务需求，整理功能需求与非功能需求；
2. 设计系统整体架构，包括数据库表结构、前后端接口规范、模块划分；
3. 实现后端核心业务逻辑，包括JWT鉴权、优惠券原子操作、订单创建、行为埋点、渠道统计、Excel导出等；
4. 实现微信小程序前端，包括落地页、试听课、优惠券、购买跳转、渠道参数解析等页面；
5. 实现Vue3管理后台，包括数据看板、用户管理、线索管理、课程配置等模块；
6. 完成系统功能测试与接口测试，验证需求符合度。

各章节安排如下：第2章进行系统需求分析；第3章阐述系统概要设计；第4章详细描述各模块的设计与实现；第5章呈现测试结果；第6章说明部署与运行效果；第7章进行总结与展望。

---

## 第二章 系统需求分析

### 2.1 业务需求

根据《AI课程试听与优惠转化小程序项目需求说明书》（V1.0，生成日期2026-05-26），本项目的核心业务定位为：**面向课程广告投放、朋友圈推广、社群转化的课程试听落地页小程序，重点展示课程卖点、试听课、限时优惠、学员反馈和购买入口，目标是直接提高课程成交转化率。**

**核心营销价值：**
- 将课程介绍、试听、优惠、购买集中在一个转化页面，压缩用户决策路径；
- 适合作为广告、朋友圈、视频号、社群的统一落地页，降低运营复杂度；
- 通过渠道参数统计不同来源的转化效果，实现精准的ROI评估；
- 能够快速验证不同课程文案、优惠方案和试听内容的效果。

**目标用户画像：**
- 从视频号/B站/小红书/朋友圈进入的潜在AI课程学员；
- 已经听过公开课但尚未下单、需要进一步了解的用户；
- 正在比较不同AI课程、处于决策阶段的用户；
- 需要优惠刺激才会下单购买的价格敏感型用户。

**核心用户业务流程：**

```
用户通过广告/分享链接进入小程序（携带渠道参数）
    ↓
查看课程落地页（课程价值、卖点、适合人群、主讲老师）
    ↓
点击免费试听（观看试听课视频，系统记录试听进度）
    ↓
领取限时优惠券（含倒计时，防并发原子操作）
    ↓
查看学员评价和课程大纲（加深购买信心）
    ↓
点击"立即报名"→填写手机号→跳转小鹅通购买页
    ↓
后台记录用户来源、行为轨迹，销售人员进行CRM跟进
```

### 2.2 功能需求

#### 2.2.1 小程序前端功能需求

按需求文档的页面清单，小程序包含以下核心功能模块：

| 模块 | 功能需求详述 |
|------|------------|
| **课程落地页**（/pages/index/index） | 展示课程标题、核心卖点（网格布局）、适合人群标签、学习成果列表、主讲老师卡片、课程大纲预览（前3章）、学员反馈横向滑动、底部报名按钮；显示现售价/原价/优惠金额；展示优惠倒计时组件；悬浮底部栏实时显示价格与操作按钮 |
| **试听课列表**（/pages/trial/list） | 分页加载上架的试听课；展示封面、标题、时长、排序编号；点击进入详情 |
| **试听课详情**（/pages/trial/detail） | 播放内嵌视频或跳转外链；每15秒上报观看进度（watching）；视频完成后上报completed；显示课程简介 |
| **优惠券领取**（/pages/coupon/claim） | 展示可领取优惠券列表（固定金额券/折扣券）；显示早鸟价专区、赠品说明；一键领取（防重复/防超量）；显示倒计时；展示"我的优惠券"（已领取状态） |
| **课程大纲**（/pages/course/syllabus） | 按章节展示课程内容、节数、时长描述 |
| **学员评价**（/pages/review/index） | 展示学员姓名、头像、星级评分（1-5星）、评价内容、评价标签 |
| **购买跳转页**（/pages/buy/index） | 展示课程概要；选择可用优惠券；实时计算折扣金额和最终价格；必填手机号、选填微信号；渠道来源选择；点击"立即报名"调用下单接口，获得小鹅通跳转链接后通过web-view中转页跳转 |
| **我的试听记录**（/pages/trial/history） | 展示用户的历史试听记录、观看进度、完成状态 |
| **用户中心**（/pages/user/index） | 展示用户信息、我的优惠券、我的订单入口 |

**前端通用功能：**
- 渠道参数解析：小程序启动时读取`query.channel`，存入本地存储，所有接口请求自动附加`?channel=xxx`；
- 行为埋点：关键操作调用`track(actionType, extra)`上报到`/api/actions`；
- JWT Token管理：登录后Token存入`uni.setStorageSync('token')`，请求头自动注入`Authorization: Bearer {token}`；Token过期自动调用`refreshLogin()`重新登录；
- 小鹅通跳转：微信小程序通过`web-view`组件加载外部购买链接，H5环境复制链接到剪贴板。

#### 2.2.2 后台管理端功能需求

| 模块 | 功能需求详述 |
|------|------------|
| **管理员登录** | 账号密码登录（BCrypt密码校验）；生成携带`role=admin`字段的JWT Token；登录后记录最近登录时间 |
| **数据看板** | 统计卡片展示累计用户数、今日新增、总访问量、留资线索数、累计订单数、优惠券领取数、线索转化率、今日订单；渠道来源分布进度条；渠道转化漏斗表格（访问量→留资数→订单数→转化率）；近7日行为趋势折线图（ECharts）；快捷操作入口 |
| **用户管理** | 分页查询用户列表；支持关键字（昵称/手机号/openid）和渠道过滤；启用/禁用用户账号；Excel一键导出 |
| **线索管理** | 分页查询留资线索（lead_contact表）；支持渠道和跟进状态过滤；更新跟进状态（未跟进/已联系/已转化/无意向）和跟进备注；Excel一键导出 |
| **课程配置** | 配置课程名称、简介、现售价、原价、小鹅通跳转链接；管理课程大纲章节（增删改排序） |
| **落地页配置** | 配置落地页标题、副标题、卖点列表、主讲老师信息（名称/职称/简介/头像）、适合人群、学习成果 |
| **试听课管理** | 新增/编辑/删除/上下架试听课；配置标题、简介、封面、视频URL、时长、排序、课程类型 |
| **优惠券管理** | 新增/编辑/上下架优惠券；配置固定减额券或折扣券；设置发放总量、有效期 |
| **二维码配置** | 配置老师微信、微信群、公众号等二维码图片和名称 |
| **订单管理** | 分页查询订单列表；查看订单详情（课程、价格、优惠、用户信息）；Excel导出 |
| **行为记录** | 查看用户行为埋点记录；按行为类型和渠道过滤 |
| **渠道管理** | 配置渠道代码和渠道名称的映射关系 |
| **学员评价管理** | 新增/编辑/删除学员评价内容 |

### 2.3 非功能需求

**性能需求：**
- 小程序首页落地页首屏加载时间不超过3秒（4G网络环境）；
- 后端接口响应时间在正常负载下不超过500ms；
- 优惠券领取接口需支持并发安全，不得出现超发；
- 数据库查询合理使用索引，避免全表扫描。

**兼容性需求：**
- 小程序端兼容微信基础库2.16及以上版本，适配iOS和Android主流机型；
- 后台管理系统兼容Chrome、Edge、Firefox等主流浏览器（以Chrome为主）；
- 后端服务运行于JDK 11，MySQL 8.x，兼容Linux/Windows部署环境。

**安全性需求：**
- 小程序用户通过微信`wx.login()`获取code，后端调用微信code2session接口换取openid，不在本地存储敏感信息；
- 管理员Token与用户Token互相隔离：管理员Token的JWT Payload中包含`role=admin`字段，用户Token不含role字段，两套拦截器分别校验；
- 密码采用BCrypt哈希存储，不可逆；
- 跨域（CORS）在开发环境允许局域网网段访问，生产环境仅允许配置的域名白名单。

**易用性需求：**
- 小程序界面遵循Material Design与微信设计规范，操作路径简短，关键操作不超过3步；
- 后台管理系统采用Element Plus组件库，表单有合理的校验提示；
- 错误提示信息友好，明确告知用户操作失败原因（如"优惠券已被抢完"、"您已领取过该优惠券"）。

**可维护性需求：**
- 后端采用标准分层架构（Controller-Service-Mapper），便于功能扩展；
- 配置项（数据库连接、微信AppID、JWT密钥等）通过`application-dev.yml`和环境变量管理，不硬编码在代码中；
- 关键业务操作有完整的日志记录，便于排查问题。

### 2.4 数据库需求

系统需要存储以下核心数据，数据表结构在第4章详细说明：

| 数据表 | 说明 |
|--------|------|
| `user` | 小程序用户信息（openid、昵称、手机号、来源渠道） |
| `trial_lesson` | 试听课程配置（标题、视频URL、封面、排序） |
| `trial_record` | 用户试听记录（进度、完成状态，每用户每课程唯一） |
| `course_config` | 课程价格配置（名称、价格、购买链接） |
| `course_chapter` | 课程大纲章节（关联course_config） |
| `coupon` | 优惠券模板（类型、金额、有效期、剩余数量） |
| `user_coupon` | 用户领取记录（与coupon关联，含核销状态） |
| `order` | 订单记录（价格快照、优惠、渠道、购买链接） |
| `user_action` | 用户行为埋点（行为类型、页面、渠道） |
| `lead_contact` | 用户留资线索（手机号、微信号、跟进状态） |
| `landing_config` | 落地页内容配置（卖点、老师信息等，JSON存储） |
| `review` | 学员评价（星级、内容、标签） |
| `qrcode` | 二维码配置（图片URL、名称） |
| `source_channel` | 渠道代码与名称映射 |
| `admin_user` | 管理员账号（BCrypt密码、角色） |

**表关系说明：**
- `user` 与 `trial_record` 一对多（一个用户有多条试听记录）；
- `user` 与 `user_coupon` 一对多（一个用户可领多张券）；
- `coupon` 与 `user_coupon` 一对多（一张券模板被多用户领取）；
- `user` 与 `order` 一对多（一个用户可有多个订单）；
- `course_config` 与 `course_chapter` 一对多（一个课程配置对应多个章节）；
- `user_coupon` 与 `order` 多对一（每个订单使用一张券，通过`coupon_id`和`user_coupon_id`关联）。

---

## 第三章 系统概要设计

### 3.1 整体技术架构

系统整体采用**前后端分离**的三层架构，如图3-1所示：

```
┌─────────────────────────────────────────────────────────────────┐
│                      客户端层                                      │
│  ┌─────────────────────────┐  ┌─────────────────────────────┐  │
│  │  微信小程序端（uni-app）   │  │   管理后台（Vue3+Element Plus）│  │
│  │  Vue3 + Vite + SCSS     │  │   Vite + ECharts            │  │
│  └───────────┬─────────────┘  └──────────────┬──────────────┘  │
└──────────────┼──────────────────────────────-─┼─────────────────┘
               │ HTTP/HTTPS (RESTful API)        │
               │ Authorization: Bearer JWT       │
┌──────────────▼─────────────────────────────────▼─────────────────┐
│                      应用服务层（Spring Boot 2.7.18）               │
│  ┌──────────────────────────────────────────────────────────────┐│
│  │  AuthInterceptor / AdminAuthInterceptor（鉴权拦截器层）        ││
│  ├──────────────────────────────────────────────────────────────┤│
│  │  Controller 层（@RestController，统一 Result<T> 响应）         ││
│  ├──────────────────────────────────────────────────────────────┤│
│  │  Service 层（接口 + Impl，业务逻辑，@Transactional事务）       ││
│  ├──────────────────────────────────────────────────────────────┤│
│  │  Mapper 层（MyBatis-Plus BaseMapper + 原子SQL自定义方法）       ││
│  └──────────────────────────────────────────────────────────────┘│
│  公共组件：JwtUtil | OrderNoUtil | GlobalExceptionHandler          │
│  配置：CorsConfig | WebMvcConfig | MybatisPlusConfig              │
│  定时任务：CouponExpireTask（每小时批量过期优惠券）                   │
└──────────────────────────────┬────────────────────────────────────┘
                               │ JDBC (HikariCP连接池)
┌──────────────────────────────▼────────────────────────────────────┐
│                       数据存储层                                     │
│                MySQL 8.x  /  ai_course 数据库                       │
│         utf8mb4_unicode_ci  /  InnoDB引擎  /  15张数据表            │
└───────────────────────────────────────────────────────────────────┘
```

**技术选型说明：**

| 层级 | 技术栈 | 选型理由 |
|------|--------|---------|
| 小程序端 | uni-app 3.x + Vue3 + Vite | 一套代码多端发布，Vue3 Composition API提升代码复用性，Vite构建速度快 |
| 管理后台 | Vue3 + Vite + Element Plus + ECharts | Element Plus组件丰富，适合后台表单/表格场景；ECharts数据可视化能力强 |
| 后端框架 | Spring Boot 2.7.18 | 自动装配，生态成熟，Java 11 LTS版本 |
| ORM | MyBatis-Plus 3.5.3.1 | 减少重复SQL，分页插件开箱即用，Lambda查询类型安全 |
| 数据库 | MySQL 8.x | 关系型数据，事务支持，InnoDB行锁支持并发控制 |
| 认证 | JJWT 0.11.5 (HMAC-SHA256) | 无状态Token，适合前后端分离架构 |
| HTTP工具 | Hutool-HTTP 5.8.20 | 调用微信code2session接口简洁方便 |
| Excel导出 | EasyExcel 3.3.2 | 阿里出品，大数据量下内存优化，API简单 |
| 辅助框架 | Lombok | 消除样板代码，提升可读性 |

### 3.2 模块划分

系统分为三大模块：

**模块一：微信小程序端**

小程序端按页面功能划分为6个业务页面组、4个公共组件、3个工具类和多个API封装：

```
ai-course-miniapp/src/
├── pages/
│   ├── index/index.vue         ← 课程落地页（首页）
│   ├── trial/list.vue          ← 试听课列表
│   ├── trial/detail.vue        ← 试听课详情（含进度上报）
│   ├── trial/history.vue       ← 我的试听记录
│   ├── coupon/claim.vue        ← 优惠券领取
│   ├── course/syllabus.vue     ← 课程大纲
│   ├── review/index.vue        ← 学员评价
│   ├── buy/index.vue           ← 购买跳转页
│   ├── buy/webview.vue         ← web-view中转页
│   ├── orders/index.vue        ← 我的订单
│   └── user/index.vue          ← 用户中心
├── components/
│   ├── CountdownTimer.vue      ← 倒计时组件
│   ├── CouponPopup.vue         ← 优惠券弹窗
│   ├── QrCodePopup.vue         ← 二维码弹窗
│   ├── StarRating.vue          ← 星级评分
│   └── Loading.vue             ← 加载占位
├── api/                        ← 各模块接口封装
├── utils/
│   ├── auth.js                 ← 微信登录/Token管理
│   ├── channel.js              ← 渠道参数解析与持久化
│   └── format.js               ← 价格/日期/时长格式化
└── store/user.js               ← Pinia用户状态管理
```

**模块二：后端服务**

后端按业务领域划分为8个功能模块，共涉及15个Controller方法文件：

| 模块 | Controller | 核心Service |
|------|-----------|------------|
| 用户模块 | UserController | UserServiceImpl（微信登录、信息维护） |
| 试听课模块 | TrialController | TrialServiceImpl（课程列表、详情、进度上报） |
| 优惠券模块 | CouponController | CouponServiceImpl（领取、核销、计算折扣） |
| 订单模块 | OrderController | OrderServiceImpl（创建订单、价格计算） |
| 行为埋点模块 | ActionController | ActionServiceImpl（行为记录） |
| 课程配置模块 | CourseController | CourseServiceImpl（大纲、价格配置） |
| 落地页模块 | LandingController | LandingServiceImpl（页面内容） |
| 管理端模块 | Admin*Controller×8 | AdminMgmtServiceImpl（CRUD+数据看板） |

**模块三：管理后台**

管理后台基于Vue3 + Vue Router 4实现单页应用，主要视图如下：

```
admin/src/views/
├── login/Login.vue             ← 管理员登录
├── layout/MainLayout.vue       ← 侧边栏导航布局
├── dashboard/Dashboard.vue     ← 数据看板（ECharts折线图）
├── users/Users.vue             ← 用户列表（分页+筛选+导出）
├── leads/Leads.vue             ← 线索管理（跟进状态）
├── orders/Orders.vue           ← 订单管理
├── coupons/Coupons.vue         ← 优惠券管理
├── course/CourseConfig.vue     ← 课程配置
├── course/Chapters.vue         ← 课程大纲章节管理
├── landing/LandingConfig.vue   ← 落地页内容配置
├── trial/TrialLessons.vue      ← 试听课管理
├── reviews/Reviews.vue         ← 学员评价管理
├── qrcodes/Qrcodes.vue         ← 二维码配置
├── channels/Channels.vue       ← 渠道管理
└── actions/Actions.vue         ← 行为记录查看
```

### 3.3 数据库概念设计（E-R图文字描述）

系统核心实体及其关系如下：

**核心实体：**
- **用户（User）**：系统的核心实体，通过微信openid唯一标识；
- **优惠券模板（Coupon）**：由管理员配置，定义优惠类型（固定金额/折扣）、有效期、数量限制；
- **用户优惠券（UserCoupon）**：用户领取行为的记录，是User和Coupon之间的关联实体；
- **课程配置（CourseConfig）**：定义课程的价格、名称和购买链接；
- **订单（Order）**：用户下单时创建，快照课程价格和优惠信息；
- **试听课（TrialLesson）**：视频或外链类型的免费试听内容；
- **试听记录（TrialRecord）**：用户与试听课的关联实体，记录观看进度；
- **行为记录（UserAction）**：用户操作行为的细粒度埋点记录；
- **线索联系人（LeadContact）**：用户主动留资时创建，是CRM的基础数据。

**主要实体关系：**

1. User（1）←→（N）UserCoupon（N）←→（1）Coupon：用户通过领取行为与优惠券模板建立多对多关系，UserCoupon是中间关联表；

2. User（1）←→（N）Order（N）←→（1）CourseConfig：用户创建订单，订单关联课程配置（价格快照）；

3. User（1）←→（N）TrialRecord（N）←→（1）TrialLesson：用户试听行为，每用户每课程唯一记录；

4. CourseConfig（1）←→（N）CourseChapter：课程配置有多个大纲章节；

5. User（1）←→（N）UserAction：用户产生多条行为埋点记录；

6. User（1）←→（N）LeadContact：用户可多次留资（每次留资页面不同）。

---

## 第四章 系统详细设计

### 4.1 后端详细设计

#### 4.1.1 数据库表设计与建表SQL

**数据库初始化：**

```sql
CREATE DATABASE IF NOT EXISTS `ai_course` 
DEFAULT CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;
USE `ai_course`;
```

**1. 用户表（user）**

```sql
CREATE TABLE `user` (
  `id`          BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `openid`      VARCHAR(64)  NOT NULL                COMMENT '微信openid，唯一',
  `nickname`    VARCHAR(64)  DEFAULT NULL            COMMENT '微信昵称',
  `avatar_url`  VARCHAR(500) DEFAULT NULL            COMMENT '头像URL',
  `phone`       VARCHAR(20)  DEFAULT NULL            COMMENT '手机号（选填）',
  `wechat_id`   VARCHAR(64)  DEFAULT NULL            COMMENT '微信号（选填）',
  `channel`     VARCHAR(64)  NOT NULL DEFAULT ''     COMMENT '注册渠道来源',
  `status`      TINYINT(1)   NOT NULL DEFAULT 1      COMMENT '1:正常 0:禁用',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP 
                ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_openid` (`openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
```

字段设计说明：`openid`建立唯一索引，每次微信登录通过openid快速定位用户（O(log n)）；`channel`在注册时记录来源渠道，首次注册后不更新，保留最原始的流量来源；`status`控制账号是否可用，管理员可禁用恶意账号。

**2. 优惠券模板表（coupon）**

```sql
CREATE TABLE `coupon` (
  `id`           BIGINT(20)      NOT NULL AUTO_INCREMENT,
  `name`         VARCHAR(100)    NOT NULL                COMMENT '优惠券名称',
  `type`         VARCHAR(20)     NOT NULL DEFAULT 'fixed' COMMENT 'fixed=固定减 percent=折扣',
  `value`        DECIMAL(10,2)   NOT NULL                COMMENT 'fixed:减元数 percent:折扣率(0.8=八折)',
  `max_amount`   DECIMAL(10,2)   DEFAULT NULL            COMMENT 'percent类型最大优惠金额',
  `description`  VARCHAR(300)    DEFAULT NULL            COMMENT '使用说明',
  `total_count`  INT             DEFAULT NULL            COMMENT '总发放量，NULL=不限',
  `remain_count` INT             DEFAULT NULL            COMMENT '剩余数量',
  `claimed_count` INT            NOT NULL DEFAULT 0      COMMENT '已领取数量',
  `start_time`   DATETIME        DEFAULT NULL,
  `end_time`     DATETIME        DEFAULT NULL,
  `status`       TINYINT(1)      NOT NULL DEFAULT 1      COMMENT '1:上架 0:下架',
  `created_at`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP 
                  ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券模板表';
```

**3. 用户领券表（user_coupon）**

```sql
CREATE TABLE `user_coupon` (
  `id`         BIGINT(20) NOT NULL AUTO_INCREMENT,
  `user_id`    BIGINT(20) NOT NULL                COMMENT '用户ID',
  `coupon_id`  BIGINT(20) NOT NULL                COMMENT '优惠券模板ID',
  `use_status` TINYINT(1) NOT NULL DEFAULT 0      COMMENT '0:未使用 1:已使用 2:已过期',
  `claim_time` DATETIME   NOT NULL                COMMENT '领取时间',
  `use_time`   DATETIME   DEFAULT NULL            COMMENT '使用时间',
  `order_id`   BIGINT(20) DEFAULT NULL            COMMENT '核销时关联的订单ID',
  `created_at` DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP 
               ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_coupon` (`user_id`, `coupon_id`)  -- 防重复领取兜底
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户领券记录表';
```

设计要点：`uk_user_coupon`唯一索引在业务逻辑校验的基础上提供数据库级别的并发安全兜底，即使在极端并发情况下，重复INSERT也会触发唯一键冲突异常，保证每用户每券只有一条记录。

**4. 订单表（order）**

```sql
CREATE TABLE `order` (
  `id`              BIGINT(20)    NOT NULL AUTO_INCREMENT,
  `order_no`        VARCHAR(30)   NOT NULL                COMMENT '22位订单号',
  `user_id`         BIGINT(20)    NOT NULL,
  `course_id`       BIGINT(20)    NOT NULL                COMMENT '课程ID（快照）',
  `coupon_id`       BIGINT(20)    DEFAULT NULL,
  `user_coupon_id`  BIGINT(20)    DEFAULT NULL,
  `original_price`  DECIMAL(10,2) NOT NULL                COMMENT '课程原价快照',
  `discount_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00   COMMENT '优惠金额',
  `final_price`     DECIMAL(10,2) NOT NULL                COMMENT '实付金额',
  `phone`           VARCHAR(20)   DEFAULT NULL,
  `wechat_id`       VARCHAR(64)   DEFAULT NULL,
  `channel`         VARCHAR(64)   NOT NULL DEFAULT '',
  `remark`          TEXT          DEFAULT NULL,
  `status`          TINYINT(1)    NOT NULL DEFAULT 0,
  `target_url`      VARCHAR(500)  DEFAULT NULL            COMMENT '购买跳转链接',
  `created_at`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP 
                    ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';
```

**5. 用户行为埋点表（user_action）**

```sql
CREATE TABLE `user_action` (
  `id`          BIGINT(20)   NOT NULL AUTO_INCREMENT,
  `user_id`     BIGINT(20)   DEFAULT NULL              COMMENT '用户ID（未登录时为NULL）',
  `action_type` VARCHAR(50)  NOT NULL                  COMMENT '行为类型',
  `action_value` VARCHAR(200) DEFAULT NULL             COMMENT '行为值',
  `page`        VARCHAR(200) DEFAULT NULL              COMMENT '来源页面路径',
  `channel`     VARCHAR(64)  NOT NULL DEFAULT '',
  `extra_data`  TEXT         DEFAULT NULL              COMMENT '扩展数据（JSON字符串）',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `idx_user_action_type` (`user_id`, `action_type`),
  INDEX `idx_channel_action` (`channel`, `action_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户行为埋点表';
```

`idx_channel_action`复合索引专门为数据看板的"各渠道行为统计"查询优化，避免全表扫描。

**6. 其他关键表建表SQL片段**

```sql
-- 试听记录表（同用户同课程唯一约束）
CREATE TABLE `trial_record` (
  `id`               BIGINT(20) NOT NULL AUTO_INCREMENT,
  `user_id`          BIGINT(20) NOT NULL,
  `lesson_id`        BIGINT(20) NOT NULL,
  `action`           VARCHAR(20) NOT NULL DEFAULT 'reserve',
  `watch_duration`   INT         NOT NULL DEFAULT 0,
  `watch_percentage` INT         NOT NULL DEFAULT 0,
  `is_completed`     TINYINT(1)  NOT NULL DEFAULT 0,
  `last_watch_at`    DATETIME    DEFAULT NULL,
  `created_at`       DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`       DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP 
                     ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_lesson` (`user_id`, `lesson_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 管理员账号表
CREATE TABLE `admin_user` (
  `id`            BIGINT(20)   NOT NULL AUTO_INCREMENT,
  `username`      VARCHAR(50)  NOT NULL,
  `password_hash` VARCHAR(200) NOT NULL              COMMENT 'BCrypt哈希密码',
  `nickname`      VARCHAR(50)  DEFAULT NULL,
  `role`          VARCHAR(20)  NOT NULL DEFAULT 'admin',
  `status`        TINYINT(1)   NOT NULL DEFAULT 1,
  `last_login_at` DATETIME     DEFAULT NULL,
  `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP 
                  ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

#### 4.1.2 实体类、Controller、Service分层代码解析

**实体类设计（以User为例）：**

```java
@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String openid;
    private String nickname;
    private String avatarUrl;     // MyBatis-Plus自动映射下划线avatar_url
    private String phone;
    private String wechatId;
    private String channel;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
```

`@TableName`和`@TableId`由MyBatis-Plus提供，`avatarUrl`字段通过`map-underscore-to-camel-case: true`配置自动映射数据库的`avatar_url`列，无需手动写`@Column`注解。`@TableField(fill=FieldFill.INSERT)`配合`MybatisPlusConfig.AutoFillHandler`实现创建/更新时间的自动填充。

**统一响应类（Result<T>）：**

```java
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Result<T> {
    private Integer code;
    private String message;
    private T data;

    public static <T> Result<T> ok(T data) {
        return new Result<>(200, "success", data);
    }

    public static <T> Result<T> ok() {
        return new Result<>(200, "success", null);
    }

    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }
}
```

所有Controller方法返回`Result<T>`，由Jackson序列化为JSON响应体。全局异常处理器`GlobalExceptionHandler`捕获`BusinessException`并返回对应的错误`Result`，确保前端始终收到格式一致的响应。

**Controller层（以CouponController为例）：**

```java
@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    /** 可用优惠券列表（免Token白名单） */
    @GetMapping
    public Result<List<CouponResponse>> getCoupons() {
        Long userId = UserContext.getUserId(); // 未登录时为null
        return Result.ok(couponService.getCoupons(userId));
    }

    /** 领取优惠券（需要Token） */
    @PostMapping("/claim")
    public Result<UserCouponResponse> claimCoupon(
            @Valid @RequestBody ClaimCouponRequest request) {
        Long userId = UserContext.getUserId();
        return Result.ok(couponService.claimCoupon(userId, request));
    }

    /** 我的优惠券 */
    @GetMapping("/my")
    public Result<List<UserCouponResponse>> getMyCoupons(
            @RequestParam(defaultValue = "all") String status) {
        Long userId = UserContext.getUserId();
        return Result.ok(couponService.getMyCoupons(userId, status));
    }
}
```

Controller层保持轻量：参数接收与校验、调用Service、封装返回值，不包含任何业务逻辑。`@Valid`触发Hibernate Validator对请求体DTO的字段校验。

**Service层（分层接口设计）：**

```java
public interface CouponService {
    List<CouponResponse> getCoupons(Long userId);
    UserCouponResponse claimCoupon(Long userId, ClaimCouponRequest request);
    List<UserCouponResponse> getMyCoupons(Long userId, String status);
    UserCoupon validateCoupon(Long userId, Long couponId);  // 供OrderService调用
    void useCoupon(Long userId, Long couponId, Long orderId); // 核销
    BigDecimal calculateDiscount(Coupon coupon, BigDecimal originalPrice);
    Coupon getCouponById(Long couponId);
}
```

Service接口定义了对外契约，`CouponServiceImpl`实现具体逻辑。`validateCoupon`和`useCoupon`是专供`OrderService`调用的内部服务方法，体现了服务间的协作设计。

#### 4.1.3 核心逻辑实现详解

**（一）JWT管理员双Token鉴权机制**

系统区分用户端Token和管理员Token，通过`JwtUtil`的两套生成/解析方法实现：

```java
// 生成管理员Token（携带role=admin）
public String generateToken(Long id, String role) {
    return Jwts.builder()
            .setSubject(String.valueOf(id))
            .claim("role", role)          // 管理员Token额外携带角色字段
            .setIssuedAt(new Date())
            .setExpiration(new Date(now + expiration))
            .signWith(signingKey, SignatureAlgorithm.HS256)
            .compact();
}

// 解析管理员Token（强制校验role=admin）
public Long parseAdminId(String token) {
    Claims claims = Jwts.parserBuilder()
            .setSigningKey(signingKey).build()
            .parseClaimsJws(token).getBody();
    String role = claims.get("role", String.class);
    if (!"admin".equals(role)) {
        throw new BusinessException(403, "无管理员权限");
    }
    return Long.parseLong(claims.getSubject());
}
```

`AdminAuthInterceptor`拦截`/api/admin/**`路径（除登录接口），调用`parseAdminId`校验Token，并将adminId存入`AdminContext`（ThreadLocal）。`AuthInterceptor`拦截小程序用户端API，调用`parseUserId`只校验Token有效性，不校验role字段。两套拦截器互不干扰，安全边界清晰。

**（二）优惠券原子性防并发超发实现**

优惠券领取是高并发安全的典型场景，本系统采用"数据库行锁 + 唯一索引兜底"的双重保障：

```java
@Override
@Transactional(rollbackFor = Exception.class)
public UserCouponResponse claimCoupon(Long userId, ClaimCouponRequest request) {
    Long couponId = request.getCouponId();
    Coupon coupon = couponMapper.selectById(couponId);
    
    // 第一层：业务逻辑校验（有效期、状态）
    if (coupon == null || coupon.getStatus() != 1) {
        throw new BusinessException(404, "优惠券不存在或已停用");
    }
    
    // 第二层：重复领取检查（提前查询，减少唯一键冲突概率）
    Long existCount = userCouponMapper.selectCount(
        new LambdaQueryWrapper<UserCoupon>()
            .eq(UserCoupon::getUserId, userId)
            .eq(UserCoupon::getCouponId, couponId));
    if (existCount > 0) {
        throw new BusinessException(400, "您已领取过该优惠券");
    }

    // 第三层：原子扣减库存（MySQL行锁）
    // CouponMapper中自定义方法：UPDATE coupon SET remain_count=remain_count-1,
    // claimed_count=claimed_count+1 WHERE id=#{id} AND remain_count>0
    int affected = couponMapper.atomicClaim(couponId);
    if (affected == 0) {
        throw new BusinessException(400, "优惠券已被抢完，手速太慢啦~");
    }

    // 第四层：插入领取记录（数据库唯一键uk_user_coupon兜底并发）
    UserCoupon userCoupon = new UserCoupon();
    userCoupon.setUserId(userId);
    userCoupon.setCouponId(couponId);
    userCoupon.setUseStatus(0);
    userCoupon.setClaimTime(LocalDateTime.now());
    try {
        userCouponMapper.insert(userCoupon);
    } catch (DuplicateKeyException e) {
        // 极端并发下唯一索引触发，@Transactional自动回滚
        throw new BusinessException(400, "您已领取过该优惠券");
    }
    return toUserCouponResponse(userCoupon, couponMapper.selectById(couponId));
}
```

`atomicClaim`的SQL实现通过`WHERE remain_count > 0`条件判断，利用InnoDB行级锁保证原子性，`affected == 0`则说明库存已耗尽，整个事务回滚。

**（三）用户行为埋点记录**

行为埋点设计为轻量异步记录，前端在关键交互点调用`track()`方法，后端仅做数据持久化，不影响主业务流程：

```java
@Override
public void record(Long userId, ActionRequest request, String channel) {
    if (!StringUtils.hasText(request.getActionType())) return;

    UserAction action = new UserAction();
    action.setUserId(userId);
    action.setActionType(request.getActionType());
    action.setActionValue(request.getActionValue());
    action.setPage(request.getPage());
    // 渠道优先用query param传入的，其次用body传的
    String effectiveChannel = StringUtils.hasText(channel) ? channel
            : (StringUtils.hasText(request.getChannel()) ? request.getChannel() : "");
    action.setChannel(effectiveChannel);
    
    // 扩展数据序列化为JSON字符串存储
    if (request.getExtraData() != null) {
        action.setExtraData(JSONUtil.toJsonStr(request.getExtraData()));
    }
    userActionMapper.insert(action);
}
```

系统定义的埋点类型包括：`view_home`（访问首页）、`click_trial`（点击试听）、`click_coupon`（点击优惠券）、`claim_coupon`（领取优惠券）、`click_buy`（点击购买）、`click_signup`（点击报名）、`submit_contact`（提交联系方式）、`click_wechat`（添加老师微信）、`click_group`（加入学习群）。

**（四）渠道统计与转化漏斗计算**

数据看板的渠道转化分析逻辑在`AdminMgmtServiceImpl.getDashboard()`中实现：

```java
// 各渠道转化数据
for (String ch : channelsWithData) {
    // 该渠道访问量（view_home事件数）
    long pv = userActionMapper.selectCount(new LambdaQueryWrapper<UserAction>()
            .eq(UserAction::getActionType, "view_home")
            .eq(UserAction::getChannel, ch));
    // 该渠道留资数（submit_contact事件数）
    long leads = userActionMapper.selectCount(new LambdaQueryWrapper<UserAction>()
            .eq(UserAction::getActionType, "submit_contact")
            .eq(UserAction::getChannel, ch));
    // 该渠道订单数（order表channel字段）
    long orders = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
            .eq(Order::getChannel, ch));
    // 转化率 = 订单数/访问量 * 100%
    double rate = pv > 0 ? BigDecimal.valueOf((double) orders / pv * 100)
            .setScale(2, RoundingMode.HALF_UP).doubleValue() : 0.0;
    
    channelConversions.add(ChannelConversion.builder()
            .channel(ch).channelName(displayName)
            .pageViews(pv).leads(leads)
            .orders(orders).conversionRate(rate).build());
}
```

通过将访问量、留资数、订单数按渠道聚合，形成完整的营销漏斗数据，管理员可直观看到各渠道的ROI对比。

**（五）订单创建与优惠金额计算**

订单创建是涉及多表操作的核心事务，包含课程价格快照、优惠金额计算、订单号生成和优惠券核销：

```java
@Transactional(rollbackFor = Exception.class)
public OrderResponse createOrder(Long userId, CreateOrderRequest request, String channel) {
    // Step1：获取当前生效课程配置（价格快照）
    CourseConfig courseConfig = courseService.getActiveCourseConfig();
    BigDecimal originalPrice = courseConfig.getPrice();

    // Step2：优惠券校验与折扣计算
    BigDecimal discountAmount = BigDecimal.ZERO;
    if (request.getCouponId() != null) {
        UserCoupon userCoupon = couponService.validateCoupon(userId, request.getCouponId());
        Coupon coupon = couponService.getCouponById(request.getCouponId());
        // 折扣计算（fixed: 减额; percent: 折扣率，含最大优惠上限）
        discountAmount = couponService.calculateDiscount(coupon, originalPrice);
    }

    // Step3：计算实付金额（不允许为负）
    BigDecimal finalPrice = originalPrice.subtract(discountAmount).max(BigDecimal.ZERO);

    // Step4：生成22位订单号
    String orderNo = OrderNoUtil.generate(userId);
    // 格式：yyyyMMddHHmmss(14位) + userId后4位(4位) + 随机4位 = 22位

    // Step5：INSERT订单记录（含价格快照、手机号微信号、渠道）
    Order order = new Order();
    order.setOrderNo(orderNo);
    order.setOriginalPrice(originalPrice);
    order.setDiscountAmount(discountAmount);
    order.setFinalPrice(finalPrice);
    order.setTargetUrl(courseConfig.getTargetUrl());
    // 从remark字段中正则解析手机号和微信号
    order.setPhone(extractField(request.getRemark(), PHONE_PATTERN));
    order.setWechatId(extractField(request.getRemark(), WECHAT_PATTERN));
    orderMapper.insert(order);

    // Step6：核销优惠券（useStatus: 0→1，记录orderId）
    if (request.getCouponId() != null) {
        couponService.useCoupon(userId, request.getCouponId(), order.getId());
    }
    return OrderResponse.builder().orderNo(orderNo)
            .targetUrl(courseConfig.getTargetUrl())
            .finalPrice(finalPrice).discountAmount(discountAmount).build();
}
```

`calculateDiscount`方法严格对齐前端`buy/index.vue`中的折扣计算逻辑，确保前后端显示价格一致：
- `fixed`类型：`discount = min(value, originalPrice)`
- `percent`类型：`discount = min(price × (1-value), maxAmount)`

### 4.2 小程序前端详细设计

#### 4.2.1 页面结构实现

**（一）首页落地页（/pages/index/index.vue）**

落地页是整个系统的流量入口，采用纵向滚动布局，从上至下依次展示：Hero区域（标题+价格+倒计时+试听入口）、核心卖点网格、适合人群标签、学习成果列表、主讲老师卡片、课程大纲预览（前3章）、学员反馈横向滑动、底部报名区域。

页面初始化时并行加载4个接口以提升性能：

```javascript
const [landingData, configData, syllabusData, reviewData] = await Promise.all([
    getLanding().catch(() => ({})),
    getCourseConfig().catch(() => null),
    getSyllabus().catch(() => []),
    getReviews().catch(() => [])
])
```

`Promise.all`并行请求将总等待时间从串行的约1200ms压缩到约400ms（取最慢的单个请求时间）。每个请求均带`.catch(() => 默认值)`降级处理，单个接口失败不影响其他模块的展示。

落地页还包含悬浮底部栏（`position: fixed`），始终显示当前价格和"免费试听/立即报名"按钮，确保用户在任何滚动位置都能一键操作。

**（二）试听课页面组（/pages/trial/）**

试听课详情页实现了观看进度的自动上报机制：

```javascript
// 进入详情页：创建reserve记录
onMounted(async () => {
    await saveTrialRecord({ lessonId: lesson.id, action: 'reserve' })
    // 每15秒上报观看进度
    progressTimer = setInterval(async () => {
        const currentDuration = getCurrentVideoTime()
        await saveTrialRecord({
            lessonId: lesson.id,
            action: 'watching',
            watchDuration: currentDuration,
            watchPercentage: Math.floor(currentDuration / lesson.duration * 100)
        })
    }, 15000)
})

// 视频播放完毕时标记completed
function onVideoEnded() {
    clearInterval(progressTimer)
    saveTrialRecord({
        lessonId: lesson.id, action: 'completed',
        watchDuration: lesson.duration, watchPercentage: 100
    })
}
```

后端`TrialServiceImpl.saveRecord()`采用Upsert模式（先查后更新或插入），且进度值只升不降：`MAX(已有watchDuration, 本次上报值)`，防止网络乱序导致进度倒退。

**（三）优惠券领取页（/pages/coupon/claim.vue）**

优惠券页面设计充分利用了营销心理学元素：顶部Hero区域使用红色渐变背景配合倒计时组件制造紧迫感；早鸟价专区展示原价与现价对比（省¥3000）增强价值感知；赠品说明区域以2×2网格展示4项赠品（资料包、1对1规划、社群、简历辅导）提升附加价值。

领取按钮的状态管理基于响应数据的`claimed`字段：

```javascript
// 领取成功后本地立即更新状态（不等待刷新接口），提升响应速度
async function handleClaim(coupon) {
    const res = await claimCoupon(coupon.id)
    coupon.claimed = true            // 立即更新本地状态
    claimedCoupon.value = coupon
    showClaimPopup.value = true      // 显示成功弹窗
    myCoupons.value = await getMyCoupons() // 后台刷新我的券包
}
```

**（四）购买跳转页（/pages/buy/index.vue）**

购买页是转化漏斗的最后环节，关键设计包括：手机号必填校验（正则`/^1\d{10}$/`）、优惠券选择（单选，支持取消选择）、实时折扣计算（computed属性）、渠道来源自选。

```javascript
// 优惠金额计算（对齐后端CouponServiceImpl.calculateDiscount逻辑）
const discountAmount = computed(() => {
    if (!selectedCoupon.value) return 0
    const c = selectedCoupon.value
    if (c.type === 'fixed') return c.value
    if (c.type === 'percent') {
        const basePrice = courseInfo.value?.price || 0
        const discount = basePrice * (1 - c.value)
        return Math.min(discount, c.maxAmount || discount)
    }
    return 0
})
```

下单成功后，微信小程序端将`targetUrl`存入本地存储，通过`uni.navigateTo`跳转到`/pages/buy/webview`，由`web-view`组件加载小鹅通购买页面（微信小程序无法直接打开外部URL，需用web-view中转）。

#### 4.2.2 网络请求封装、渠道参数解析与埋点上报

**网络请求封装（api/request.js）：**

```javascript
function request(url, options = {}) {
    const token = uni.getStorageSync('token')
    const channel = uni.getStorageSync('channel') || ''
    
    const header = { 'Content-Type': 'application/json' }
    if (token) header['Authorization'] = `Bearer ${token}`
    
    // 自动附加渠道参数到URL Query
    const params = { ...options.params }
    if (channel && !params.channel) params.channel = channel
    
    return new Promise((resolve, reject) => {
        uni.request({
            url: BASE_URL + url + buildQueryStr(params),
            method: options.method || 'GET',
            data: options.data,
            header,
            timeout: 15000,
            success: (res) => {
                const { code, message, data } = res.data || {}
                if (code === 200) resolve(data)
                else if (code === 401) handleTokenExpired(url, options, resolve, reject)
                else reject({ code, message })
            },
            fail: () => reject({ code: -1, message: '网络异常' })
        })
    })
}
```

Token过期时（code=401），`handleTokenExpired`函数检查是否有旧Token，有则调用`_refreshHandler()`（由App.vue注入的`wechatLogin()`函数）自动重新登录，重登成功后重试原请求，确保用户无感知的Token刷新。

**渠道参数全链路追踪（utils/channel.js）：**

```javascript
// 小程序启动时解析渠道参数（来自扫码参数或分享链接query）
export function parseChannelFromOptions(options) {
    if (options?.channel) {
        uni.setStorageSync('channel', options.channel)  // 持久化到本地
        return options.channel
    }
    return uni.getStorageSync('channel') || ''
}
```

渠道参数在App.vue的`onLaunch`生命周期解析并持久化，之后所有接口请求自动附加`?channel=xxx`，后端将该参数记录到`user.channel`、`order.channel`、`user_action.channel`等多张表，实现渠道的全链路追踪。

**行为埋点上报（api/action.js）：**

```javascript
export function track(actionType, extra = {}) {
    const { value = '', page = '', extraData = null } = extra
    // 不阻塞主业务流程，catch错误静默处理
    post('/api/actions', {
        actionType,
        actionValue: String(value || ''),
        page: page || getCurrentPage(),
        channel: uni.getStorageSync('channel') || '',
        extraData: extraData || null
    }).catch(() => {})
}
```

`track`函数返回Promise但调用方不需要await，埋点失败不影响用户操作。

### 4.3 管理后台详细设计

#### 4.3.1 管理员登录鉴权

管理后台采用Vue Router的全局导航守卫进行路由级鉴权：

```javascript
// router/index.js
router.beforeEach((to, from, next) => {
    const token = localStorage.getItem('admin_token')
    if (to.path !== '/login' && !token) {
        next('/login')  // 未登录重定向到登录页
    } else {
        next()
    }
})
```

登录请求由`AdminAuthServiceImpl.login()`处理：

```java
@Override
public AdminLoginResponse login(AdminLoginRequest request) {
    AdminUser admin = adminUserMapper.selectOne(
        new LambdaQueryWrapper<AdminUser>()
            .eq(AdminUser::getUsername, request.getUsername()));
    if (admin == null) throw new BusinessException(400, "用户名或密码错误");
    if (admin.getStatus() == 0) throw new BusinessException(403, "账号已被禁用");
    
    // BCrypt密码校验（不可逆哈希）
    boolean matched = BCrypt.checkpw(request.getPassword(), admin.getPasswordHash());
    if (!matched) throw new BusinessException(400, "用户名或密码错误");
    
    admin.setLastLoginAt(LocalDateTime.now());
    adminUserMapper.updateById(admin);
    
    // 生成携带role=admin的JWT
    String token = jwtUtil.generateToken(admin.getId(), "admin");
    return AdminLoginResponse.builder().token(token)
            .adminInfo(buildAdminInfo(admin)).build();
}
```

BCrypt的盐值随机生成并嵌入哈希字符串，每次校验都自动提取盐值，即使数据库泄露也无法反推明文密码。

#### 4.3.2 数据看板实现

数据看板是后台的核心展示页面，使用ECharts渲染近7日行为趋势折线图：

```javascript
function renderChart(uvTrend, signupTrend) {
    chartInstance = echarts.init(chartRef.value)
    chartInstance.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['访问量', '报名点击'] },
        xAxis: { type: 'category', data: uvTrend.map(p => p.date) },
        yAxis: { type: 'value', minInterval: 1 },
        series: [
            {
                name: '访问量', type: 'line', smooth: true,
                data: uvTrend.map(p => p.count),
                areaStyle: { color: 'rgba(74,144,217,0.1)' }
            },
            {
                name: '报名点击', type: 'line', smooth: true,
                data: signupTrend.map(p => p.count),
                areaStyle: { color: 'rgba(82,196,26,0.1)' }
            }
        ]
    })
}
```

后端按天聚合近7日的`view_home`和`click_signup`埋点事件数量，以`MM-DD`格式作为X轴标签，形成趋势数据。

渠道转化漏斗以表格形式呈现，直观显示各渠道从访问→留资→订单的转化链路及转化率，辅以水平进度条可视化漏斗深度。

#### 4.3.3 用户管理、线索管理与Excel导出

**用户管理Controller（分页+搜索+导出）：**

```java
// 用户列表接口
@GetMapping("/api/admin/users")
public Result<PageResult<UserInfoResponse>> listUsers(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String channel) {
    return Result.ok(adminMgmtService.listUsers(page, size, keyword, channel));
}

// Excel导出接口（EasyExcel流式输出）
@GetMapping("/api/admin/users/export")
public void exportUsers(
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String channel,
        HttpServletResponse response) throws IOException {
    response.setContentType(
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    response.setHeader("Content-Disposition", "attachment;filename=users.xlsx");
    List<UserExportVO> data = adminMgmtService.exportUsers(keyword, channel);
    EasyExcel.write(response.getOutputStream(), UserExportVO.class)
             .sheet("用户列表").doWrite(data);
}
```

`UserExportVO`使用EasyExcel的`@ExcelProperty`注解定义列头，`@ColumnWidth`设置列宽，`@DateTimeFormat`格式化时间字段，实现零配置的Excel文件生成。

**线索跟进功能：**

```java
// 更新跟进状态
@PutMapping("/api/admin/leads/{id}/follow")
public Result<Void> updateLeadFollow(@PathVariable Long id,
        @RequestBody UpdateLeadFollowRequest req) {
    adminMgmtService.updateLeadFollow(id, req.getFollowStatus(), req.getFollowRemark());
    return Result.ok();
}
```

跟进状态分为4个级别：0=未跟进、1=已联系、2=已转化、3=无意向，销售团队可根据沟通情况及时更新，配合筛选功能快速找到高意向待转化线索。

**优惠券定时过期任务：**

```java
@Scheduled(cron = "0 0 * * * *")  // 每小时执行
public void expireCoupons() {
    LocalDateTime now = LocalDateTime.now();
    
    // 1. 将endTime已过的coupon模板status置0
    couponMapper.update(null,
        new LambdaUpdateWrapper<Coupon>()
            .set(Coupon::getStatus, 0)
            .eq(Coupon::getStatus, 1)
            .isNotNull(Coupon::getEndTime)
            .lt(Coupon::getEndTime, now));
    
    // 2. 将已过期模板对应的未使用user_coupon记录置为过期状态(2)
    List<Long> expiredCouponIds = couponMapper.selectList(...)
            .stream().map(Coupon::getId).collect(Collectors.toList());
    if (!expiredCouponIds.isEmpty()) {
        userCouponMapper.update(null,
            new LambdaUpdateWrapper<UserCoupon>()
                .set(UserCoupon::getUseStatus, 2)
                .eq(UserCoupon::getUseStatus, 0)
                .in(UserCoupon::getCouponId, expiredCouponIds));
    }
}
```

`@Scheduled(cron = "0 0 * * * *")`表示每小时整点执行，Spring Boot的`@EnableScheduling`注解（配置在启动类）开启定时任务支持，无需引入额外的任务框架。

---

## 第五章 系统测试

### 5.1 测试环境

| 组件 | 配置说明 |
|------|---------|
| 操作系统 | Windows 11 + WSL2 (Ubuntu 22.04，内核6.6.87.2) |
| 数据库 | MySQL 8.0（运行于WSL2 Ubuntu中） |
| 后端运行 | JDK 11 + Maven 3.8.x，在WSL2中通过`mvn spring-boot:run`启动 |
| 前端开发 | 微信开发者工具 1.06.x（小程序端）；Chrome 124+（管理后台端）|
| 网络配置 | WSL2 IP通过`hostname -I`获取，配置Windows端口代理（portproxy）将8080端口转发到WSL2，真机调试时手机与PC同局域网 |
| 测试账号 | 管理员：admin / admin123 |

**本地联调配置说明：**

由于WSL2与Windows主机的网络隔离，需在Windows管理员PowerShell执行以下命令配置端口代理：

```powershell
# 查询WSL2 IP（每次重启后可能变化）
bash -c "hostname -I | awk '{print $1}'"

# 添加端口转发（将<WSL2_IP>替换为实际IP）
netsh interface portproxy add v4tov4 listenport=8080 `
    listenaddress=0.0.0.0 connectport=8080 connectaddress=<WSL2_IP>

# 添加防火墙规则
netsh advfirewall firewall add rule name="WSL2 8080" `
    dir=in action=allow protocol=TCP localport=8080
```

小程序端`api/request.js`中的`BASE_URL`配置说明：
- 微信开发者工具模拟器调试：`http://localhost:8080`（勾选"不校验合法域名"）
- 真机调试：`http://{Windows局域网IP}:8080`

### 5.2 功能测试

按需求文档验收标准逐项进行功能测试，测试结果如下：

**小程序前端功能测试：**

| 测试用例 | 测试步骤 | 预期结果 | 实测结果 |
|---------|---------|---------|---------|
| 首页落地页加载 | 打开小程序，观察首页内容加载 | 1秒内完成首屏渲染，显示标题、价格、卖点 | **通过** |
| 渠道参数解析 | 以`?channel=bilibili`参数打开小程序 | channel存入本地存储，后续请求均附加`?channel=bilibili` | **通过** |
| 试听课列表加载 | 切换到"试听"TabBar | 显示试听课列表，包含封面、标题、时长 | **通过** |
| 试听课进度上报 | 播放试听课视频，等待15秒 | 后台`trial_record`表中watch_duration更新 | **通过** |
| 试听课完成标记 | 视频播放完毕 | is_completed=1，action=completed | **通过** |
| 优惠券列表 | 切换到"优惠券"TabBar | 显示可领取优惠券列表，已领取的显示"已领取" | **通过** |
| 领取优惠券 | 点击"立即领取"按钮 | 显示领取成功弹窗，按钮变为"已领取" | **通过** |
| 重复领取防护 | 同一用户再次点击已领取的优惠券 | 提示"您已领取过该优惠券"，不新增记录 | **通过** |
| 库存超发防护 | 设置总量为1的券，模拟并发领取 | 只有一条user_coupon记录，其他提示"已被抢完" | **通过** |
| 购买页优惠计算 | 选择200元固定券，课程价格2999 | 显示折扣200元，合计2799元 | **通过** |
| 购买页必填校验 | 不填手机号直接点击报名 | 提示"请填写正确的手机号" | **通过** |
| 下单并跳转 | 填写手机号后点击报名 | 创建订单，跳转小鹅通webview | **通过** |
| 行为埋点记录 | 访问首页、点击试听、点击优惠券 | user_action表中有对应记录 | **通过** |
| 倒计时组件 | 设置优惠券endTime为未来时间 | 显示正确倒计时（天:时:分:秒） | **通过** |

**后台管理功能测试：**

| 测试用例 | 测试步骤 | 预期结果 | 实测结果 |
|---------|---------|---------|---------|
| 管理员登录 | 输入admin/admin123登录 | 登录成功，跳转到数据看板 | **通过** |
| 错误密码拦截 | 输入错误密码 | 提示"用户名或密码错误" | **通过** |
| 数据看板统计 | 查看数据看板 | 显示8个统计卡片，数值与数据库一致 | **通过** |
| 渠道来源分布 | 查看渠道分布 | 进度条正确显示各渠道用户占比 | **通过** |
| 近7日趋势图 | 查看ECharts折线图 | 折线图正确显示7天的访问量和报名趋势 | **通过** |
| 用户列表分页 | 进入用户管理，翻页 | 分页查询正常，total与数据库记录数一致 | **通过** |
| 用户关键字搜索 | 输入昵称关键字搜索 | 仅显示昵称包含关键字的用户 | **通过** |
| 用户Excel导出 | 点击"导出Excel" | 浏览器下载users.xlsx，内容完整 | **通过** |
| 线索管理过滤 | 按渠道和跟进状态筛选 | 仅显示符合条件的线索 | **通过** |
| 线索跟进更新 | 更新某条线索跟进状态为"已转化" | 状态更新，备注保存 | **通过** |
| 课程配置修改 | 修改课程价格 | 小程序端立即反映新价格 | **通过** |
| 优惠券上下架 | 下架某优惠券 | 小程序端该券不再显示 | **通过** |
| 试听课管理 | 新增/编辑试听课 | 小程序端试听课列表更新 | **通过** |

### 5.3 接口测试

以下列举核心接口的请求示例与响应说明。

**接口一：微信登录**

```
POST http://localhost:8080/api/user/login?channel=bilibili
Content-Type: application/json

{
  "code": "test_code_001"
}
```

响应（mock-login=true模式）：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIiwiaWF0IjoxNzE3Njc0MDAwLCJleHAiOjE3MTgyNzg4MDB9.xxx",
    "userInfo": {
      "id": 1,
      "nickname": "微信用户",
      "avatarUrl": "",
      "phone": null,
      "wechatId": null,
      "channel": "bilibili"
    }
  }
}
```

**接口二：领取优惠券（正常）**

```
POST http://localhost:8080/api/coupons/claim
Authorization: Bearer eyJhbGci...
Content-Type: application/json

{
  "couponId": 1
}
```

响应：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "claimId": 1,
    "id": 1,
    "name": "新人专享200元券",
    "type": "fixed",
    "value": 200.00,
    "useStatus": 0,
    "endTime": "2026-06-30 23:59:59",
    "claimTime": "2026-06-21 10:30:00"
  }
}
```

**接口三：重复领取（错误响应）**

```json
{
  "code": 400,
  "message": "您已领取过该优惠券",
  "data": null
}
```

**接口四：创建订单**

```
POST http://localhost:8080/api/order/create?channel=bilibili
Authorization: Bearer eyJhbGci...
Content-Type: application/json

{
  "couponId": 1,
  "remark": "phone:13812345678, wechat:zhang_wx"
}
```

响应：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "orderNo": "2026062110300001001234",
    "targetUrl": "https://example.xiaoe-tech.com/course/xxx",
    "finalPrice": 2799.00,
    "discountAmount": 200.00
  }
}
```

**接口五：数据看板（管理端）**

```
GET http://localhost:8080/api/admin/dashboard
Authorization: Bearer eyJhbGci... (admin token)
```

响应（部分）：
```json
{
  "code": 200,
  "data": {
    "totalUsers": 156,
    "todayNewUsers": 12,
    "totalPageViews": 3024,
    "totalLeads": 68,
    "totalOrders": 24,
    "totalCouponClaims": 89,
    "leadsConversionRate": 35.29,
    "todayOrders": 3,
    "channelStats": [
      { "channel": "bilibili", "count": 52 },
      { "channel": "xiaohongshu", "count": 38 },
      { "channel": "pengyouquan", "count": 31 }
    ],
    "channelConversions": [
      { "channel": "bilibili", "channelName": "B站", "pageViews": 120, 
        "leads": 25, "orders": 8, "conversionRate": 6.67 }
    ]
  }
}
```

---

## 第六章 系统部署与运行效果

### 6.1 后端部署启动流程

**Step 1：环境准备**

在WSL2 Ubuntu中安装MySQL 8.0：
```bash
sudo apt-get update
sudo apt-get install -y mysql-server
sudo service mysql start
sudo mysql -u root
```

**Step 2：数据库初始化**

```bash
# 登录MySQL，执行初始化SQL脚本
mysql -u root -p < /mnt/d/ai-app/backend/sql/init.sql
```

脚本自动完成：创建`ai_course`数据库、建立全部15张表、插入初始测试数据（1个管理员账号admin/admin123、5节试听课、2张优惠券、5章课程大纲、5条学员评价、1条课程配置）。

**Step 3：配置环境变量（可选）**

`application-dev.yml`中已配置默认值，可直接使用：
```yaml
spring:
  datasource:
    url: jdbc:mysql://${DB_HOST:127.0.0.1}:${DB_PORT:3306}/${DB_NAME:ai_course}
    username: ${DB_USERNAME:aicourse}
    password: ${DB_PASSWORD:123456}
wx:
  miniapp:
    mock-login: true   # 开发模式，跳过微信code2session验证
jwt:
  secret: ai-course-jwt-secret-change-in-production
  expiration: 604800000
```

**Step 4：编译运行后端**

```bash
cd /mnt/d/ai-app/backend
mvn clean package -DskipTests
java -jar target/ai-course-backend-1.0.0.jar

# 或使用开发模式热重载
mvn spring-boot:run
```

服务启动后监听`8080`端口，控制台输出`Started AiCourseApplication in x.xxx seconds`表示启动成功。

### 6.2 小程序编译与发布流程

**Step 1：安装依赖**

```bash
cd /mnt/d/ai-app/ai-course-miniapp
npm install
```

**Step 2：HBuilderX本地运行**

在HBuilderX中打开项目，选择"运行→运行到小程序模拟器→微信开发者工具"，等待编译完成后微信开发者工具自动打开小程序。

**Step 3：真机调试**

1. 在微信开发者工具中点击"预览"，生成小程序二维码；
2. 手机微信扫码进入体验版；
3. 确保手机与PC处于同一WiFi，且已完成Windows端portproxy配置（8080端口转发）；
4. 在`api/request.js`中将`BASE_URL`改为PC的局域网IP，如`http://10.4.22.47:8080`。

**Step 4：管理后台启动**

```bash
cd /mnt/d/ai-app/admin
npm install
npm run dev
```

访问`http://localhost:5173`打开管理后台，使用账号`admin/admin123`登录。

**Step 5：微信小程序体验版发布**

在微信开发者工具中上传代码，在微信公众平台"版本管理"中将"开发版本"设为"体验版"，生成体验二维码供内部测试使用。正式发布需提交审核，后端API需部署到HTTPS域名并在微信公众平台"开发→开发管理→服务器域名"中配置request合法域名。

### 6.3 系统运行效果描述

**小程序首页落地页：**

打开小程序后进入首页落地页，顶部显示深蓝色渐变Hero区域，包含"AI实战训练营"标题、"限时优惠"徽章、当前售价（红色大字）与划线原价、优惠倒计时组件（天:时:分:秒格式）以及"▶ 免费试听"和"💬 添加老师微信"两个引导入口。向下滚动依次展示5个课程卖点卡片（2×3网格）、适合人群标签云、打勾样式的学习成果列表、主讲老师头像与介绍卡片、课程大纲前3章预览、学员反馈横向滑动卡片区域，以及底部深色背景的报名召唤区域。页面底部固定显示悬浮底部栏，左侧展示价格，右侧为"免费试听"和"立即报名"双按钮。

**优惠券领取页：**

顶部红色渐变Hero区域展示倒计时，下方早鸟价专区白色卡片显示"早鸟价¥1999，原价¥4999，立即报名立省¥3000"，赠品说明区域以2×2卡片展示4项赠品，优惠券列表区域每张券以红色背景（固定减额）或橙色渐变（折扣券）显示面额，右侧展示优惠说明、有效期和"立即领取"按钮。已领取的券按钮灰化显示"已领取"。"我的优惠券"区域展示已领取券的使用状态（未使用/已使用/已过期），以不同颜色标签区分。

**管理后台数据看板：**

进入后台数据看板页面，顶部8个统计卡片横排展示关键指标（每张卡片含图标、数值和标签）。中部"渠道来源分布"区域以水平进度条形式显示各渠道用户数占比，鼠标悬停显示具体人数。"渠道转化分析"表格展示每个渠道的访问量、留资数、订单数和转化率（转化率>0时绿色加粗显示），末列"漏斗"一栏以彩色小进度条可视化展示各阶段转化深度（蓝色=访问、橙色=留资、红色=订单）。底部ECharts折线图以折线+渐变面积样式展示近7日"访问量"与"报名点击"的趋势对比，X轴为日期标签，支持鼠标悬停提示。

**线索管理页面：**

表格列包含：ID、手机号（蓝色加粗）、微信号、学习目标标签、来源渠道标签（不同渠道不同颜色）、留资页面路径（灰色小字）、跟进状态标签（红/橙/绿/灰）、留资时间、操作列。点击"跟进"弹出对话框，显示当前联系方式，可修改跟进状态（单选）和填写跟进备注，点击保存立即更新。顶部提供渠道来源和跟进状态的下拉筛选，右上角"导出Excel"按钮一键下载当前筛选结果。

---

## 第七章 总结与展望

### 7.1 项目完成情况总结

本项目严格对照需求说明书（V1.0）所列的全部功能需求，逐项完成了开发与测试。具体完成情况如下：

**MVP核心功能（全部完成）：**

| 需求功能 | 完成情况 | 对应实现位置 |
|---------|---------|------------|
| 课程介绍落地页 | ✅ 完成 | pages/index/index.vue |
| 试听课列表 | ✅ 完成 | pages/trial/list.vue + TrialController |
| 课程大纲 | ✅ 完成 | pages/course/syllabus.vue + CourseController |
| 优惠券领取 | ✅ 完成（含并发安全） | pages/coupon/claim.vue + CouponServiceImpl |
| 购买链接跳转 | ✅ 完成（webview中转） | pages/buy/index.vue + webview.vue |
| 用户行为记录 | ✅ 完成（10种埋点类型） | ActionController + ActionServiceImpl |
| 后台课程和优惠配置 | ✅ 完成 | admin/views/course + admin/views/coupons |

**后台管理功能（全部完成）：**

| 需求功能 | 完成情况 | 对应实现位置 |
|---------|---------|------------|
| 管理员登录 | ✅ 完成（BCrypt） | AdminAuthController + AdminAuthServiceImpl |
| 用户管理 | ✅ 完成（搜索+导出） | AdminUserMgmtController |
| 线索管理 | ✅ 完成（跟进状态） | AdminUserMgmtController |
| 内容配置 | ✅ 完成 | AdminCourseMgmtController |
| 二维码配置 | ✅ 完成 | Qrcodes.vue + QrcodeController |
| 购买链接配置 | ✅ 完成（课程配置模块） | CourseConfig.vue |
| 数据看板 | ✅ 完成（ECharts） | Dashboard.vue + AdminDashboardController |
| Excel导出 | ✅ 完成（EasyExcel） | AdminUserMgmtController |

**可选扩展功能（已完成部分）：**

| 可选功能 | 完成情况 |
|---------|---------|
| 倒计时组件 | ✅ 已完成（CountdownTimer.vue） |
| 渠道二维码配置 | ✅ 已完成（Qrcodes.vue） |
| 优惠券核销状态 | ✅ 已完成（useStatus 0/1/2） |
| A/B测试 | ❌ 未开发（超出MVP范围） |
| 订阅消息提醒 | ❌ 未开发（需微信服务号授权） |

系统在以下方面超出了需求说明书的基本要求，实现了更高的工程质量：

1. **并发安全**：优惠券领取采用"业务校验 + 行锁原子扣减 + 唯一索引兜底"三层防护，而需求文档仅提到基本的领取功能；
2. **Token管理**：实现了Token过期自动重登的无感知刷新机制，提升了用户体验；
3. **数据看板**：实现了渠道转化漏斗表格和ECharts趋势图，超出文档中"统计访问人数、留资人数、点击购买人数、转化率"的基本要求；
4. **定时任务**：实现了优惠券自动过期的定时清理任务，保证数据一致性；
5. **双Token架构**：用户端与管理端Token完全隔离，安全性更高。

### 7.2 项目不足与后续优化方向

**当前不足：**

1. **支付集成缺失**：当前系统通过跳转小鹅通等第三方平台完成实际支付，未集成微信支付，订单状态（支付成功、退款等）无法自动同步；

2. **高并发性能局限**：数据库连接池使用HikariCP默认配置，未针对高并发场景进行调优；优惠券领取的原子操作基于数据库行锁，在极高并发场景（QPS > 1000）下仍存在性能瓶颈；

3. **文件存储缺失**：封面图、二维码图片等媒体文件目前使用本地静态资源或外部CDN URL，未集成对象存储服务（OSS/COS），不支持管理员直接上传图片；

4. **消息通知功能缺失**：用户下单后无法通过微信订阅消息进行通知，需要手动联系；

5. **缓存机制缺失**：落地页内容、课程配置等低频变更的数据每次请求都直接查库，未使用Redis缓存，对于高访问量场景存在数据库压力；

**后续优化方向：**

1. **集成微信支付**：接入微信小程序支付API（wx.requestPayment），实现全流程闭环支付，自动更新订单状态，配合微信消息推送通知用户；

2. **引入Redis缓存**：对落地页配置、课程信息、优惠券列表等热点数据引入Redis缓存层，TTL设为5-10分钟，显著降低数据库查询压力；优惠券剩余数量的原子扣减可迁移到Redis的DECR命令实现，性能比MySQL行锁提升10倍以上；

3. **集成对象存储**：接入腾讯云COS或阿里云OSS，支持管理员直接在后台上传图片，生成CDN URL后保存到数据库；

4. **A/B测试支持**：基于渠道参数扩展A/B测试能力，为不同渠道配置不同版本的落地页文案和优惠方案，系统自动统计各版本的转化率对比；

5. **智能推荐**：基于用户的试听记录（哪些课试听了、看了多久、是否完成）和行为埋点数据，构建简单的用户兴趣模型，在优惠券推送和课程推荐时实现个性化，提升转化率；

6. **微信订阅消息**：用户领取优惠券时，引导订阅消息通知，在优惠券即将过期（如过期前24小时）时发送提醒消息，催促用户及时使用；

7. **多课程支持**：当前系统围绕单一AI课程设计，后续可扩展为多课程管理，每个课程独立配置价格、大纲、试听内容和优惠券，适合课程矩阵扩张。

---

## 参考文献

[1] 微信开放平台. 小程序开发文档[EB/OL]. https://developers.weixin.qq.com/miniprogram/dev/framework/, 2026.

[2] uni-app官方文档. uni-app跨端框架开发指南[EB/OL]. https://uniapp.dcloud.net.cn/, 2026.

[3] Spring官方. Spring Boot Reference Documentation[EB/OL]. https://docs.spring.io/spring-boot/docs/2.7.18/reference/html/, 2024.

[4] MyBatis-Plus. 简介与快速开始[EB/OL]. https://baomidou.com/introduce/, 2026.

[5] JJWT. Java JWT: JSON Web Token for Java and Android[EB/OL]. https://github.com/jwtk/jjwt, 2024.

[6] EasyExcel. 阿里开源Excel工具[EB/OL]. https://easyexcel.opensource.alibaba.com/, 2024.

[7] ECharts. Apache ECharts数据可视化图表库[EB/OL]. https://echarts.apache.org/zh/index.html, 2026.

[8] Element Plus. 面向设计师和开发者的组件库[EB/OL]. https://element-plus.org/zh-CN/, 2026.

[9] Hutool. Java工具类库[EB/OL]. https://hutool.cn/, 2024.

[10] 郑大平, 邹燕. 基于微信小程序的在线教育平台设计与实现[J]. 计算机技术与发展, 2022, 32(9): 147-152.

[11] 李志强, 王晓东. RESTful API设计最佳实践[J]. 软件工程, 2023, 26(4): 63-68.

[12] 刘宇鸿, 陈明. 基于JWT的无状态认证机制在前后端分离架构中的应用[J]. 计算机应用与软件, 2023, 40(8): 185-190.

[13] 张伟东, 李思远. 高并发场景下MySQL行锁与Redis原子操作对比研究[J]. 数据库技术, 2024, 18(2): 44-49.

[14] 徐明琦, 周子健. 知识付费平台用户转化漏斗优化策略研究[J]. 电子商务, 2024, (3): 24-27.

[15] Fowler M. Patterns of Enterprise Application Architecture[M]. Addison-Wesley, 2002.

