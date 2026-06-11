<template>
  <div class="auth-shell">
    <div class="auth-glow auth-glow-left"></div>
    <div class="auth-glow auth-glow-right"></div>

    <section class="auth-story">
      <span class="page-kicker">Campus Care Console</span>
      <h1>让校园流浪猫照护，从零散协作变成有秩序的日常系统。</h1>
      <p class="story-text">
        登录后即可统一查看猫咪档案、云养护点位、救助任务、领养公示和数据看板，让照护工作更稳定、更透明。
      </p>

      <div class="story-grid">
        <article class="story-card">
          <span class="story-code">AT</span>
          <h3>完整档案</h3>
          <p>把猫咪状态、位置、评论和上报信息集中在同一套视图中。</p>
        </article>
        <article class="story-card">
          <span class="story-code">FD</span>
          <h3>投喂协作</h3>
          <p>用地图、任务和库存把“知道要做什么”变成“知道谁在做”。</p>
        </article>
        <article class="story-card">
          <span class="story-code">DB</span>
          <h3>实时总览</h3>
          <p>关键指标与趋势图集中展示，方便老师、志愿者和管理者快速判断状态。</p>
        </article>
      </div>

      <div class="auth-tip">默认管理员账号：admin / admin123</div>
    </section>

    <section class="auth-panel">
      <div class="auth-panel-head">
        <span class="panel-kicker">Sign In</span>
        <h2>欢迎回来</h2>
        <p>输入账号信息，继续管理校园猫咪照护协作。</p>
      </div>

      <el-form :model="form" class="auth-form" label-position="top">
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input
            v-model="form.password"
            placeholder="请输入密码"
            show-password
            type="password"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item class="auth-actions">
          <el-button class="auth-button" type="primary" @click="handleLogin">登录</el-button>
          <el-button class="auth-button" @click="goRegister">注册新账号</el-button>
        </el-form-item>
      </el-form>
    </section>
  </div>
</template>

<script setup>
import { reactive } from 'vue';
import { useRouter } from 'vue-router';
import { useUserStore } from '../stores/user';

const router = useRouter();
const userStore = useUserStore();

const form = reactive({
  username: '',
  password: ''
});

const handleLogin = async () => {
  await userStore.login(form);
  router.push('/cats');
};

const goRegister = () => router.push('/register');
</script>

<style scoped>
.auth-shell {
  position: relative;
  display: grid;
  grid-template-columns: minmax(0, 1.15fr) minmax(360px, 460px);
  gap: 28px;
  min-height: 100vh;
  padding: 32px;
}

.auth-glow {
  position: absolute;
  width: 320px;
  height: 320px;
  border-radius: 50%;
  filter: blur(70px);
  opacity: 0.46;
  pointer-events: none;
}

.auth-glow-left {
  top: 32px;
  left: 24px;
  background: rgba(196, 104, 59, 0.22);
}

.auth-glow-right {
  right: 30px;
  bottom: 32px;
  background: rgba(53, 93, 80, 0.18);
}

.auth-story,
.auth-panel {
  position: relative;
  z-index: 1;
}

.auth-story {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 28px;
  padding: 40px;
  border: 1px solid rgba(79, 59, 45, 0.08);
  border-radius: 34px;
  background:
    radial-gradient(circle at top left, rgba(255, 226, 201, 0.54), transparent 34%),
    linear-gradient(160deg, rgba(255, 255, 255, 0.82), rgba(249, 242, 235, 0.64));
  box-shadow: 0 30px 80px rgba(79, 59, 45, 0.12);
  overflow: hidden;
}

.auth-story h1 {
  font-size: clamp(2rem, 1.55rem + 1.6vw, 3.35rem);
  line-height: 1.24;
}

.story-text {
  max-width: 620px;
  color: #68594d;
  font-size: 1rem;
}

.story-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.story-card {
  padding: 20px;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.62);
  border: 1px solid rgba(79, 59, 45, 0.08);
}

.story-code {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 42px;
  height: 30px;
  padding: 0 10px;
  border-radius: 999px;
  background: rgba(196, 104, 59, 0.12);
  color: #a14c2f;
  font-size: 0.74rem;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.story-card h3 {
  margin-top: 16px;
  margin-bottom: 10px;
  font-size: 1.08rem;
}

.story-card p {
  color: #6d5f52;
  font-size: 0.94rem;
}

.auth-tip {
  display: inline-flex;
  align-items: center;
  min-height: 46px;
  padding: 0 18px;
  border-radius: 999px;
  background: rgba(53, 93, 80, 0.1);
  color: #294f43;
  font-weight: 600;
  width: fit-content;
}

.auth-panel {
  align-self: center;
  padding: 32px;
  border: 1px solid rgba(79, 59, 45, 0.08);
  border-radius: 32px;
  background: rgba(255, 252, 247, 0.86);
  box-shadow: 0 28px 60px rgba(79, 59, 45, 0.12);
  backdrop-filter: blur(18px);
}

.auth-panel-head h2 {
  margin-top: 10px;
  font-size: 2rem;
}

.auth-panel-head p {
  margin-top: 10px;
  color: #6f6155;
}

.auth-form {
  margin-top: 26px;
}

.auth-actions :deep(.el-form-item__content) {
  gap: 12px;
  justify-content: stretch;
}

.auth-button {
  flex: 1;
}

@media (max-width: 1080px) {
  .auth-shell {
    grid-template-columns: 1fr;
  }

  .story-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .auth-shell {
    padding: 16px;
  }

  .auth-story,
  .auth-panel {
    padding: 24px;
    border-radius: 28px;
  }
}
</style>
