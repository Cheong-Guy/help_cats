<template>
  <div class="page-card">
    <h3>猫咪发现上报</h3>
    <el-form :model="form" label-width="100px">
      <el-form-item label="名称">
        <el-input v-model="form.name" />
      </el-form-item>
      <el-form-item label="性别">
        <el-select v-model="form.gender" placeholder="请选择">
          <el-option label="公" value="MALE" />
          <el-option label="母" value="FEMALE" />
        </el-select>
      </el-form-item>
      <el-form-item label="位置">
        <el-input v-model="form.location" />
      </el-form-item>
      <el-form-item label="描述">
        <el-input v-model="form.description" type="textarea" />
      </el-form-item>
      <el-form-item label="照片地址">
        <el-input v-model="form.photoUrl" placeholder="上传后填写返回的 URL" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="submit">提交上报</el-button>
      </el-form-item>
    </el-form>

    <el-divider>我的上报记录</el-divider>
    <el-table :data="reports">
      <el-table-column prop="catId" label="猫咪ID" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="rejectionReason" label="驳回原因" />
      <el-table-column prop="createdAt" label="时间" />
    </el-table>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue';
import { reportCat, listMyReports } from '../api/cats';

const form = reactive({
  name: '',
  gender: '',
  location: '',
  description: '',
  photoUrl: ''
});

const reports = ref([]);

const loadReports = async () => {
  const data = await listMyReports({ page: 0, size: 10 });
  reports.value = data.content || [];
};

const submit = async () => {
  await reportCat(form);
  loadReports();
};

onMounted(loadReports);
</script>
