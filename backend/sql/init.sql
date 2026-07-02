-- =============================================================
-- AI课程试听与优惠转化小程序 - MySQL全量初始化建表脚本
-- 生成时间: 2026-06-06
-- 数据库: utf8mb4 / InnoDB
-- =============================================================

CREATE DATABASE IF NOT EXISTS `ai_course` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `ai_course`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- -----------------------------------------------------------
-- 1. 用户表 user
--    接口: POST /api/user/login  GET/PUT /api/user/info
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id`          BIGINT(20)   NOT NULL AUTO_INCREMENT          COMMENT '用户ID',
  `openid`      VARCHAR(64)  NOT NULL                         COMMENT '微信openid，唯一',
  `nickname`    VARCHAR(64)  DEFAULT NULL                     COMMENT '微信昵称',
  `avatar_url`  VARCHAR(500) DEFAULT NULL                     COMMENT '头像URL',
  `phone`       VARCHAR(20)  DEFAULT NULL                     COMMENT '手机号（选填）',
  `wechat_id`   VARCHAR(64)  DEFAULT NULL                     COMMENT '微信号（选填）',
  `channel`     VARCHAR(64)  NOT NULL DEFAULT ''              COMMENT '注册渠道来源',
  `status`      TINYINT(1)   NOT NULL DEFAULT 1               COMMENT '状态 1:正常 0:禁用',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_openid` (`openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';


-- -----------------------------------------------------------
-- 2. 试听课程表 trial_lesson
--    接口: GET /api/trial-lessons  GET /api/trial-lessons/{id}
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `trial_lesson`;
CREATE TABLE `trial_lesson` (
  `id`            BIGINT(20)   NOT NULL AUTO_INCREMENT          COMMENT '课程ID',
  `title`         VARCHAR(200) NOT NULL                         COMMENT '课程标题',
  `summary`       VARCHAR(500) DEFAULT NULL                     COMMENT '课程简介',
  `cover_image`   VARCHAR(500) DEFAULT NULL                     COMMENT '封面图URL',
  `video_url`     VARCHAR(500) DEFAULT NULL                     COMMENT '视频播放URL',
  `duration`      INT(11)      NOT NULL DEFAULT 0               COMMENT '视频时长（秒）',
  `sort_order`    INT(11)      NOT NULL DEFAULT 0               COMMENT '排序权重（升序）',
  `lesson_type`   VARCHAR(20)  NOT NULL DEFAULT 'video'         COMMENT '课程类型 video:内嵌视频 external:外链',
  `external_link` VARCHAR(500) DEFAULT NULL                     COMMENT '外链地址（小鹅通等）',
  `status`        TINYINT(1)   NOT NULL DEFAULT 1               COMMENT '状态 1:上架 0:下架',
  `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_sort_order` (`sort_order`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试听课程表';


-- -----------------------------------------------------------
-- 3. 课程配置表 course_config
--    接口: GET /api/course/config
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `course_config`;
CREATE TABLE `course_config` (
  `id`             BIGINT(20)    NOT NULL AUTO_INCREMENT          COMMENT '配置ID',
  `course_name`    VARCHAR(200)  NOT NULL                         COMMENT '课程名称',
  `course_desc`    VARCHAR(1000) DEFAULT NULL                     COMMENT '课程简介',
  `price`          DECIMAL(10,2) NOT NULL                         COMMENT '现售价（元）',
  `original_price` DECIMAL(10,2) DEFAULT NULL                     COMMENT '原价（划线价）',
  `target_url`     VARCHAR(500)  DEFAULT NULL                     COMMENT '购买跳转链接（小鹅通）',
  `is_active`      TINYINT(1)    NOT NULL DEFAULT 1               COMMENT '1:启用 0:停用',
  `created_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程配置表（价格/跳转链接）';


-- -----------------------------------------------------------
-- 4. 课程大纲章节表 course_chapter
--    接口: GET /api/course/syllabus
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `course_chapter`;
CREATE TABLE `course_chapter` (
  `id`           BIGINT(20)   NOT NULL AUTO_INCREMENT          COMMENT '章节ID',
  `course_id`    BIGINT(20)   NOT NULL                         COMMENT '所属课程ID（关联course_config）',
  `chapter_name` VARCHAR(200) NOT NULL                         COMMENT '章节名称',
  `lesson_count` INT(11)      NOT NULL DEFAULT 0               COMMENT '节数',
  `duration`     VARCHAR(50)  DEFAULT NULL                     COMMENT '时长描述（如 "2小时30分"）',
  `sort_order`   INT(11)      NOT NULL DEFAULT 0               COMMENT '排序',
  `content`      JSON         DEFAULT NULL                     COMMENT '章节小节列表（JSON数组，每项含 title/summary）',
  `homework_desc` VARCHAR(500) DEFAULT NULL                    COMMENT '作业安排描述',
  `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_course_id` (`course_id`, `sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程大纲章节表';


-- -----------------------------------------------------------
-- 5. 优惠券模板表 coupon
--    接口: GET /api/coupons  POST /api/coupons/claim
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `coupon`;
CREATE TABLE `coupon` (
  `id`             BIGINT(20)    NOT NULL AUTO_INCREMENT          COMMENT '优惠券ID',
  `name`           VARCHAR(100)  NOT NULL                         COMMENT '优惠券名称',
  `type`           VARCHAR(20)   NOT NULL                         COMMENT '类型 fixed:满减 percent:折扣',
  `value`          DECIMAL(10,2) NOT NULL                         COMMENT '面值（固定金额/折扣率，折扣率如0.8=8折）',
  `max_amount`     DECIMAL(10,2) DEFAULT NULL                     COMMENT '折扣券最高优惠上限（元），NULL=不限',
  `description`    VARCHAR(500)  DEFAULT NULL                     COMMENT '使用说明',
  `total_count`    INT(11)       NOT NULL DEFAULT -1              COMMENT '发放总量 -1:不限量',
  `claimed_count`  INT(11)       NOT NULL DEFAULT 0               COMMENT '已领取数量',
  `remain_count`   INT(11)       DEFAULT NULL                     COMMENT '剩余数量（NULL=不限量）',
  `start_time`     DATETIME      DEFAULT NULL                     COMMENT '领取开始时间',
  `end_time`       DATETIME      DEFAULT NULL                     COMMENT '领取截止时间',
  `status`         TINYINT(1)    NOT NULL DEFAULT 1               COMMENT '1:启用 0:停用',
  `created_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_status_end_time` (`status`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券模板表';


-- -----------------------------------------------------------
-- 6. 用户优惠券领取记录表 user_coupon
--    接口: GET /api/coupons/my  POST /api/coupons/claim
--    前端字段: claimId = user_coupon.id
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `user_coupon`;
CREATE TABLE `user_coupon` (
  `id`         BIGINT(20) NOT NULL AUTO_INCREMENT          COMMENT '领取记录ID（claimId）',
  `user_id`    BIGINT(20) NOT NULL                         COMMENT '用户ID',
  `coupon_id`  BIGINT(20) NOT NULL                         COMMENT '优惠券模板ID',
  `use_status` TINYINT(1) NOT NULL DEFAULT 0               COMMENT '使用状态 0:未使用 1:已使用 2:已过期',
  `claim_time` DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
  `use_time`   DATETIME   DEFAULT NULL                     COMMENT '核销时间',
  `order_id`   BIGINT(20) DEFAULT NULL                     COMMENT '核销订单ID',
  `created_at` DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_coupon` (`user_id`, `coupon_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_coupon_id` (`coupon_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券领取记录表';


-- -----------------------------------------------------------
-- 7. 订单表 order
--    接口: POST /api/order/create
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `order`;
CREATE TABLE `order` (
  `id`              BIGINT(20)    NOT NULL AUTO_INCREMENT          COMMENT '订单ID',
  `order_no`        VARCHAR(64)   NOT NULL                         COMMENT '订单号（唯一）',
  `user_id`         BIGINT(20)    NOT NULL                         COMMENT '用户ID',
  `course_id`       BIGINT(20)    NOT NULL                         COMMENT '课程配置ID',
  `coupon_id`       BIGINT(20)    DEFAULT NULL                     COMMENT '优惠券模板ID',
  `user_coupon_id`  BIGINT(20)    DEFAULT NULL                     COMMENT '用户优惠券ID（claimId）',
  `original_price`  DECIMAL(10,2) NOT NULL                         COMMENT '课程原价（元）',
  `discount_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00            COMMENT '优惠减免金额（元）',
  `final_price`     DECIMAL(10,2) NOT NULL                         COMMENT '实付金额（元）',
  `phone`           VARCHAR(20)   DEFAULT NULL                     COMMENT '联系手机（选填）',
  `wechat_id`       VARCHAR(64)   DEFAULT NULL                     COMMENT '微信号（选填）',
  `channel`         VARCHAR(64)   NOT NULL DEFAULT ''              COMMENT '来源渠道',
  `remark`          VARCHAR(500)  DEFAULT NULL                     COMMENT '备注信息',
  `status`          TINYINT(1)    NOT NULL DEFAULT 0               COMMENT '订单状态 0:待处理 1:已跳转 2:已取消',
  `target_url`      VARCHAR(500)  DEFAULT NULL                     COMMENT '返回给前端的跳转购买链接',
  `created_at`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';


-- -----------------------------------------------------------
-- 8. 用户行为埋点表 user_action（即试听记录）
--    接口: POST /api/actions
--    actionType: click_trial / click_coupon / click_buy / claim_coupon 等
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `user_action`;
CREATE TABLE `user_action` (
  `id`           BIGINT(20)   NOT NULL AUTO_INCREMENT          COMMENT '记录ID',
  `user_id`      BIGINT(20)   DEFAULT NULL                     COMMENT '用户ID（未登录时为NULL）',
  `action_type`  VARCHAR(64)  NOT NULL                         COMMENT '行为类型',
  `action_value` VARCHAR(255) NOT NULL DEFAULT ''              COMMENT '行为关联值（如课程ID）',
  `page`         VARCHAR(200) NOT NULL DEFAULT ''              COMMENT '触发页面路径',
  `channel`      VARCHAR(64)  NOT NULL DEFAULT ''              COMMENT '渠道标识',
  `extra_data`   JSON         DEFAULT NULL                     COMMENT '扩展数据（watchDuration/lessonTitle等）',
  `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_action_type` (`action_type`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户行为埋点/试听记录表';


-- -----------------------------------------------------------
-- 9. 落地页配置表 landing_config
--    接口: GET /api/landing
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `landing_config`;
CREATE TABLE `landing_config` (
  `id`                  BIGINT(20)    NOT NULL AUTO_INCREMENT          COMMENT '配置ID',
  `title`               VARCHAR(200)  DEFAULT NULL                     COMMENT '主标题',
  `subtitle`            VARCHAR(500)  DEFAULT NULL                     COMMENT '副标题',
  `sell_points`         JSON          DEFAULT NULL                     COMMENT '课程亮点列表（JSON数组）',
  `target_audience`     TEXT          DEFAULT NULL                     COMMENT '适合人群（换行分隔多条）',
  `learning_outcomes`   JSON          DEFAULT NULL                     COMMENT '学习成果列表（JSON数组）',
  `teacher_name`        VARCHAR(64)   DEFAULT NULL                     COMMENT '主讲老师姓名',
  `teacher_avatar`      VARCHAR(500)  DEFAULT NULL                     COMMENT '老师头像URL',
  `teacher_title`       VARCHAR(200)  DEFAULT NULL                     COMMENT '老师职称/头衔',
  `teacher_desc`        VARCHAR(1000) DEFAULT NULL                     COMMENT '老师简介',
  `trial_reminder_text` VARCHAR(100)  DEFAULT '免费试听'               COMMENT '试听入口文案',
  `is_active`           TINYINT(1)    NOT NULL DEFAULT 1               COMMENT '1:启用 0:停用',
  `updated_at`          DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='落地页配置表';


-- -----------------------------------------------------------
-- 10. 学员评价表 review
--     接口: GET /api/reviews
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `review`;
CREATE TABLE `review` (
  `id`                 BIGINT(20)   NOT NULL AUTO_INCREMENT          COMMENT '评价ID',
  `student_name`       VARCHAR(64)  NOT NULL                         COMMENT '学员昵称',
  `avatar`             VARCHAR(500) DEFAULT NULL                     COMMENT '学员头像URL',
  `rating`             TINYINT(1)   NOT NULL DEFAULT 5               COMMENT '评分 1-5颗星',
  `content`            TEXT         NOT NULL                         COMMENT '评价正文',
  `tags`               JSON         DEFAULT NULL                     COMMENT '标签（JSON字符串数组）',
  `employment_info`    VARCHAR(200) DEFAULT NULL                     COMMENT '就业信息：公司/职位',
  `project_image_urls` JSON         DEFAULT NULL                     COMMENT '项目成果图片URL列表（JSON数组）',
  `work_case_urls`     JSON         DEFAULT NULL                     COMMENT '作品案例图片URL列表（JSON数组）',
  `is_show`            TINYINT(1)   NOT NULL DEFAULT 1               COMMENT '1:显示 0:隐藏',
  `sort_order`         INT(11)      NOT NULL DEFAULT 0               COMMENT '排序权重',
  `created_at`         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_is_show` (`is_show`, `sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学员评价表';


-- -----------------------------------------------------------
-- 11. 二维码表 qrcode
--     接口: GET /api/qrcodes
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `qrcode`;
CREATE TABLE `qrcode` (
  `id`         BIGINT(20)   NOT NULL AUTO_INCREMENT          COMMENT '二维码ID',
  `name`       VARCHAR(100) NOT NULL                         COMMENT '名称/用途描述',
  `image_url`  VARCHAR(500) NOT NULL                         COMMENT '二维码图片URL',
  `target_url` VARCHAR(500) DEFAULT NULL                     COMMENT '扫码目标链接',
  `channel`    VARCHAR(64)  DEFAULT NULL                     COMMENT '渠道标识',
  `sort_order` INT(11)      NOT NULL DEFAULT 0               COMMENT '排序',
  `is_active`  TINYINT(1)   NOT NULL DEFAULT 1               COMMENT '1:启用 0:停用',
  `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_is_active` (`is_active`, `sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='二维码表';


-- -----------------------------------------------------------
-- 12. 试听记录表 trial_record
--     接口: POST /api/trial-records  GET /api/trial-records/my
--     记录用户观看试听课的进度与完成状态
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `trial_record`;
CREATE TABLE `trial_record` (
  `id`               BIGINT(20)  NOT NULL AUTO_INCREMENT          COMMENT '记录ID',
  `user_id`          BIGINT(20)  NOT NULL                         COMMENT '用户ID',
  `lesson_id`        BIGINT(20)  NOT NULL                         COMMENT '试听课程ID',
  `action`           VARCHAR(20) NOT NULL DEFAULT 'reserve'       COMMENT '状态 reserve:已预约 watching:观看中 completed:已完成',
  `watch_duration`   INT(11)     NOT NULL DEFAULT 0               COMMENT '累计观看时长（秒）',
  `watch_percentage` INT(11)     NOT NULL DEFAULT 0               COMMENT '观看进度百分比（0-100）',
  `is_completed`     TINYINT(1)  NOT NULL DEFAULT 0               COMMENT '是否完整观看 1:是 0:否',
  `last_watch_at`    DATETIME    DEFAULT NULL                     COMMENT '最近一次观看时间',
  `created_at`       DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`       DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_lesson` (`user_id`, `lesson_id`),
  KEY `idx_user_id` (`user_id`, `action`),
  KEY `idx_lesson_id` (`lesson_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户试听记录表';


SET FOREIGN_KEY_CHECKS = 1;

-- =============================================================
-- 初始化种子数据（示例）
-- =============================================================

-- 落地页配置默认数据
INSERT INTO `landing_config` (`title`, `subtitle`, `sell_points`, `target_audience`, `learning_outcomes`,
  `teacher_name`, `teacher_title`, `teacher_desc`, `trial_reminder_text`, `is_active`)
VALUES (
  'AI实战训练营',
  '零基础入门到项目实战，30天掌握AI核心技能',
  '["名师直播授课","项目实战训练","就业全程辅导","终身学习社群","定期更新课程"]',
  '想转行AI行业的职场人\n在校学生/应届生\n希望用AI提升工作效率的人\n创业者/产品经理',
  '["掌握AI主流工具与框架","独立完成3个实战项目","具备AI岗位求职竞争力","加入AI学习社群持续成长"]',
  '张老师',
  'AI领域资深讲师 / 前大厂算法工程师',
  '10年AI行业经验，主导过多个落地AI项目，累计带教学员2000+',
  '免费试听',
  1
);

-- 课程配置默认数据
INSERT INTO `course_config` (`course_name`, `course_desc`, `price`, `original_price`, `target_url`, `is_active`)
VALUES (
  'AI实战训练营',
  '系统学习AI核心技能，30天从入门到实战',
  2999.00,
  4999.00,
  'https://example.xiaoe-tech.com/course/xxx',
  1
);


-- -----------------------------------------------------------
-- 试听课程种子数据
-- -----------------------------------------------------------
-- 视频 URL 使用可公开访问的 30 秒示例 MP4，上线前替换为真实 AI 课程视频
-- 推荐替换为你自己上传到 OSS / CDN 的课程预览片段
INSERT INTO `trial_lesson` (`title`, `summary`, `cover_image`, `video_url`, `duration`, `sort_order`, `lesson_type`, `external_link`, `status`)
VALUES
  ('AI入门：大模型是什么？', '用最通俗的语言讲清楚ChatGPT、大模型的原理，零基础也能听懂。', NULL, 'https://www.w3schools.com/html/mov_bbb.mp4', 30, 1, 'video', NULL, 1),
  ('Python快速上手 · 环境搭建演示', '带你在30秒内看完 Python 环境搭建到第一行 AI 代码的完整流程。', NULL, 'https://media.w3.org/2010/05/sintel/trailer.mp4', 30, 2, 'video', NULL, 1),
  ('Prompt工程实战：让AI听你的话', '实战演示如何设计高质量Prompt，解锁GPT-4、Claude等大模型的真实潜力。', NULL, 'https://media.w3.org/2010/05/sintel/trailer.mp4', 30, 3, 'video', NULL, 1),
  ('RAG实战：给AI接上你的知识库', '手把手演示检索增强生成（RAG）架构，20行代码搭建私有知识问答系统。', NULL, NULL, 0, 4, 'external', 'https://example.xiaoe-tech.com/trial/rag', 1);


-- -----------------------------------------------------------
-- 课程大纲种子数据（对应 course_config id=1）
-- -----------------------------------------------------------
INSERT INTO `course_chapter` (`course_id`, `chapter_name`, `lesson_count`, `duration`, `sort_order`, `content`, `homework_desc`)
VALUES
  (1, 'AI基础与工具入门', 4, '3小时', 1,
   '[{"title":"大模型原理与发展现状","summary":"了解Transformer、GPT系列等核心概念"},{"title":"主流AI工具横向对比","summary":"ChatGPT / Claude / Gemini / 文心一言"},{"title":"Prompt基础技巧","summary":"角色扮演、思维链、Few-shot等常用方法"},{"title":"Python环境搭建与AI库安装","summary":"Anaconda + VSCode + OpenAI SDK快速配置"}]',
   '使用Prompt完成一个完整的工作任务（如写一份市场分析报告），提交截图'),
  (1, 'AI编程实战基础', 5, '4小时', 2,
   '[{"title":"Python基础快速回顾","summary":"变量、函数、类等核心语法10分钟过完"},{"title":"OpenAI API调用详解","summary":"Chat、Embedding、TTS、DALL-E接口实战"},{"title":"流式输出与对话历史管理","summary":"实现有记忆的多轮对话"},{"title":"错误处理与限速策略","summary":"生产级代码必备的异常处理模式"},{"title":"费用控制与Token优化","summary":"Token计算、模型选择、缓存策略"}]',
   '独立完成一个多轮对话CLI程序，支持上下文记忆和流式输出'),
  (1, 'RAG知识库系统开发', 6, '5小时', 3,
   '[{"title":"RAG架构原理与应用场景","summary":"向量检索 + LLM生成的完整流程"},{"title":"文档解析与文本切块策略","summary":"PDF/Word/网页内容提取与分块技巧"},{"title":"向量数据库实战（Chroma/FAISS）","summary":"本地向量库的创建、存储与检索"},{"title":"Embedding模型选型","summary":"OpenAI vs 本地开源模型对比"},{"title":"检索质量优化","summary":"混合检索、重排序、HyDE技术详解"},{"title":"端到端项目：企业知识问答系统","summary":"从0到1完整交付一个可运行的RAG应用"}]',
   '基于提供的技术文档，搭建一个可运行的RAG问答系统，支持至少50篇文档的检索'),
  (1, 'AI Agent智能体开发', 5, '5小时', 4,
   '[{"title":"Agent核心概念：ReAct与Tool Use","summary":"理解LLM如何规划和调用工具"},{"title":"函数调用（Function Calling）实战","summary":"让AI自动调用天气、搜索、数据库等工具"},{"title":"LangChain/AutoGen框架实战","summary":"用主流框架10分钟搭建Agent"},{"title":"多Agent协作系统设计","summary":"任务拆解、并行执行、结果汇总"},{"title":"项目：AI自动化工作流","summary":"构建能自动完成研究、写作、邮件发送的Agent系统"}]',
   '设计并实现一个Agent，能自动爬取竞品信息并生成分析报告'),
  (1, '项目实战与就业辅导', 4, '3小时', 5,
   '[{"title":"简历中如何展示AI项目经验","summary":"HR视角的项目描述方法论"},{"title":"AI岗位面试高频题解析","summary":"原理题、代码题、场景题全覆盖"},{"title":"毕业项目答辩与review","summary":"导师一对一指导项目上线"},{"title":"职业规划与持续学习路径","summary":"AI行业发展趋势与个人成长建议"}]',
   '完善个人GitHub主页，添加至少2个AI项目，附完整README和在线Demo');


-- -----------------------------------------------------------
-- 学员评价种子数据
-- -----------------------------------------------------------
INSERT INTO `review` (`student_name`, `rating`, `content`, `tags`, `employment_info`, `is_show`, `sort_order`)
VALUES
  ('张同学', 5,
   '之前完全没有编程基础，跟着课程学了一个月，现在能独立搭RAG系统了。老师讲得非常接地气，每个知识点都有实际场景对应，不是单纯背概念。作业量适中，跟得上节奏。',
   '["零基础友好","实战项目多","讲师负责"]', '已拿到AI助理工程师岗位offer，薪资提升40%', 1, 1),
  ('李同学', 5,
   '作为产品经理，之前完全看不懂技术文档。学完这门课之后，跟研发沟通的效率提升了一倍，自己也能用AI工具完成数据分析和竞品研究，真的很实用。',
   '["产品/运营适用","工具实战","提升效率"]', NULL, 1, 2),
  ('王同学', 5,
   'RAG那一章讲得太好了，把我之前看文档没搞明白的embedding和向量检索全部讲透了。跟着做完项目之后直接放到GitHub上，面试的时候被问到了，很加分。',
   '["技术深度好","面试加分","社群活跃"]', '斩获大厂AI岗位实习', 1, 3),
  ('陈同学', 4,
   '课程内容很扎实，Agent那一章稍微有点难，建议多刷几遍。不过老师在群里答疑很及时，有问题基本当天就能得到回复。整体性价比非常高，推荐！',
   '["答疑及时","性价比高","内容扎实"]', NULL, 1, 4),
  ('刘同学', 5,
   '我是转行选手，之前做销售。学完整个课程之后，拿到了一家AI初创公司的提示词工程师职位。最有用的是Prompt那章，直接指导了我日常工作。',
   '["转行成功","Prompt工程","职业改变"]', '成功转行，入职AI提示词工程师', 1, 5),
  ('赵同学', 5,
   '老师的教学风格我很喜欢，理论和实践结合得很好。最后的毕业项目做了一个内部知识库系统，已经在公司真实落地使用，同事反馈很好！',
   '["项目落地","企业应用","高质量内容"]', '项目已在公司内部落地', 1, 6);


-- -----------------------------------------------------------
-- 优惠券种子数据
-- -----------------------------------------------------------
INSERT INTO `coupon` (`name`, `type`, `value`, `max_amount`, `description`, `total_count`, `claimed_count`, `remain_count`, `start_time`, `end_time`, `status`)
VALUES
  ('早鸟优惠券', 'fixed', 500.00, NULL, '限时早鸟专享，直减500元，先到先得', 100, 0, 100,
   NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1),
  ('学员推荐券', 'fixed', 200.00, NULL, '被推荐学员专属优惠，立减200元', 500, 0, 500,
   NOW(), DATE_ADD(NOW(), INTERVAL 60 DAY), 1),
  ('限时折扣券', 'percent', 0.85, 600.00, '8.5折优惠，最高减600元', 200, 0, 200,
   NOW(), DATE_ADD(NOW(), INTERVAL 15 DAY), 1);


-- -----------------------------------------------------------
-- 二维码种子数据（占位图，上线前替换为实际二维码）
-- -----------------------------------------------------------
INSERT INTO `qrcode` (`name`, `image_url`, `target_url`, `channel`, `sort_order`, `is_active`)
VALUES
  ('老师微信二维码', 'https://via.placeholder.com/300x300.png?text=Teacher+WeChat', NULL, NULL, 1, 1),
  ('学习交流群', 'https://via.placeholder.com/300x300.png?text=Study+Group', NULL, NULL, 2, 1);


-- -----------------------------------------------------------
-- 13. 管理员账号表 admin_user
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `admin_user`;
CREATE TABLE `admin_user` (
  `id`            BIGINT(20)   NOT NULL AUTO_INCREMENT          COMMENT '管理员ID',
  `username`      VARCHAR(64)  NOT NULL                         COMMENT '登录用户名，唯一',
  `password_hash` VARCHAR(255) NOT NULL                         COMMENT '密码 BCrypt 哈希',
  `nickname`      VARCHAR(64)  DEFAULT NULL                     COMMENT '显示昵称',
  `role`          VARCHAR(20)  NOT NULL DEFAULT 'admin'         COMMENT 'admin=超管 operator=运营',
  `status`        TINYINT(1)   NOT NULL DEFAULT 1               COMMENT '1:启用 0:禁用',
  `last_login_at` DATETIME     DEFAULT NULL                     COMMENT '最近登录时间',
  `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员账号表';

-- 默认管理员账号：admin / admin123
-- BCrypt hash of "admin123" (cost=10)
INSERT INTO `admin_user` (`username`, `password_hash`, `nickname`, `role`, `status`)
VALUES (
  'admin',
  '$2b$10$wkFDn9HbdpfL/mQ5dWcGEeWD/8USjoznH6XfJHxMfPsw1tamMSz/K',
  '超级管理员',
  'admin',
  1
);


-- -----------------------------------------------------------
-- 14. 线索表 lead_contact（需求说明书明确要求）
--     接口: POST /api/contacts  GET /api/admin/leads
--     记录用户主动留资，含跟进状态
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `lead_contact`;
CREATE TABLE `lead_contact` (
  `id`             BIGINT(20)   NOT NULL AUTO_INCREMENT          COMMENT '线索ID',
  `user_id`        BIGINT(20)   DEFAULT NULL                     COMMENT '用户ID（未登录时为NULL）',
  `phone`          VARCHAR(20)  DEFAULT NULL                     COMMENT '手机号',
  `wechat_id`      VARCHAR(64)  DEFAULT NULL                     COMMENT '微信号',
  `learning_goal`  VARCHAR(200) DEFAULT NULL                     COMMENT '学习目标（如：转行/提效/考证）',
  `remark`         VARCHAR(500) DEFAULT NULL                     COMMENT '用户备注/留言',
  `page`           VARCHAR(200) NOT NULL DEFAULT ''              COMMENT '留资页面路径',
  `channel`        VARCHAR(64)  NOT NULL DEFAULT ''              COMMENT '来源渠道',
  `follow_status`  TINYINT(1)   NOT NULL DEFAULT 0               COMMENT '跟进状态 0:未跟进 1:已联系 2:已转化 3:无意向',
  `follow_remark`  VARCHAR(500) DEFAULT NULL                     COMMENT '跟进备注（运营填写）',
  `followed_at`    DATETIME     DEFAULT NULL                     COMMENT '最后跟进时间',
  `created_at`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_phone` (`phone`),
  KEY `idx_follow_status` (`follow_status`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_channel` (`channel`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户留资线索表';
