# OA+电子政务学习通 系统设计文档

## 1. 系统架构

```mermaid
flowchart TD
    subgraph Frontend["前端应用 (Vue 3 + Vite)"]
        A[App.vue] --> B[Layout 布局组件]
        B --> C[Header 头部]
        B --> D[Sidebar 侧边导航]
        B --> E[Main 主体内容]
        B --> F[Footer 底部]
        
        E --> G[Dashboard 工作台]
        E --> H[OA 办公模块]
        E --> I[学习中心]
        E --> J[政务服务]
    end
    
    subgraph Modules["功能模块"]
        H --> H1[待办事项]
        H --> H2[公告通知]
        H --> H3[日程管理]
        
        I --> I1[课程学习]
        I --> I2[考试中心]
        I --> I3[学习记录]
        
        J --> J1[政策法规]
        J --> J2[办事指南]
        J --> J3[在线申报]
    end
```

## 2. 页面结构设计

```mermaid
flowchart LR
    subgraph Layout["页面布局"]
        direction TB
        Header["Header 头部 (64px)"]
        Content["Content 内容区"]
        Footer["Footer 底部 (48px)"]
        
        Header --> Content
        Content --> Footer
    end
    
    subgraph ContentArea["内容区结构"]
        direction LR
        Sidebar["Sidebar 侧边栏 (220px)"]
        Main["Main 主内容区 (flex: 1)"]
    end
```

## 3. UI/UX 规范

### 3.1 色彩系统
| 用途 | 色值 | 说明 |
|------|------|------|
| 主色调 | #1890ff | 品牌蓝，用于主要按钮、链接 |
| 成功色 | #52c41a | 成功状态 |
| 警告色 | #faad14 | 警告状态 |
| 错误色 | #ff4d4f | 错误状态 |
| 标题文字 | #262626 | 一级标题 |
| 正文文字 | #595959 | 正文内容 |
| 辅助文字 | #8c8c8c | 辅助说明 |
| 边框色 | #d9d9d9 | 边框、分割线 |
| 背景色 | #f0f2f5 | 页面背景 |
| 组件背景 | #ffffff | 卡片、组件背景 |

### 3.2 字体规范
- 主字体：-apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'PingFang SC', 'Microsoft YaHei'
- 标题字号：20px / 18px / 16px
- 正文字号：14px
- 辅助字号：12px

### 3.3 间距规范
- 基础单位：8px
- 常用间距：8px / 16px / 24px / 32px
- 卡片圆角：8px
- 按钮圆角：4px

### 3.4 阴影规范
- 卡片阴影：0 2px 8px rgba(0, 0, 0, 0.08)
- 悬浮阴影：0 4px 12px rgba(0, 0, 0, 0.12)

## 4. 路由规划

| 路径 | 组件 | 说明 |
|------|------|------|
| / | Dashboard | 工作台首页 |
| /oa/todo | TodoList | 待办事项 |
| /oa/notice | NoticeList | 公告通知 |
| /oa/schedule | Schedule | 日程管理 |
| /study/course | CourseList | 课程列表 |
| /study/exam | ExamCenter | 考试中心 |
| /study/record | StudyRecord | 学习记录 |
| /gov/policy | PolicyList | 政策法规 |
| /gov/guide | ServiceGuide | 办事指南 |
| /gov/apply | OnlineApply | 在线申报 |

## 5. 项目结构

```
frontend-admin/
├── public/
├── src/
│   ├── api/                 # API 接口
│   ├── assets/              # 静态资源
│   │   └── styles/          # 全局样式
│   ├── components/          # 公共组件
│   │   ├── layout/          # 布局组件
│   │   │   ├── AppHeader.vue
│   │   │   ├── AppSidebar.vue
│   │   │   ├── AppFooter.vue
│   │   │   └── AppLayout.vue
│   │   └── common/          # 通用组件
│   ├── router/              # 路由配置
│   ├── store/               # 状态管理
│   ├── views/               # 页面视图
│   ├── utils/               # 工具函数
│   ├── App.vue
│   └── main.js
├── Dockerfile
├── nginx.conf
├── package.json
└── vite.config.js
```
