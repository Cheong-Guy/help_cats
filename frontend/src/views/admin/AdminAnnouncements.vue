<template>
  <div class="page-card">
    <h3>公告管理</h3>
    <el-form :model="form" label-width="80px">
      <el-form-item label="标题">
        <el-input v-model="form.title" />
      </el-form-item>
      <el-form-item label="内容">
        <el-input v-model="form.content" type="textarea" />
      </el-form-item>
      <el-form-item label="置顶">
        <el-switch v-model="form.pinned" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="save">
          {{ editingId ? '更新' : '发布' }}
        </el-button>
        <el-button v-if="editingId" @click="reset">取消</el-button>
      </el-form-item>
    </el-form>

    <el-divider>公告列表</el-divider>
    <el-table :data="announcements">
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="pinned" label="置顶" />
      <el-table-column prop="views" label="浏览量" />
      <el-table-column label="操作" width="220">
        <template #default="scope">
          <el-button size="small" @click="edit(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="remove(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue';
import {
  listAnnouncements,
  adminCreateAnnouncement,
  adminUpdateAnnouncement,
  adminDeleteAnnouncement
} from '../../api/announcements';

const announcements = ref([]);
const editingId = ref(null);
const form = reactive({
  title: '',
  content: '',
  pinned: false
});

const load = async () => {
  const data = await listAnnouncements({ page: 0, size: 10 });
  announcements.value = data.content || [];
};

const reset = () => {
  editingId.value = null;
  form.title = '';
  form.content = '';
  form.pinned = false;
};

const save = async () => {
  if (editingId.value) {
    await adminUpdateAnnouncement(editingId.value, form);
  } else {
    await adminCreateAnnouncement(form);
  }
  reset();
  load();
};

const edit = (row) => {
  editingId.value = row.id;
  form.title = row.title;
  form.content = row.content;
  form.pinned = row.pinned;
};

const remove = async (id) => {
  await adminDeleteAnnouncement(id);
  load();
};

onMounted(load);
</script>
