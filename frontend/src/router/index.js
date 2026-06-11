import { createRouter, createWebHistory } from 'vue-router';
import { useUserStore } from '../stores/user';

const ALL_ROLES = ['ADMIN', 'VOLUNTEER', 'TEACHER_STUDENT', 'ADOPTER'];

const routes = [
  { path: '/', redirect: '/cats' },
  {
    path: '/login',
    component: () => import('../views/Login.vue'),
    meta: {
      public: true,
      title: '欢迎回来',
      summary: '登录后继续参与校园流浪猫照护、救助和领养协作。',
      section: '身份认证'
    }
  },
  {
    path: '/register',
    component: () => import('../views/Register.vue'),
    meta: {
      public: true,
      title: '创建新账号',
      summary: '完善基础信息后即可加入校园猫咪关怀网络。',
      section: '身份认证'
    }
  },
  {
    path: '/cats',
    component: () => import('../views/CatList.vue'),
    meta: {
      title: '猫咪档案',
      summary: '快速浏览校园流浪猫档案、位置和状态，建立更完整的照护视图。',
      section: '核心协作'
    }
  },
  {
    path: '/cats/:id',
    component: () => import('../views/CatDetail.vue'),
    meta: {
      title: '猫咪详情',
      summary: '查看单只猫咪的档案、记录与互动信息。',
      section: '核心协作'
    }
  },
  {
    path: '/report',
    component: () => import('../views/CatReport.vue'),
    meta: {
      roles: ['ADMIN', 'VOLUNTEER', 'TEACHER_STUDENT'],
      title: '猫咪上报',
      summary: '提交新增猫咪线索，帮助平台持续补全校园猫咪档案。',
      section: '执行与记录'
    }
  },
  {
    path: '/records',
    component: () => import('../views/RescueRecords.vue'),
    meta: {
      roles: ['ADMIN', 'VOLUNTEER'],
      title: '救助记录',
      summary: '记录病历、费用和救助过程，让后续协作更连续。',
      section: '执行与记录'
    }
  },
  {
    path: '/donations',
    component: () => import('../views/Donations.vue'),
    meta: {
      roles: ALL_ROLES,
      title: '物资捐赠',
      summary: '汇总校园内外的物资支持情况，衔接捐赠与实际使用。',
      section: '执行与记录'
    }
  },
  {
    path: '/tasks',
    component: () => import('../views/Tasks.vue'),
    meta: {
      roles: ['ADMIN', 'VOLUNTEER'],
      title: '救助任务',
      summary: '查看待执行任务，协调志愿者分工与任务进度。',
      section: '执行与记录'
    }
  },
  {
    path: '/announcements',
    component: () => import('../views/Announcements.vue'),
    meta: {
      title: '公告',
      summary: '集中查看平台通知、活动安排和系统公告。',
      section: '核心协作'
    }
  },
  {
    path: '/announcements/:id',
    component: () => import('../views/AnnouncementDetail.vue'),
    meta: {
      title: '公告详情',
      summary: '查看具体公告内容与发布时间。',
      section: '核心协作'
    }
  },
  {
    path: '/feeding',
    component: () => import('../views/FeedingMap.vue'),
    meta: {
      roles: ALL_ROLES,
      title: '云养护',
      summary: '在地图、任务、记录与库存之间建立完整的投喂协作闭环。',
      section: '核心协作'
    }
  },
  {
    path: '/adoption',
    component: () => import('../views/Adoption.vue'),
    meta: {
      roles: ALL_ROLES,
      title: '领养公示',
      summary: '发布领养信息、跟踪申请审核状态，提升领养流程透明度。',
      section: '核心协作'
    }
  },
  {
    path: '/dashboard',
    component: () => import('../views/Dashboard.vue'),
    meta: {
      roles: ALL_ROLES,
      title: '数据看板',
      summary: '汇总猫咪档案、投喂、救助和领养数据，提供整体运行视角。',
      section: '核心协作'
    }
  },
  {
    path: '/profile',
    component: () => import('../views/Profile.vue'),
    meta: {
      title: '个人中心',
      summary: '维护个人资料与密码设置，保持志愿协作信息准确。',
      section: '执行与记录'
    }
  },
  {
    path: '/admin/users',
    component: () => import('../views/admin/AdminUsers.vue'),
    meta: {
      roles: ['ADMIN'],
      title: '用户管理',
      summary: '调整平台用户角色与状态，维护协作秩序。',
      section: '系统管理'
    }
  },
  {
    path: '/admin/cat-reports',
    component: () => import('../views/admin/AdminCatReports.vue'),
    meta: {
      roles: ['ADMIN'],
      title: '猫咪审核',
      summary: '审核新上报猫咪信息，确保档案数据可靠。',
      section: '系统管理'
    }
  },
  {
    path: '/admin/cats',
    component: () => import('../views/admin/AdminCats.vue'),
    meta: {
      roles: ['ADMIN'],
      title: '猫咪管理',
      summary: '维护猫咪状态、信息质量与生命周期记录。',
      section: '系统管理'
    }
  },
  {
    path: '/admin/tasks',
    component: () => import('../views/admin/AdminTasks.vue'),
    meta: {
      roles: ['ADMIN'],
      title: '任务管理',
      summary: '查看与调度系统中的救助任务和执行状态。',
      section: '系统管理'
    }
  },
  {
    path: '/admin/donations',
    component: () => import('../views/admin/AdminDonations.vue'),
    meta: {
      roles: ['ADMIN'],
      title: '物资管理',
      summary: '统一维护捐赠记录和物资履约情况。',
      section: '系统管理'
    }
  },
  {
    path: '/admin/announcements',
    component: () => import('../views/admin/AdminAnnouncements.vue'),
    meta: {
      roles: ['ADMIN'],
      title: '公告管理',
      summary: '发布、编辑和维护全站公告信息。',
      section: '系统管理'
    }
  },
  {
    path: '/admin/logs',
    component: () => import('../views/admin/AdminLogs.vue'),
    meta: {
      roles: ['ADMIN'],
      title: '操作日志',
      summary: '追踪后台关键操作，辅助审计与排查。',
      section: '系统管理'
    }
  },
  {
    path: '/admin/system-configs',
    component: () => import('../views/admin/AdminSystemConfigs.vue'),
    meta: {
      roles: ['ADMIN'],
      title: '系统配置',
      summary: '统一维护系统级参数与运行配置。',
      section: '系统管理'
    }
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore();
  await userStore.ensureLoaded();

  if (to.meta.public) {
    return next();
  }

  if (!userStore.user) {
    return next('/login');
  }

  const allowRoles = to.meta.roles;
  if (Array.isArray(allowRoles) && !allowRoles.includes(userStore.user.role)) {
    return next('/cats');
  }

  return next();
});

export default router;
