<template>
  <div class="page-card">
    <h3>操作日志管理</h3>
    <el-form :inline="true" :model="query" class="filter-form">
      <el-form-item label="模块">
        <el-select v-model="query.module" clearable placeholder="全部模块" style="width: 180px">
          <el-option label="系统" value="SYSTEM" />
          <el-option label="投喂" value="FEEDING" />
          <el-option label="救助" value="RESCUE" />
          <el-option label="领养" value="ADOPTION" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="load">查询</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="logs">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="createdAt" label="时间" width="180" />
      <el-table-column prop="module" label="模块" width="120" />
      <el-table-column prop="operation" label="操作" width="220" />
      <el-table-column prop="userId" label="用户ID" width="100" />
      <el-table-column prop="ip" label="IP" width="140" />
      <el-table-column prop="detail" label="详情" />
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue';
import { listOperationLogs } from '../../api/admin';

const logs = ref([]);
const query = reactive({
  module: ''
});

const load = async () => {
  const data = await listOperationLogs({ page: 0, size: 100, module: query.module || undefined });
  logs.value = data.content || [];
};

onMounted(load);
</script>

<style scoped>
.filter-form {
  margin-bottom: 10px;
}
</style>
