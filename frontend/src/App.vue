<template>
  <div v-if="userStore.user" class="app-shell" :class="{ 'sidebar-open': sidebarOpen }">
    <div class="shell-aura shell-aura-left"></div>
    <div class="shell-aura shell-aura-right"></div>

    <aside class="app-sidebar">
      <div class="brand-panel">
        <div class="brand-mark">
          <span class="brand-mark-core"></span>
        </div>
        <div class="brand-copy">
          <div class="brand-kicker">Campus Care Console</div>
          <div class="brand-title">校园流浪猫云养护</div>
          <p class="brand-summary">用一套更有温度的界面，组织猫咪档案、救助、投喂与领养协作。</p>
        </div>
      </div>

      <el-scrollbar class="sidebar-scroll">
        <el-menu :default-active="route.path" class="sidebar-menu" router unique-opened>
          <el-menu-item-group>
            <template #title>核心协作</template>
            <el-menu-item index="/cats">
              <div class="menu-entry">
                <span class="menu-code">AT</span>
                <span>猫咪档案</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/dashboard">
              <div class="menu-entry">
                <span class="menu-code">DB</span>
                <span>数据看板</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/feeding">
              <div class="menu-entry">
                <span class="menu-code">FD</span>
                <span>云养护</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/adoption">
              <div class="menu-entry">
                <span class="menu-code">AD</span>
                <span>领养公示</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/announcements">
              <div class="menu-entry">
                <span class="menu-code">NT</span>
                <span>公告</span>
              </div>
            </el-menu-item>
          </el-menu-item-group>

          <el-menu-item-group>
            <template #title>执行与记录</template>
            <el-menu-item v-if="canReport" index="/report">
              <div class="menu-entry">
                <span class="menu-code">RP</span>
                <span>猫咪上报</span>
              </div>
            </el-menu-item>
            <el-menu-item v-if="canRescueRecord" index="/records">
              <div class="menu-entry">
                <span class="menu-code">RC</span>
                <span>救助记录</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/donations">
              <div class="menu-entry">
                <span class="menu-code">DN</span>
                <span>物资捐赠</span>
              </div>
            </el-menu-item>
            <el-menu-item v-if="canTasks" index="/tasks">
              <div class="menu-entry">
                <span class="menu-code">TS</span>
                <span>救助任务</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/profile">
              <div class="menu-entry">
                <span class="menu-code">ME</span>
                <span>个人中心</span>
              </div>
            </el-menu-item>
          </el-menu-item-group>

          <el-menu-item-group v-if="isAdmin">
            <template #title>系统管理</template>
            <el-sub-menu index="admin">
              <template #title>
                <div class="menu-entry">
                  <span class="menu-code">AM</span>
                  <span>管理员面板</span>
                </div>
              </template>
              <el-menu-item index="/admin/users">
                <div class="menu-entry">
                  <span class="menu-code menu-code-sub">US</span>
                  <span>用户管理</span>
                </div>
              </el-menu-item>
              <el-menu-item index="/admin/cat-reports">
                <div class="menu-entry">
                  <span class="menu-code menu-code-sub">CR</span>
                  <span>猫咪审核</span>
                </div>
              </el-menu-item>
              <el-menu-item index="/admin/cats">
                <div class="menu-entry">
                  <span class="menu-code menu-code-sub">CM</span>
                  <span>猫咪管理</span>
                </div>
              </el-menu-item>
              <el-menu-item index="/admin/tasks">
                <div class="menu-entry">
                  <span class="menu-code menu-code-sub">TM</span>
                  <span>任务管理</span>
                </div>
              </el-menu-item>
              <el-menu-item index="/admin/donations">
                <div class="menu-entry">
                  <span class="menu-code menu-code-sub">DM</span>
                  <span>物资管理</span>
                </div>
              </el-menu-item>
              <el-menu-item index="/admin/announcements">
                <div class="menu-entry">
                  <span class="menu-code menu-code-sub">AN</span>
                  <span>公告管理</span>
                </div>
              </el-menu-item>
              <el-menu-item index="/admin/system-configs">
                <div class="menu-entry">
                  <span class="menu-code menu-code-sub">SC</span>
                  <span>系统配置</span>
                </div>
              </el-menu-item>
              <el-menu-item index="/admin/logs">
                <div class="menu-entry">
                  <span class="menu-code menu-code-sub">LG</span>
                  <span>操作日志</span>
                </div>
              </el-menu-item>
            </el-sub-menu>
          </el-menu-item-group>
        </el-menu>
      </el-scrollbar>

      <div class="sidebar-profile">
        <div class="profile-avatar">{{ userInitial }}</div>
        <div class="profile-copy">
          <div class="profile-name">{{ userStore.user?.name || userStore.user?.username }}</div>
          <div class="profile-role">{{ roleLabel }}</div>
        </div>
      </div>
    </aside>

    <div v-if="sidebarOpen" class="app-overlay" @click="sidebarOpen = false"></div>

    <div class="app-frame">
      <header class="app-topbar">
        <div class="topbar-main">
          <div class="topbar-intro">
            <button class="sidebar-toggle" type="button" @click="toggleSidebar">菜单</button>
            <div>
              <div class="topbar-kicker">{{ currentSection }}</div>
              <h1 class="topbar-title">{{ currentTitle }}</h1>
              <p class="topbar-summary">{{ currentSummary }}</p>
            </div>
          </div>

          <div class="topbar-actions">
            <div class="topbar-date">{{ todayText }}</div>
            <span class="role-pill" :class="`role-${(userStore.user?.role || '').toLowerCase()}`">{{ roleLabel }}</span>
            <el-button class="topbar-button" @click="router.push('/profile')">个人中心</el-button>
            <el-button type="primary" class="topbar-button" @click="handleLogout">退出登录</el-button>
          </div>
        </div>
      </header>

      <main class="app-content">
        <router-view />
      </main>
    </div>
  </div>

  <router-view v-else />
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useUserStore } from './stores/user';

const userStore = useUserStore();
const route = useRoute();
const router = useRouter();
const sidebarOpen = ref(false);

const roleLabelMap = {
  ADMIN: '管理员',
  VOLUNTEER: '志愿者',
  TEACHER_STUDENT: '师生',
  ADOPTER: '领养人'
};

const hasAnyRole = (roles) => {
  const role = userStore.user?.role;
  return Boolean(role && roles.includes(role));
};

const isAdmin = computed(() => hasAnyRole(['ADMIN']));
const canReport = computed(() => hasAnyRole(['ADMIN', 'VOLUNTEER', 'TEACHER_STUDENT']));
const canRescueRecord = computed(() => hasAnyRole(['ADMIN', 'VOLUNTEER']));
const canTasks = computed(() => hasAnyRole(['ADMIN', 'VOLUNTEER']));
const roleLabel = computed(() => roleLabelMap[userStore.user?.role] || '访客');
const currentTitle = computed(() => route.meta.title || '校园流浪猫云养护');
const currentSummary = computed(
  () => route.meta.summary || '用更有秩序、更有温度的方式，完成校园流浪猫日常照护与协作。'
);
const currentSection = computed(() => route.meta.section || '系统导航');
const userInitial = computed(() => {
  const source = userStore.user?.name || userStore.user?.username || '猫';
  return source.slice(0, 1).toUpperCase();
});
const todayText = computed(() =>
  new Intl.DateTimeFormat('zh-CN', {
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  }).format(new Date())
);

const toggleSidebar = () => {
  sidebarOpen.value = !sidebarOpen.value;
};

const handleLogout = async () => {
  await userStore.logout();
  router.push('/login');
};

watch(
  () => route.fullPath,
  () => {
    sidebarOpen.value = false;
  }
);

onMounted(() => {
  userStore.ensureLoaded();
});
</script>

<style scoped>
.app-shell {
  position: relative;
  display: grid;
  grid-template-columns: 320px minmax(0, 1fr);
  min-height: 100vh;
}

.shell-aura {
  position: fixed;
  width: 380px;
  height: 380px;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.42;
  pointer-events: none;
  z-index: 0;
}

.shell-aura-left {
  top: -120px;
  left: -140px;
  background: rgba(196, 104, 59, 0.28);
}

.shell-aura-right {
  right: -140px;
  bottom: -120px;
  background: rgba(56, 103, 86, 0.24);
}

.app-sidebar {
  position: sticky;
  top: 0;
  display: flex;
  flex-direction: column;
  gap: 22px;
  height: 100vh;
  padding: 24px 20px 20px;
  background: linear-gradient(180deg, rgba(30, 34, 35, 0.96), rgba(24, 29, 31, 0.9));
  border-right: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow: 24px 0 60px rgba(28, 24, 21, 0.18);
  z-index: 3;
}

.brand-panel {
  position: relative;
  display: flex;
  gap: 16px;
  padding: 18px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 28px;
  background:
    radial-gradient(circle at top left, rgba(211, 133, 80, 0.22), transparent 55%),
    linear-gradient(160deg, rgba(255, 255, 255, 0.07), rgba(255, 255, 255, 0.02));
  overflow: hidden;
}

.brand-mark {
  position: relative;
  flex: 0 0 58px;
  width: 58px;
  height: 58px;
  border-radius: 20px;
  background: linear-gradient(145deg, #f2c09a, #c4683b);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.35);
}

.brand-mark::before,
.brand-mark::after,
.brand-mark-core {
  position: absolute;
  content: "";
  border-radius: 999px;
  background: rgba(53, 45, 37, 0.82);
}

.brand-mark::before {
  width: 11px;
  height: 24px;
  left: 17px;
  top: 12px;
  transform: rotate(-16deg);
}

.brand-mark::after {
  width: 11px;
  height: 24px;
  right: 17px;
  top: 12px;
  transform: rotate(16deg);
}

.brand-mark-core {
  width: 26px;
  height: 14px;
  left: 50%;
  bottom: 12px;
  transform: translateX(-50%);
}

.brand-copy {
  min-width: 0;
  color: rgba(255, 250, 244, 0.88);
}

.brand-kicker {
  font-size: 0.72rem;
  letter-spacing: 0.22em;
  text-transform: uppercase;
  color: rgba(255, 255, 255, 0.52);
}

.brand-title {
  margin-top: 8px;
  font-size: 1.22rem;
  font-family: "STZhongsong", "Songti SC", "Noto Serif SC", serif;
}

.brand-summary {
  margin-top: 8px;
  font-size: 0.92rem;
  line-height: 1.7;
  color: rgba(255, 250, 244, 0.7);
}

.sidebar-scroll {
  flex: 1;
}

:deep(.sidebar-menu.el-menu) {
  background: transparent;
  border-right: none;
}

:deep(.sidebar-menu .el-menu-item-group__title) {
  padding: 18px 12px 8px;
  font-size: 0.72rem;
  letter-spacing: 0.22em;
  text-transform: uppercase;
  color: rgba(255, 255, 255, 0.42);
}

:deep(.sidebar-menu .el-menu-item),
:deep(.sidebar-menu .el-sub-menu__title) {
  height: 54px;
  margin: 4px 0;
  border-radius: 18px;
  color: rgba(255, 248, 241, 0.82);
}

:deep(.sidebar-menu .el-menu-item:hover),
:deep(.sidebar-menu .el-sub-menu__title:hover) {
  background: rgba(255, 255, 255, 0.08);
}

:deep(.sidebar-menu .el-menu-item.is-active),
:deep(.sidebar-menu .el-sub-menu.is-active > .el-sub-menu__title) {
  background:
    linear-gradient(135deg, rgba(196, 104, 59, 0.34), rgba(196, 104, 59, 0.16)),
    rgba(255, 255, 255, 0.06);
  color: #fff8f0;
}

:deep(.sidebar-menu .el-sub-menu .el-menu) {
  background: transparent;
}

.menu-entry {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.menu-code {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 34px;
  height: 28px;
  padding: 0 8px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.1);
  font-size: 0.74rem;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.menu-code-sub {
  min-width: 30px;
  height: 24px;
  font-size: 0.68rem;
}

.sidebar-profile {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.07);
  border: 1px solid rgba(255, 255, 255, 0.08);
  color: #fff5eb;
}

.profile-avatar {
  display: grid;
  place-items: center;
  width: 48px;
  height: 48px;
  border-radius: 18px;
  background: linear-gradient(145deg, #f0dbc6, #c4683b);
  color: #4a2d1f;
  font-weight: 700;
  font-size: 1.15rem;
}

.profile-name {
  font-weight: 600;
}

.profile-role {
  margin-top: 4px;
  color: rgba(255, 245, 235, 0.66);
  font-size: 0.88rem;
}

.app-frame {
  position: relative;
  z-index: 1;
  padding: 24px;
}

.app-topbar {
  position: sticky;
  top: 18px;
  z-index: 2;
  margin-bottom: 22px;
}

.topbar-main {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 18px 22px;
  border-radius: 28px;
  border: 1px solid rgba(80, 61, 46, 0.08);
  background: rgba(255, 252, 247, 0.78);
  box-shadow: 0 24px 50px rgba(64, 47, 34, 0.1);
  backdrop-filter: blur(18px);
}

.topbar-intro {
  display: flex;
  align-items: center;
  gap: 16px;
  min-width: 0;
}

.sidebar-toggle {
  display: none;
  border: none;
  border-radius: 999px;
  padding: 10px 16px;
  background: rgba(53, 93, 80, 0.1);
  color: #234538;
  font-weight: 700;
  cursor: pointer;
}

.topbar-kicker {
  font-size: 0.72rem;
  letter-spacing: 0.22em;
  text-transform: uppercase;
  color: #8b735f;
}

.topbar-title {
  margin-top: 6px;
  font-size: clamp(1.5rem, 1.4rem + 0.8vw, 2.15rem);
}

.topbar-summary {
  margin-top: 8px;
  max-width: 720px;
  color: #6f6155;
  line-height: 1.7;
}

.topbar-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.topbar-date {
  padding: 10px 14px;
  border-radius: 999px;
  background: rgba(35, 69, 56, 0.08);
  color: #234538;
  font-weight: 600;
  white-space: nowrap;
}

.role-pill {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  height: 40px;
  padding: 0 16px;
  border-radius: 999px;
  font-size: 0.88rem;
  font-weight: 700;
  letter-spacing: 0.04em;
  white-space: nowrap;
}

.role-admin {
  background: rgba(170, 76, 46, 0.12);
  color: #9d4d30;
}

.role-volunteer {
  background: rgba(47, 93, 80, 0.12);
  color: #2f5d50;
}

.role-teacher_student {
  background: rgba(68, 91, 130, 0.12);
  color: #455b82;
}

.role-adopter {
  background: rgba(182, 133, 52, 0.14);
  color: #9c6a1f;
}

.topbar-button {
  min-width: 108px;
}

.app-content {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.app-overlay {
  display: none;
}

@media (max-width: 1200px) {
  .app-shell {
    grid-template-columns: 292px minmax(0, 1fr);
  }

  .topbar-main {
    align-items: flex-start;
    flex-direction: column;
  }

  .topbar-actions {
    width: 100%;
    justify-content: flex-start;
  }
}

@media (max-width: 960px) {
  .app-shell {
    grid-template-columns: 1fr;
  }

  .app-sidebar {
    position: fixed;
    top: 0;
    left: 0;
    width: min(320px, calc(100vw - 28px));
    transform: translateX(-100%);
    transition: transform 0.28s ease;
  }

  .app-shell.sidebar-open .app-sidebar {
    transform: translateX(0);
  }

  .app-overlay {
    position: fixed;
    inset: 0;
    display: block;
    background: rgba(17, 19, 20, 0.42);
    backdrop-filter: blur(4px);
    z-index: 2;
  }

  .sidebar-toggle {
    display: inline-flex;
    align-items: center;
    justify-content: center;
  }

  .app-frame {
    padding: 18px;
  }

  .app-topbar {
    top: 12px;
  }
}

@media (max-width: 640px) {
  .app-frame {
    padding: 14px;
  }

  .brand-summary,
  .topbar-summary {
    font-size: 0.92rem;
  }

  .topbar-main {
    padding: 16px;
    border-radius: 24px;
  }

  .sidebar-profile {
    padding: 14px;
  }
}
</style>
