<template>
  <div class="page-card">
    <h3>任务管理</h3>
    <el-form :model="form" label-width="100px">
      <el-form-item label="标题">
        <el-input v-model="form.title" />
      </el-form-item>
      <el-form-item label="类型">
        <el-select v-model="form.taskType">
          <el-option label="就医" value="VET_VISIT" />
          <el-option label="绝育" value="NEUTERING" />
          <el-option label="送粮" value="FOOD_DELIVERY" />
          <el-option label="其他" value="OTHER" />
        </el-select>
      </el-form-item>
      <el-form-item label="猫咪ID">
        <el-input v-model="form.catId" />
      </el-form-item>
      <el-form-item label="描述">
        <el-input v-model="form.description" type="textarea" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="create">创建任务</el-button>
      </el-form-item>
    </el-form>

    <el-divider>任务列表</el-divider>
    <el-table :data="tasks">
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="assignedToId" label="认领人" />
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" type="primary" @click="review(scope.row.id, true)">通过</el-button>
          <el-button size="small" type="danger" @click="review(scope.row.id, false)">拒绝</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue';
import { adminCreateTask, listTasks, adminReviewTask } from '../../api/tasks';

const tasks = ref([]);
const form = reactive({
  title: '',
  taskType: '',
  catId: '',
  description: ''
});

const load = async () => {
  const data = await listTasks({ page: 0, size: 10 });
  tasks.value = data.content || [];
};

const create = async () => {
  await adminCreateTask({
    title: form.title,
    taskType: form.taskType,
    catId: form.catId || null,
    description: form.description
  });
  form.title = '';
  form.taskType = '';
  form.catId = '';
  form.description = '';
  load();
};

const review = async (id, approved) => {
  await adminReviewTask(id, { approved });
  load();
};

onMounted(load);
</script>
