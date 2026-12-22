# 校园讲座/活动报名系统（JavaEE 课程期末项目）

一个前后端分离的校园讲座/活动报名平台：学生可浏览、搜索、报名、签到校园活动，管理员可发布与管理活动、审核报名、管理签到码并导出 Excel 名单。

## 技术路线

- **后端**：SpringBoot 路线（SpringBoot 3.3.5 + MyBatis 3.0.3 + MySQL 8.0 + Maven Wrapper）
- **前端**：Vue.js 路线（Vue 3.5 + Vite 5 + Element Plus 2.8 + Axios + Pinia + Vue Router）
- **认证方式**：Token 认证（JWT，jjwt 0.12.6，无状态认证）
- **缓存**：Redis（热点数据缓存，本地未启动时自动降级，不阻塞业务）
- **架构**：前后端分离，后端只返回 RESTful JSON 响应，不渲染 JSP/HTML 视图

## 运行方式

### 项目端口

| 服务 | 端口 | 地址 |
| --- | --- | --- |
| 后端 API | `8080` | http://localhost:8080 |
| 前端开发服务器 | `5173` | http://localhost:5173 |
| 接口文档（Swagger UI） | `8080` | http://localhost:8080/swagger-ui.html |

### 环境要求

| 工具 | 版本 |
| --- | --- |
| JDK | 23 |
| Maven | 3.8+（项目已内置 Maven Wrapper `mvnw`，无需单独安装） |
| Node.js | 18+（推荐 22） |
| MySQL | 8.0 |

### 启动步骤

1. **初始化数据库**（脚本自带建库语句，含 7 张表、外键、测试数据与 BCrypt 加密账号）：

   ```bash
   mysql -u root -p < database/database.sql
   ```

2. **配置本地数据库连接**（敏感信息不入库）：

   ```bash
   cp backend/src/main/resources/application-local.yml.example backend/src/main/resources/application-local.yml
   # 编辑 application-local.yml，把 username / password 改为本机 MySQL 的账号密码
   ```

   主配置 `application.yml` 已通过 `spring.profiles.active: local` 引入该文件，也支持环境变量注入，例如 `DB_PASSWORD`。

3. **启动后端**（打包后 `java -jar` 运行）：

   ```bash
   cd backend
   ./mvnw clean package -DskipTests
   java -jar target/activity-1.0.0.jar
   # Windows 使用：mvnw.cmd clean package -DskipTests
   ```

   > 在 IDEA 中也可直接运行启动类 `com.pxxy.activity.ActivityApplication`（工作目录设为 `backend`）。  
   > 请勿使用 `spring-boot:run`：中文路径 + JDK 23 环境下会因类路径解析报 `ClassNotFoundException`。

4. **启动前端**：

   ```bash
   cd frontend
   npm install
   npm run dev
   ```

   前端运行在 http://localhost:5173 ，Vite 开发服务器将 `/api` 与 `/upload` 请求代理到后端 `8080` 端口。

5. **验证启动成功**：

   - 后端健康检查：`curl http://localhost:8080/api/health`（返回 `"status":"UP"`）
   - 接口文档：浏览器打开 http://localhost:8080/swagger-ui.html
   - 前端页面：浏览器打开 http://localhost:5173 （演示账号见下方「数据库说明」）

### 一键 Docker 部署（可选）

项目提供 `Dockerfile` 与 `docker-compose.yml`，可一键启动 MySQL + Redis + 后端 + 前端四个服务：

```bash
docker-compose up -d --build
```

启动后：

- 前端：http://localhost:5173 （Nginx 托管 + 反向代理）
- 后端：http://localhost:8080
- Swagger：http://localhost:8080/swagger-ui.html

> 数据库初始化脚本会在 MySQL 首次启动时自动导入；上传文件持久化到命名卷 `upload-data`；数据库密码等敏感信息通过环境变量注入，未硬编码。

## 功能清单

| 模块 | 普通用户（role=0） | 管理员（role=1） |
| --- | --- | --- |
| 认证 | 注册 / 登录 / 注销 / 上传头像 | 同左 |
| 活动 | 浏览列表 / 关键词搜索 / 分类筛选 / 查看详情 / 报名 / 签到 | 发布 / 编辑 / 上下架 / 删除 / 表格列排序（升序、降序切换） |
| 报名 | 在线报名 / 取消报名 / 我的报名 | 按活动查看名单 / 审核 / 导出 Excel |
| 分类 / 地点 | 查看 | 增删改查 |
| 签到 | 在活动详情页输入签到码签到 / 我的签到 | 刷新签到码 / 查看签到记录 / 导出 Excel |
| 文件 | 上传头像 | 上传封面（单文件）/ 上传附件（多文件）/ 下载附件 |

> 接口文档：启动后端后访问 http://localhost:8080/swagger-ui.html 查看全部 RESTful 接口。

## 数据库说明

- 初始化脚本：`database/database.sql`（命令行 `mysql -u root -p < database/database.sql` 直接执行，脚本内置 `DROP/CREATE DATABASE campus_activity`）。
- 共 7 张表：`user`、`category`、`location`、`activity`、`signup`、`checkin`、`attachment`，含外键约束。
- 初始化数据：4 个活动分类、5 个地点、**12 个演示活动**（学术讲座 / 文体活动 / 社团活动 / 志愿公益各 3 个，均带封面图路径）、3 个账号：

| 账号 | 密码 | 角色 |
| --- | --- | --- |
| `admin` | `admin123` | 管理员（role=1） |
| `zhangsan` | `123456` | 普通用户（role=0） |
| `lisi` | `123456` | 普通用户（role=0） |

- 密码均以 BCrypt 加密存储；12 张演示封面随仓库分发在 `backend/upload/cover/` 下，导入脚本后即可正常显示。

## 敏感信息管理

数据库连接、JWT 密钥等敏感信息**不提交到仓库**：

- 本地配置放在 `backend/src/main/resources/application-local.yml`（已被 `.gitignore` 排除），模板为 `application-local.yml.example`。
- 主配置 `application.yml` 通过 `spring.profiles.active: local` 引用本地配置。
- 部署时可通过环境变量注入，例如：

```yaml
spring:
  datasource:
    password: ${DB_PASSWORD}
```

## 小组成员

| 姓名 | 学号 | 角色 |
| --- | --- | --- |
| 朱福培 | 231124073 | 组长（独立完成，贡献 100%） |

## 目录结构

```
javaee-activity-system/
├── backend/                 # SpringBoot 后端
│   ├── src/main/java/com/pxxy/activity/
│   │   ├── ActivityApplication.java
│   │   ├── controller/ service/ mapper/ entity/ dto/ vo/
│   │   ├── interceptor/ filter/ config/ exception/ util/ excel/
│   │   └── annotation/ common/
│   ├── src/main/resources/  application.yml / mapper/*.xml
│   └── upload/cover/        # 随仓库分发的演示活动封面（其余上传文件不入库）
├── frontend/                # Vue3 前端
│   └── src/
│       ├── api/             # 接口封装
│       ├── router/ store/ utils/ styles/
│       └── views/           # 页面（含 admin/ 管理端）
├── database/
│   └── database.sql
├── .gitignore
└── README.md
```

## 提交规范

本项目采用约定式提交（Conventional Commits）：

- `feat:` 新功能
- `fix:` 修复
- `docs:` 文档
- `chore:` 工程/构建配置
- `refactor:` 重构
- `test:` 测试
- `style:` 格式调整
