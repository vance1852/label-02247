# OA电子政务学习通

一个基于 Vue 3 + Spring Boot 3 的全栈 OA 办公与电子政务学习系统。

## 快速启动

### Docker 方式（推荐）

```bash
# 构建并启动所有服务
docker-compose up --build -d

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

启动后数据库会自动初始化测试数据，无需手动导入。

### 本地开发

```bash
# 1. 启动 MySQL（确保本地有 MySQL 服务）
# 执行 backend/src/main/resources/schema.sql 初始化数据库

# 2. 启动后端
cd backend
mvn spring-boot:run

# 3. 启动前端
cd frontend-admin
npm install
npm run dev
```

## 服务地址

### Docker 部署

| 服务 | 地址 | 说明 |
|------|------|------|
| 前端 | http://localhost:8081 | Nginx 托管的 Vue 应用 |
| 后端 | http://localhost:8080 | Spring Boot API |
| MySQL | localhost:3306 | 数据库（容器内部） |

### 本地开发

| 服务 | 地址 | 说明 |
|------|------|------|
| 前端 | http://localhost:5173 | Vite 开发服务器 |
| 后端 | http://localhost:8080 | Spring Boot API |
| MySQL | localhost:3306 | 本地 MySQL 服务 |

> 本地开发时，Vite 会自动代理 `/api` 请求到 `localhost:8080`，无需额外配置。

## 测试账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | 123456 | 管理员 |

## 功能模块

### ✅ 已实现功能

#### 认证模块
- 用户登录/退出
- JWT Token 认证
- 用户信息获取

#### 工作台
- 数据统计卡片（待办、通知、课程、考试数量）
- 待办事项快捷入口
- 最新公告展示

#### OA办公
- 待办事项：列表查看、新增、编辑、删除、状态筛选
- 公告通知：列表查看、详情查看、阅读计数
- 日程管理：月历视图、日程列表、新增、删除

#### 学习中心
- 课程学习：课程列表、课程详情、学习进度展示
- 考试中心：考试列表、考试状态展示
- 学习记录：学习统计（总学时、完成课程数、平均分）

#### 政务服务
- 政策法规：政策列表、分类筛选、详情查看
- 办事指南：分类展示、办理流程、所需材料
- 在线申报：申报列表、新建申报、状态跟踪

### 🚧 规划中功能

- 忘记密码/密码重置
- 第三方登录（企业微信、钉钉、SSO）
- 课程视频播放
- 在线考试答题
- 消息通知中心
- 个人中心/账号设置

## 技术栈

**前端**
- Vue 3 + Vite
- Ant Design Vue 4.x
- Pinia + Vue Router 4
- Axios + SCSS

**后端**
- Java 17 + Spring Boot 3.2
- MyBatis Plus 3.5
- MySQL 8.0
- JWT 认证

## API 接口

| 模块 | 接口 | 方法 | 说明 |
|------|------|------|------|
| 认证 | /api/auth/login | POST | 登录 |
| 认证 | /api/auth/userInfo | GET | 用户信息 |
| 认证 | /api/auth/logout | POST | 退出 |
| 工作台 | /api/dashboard/stats | GET | 统计数据 |
| 待办 | /api/oa/todo/list | GET | 待办列表 |
| 待办 | /api/oa/todo | POST | 新增待办 |
| 待办 | /api/oa/todo/{id} | PUT | 更新待办 |
| 待办 | /api/oa/todo/{id} | DELETE | 删除待办 |
| 公告 | /api/oa/notice/list | GET | 公告列表 |
| 公告 | /api/oa/notice/{id} | GET | 公告详情 |
| 日程 | /api/oa/schedule/month | GET | 月日程 |
| 日程 | /api/oa/schedule | POST | 新增日程 |
| 日程 | /api/oa/schedule/{id} | DELETE | 删除日程 |
| 课程 | /api/study/course/list | GET | 课程列表 |
| 课程 | /api/study/course/{id} | GET | 课程详情 |
| 考试 | /api/study/exam/list | GET | 考试列表 |
| 学习 | /api/study/record/stats | GET | 学习统计 |
| 政策 | /api/gov/policy/list | GET | 政策列表 |
| 政策 | /api/gov/policy/{id} | GET | 政策详情 |
| 指南 | /api/gov/guide/list | GET | 办事指南 |
| 指南 | /api/gov/guide/{id} | GET | 指南详情 |
| 申报 | /api/gov/application/list | GET | 申报列表 |
| 申报 | /api/gov/application | POST | 新建申报 |

## 项目结构

```
├── backend/                    # Spring Boot 后端
│   ├── src/main/java/com/oa/
│   │   ├── controller/        # 控制器
│   │   ├── service/           # 服务层
│   │   ├── mapper/            # MyBatis Mapper
│   │   ├── entity/            # 实体类
│   │   ├── config/            # 配置
│   │   └── util/              # 工具类
│   └── src/main/resources/
│       ├── application.yml    # 配置文件
│       └── schema.sql         # 数据库初始化
├── frontend-admin/            # Vue 3 前端
│   ├── src/
│   │   ├── api/              # API 封装
│   │   ├── components/       # 公共组件
│   │   ├── views/            # 页面
│   │   ├── router/           # 路由
│   │   └── store/            # 状态管理
│   └── Dockerfile
├── docker-compose.yml         # Docker 编排
└── README.md
```
