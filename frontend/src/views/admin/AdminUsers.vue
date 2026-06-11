<template>
  <div class="page-card">
    <h3>用户管理</h3>
    <el-table :data="users">
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="name" label="姓名" />
      <el-table-column prop="department" label="院系" />
      <el-table-column prop="role" label="角色" width="180">
        <template #default="scope">
          <el-select v-model="scope.row.role" size="small" style="width: 160px" @change="(val) => changeRole(scope.row.id, val)">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="志愿者" value="VOLUNTEER" />
            <el-option label="师生" value="TEACHER_STUDENT" />
            <el-option label="领养人" value="ADOPTER" />
          </el-select>
        </template>
      </el-table-column>
      <el-table-column prop="enabled" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.enabled ? 'success' : 'danger'">
            {{ scope.row.enabled ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" @click="enable(scope.row.id)">启用</el-button>
          <el-button size="small" type="danger" @click="disable(scope.row.id)">禁用</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { listUsers, enableUser, disableUser, updateUserRole } from '../../api/users';

const users = ref([]);

const load = async () => {
  const data = await listUsers({ page: 0, size: 50 });
  users.value = data.content || [];
};

const enable = async (id) => {
  await enableUser(id);
  await load();
};

const disable = async (id) => {
  await disableUser(id);
  await load();
};

const changeRole = async (id, role) => {
  await updateUserRole(id, { role });
  ElMessage.success('角色已更新');
  await load();
};

onMounted(load);
</script>
