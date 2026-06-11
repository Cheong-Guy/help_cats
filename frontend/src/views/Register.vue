<template>
  <div class="auth-shell register-shell">
    <div class="auth-glow auth-glow-left"></div>
    <div class="auth-glow auth-glow-right"></div>

    <section class="auth-story">
      <span class="page-kicker">Join The Network</span>
      <h1>把每一次发现、每一次投喂、每一次救助，连成可协作的校园照护网络。</h1>
      <p class="story-text">
        注册后你可以提交猫咪线索、参与投喂或领养流程，并在统一平台中留下持续可追踪的照护记录。
      </p>

      <div class="story-bands">
        <div class="story-band">
          <strong>统一身份</strong>
          <span>账号会关联你的姓名、院系与联系方式，方便后续任务协作。</span>
        </div>
        <div class="story-band">
          <strong>持续参与</strong>
          <span>无论你是师生、志愿者还是领养人，都能在同一平台中找到自己的角色入口。</span>
        </div>
        <div class="story-band">
          <strong>数据留痕</strong>
          <span>后续提交的上报、申请、评论和个人资料都会保留在系统中，便于管理与追踪。</span>
        </div>
      </div>
    </section>

    <section class="auth-panel">
      <div class="auth-panel-head">
        <span class="panel-kicker">Create Account</span>
        <h2>注册新账号</h2>
        <p>填写基础信息后即可加入校园流浪猫关怀协作。</p>
      </div>

      <el-form :model="form" class="auth-form" label-position="top">
        <div class="field-grid">
          <el-form-item label="用户名">
            <el-input v-model="form.username" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="form.password" show-password type="password" />
          </el-form-item>
          <el-form-item label="姓名">
            <el-input v-model="form.name" />
          </el-form-item>
          <el-form-item label="学号">
            <el-input v-model="form.studentId" />
          </el-form-item>
          <el-form-item label="院系">
            <el-input v-model="form.department" />
          </el-form-item>
          <el-form-item label="电话">
            <el-input v-model="form.phone" />
          </el-form-item>
          <el-form-item class="field-full" label="邮箱">
            <el-input v-model="form.email" @keyup.enter="handleRegister" />
          </el-form-item>
        </div>

        <el-form-item class="auth-actions">
          <el-button class="auth-button" type="primary" @click="handleRegister">立即注册</el-button>
          <el-button class="auth-button" @click="goLogin">返回登录</el-button>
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
  password: '',
  name: '',
  studentId: '',
  department: '',
  phone: '',
  email: ''
});

const handleRegister = async () => {
  await userStore.register(form);
  router.push('/login');
};

const goLogin = () => router.push('/login');
</script>

<style scoped>
.auth-shell {
  position: relative;
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(420px, 540px);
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
  opacity: 0.44;
  pointer-events: none;
}

.auth-glow-left {
  top: 48px;
  left: 32px;
  background: rgba(196, 104, 59, 0.18);
}

.auth-glow-right {
  right: 20px;
  bottom: 40px;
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
  justify-content: center;
  gap: 22px;
  padding: 40px;
  border-radius: 34px;
  border: 1px solid rgba(79, 59, 45, 0.08);
  background:
    radial-gradient(circle at top left, rgba(233, 216, 203, 0.8), transparent 34%),
    linear-gradient(165deg, rgba(255, 255, 255, 0.82), rgba(247, 241, 233, 0.68));
  box-shadow: 0 30px 80px rgba(79, 59, 45, 0.12);
}

.auth-story h1 {
  font-size: clamp(2rem, 1.55rem + 1.5vw, 3.1rem);
  line-height: 1.24;
}

.story-text {
  color: #695a4e;
}

.story-bands {
  display: grid;
  gap: 14px;
}

.story-band {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 18px 20px;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.66);
  border: 1px solid rgba(79, 59, 45, 0.08);
}

.story-band strong {
  font-size: 1.02rem;
}

.story-band span {
  color: #6f6155;
}

.auth-panel {
  align-self: center;
  padding: 32px;
  border-radius: 32px;
  border: 1px solid rgba(79, 59, 45, 0.08);
  background: rgba(255, 252, 247, 0.88);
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

.field-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 14px;
}

.field-full {
  grid-column: 1 / -1;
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

  .field-grid {
    grid-template-columns: 1fr;
  }
}
</style>
