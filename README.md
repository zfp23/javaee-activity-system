# 校园讲座/活动报名系统（JavaEE 课程期末项目）

一个前后端分离的校园讲座/活动报名平台，支持学生浏览、报名、签到活动，管理员发布与管理活动、审核报名、导出名单。

## 一、技术路线

- **后端**：SpringBoot 3.3.x + MyBatis + MySQL 8.0 + Maven Wrapper
- **前端**：Vue 3 + Vite + Element Plus + Axios + Pinia + Vue Router
- **认证方式**：JWT Token（无状态认证，前后端分离）
- **架构**：前后端分离，后端仅返回 RESTful JSON

## 二、项目端口

| 服务 | 端口 |
| --- | --- |
| 后端 API | `8080` |
| 前端开发服务器 | `5173` |

## 三、环境要求

| 工具 | 版本 |
| --- | --- |
| JDK | 23 |
| Maven | 3.8+（项目已内置 Maven Wrapper，无需单独安装） |
| Node.js | 18+ |
| MySQL | 8.0 |

## 四、启动命令

### 后端

```bash
cd backend
./mvnw spring-boot:run          # Windows 使用 mvnw.cmd spring-boot:run
```

> 首次运行前，请先初始化数据库（见下方「数据库」），并配置本地数据库连接（见「敏感信息」）。

### 前端

```bash
cd frontend
npm install
npm run dev
```

## 五、功能清单

| 模块 | 普通用户（role=0） | 管理员（role=1） |
| --- | --- | --- |
| 认证 | 注册 / 登录 / 注销 | 同左 |
| 活动 | 浏览列表 / 搜索 / 分类筛选 / 查看详情 | 发布 / 编辑 / 上下架 / 删除 |
| 报名 | 报名 / 取消报名 / 我的报名 | 审核报名 / 导出名单 Excel |
| 分类 / 地点 | 查看 | 增删改 |
| 签到 | 输码签到 / 我的签到 | 刷新签到码 / 查看记录 / 导出 Excel |
| 文件 | 上传头像 | 上传海报 / 上传附件 / 下载 |

## 六、数据库

1. 使用 MySQL 8.0 创建数据库并导入初始化脚本：

```sql
mysql -u root -p < database/database.sql
```

2. 脚本包含：建库语句、数据表（含外键）、测试数据、管理员账号（role=1）与普通账号（role=0），密码均以 BCrypt 加密存储。

## 七、敏感信息管理

数据库连接、JWT 密钥等敏感信息**不提交到仓库**：

- 本地配置放在 `backend/src/main/resources/application-local.yml`（已被 `.gitignore` 排除）。
- 主配置 `application.yml` 通过 `spring.profiles.active: local` 引用本地配置。
- 如需部署，请通过环境变量注入，例如：

```yaml
spring:
  datasource:
    password: ${DB_PASSWORD}
```

## 八、成员信息

| 学号 | 姓名 | 角色 |
| --- | --- | --- |
| （待填） | （待填） | 组长 / 开发者 |

## 九、目录结构

```
javaee-activity-system/
├── backend/                 # SpringBoot 后端
│   └── src/main/java/com/pxxy/activity/
│       ├── ActivityApplication.java
│       ├── controller/ service/ mapper/ entity/ dto/ vo/
│       ├── interceptor/ config/ exception/ util/ excel/
│       └── resources/ application.yml / mapper/*.xml
├── frontend/                # Vue3 前端
│   └── src/
│       ├── api/             # 接口封装
│       ├── router/ store/ utils/
│       └── views/           # 页面（含 admin/ 管理端）
├── database/                # 数据库脚本
│   └── database.sql
├── .gitignore
└── README.md
```

## 十、提交规范

本项目采用约定式提交（Conventional Commits）：

- `feat:` 新功能
- `fix:` 修复
- `docs:` 文档
- `chore:` 工程/构建配置
- `refactor:` 重构
- `test:` 测试
- `style:` 格式调整
