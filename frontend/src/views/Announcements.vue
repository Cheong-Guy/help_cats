<template>
  <div class="page-card">
    <h3>公告列表</h3>
    <el-table :data="announcements" @row-click="goDetail">
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="pinned" label="置顶" />
      <el-table-column prop="views" label="浏览量" />
      <el-table-column prop="createdAt" label="时间" />
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import { listAnnouncements } from '../api/announcements';

const router = useRouter();
const announcements = ref([]);

const load = async () => {
  const data = await listAnnouncements({ page: 0, size: 10 });
  announcements.value = data.content || [];
};

const goDetail = (row) => {
  router.push(`/announcements/${row.id}`);
};

onMounted(load);
</script>
