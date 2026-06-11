<template>
  <div class="page-card">
    <h3>猫咪上报审核</h3>
    <el-table :data="reports">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="catId" label="猫咪ID" width="100" />
      <el-table-column prop="reporterId" label="上报人" width="100" />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="驳回原因" width="200">
        <template #default="scope">
          <el-input v-model="reasonMap[scope.row.id]" size="small" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="scope">
          <el-button size="small" type="primary" @click="approve(scope.row.id)">通过</el-button>
          <el-button size="small" type="danger" @click="reject(scope.row.id)">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, ref, reactive } from 'vue';
import { adminListReports, adminApproveReport, adminRejectReport } from '../../api/cats';

const reports = ref([]);
const reasonMap = reactive({});

const load = async () => {
  const data = await adminListReports({ page: 0, size: 10 });
  reports.value = data.content || [];
};

const approve = async (id) => {
  await adminApproveReport(id);
  load();
};

const reject = async (id) => {
  await adminRejectReport(id, { rejectionReason: reasonMap[id] || '信息不完整' });
  load();
};

onMounted(load);
</script>
