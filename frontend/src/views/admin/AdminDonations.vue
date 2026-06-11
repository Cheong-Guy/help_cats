<template>
  <div class="page-card">
    <h3>物资管理</h3>
    <el-table :data="donations">
      <el-table-column prop="donorName" label="捐赠人" />
      <el-table-column prop="itemType" label="物资" />
      <el-table-column prop="quantity" label="数量" />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="更新状态" width="200">
        <template #default="scope">
          <el-select v-model="statusMap[scope.row.id]" size="small" style="width: 120px">
            <el-option label="已捐赠" value="DONATED" />
            <el-option label="待接收" value="PENDING" />
            <el-option label="已送达" value="DELIVERED" />
          </el-select>
          <el-button size="small" type="primary" @click="update(scope.row.id)">保存</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, ref, reactive } from 'vue';
import { adminListDonations, adminUpdateDonationStatus } from '../../api/donations';

const donations = ref([]);
const statusMap = reactive({});

const load = async () => {
  const data = await adminListDonations({ page: 0, size: 10 });
  donations.value = data.content || [];
  donations.value.forEach((d) => {
    statusMap[d.id] = d.status;
  });
};

const update = async (id) => {
  await adminUpdateDonationStatus(id, { status: statusMap[id] });
  load();
};

onMounted(load);
</script>
