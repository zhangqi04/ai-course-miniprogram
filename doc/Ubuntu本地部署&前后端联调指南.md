# Ubuntu 本地部署 & 前后端联调指南

> 项目：AI课程试听与优惠转化微信小程序（uni-app）  
> 适用系统：Ubuntu 20.04 / 22.04 LTS  
> 文档版本：v1.0 · 2026-06-06

---

## 目录

1. [环境要求](#1-环境要求)
2. [MySQL 安装与建库](#2-mysql-安装与建库)
3. [后端配置（仅需改3项）](#3-后端配置仅需改-3-项)
4. [后端启动](#4-后端启动)
5. [前端联调](#5-前端联调)
6. [常见问题](#6-常见问题)

---

## 1. 环境要求

| 组件 | 要求版本 | 说明 |
|------|---------|------|
| Ubuntu | 20.04 / 22.04 LTS | 其他 Linux 发行版同理 |
| JDK | **11**（必须） | Spring Boot 2.7.18 要求 Java 11+ |
| Maven | 3.6+ | 构建后端工程 |
| MySQL | **8.0**（推荐） | 5.7 亦可，需确认 `serverTimezone` 支持 |
| Node.js | 16+ | HBuilderX CLI 依赖（可选） |
| HBuilderX | 最新稳定版 | uni-app 前端开发工具 |
| 微信开发者工具 | 最新稳定版 | 小程序端真机/模拟器调试 |

### 1.1 安装 JDK 11

```bash
sudo apt update
sudo apt install -y openjdk-11-jdk

# 验证
java -version
# 预期输出：openjdk version "11.x.x" ...
```

### 1.2 安装 Maven

```bash
sudo apt install -y maven

# 验证
mvn -version
# 预期输出：Apache Maven 3.x.x ...
```

> **提示**：若公司内网访问 Maven Central 较慢，在 `~/.m2/settings.xml` 中配置阿里云镜像：
>
> ```xml
> <mirror>
>   <id>aliyun</id>
>   <mirrorOf>central</mirrorOf>
>   <url>https://maven.aliyun.com/repository/central</url>
> </mirror>
> ```

---

## 2. MySQL 安装与建库

### 2.1 安装 MySQL 8.0

```bash
sudo apt update
sudo apt install -y mysql-server

# 启动并设置开机自启
sudo systemctl start mysql
sudo systemctl enable mysql

# 验证运行状态
sudo systemctl status mysql
```

### 2.2 设置 root 密码

```bash
sudo mysql

# 进入 MySQL 命令行后执行：
ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY '你的密码';
FLUSH PRIVILEGES;
EXIT;
```

> **记住这个密码**，下一步配置文件中需要填入。

### 2.3 执行建库 SQL

```bash
# 使用 root 登录 MySQL
mysql -u root -p

# 输入密码后执行初始化脚本（路径根据实际调整）
SOURCE /mnt/d/ai-app/backend/sql/init.sql;

# 验证建库结果
SHOW DATABASES;
# 应看到 ai_course

USE ai_course;
SHOW TABLES;
# 应看到 12 张表：
# user, trial_lesson, course_config, course_chapter,
# coupon, user_coupon, order, user_action,
# landing_config, review, qrcode, trial_record
```

或通过命令行一步执行：

```bash
mysql -u root -p < /mnt/d/ai-app/backend/sql/init.sql
```

---

## 3. 后端配置（仅需改 3 项）

打开配置文件：

```bash
# 路径
/mnt/d/ai-app/backend/src/main/resources/application-dev.yml
```

**只需修改以下 3 处**，其余保持默认即可：

```yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/ai_course?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
    username: root
    password: 你的MySQL密码        # ★ 改这里（第2步设置的密码）

wx:
  miniapp:
    appid: wx1234567890abcdef     # ★ 改这里（微信小程序 AppID）
    secret: abcdef1234567890...   # ★ 改这里（微信小程序 AppSecret）
    code2session-url: https://api.weixin.qq.com/sns/jscode2session  # 无需修改
```

> **AppID / AppSecret 获取方式**：  
> 登录 [微信公众平台](https://mp.weixin.qq.com) → 开发管理 → 开发设置 → 小程序 AppID 和 AppSecret

**其余配置均无需修改**，包括：

| 配置项 | 当前默认值 | 说明 |
|--------|-----------|------|
| `server.port` | 8080 | 后端服务端口 |
| `jwt.secret` | 内置默认值 | 本地调试无需修改 |
| `jwt.expiration` | 604800000（7天） | Token 有效期 |
| `cors.allowed-origins` | 含 localhost:8080/3000 | 本地调试已包含 |

---

## 4. 后端启动

### 4.1 方式一：Maven 命令启动（推荐）

```bash
cd /mnt/d/ai-app/backend

# 首次启动：下载依赖 + 编译 + 运行
mvn spring-boot:run

# 或先编译打包再运行（跳过测试）
mvn clean package -DskipTests
java -jar target/ai-course-backend-1.0.0.jar
```

### 4.2 方式二：IDE 启动（IntelliJ IDEA）

1. 用 IDEA 打开 `/mnt/d/ai-app/backend` 目录
2. 等待 Maven 依赖下载完成
3. 找到 `AiCourseApplication.java` → 右键 → Run

### 4.3 验证启动成功

启动后在浏览器或终端访问：

```bash
curl http://localhost:8080/api/course/config
```

预期返回（免 Token 白名单接口）：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "courseName": "AI实战训练营",
    "price": 2999.00,
    "originalPrice": 4999.00
  }
}
```

看到 `"code": 200` 即表示后端启动正常。

### 4.4 查看运行日志

控制台日志会持续输出 SQL 和请求记录（`log-impl: StdOutImpl` 已开启）。  
如需后台运行：

```bash
nohup java -jar target/ai-course-backend-1.0.0.jar > app.log 2>&1 &

# 查看日志
tail -f app.log
```

---

## 5. 前端联调

### 5.1 修改前端请求地址

打开前端请求封装文件：

```
/mnt/d/ai-app/ai-course-miniapp/api/request.js
```

将 `BASE_URL` 改为本地后端地址：

```js
// 本地联调时改为：
const BASE_URL = 'http://127.0.0.1:8080'

// 上线后改回实际域名：
// const BASE_URL = 'https://shturl.cc'
```

---

### 5.2 场景一：微信小程序端调试（微信开发者工具）

> **小程序端无需后端 CORS 配置。**  
> `uni.request` 由微信客户端直接发起 HTTPS 请求，不经过浏览器，**完全不受跨域机制约束**，后端 `CorsConfig.java` 对小程序包无任何作用。

**操作步骤**：

1. 在 HBuilderX 中打开项目 `/mnt/d/ai-app/ai-course-miniapp`

2. 修改 `api/request.js` 中 `BASE_URL` 为 `http://127.0.0.1:8080`

3. 点击菜单：**运行 → 运行到小程序模拟器 → 微信开发者工具**

4. 在微信开发者工具中，打开**详情 → 本地设置**，勾选：
   - ✅ **不校验合法域名、web-view（业务域名）、TLS版本及HTTPS证书**

   > 这一步很关键！微信默认只允许访问已备案域名，勾选此项才能访问 `localhost`。

5. 点击小程序内任意页面，观察 Network 面板请求是否返回 `code: 200`

**验证方法**：
- 打开首页 → 应看到课程价格、大纲、评价数据（均为免 Token 接口，无需登录）
- 点击"免费试听" → 进入试听列表 → 应显示试听课程列表

---

### 5.3 场景二：H5 网页版预览（HBuilderX 内置浏览器）

> **H5 端受浏览器 CORS 约束。**  
> HBuilderX 内置浏览器和普通浏览器一样会发送跨域预检请求（`OPTIONS`）。  
> 后端 `CorsConfig.java` 的跨域白名单必须包含前端运行地址才能正常通信。

**操作步骤**：

1. 确认 `application-dev.yml` 中 `cors.allowed-origins` 已包含 HBuilderX 预览地址：

   ```yaml
   cors:
     allowed-origins:
       - http://localhost:8080    # HBuilderX 默认 H5 预览端口（8080 或其他）
       - http://localhost:3000
       - http://127.0.0.1:8080
       - http://127.0.0.1:3000
   ```

   > 若 HBuilderX 使用了其他端口，按实际端口补充到白名单后**重启后端**。

2. 在 HBuilderX 中点击菜单：**运行 → 运行到浏览器 → Chrome**（或内置浏览器）

3. 打开浏览器开发者工具（F12）→ Network 面板，观察请求：
   - 预检请求（`OPTIONS`）应返回 `200`，响应头包含 `Access-Control-Allow-Origin`
   - 业务请求（`GET` / `POST`）应返回 `{"code": 200, ...}`

4. 若 Network 看到 **CORS error** 或 `blocked by CORS policy`：
   - 检查后端 `cors.allowed-origins` 是否包含当前浏览器地址（含端口）
   - 修改配置后**必须重启后端**才能生效

**H5 vs 小程序端调试差异对比**：

| 项目 | 微信小程序端 | H5 网页端（浏览器） |
|------|------------|-------------------|
| 请求发起方 | 微信客户端 | 浏览器 |
| 是否受 CORS 约束 | **否** | **是** |
| 需要后端 CorsConfig | 否 | **是** |
| 需要勾选"不校验域名" | **是**（开发者工具） | 否 |
| 登录方式 | 调用 `wx.login()` 获取 code | H5 无 `wx.login()`，需单独处理 |

---

## 6. 常见问题

### Q1：后端启动报 `Communications link failure`

**原因**：MySQL 未启动或密码错误。

```bash
# 检查 MySQL 是否运行
sudo systemctl status mysql

# 若未运行则启动
sudo systemctl start mysql

# 测试密码是否正确
mysql -u root -p -e "SELECT 1;"
```

---

### Q2：后端启动报 `Table 'ai_course.xxx' doesn't exist`

**原因**：`init.sql` 未执行或执行失败。

```bash
# 重新执行建库脚本
mysql -u root -p < /mnt/d/ai-app/backend/sql/init.sql

# 验证
mysql -u root -p -e "USE ai_course; SHOW TABLES;"
```

---

### Q3：小程序调试报 `request:fail url not in domain list`

**原因**：微信开发者工具未关闭域名校验。

**解决**：微信开发者工具 → 右上角**详情** → **本地设置** → 勾选  
"**不校验合法域名、web-view（业务域名）、TLS版本及HTTPS证书**"

---

### Q4：H5 端报 `Access to XMLHttpRequest blocked by CORS policy`

**原因**：当前浏览器访问地址不在后端跨域白名单中。

**解决**：

1. 查看浏览器地址栏当前 URL（如 `http://localhost:5173`）
2. 将该 origin 加入 `application-dev.yml`：

   ```yaml
   cors:
     allowed-origins:
       - http://localhost:5173   # 新增
       - http://localhost:8080
       ...
   ```

3. **重启后端**（配置修改必须重启才能生效）

---

### Q5：登录接口报 `无效的微信登录code`

**原因**：`wx.miniapp.appid` / `secret` 填写错误，或 code 已过期（有效期5分钟）。

**解决**：
- 确认 `application-dev.yml` 中 AppID/AppSecret 与微信公众平台一致
- code 只能使用一次，刷新小程序重新触发 `wx.login()` 获取新 code

---

### Q6：Maven 下载依赖超时

**解决**：配置阿里云 Maven 镜像（参见 [1.2 安装 Maven](#12-安装-maven) 中的提示）

---

### Q7：端口 8080 被占用

```bash
# 查看占用 8080 端口的进程
sudo lsof -i :8080

# 终止该进程（替换 PID）
sudo kill -9 <PID>

# 或修改后端端口（application.yml）
server:
  port: 9090
```

---

*如有其他问题，可查阅 `/mnt/d/ai-app/doc/API接口文档.md` 和《后端详细设计说明书.md》。*
