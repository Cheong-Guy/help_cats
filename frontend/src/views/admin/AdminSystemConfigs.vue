<template>
  <div class="page-card">
    <h3>系统配置管理</h3>

    <el-form :inline="true" :model="form" class="inline-form">
      <el-form-item label="配置键">
        <el-input v-model="form.configKey" placeholder="如 system.name" style="width: 180px" />
      </el-form-item>
      <el-form-item label="配置值">
        <el-input v-model="form.configValue" style="width: 220px" />
      </el-form-item>
      <el-form-item label="说明">
        <el-input v-model="form.description" style="width: 220px" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="submit">保存配置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="configs">
      <el-table-column prop="configKey" label="配置键" width="220" />
      <el-table-column prop="configValue" label="配置值" />
      <el-table-column prop="description" label="说明" />
      <el-table-column prop="updatedBy" label="更新人ID" width="110" />
      <el-table-column prop="updatedAt" label="更新时间" width="180" />
      <el-table-column label="操作" width="110">
        <template #default="scope">
          <el-button type="danger" size="small" @click="remove(scope.row.configKey)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { deleteSystemConfig, listSystemConfigs, saveSystemConfig } from '../../api/admin';

const configs = ref([]);
const form = reactive({
  configKey: '',
  configValue: '',
  description: ''
});

const load = async () => {
  configs.value = await listSystemConfigs();
};

const submit = async () => {
  await saveSystemConfig({
    configKey: form.configKey,
    configValue: form.configValue,
    description: form.description
  });
  form.configKey = '';
  form.configValue = '';
  form.description = '';
  ElMessage.success('配置已保存');
  await load();
};

const remove = async (configKey) => {
  await deleteSystemConfig(configKey);
  ElMessage.success('配置已删除');
  await load();
};

onMounted(load);
</script>

<style scoped>
.inline-form {
  margin-bottom: 10px;
}
</style>
