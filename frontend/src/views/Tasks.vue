<template>
  <div class="page-card">
    <h3>救助任务</h3>
    <el-table :data="tasks">
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="taskType" label="类型" />
      <el-table-column prop="deadline" label="截止时间" />
      <el-table-column label="操作" width="320">
        <template #default="scope">
          <el-input
            v-model="proofMap[scope.row.id]"
            placeholder="完成凭证 URL"
            size="small"
            style="width: 160px; margin-right: 8px"
          />
          <el-button size="small" @click="claim(scope.row.id)">认领</el-button>
          <el-button size="small" type="primary" @click="complete(scope.row.id)">完成</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, ref, reactive } from 'vue';
import { listTasks, claimTask, completeTask } from '../api/tasks';

const tasks = ref([]);
const proofMap = reactive({});

const load = async () => {
  const data = await listTasks({ page: 0, size: 10 });
  tasks.value = data.content || [];
};

const claim = async (id) => {
  await claimTask(id);
  load();
};

const complete = async (id) => {
  if (!proofMap[id]) return;
  await completeTask(id, { proofUrl: proofMap[id] });
  load();
};

onMounted(load);
</script>
