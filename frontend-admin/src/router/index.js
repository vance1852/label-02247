import { createRouter, createWebHistory } from "vue-router";
import AppLayout from "@/components/layout/AppLayout.vue";

const routes = [
  {
    path: "/",
    component: AppLayout,
    redirect: "/dashboard",
    children: [
      {
        path: "dashboard",
        name: "Dashboard",
        component: () => import("@/views/dashboard/index.vue"),
        meta: { title: "工作台", icon: "DashboardOutlined" },
      },
      // OA办公模块
      {
        path: "oa/todo",
        name: "OaTodo",
        component: () => import("@/views/oa/TodoList.vue"),
        meta: { title: "待办事项", icon: "CheckSquareOutlined" },
      },
      {
        path: "oa/notice",
        name: "OaNotice",
        component: () => import("@/views/oa/NoticeList.vue"),
        meta: { title: "公告通知", icon: "NotificationOutlined" },
      },
      {
        path: "oa/schedule",
        name: "OaSchedule",
        component: () => import("@/views/oa/Schedule.vue"),
        meta: { title: "日程管理", icon: "CalendarOutlined" },
      },
      // 学习中心
      {
        path: "study/course",
        name: "StudyCourse",
        component: () => import("@/views/study/CourseList.vue"),
        meta: { title: "课程学习", icon: "ReadOutlined" },
      },
      {
        path: "study/exam",
        name: "StudyExam",
        component: () => import("@/views/study/ExamCenter.vue"),
        meta: { title: "考试中心", icon: "FormOutlined" },
      },
      {
        path: "study/exam/manage",
        name: "StudyExamManage",
        component: () => import("@/views/study/ExamManage.vue"),
        meta: { title: "考试管理", icon: "SettingOutlined" },
      },
      {
        path: "study/exam/:id/paper",
        name: "StudyExamPaper",
        component: () => import("@/views/study/ExamPaper.vue"),
        meta: { title: "考试答题", hidden: true },
      },
      {
        path: "study/exam/:id/result",
        name: "StudyExamResult",
        component: () => import("@/views/study/ExamResult.vue"),
        meta: { title: "考试结果", hidden: true },
      },
      {
        path: "study/record",
        name: "StudyRecord",
        component: () => import("@/views/study/StudyRecord.vue"),
        meta: { title: "学习记录", icon: "HistoryOutlined" },
      },
      // 政务服务
      {
        path: "gov/policy",
        name: "GovPolicy",
        component: () => import("@/views/gov/PolicyList.vue"),
        meta: { title: "政策法规", icon: "FileTextOutlined" },
      },
      {
        path: "gov/guide",
        name: "GovGuide",
        component: () => import("@/views/gov/ServiceGuide.vue"),
        meta: { title: "办事指南", icon: "CompassOutlined" },
      },
      {
        path: "gov/apply",
        name: "GovApply",
        component: () => import("@/views/gov/OnlineApply.vue"),
        meta: { title: "在线申报", icon: "AuditOutlined" },
      },
    ],
  },
  {
    path: "/login",
    name: "Login",
    component: () => import("@/views/login/index.vue"),
    meta: { title: "登录" },
  },
  {
    path: "/:pathMatch(.*)*",
    name: "NotFound",
    component: () => import("@/views/error/404.vue"),
    meta: { title: "页面不存在" },
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach((to, from, next) => {
  document.title = to.meta.title
    ? `${to.meta.title} - OA电子政务学习通`
    : "OA电子政务学习通";
  const token = localStorage.getItem("token");
  if (to.path !== "/login" && !token) {
    next("/login");
  } else {
    next();
  }
});

export default router;
