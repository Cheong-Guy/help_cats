<template>
  <div class="page-card">
    <h3>个人中心</h3>
    <el-form :model="profile" label-width="100px">
      <el-form-item label="姓名">
        <el-input v-model="profile.name" />
      </el-form-item>
      <el-form-item label="院系">
        <el-input v-model="profile.department" />
      </el-form-item>
      <el-form-item label="电话">
        <el-input v-model="profile.phone" />
      </el-form-item>
      <el-form-item label="邮箱">
        <el-input v-model="profile.email" />
      </el-form-item>
      <el-form-item label="头像">
        <el-input v-model="profile.avatar" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="saveProfile">保存</el-button>
      </el-form-item>
    </el-form>

    <el-divider>修改密码</el-divider>
    <el-form :model="passwordForm" label-width="100px">
      <el-form-item label="旧密码">
        <el-input v-model="passwordForm.oldPassword" type="password" />
      </el-form-item>
      <el-form-item label="新密码">
        <el-input v-model="passwordForm.newPassword" type="password" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="savePassword">更新密码</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { reactive, watchEffect } from 'vue';
import { useUserStore } from '../stores/user';

const userStore = useUserStore();

const profile = reactive({
  name: '',
  department: '',
  phone: '',
  email: '',
  avatar: ''
});

const passwordForm = reactive({
  oldPassword: '',
  newPassword: ''
});

watchEffect(() => {
  if (userStore.user) {
    profile.name = userStore.user.name || '';
    profile.department = userStore.user.department || '';
    profile.phone = userStore.user.phone || '';
    profile.email = userStore.user.email || '';
    profile.avatar = userStore.user.avatar || '';
  }
});

const saveProfile = async () => {
  await userStore.saveProfile(profile);
};

const savePassword = async () => {
  await userStore.changePassword(passwordForm);
  passwordForm.oldPassword = '';
  passwordForm.newPassword = '';
};
</script>
