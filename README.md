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

| 服务 | 地址 | 说明 |
|------|------|------|
| 前端 | http://localhost:8081 | Vue 3 管理后台 |
| 后端 | http://localhost:8080 | Spring Boot API |
| MySQL | localhost:3306 | 数据库 |

## 测试账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | 123456 | 管理员 |

## 功能模块

### 工作台
- 数据统计卡片（待办、通知、课程、考试）
- 待办事项快捷入口
- 最新公告展示

### OA办公
- 待办事项：创建、编辑、删除、状态管理
- 公告通知：列表查看、详情、搜索
- 日程管理：月历视图、日程创建

### 学习中心
- 课程学习：课程列表、学习进度
- 考试中心：考试列表、考试状态
- 学习记录：学习统计、最近学习

### 政务服务
- 政策法规：政策列表、分类筛选、详情查看
- 办事指南：分类展示、办理流程、所需材料
- 在线申报：申报列表、新建申报、状态跟踪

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
| 待办 | /api/oa/todo | POST/PUT/DELETE | 待办CRUD |
| 公告 | /api/oa/notice/list | GET | 公告列表 |
| 公告 | /api/oa/notice/{id} | GET | 公告详情 |
| 日程 | /api/oa/schedule/month | GET | 月日程 |
| 日程 | /api/oa/schedule | POST/DELETE | 日程管理 |
| 课程 | /api/study/course/list | GET | 课程列表 |
| 考试 | /api/study/exam/list | GET | 考试列表 |
| 学习 | /api/study/record/stats | GET | 学习统计 |
| 政策 | /api/gov/policy/list | GET | 政策列表 |
| 指南 | /api/gov/guide/list | GET | 办事指南 |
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
