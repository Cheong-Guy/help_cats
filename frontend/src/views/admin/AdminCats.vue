<template>
  <div class="page-card">
    <h3>猫咪管理</h3>
    <el-table :data="cats">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="新状态" width="180">
        <template #default="scope">
          <el-select v-model="statusMap[scope.row.id]" size="small" style="width: 140px">
            <el-option label="正常" value="NORMAL" />
            <el-option label="已救助" value="RESCUED" />
            <el-option label="已领养" value="ADOPTED" />
          </el-select>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="scope">
          <el-button size="small" type="primary" @click="updateStatus(scope.row)">更新</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, ref, reactive } from 'vue';
import { listCats, adminUpdateCat } from '../../api/cats';

const cats = ref([]);
const statusMap = reactive({});

const load = async () => {
  const data = await listCats({ page: 0, size: 20 });
  cats.value = data.content || [];
  cats.value.forEach((cat) => {
    statusMap[cat.id] = cat.status;
  });
};

const updateStatus = async (cat) => {
  await adminUpdateCat(cat.id, {
    status: statusMap[cat.id],
    name: cat.name,
    gender: cat.gender,
    age: cat.age,
    color: cat.color,
    breed: cat.breed,
    description: cat.description,
    location: cat.location,
    latitude: cat.latitude,
    longitude: cat.longitude,
    neutered: cat.neutered,
    healthy: cat.healthy,
    friendly: cat.friendly,
    photoUrl: cat.photoUrl
  });
  load();
};

onMounted(load);
</script>
