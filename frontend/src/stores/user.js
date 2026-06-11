import { defineStore } from 'pinia';
import { ElMessage } from 'element-plus';
import { login, logout, register } from '../api/auth';
import { getMe, updateProfile, updatePassword } from '../api/users';

export const useUserStore = defineStore('user', {
  state: () => ({
    user: null,
    initialized: false
  }),
  actions: {
    async ensureLoaded() {
      if (this.initialized) return;
      try {
        const data = await getMe();
        this.user = data;
      } catch (err) {
        this.user = null;
      } finally {
        this.initialized = true;
      }
    },
    async login(payload) {
      const data = await login(payload);
      this.user = data;
      this.initialized = true;
      ElMessage.success('登录成功');
    },
    async register(payload) {
      await register(payload);
      ElMessage.success('注册成功，请登录');
    },
    async logout() {
      await logout();
      this.user = null;
      this.initialized = true;
    },
    async saveProfile(payload) {
      const data = await updateProfile(payload);
      this.user = data;
      ElMessage.success('资料已更新');
    },
    async changePassword(payload) {
      await updatePassword(payload);
      ElMessage.success('密码已更新');
    }
  }
});
