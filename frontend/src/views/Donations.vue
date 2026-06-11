<template>
  <div class="page-card">
    <h3>物资捐赠</h3>
    <el-form :model="form" label-width="100px">
      <el-form-item label="捐赠人">
        <el-input v-model="form.donorName" />
      </el-form-item>
      <el-form-item label="联系方式">
        <el-input v-model="form.donorPhone" />
      </el-form-item>
      <el-form-item label="物资类型">
        <el-input v-model="form.itemType" />
      </el-form-item>
      <el-form-item label="数量">
        <el-input v-model="form.quantity" />
      </el-form-item>
      <el-form-item label="单位">
        <el-input v-model="form.unit" />
      </el-form-item>
      <el-form-item label="交付地点">
        <el-input v-model="form.deliveryLocation" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="submit">提交</el-button>
      </el-form-item>
    </el-form>

    <el-divider>我的捐赠记录</el-divider>
    <el-table :data="donations">
      <el-table-column prop="itemType" label="物资" />
      <el-table-column prop="quantity" label="数量" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="createdAt" label="时间" />
    </el-table>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue';
import { createDonation, listMyDonations } from '../api/donations';

const form = reactive({
  donorName: '',
  donorPhone: '',
  itemType: '',
  quantity: '',
  unit: '',
  deliveryLocation: ''
});

const donations = ref([]);

const load = async () => {
  const data = await listMyDonations({ page: 0, size: 10 });
  donations.value = data.content || [];
};

const submit = async () => {
  await createDonation({
    ...form,
    quantity: Number(form.quantity)
  });
  form.donorName = '';
  form.donorPhone = '';
  form.itemType = '';
  form.quantity = '';
  form.unit = '';
  form.deliveryLocation = '';
  load();
};

onMounted(load);
</script>
