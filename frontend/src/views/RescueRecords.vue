<template>
  <div class="page-card">
    <h3>新增救助/投喂记录</h3>
    <el-form :model="form" label-width="100px">
      <el-form-item label="猫咪ID">
        <el-input v-model="form.catId" />
      </el-form-item>
      <el-form-item label="类型">
        <el-select v-model="form.type">
          <el-option label="投喂" value="FEEDING" />
          <el-option label="医疗" value="MEDICAL" />
          <el-option label="其他" value="OTHER" />
        </el-select>
      </el-form-item>
      <el-form-item label="描述">
        <el-input v-model="form.description" type="textarea" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="submit">提交</el-button>
      </el-form-item>
    </el-form>

    <el-divider>我的记录</el-divider>
    <el-table :data="records">
      <el-table-column prop="catId" label="猫咪ID" />
      <el-table-column prop="type" label="类型" />
      <el-table-column prop="description" label="描述" />
      <el-table-column prop="createdAt" label="时间" />
    </el-table>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue';
import { createRescueRecord, listMyRescueRecords } from '../api/rescueRecords';

const form = reactive({
  catId: '',
  type: '',
  description: ''
});

const records = ref([]);

const load = async () => {
  const data = await listMyRescueRecords({ page: 0, size: 10 });
  records.value = data.content || [];
};

const submit = async () => {
  if (!form.catId) return;
  await createRescueRecord(form.catId, {
    type: form.type,
    description: form.description
  });
  form.catId = '';
  form.type = '';
  form.description = '';
  load();
};

onMounted(load);
</script>
