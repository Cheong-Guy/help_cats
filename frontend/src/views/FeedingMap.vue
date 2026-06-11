<template>
  <div class="feeding-page">
    <section class="page-card feeding-hero">
      <div class="hero-copy">
        <span class="page-kicker">Feeding Network</span>
        <h2>云养护地图与执行台</h2>
        <p>把点位、任务、记录和库存放在同一个操作面板里，让校园投喂协作更清晰、更连续。</p>
      </div>

      <div class="feeding-stats">
        <article class="stat-card">
          <span>投喂点位</span>
          <strong>{{ points.length }}</strong>
        </article>
        <article class="stat-card">
          <span>待认领任务</span>
          <strong>{{ pendingTaskCount }}</strong>
        </article>
        <article class="stat-card">
          <span>已完成任务</span>
          <strong>{{ completedTaskCount }}</strong>
        </article>
        <article class="stat-card">
          <span>库存预警</span>
          <strong>{{ lowStockCount }}</strong>
        </article>
      </div>
    </section>

    <section class="feeding-layout">
      <div class="page-card map-card">
        <div class="panel-head">
          <div>
            <span class="panel-kicker">Map</span>
            <h3>校园投喂点位</h3>
          </div>
          <span class="panel-note">{{ canManage ? '当前为维护模式' : '当前为浏览模式' }}</span>
        </div>
        <div ref="mapRef" class="feeding-map"></div>
      </div>

      <div class="page-card control-card">
        <div class="panel-head">
          <div>
            <span class="panel-kicker">Control Desk</span>
            <h3>点位与入口</h3>
          </div>
          <span class="panel-note">{{ points.length }} 个点位已接入</span>
        </div>

        <div class="control-stack">
          <section v-if="canManage" class="control-block">
            <h4>新增投喂点位</h4>
            <el-form :model="pointForm" label-position="top">
              <el-form-item label="名称">
                <el-input v-model="pointForm.name" />
              </el-form-item>
              <el-form-item label="位置">
                <el-input v-model="pointForm.location" />
              </el-form-item>
              <div class="control-grid">
                <el-form-item label="纬度">
                  <el-input v-model="pointForm.latitude" />
                </el-form-item>
                <el-form-item label="经度">
                  <el-input v-model="pointForm.longitude" />
                </el-form-item>
              </div>
              <el-form-item>
                <el-button type="primary" @click="submitPoint">新增点位</el-button>
              </el-form-item>
            </el-form>
          </section>

          <section class="control-block">
            <h4>点位列表</h4>
            <el-table :data="points" max-height="320">
              <el-table-column prop="name" label="名称" />
              <el-table-column prop="location" label="位置" />
            </el-table>
          </section>
        </div>
      </div>
    </section>

    <section class="page-card">
      <div class="panel-head">
        <div>
          <span class="panel-kicker">Tasks</span>
          <h3>投喂任务</h3>
        </div>
        <span class="panel-note">待认领 {{ pendingTaskCount }} · 已认领 {{ claimedTaskCount }}</span>
      </div>

      <el-form v-if="canManage" :inline="true" :model="taskForm" class="inline-form">
        <el-form-item label="点位">
          <el-select v-model="taskForm.pointId" placeholder="选择点位" style="width: 180px">
            <el-option v-for="p in points" :key="p.id" :label="`${p.name} (${p.location})`" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model="taskForm.title" placeholder="例如：晚间补粮" style="width: 180px" />
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker v-model="taskForm.taskDate" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitTask">创建任务</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tasks">
        <el-table-column prop="title" label="任务" />
        <el-table-column prop="pointId" label="点位 ID" width="100" />
        <el-table-column prop="taskDate" label="日期" width="140" />
        <el-table-column prop="status" label="状态" width="120" />
        <el-table-column label="操作" width="220">
          <template #default="scope">
            <el-button v-if="canManage && scope.row.status === 'PENDING'" size="small" @click="claimTask(scope.row.id)">
              认领
            </el-button>
            <el-button
              v-if="canManage && scope.row.status === 'CLAIMED'"
              size="small"
              type="primary"
              @click="completeTask(scope.row.id)"
            >
              完成
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <section class="page-card">
      <div class="panel-head">
        <div>
          <span class="panel-kicker">Records</span>
          <h3>投喂记录</h3>
        </div>
        <span class="panel-note">{{ records.length }} 条最近记录</span>
      </div>

      <el-form v-if="canManage" :inline="true" :model="recordForm" class="inline-form">
        <el-form-item label="任务">
          <el-select v-model="recordForm.taskId" placeholder="选择任务" style="width: 150px">
            <el-option v-for="task in tasks" :key="task.id" :label="task.title" :value="task.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="猫咪 ID">
          <el-input v-model="recordForm.catId" style="width: 110px" />
        </el-form-item>
        <el-form-item label="食物类型">
          <el-input v-model="recordForm.foodType" style="width: 140px" />
        </el-form-item>
        <el-form-item label="数量">
          <el-input v-model="recordForm.quantity" style="width: 110px" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="recordForm.note" style="width: 180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitRecord">提交记录</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="records">
        <el-table-column prop="taskId" label="任务 ID" width="90" />
        <el-table-column prop="foodType" label="食物类型" />
        <el-table-column prop="quantity" label="数量" width="90" />
        <el-table-column prop="recordTime" label="记录时间" width="200" />
        <el-table-column prop="note" label="备注" />
      </el-table>
    </section>

    <section class="page-card">
      <div class="panel-head">
        <div>
          <span class="panel-kicker">Inventory</span>
          <h3>库存管理</h3>
        </div>
        <span class="panel-note">预警 {{ lowStockCount }} 项</span>
      </div>

      <template v-if="canManage">
        <el-form :inline="true" :model="itemForm" class="inline-form">
          <el-form-item label="物资名称">
            <el-input v-model="itemForm.name" style="width: 140px" />
          </el-form-item>
          <el-form-item label="分类">
            <el-input v-model="itemForm.category" style="width: 120px" />
          </el-form-item>
          <el-form-item label="单位">
            <el-input v-model="itemForm.unit" style="width: 100px" />
          </el-form-item>
          <el-form-item label="数量">
            <el-input v-model="itemForm.quantity" style="width: 100px" />
          </el-form-item>
          <el-form-item label="预警线">
            <el-input v-model="itemForm.warningLine" style="width: 100px" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="submitItem">新增库存</el-button>
          </el-form-item>
        </el-form>

        <el-form :inline="true" :model="flowForm" class="inline-form">
          <el-form-item label="物资">
            <el-select v-model="flowForm.itemId" placeholder="选择物资" style="width: 180px">
              <el-option v-for="item in inventoryItems" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="类型">
            <el-select v-model="flowForm.flowType" style="width: 120px">
              <el-option label="入库" value="IN" />
              <el-option label="出库" value="OUT" />
              <el-option label="盘点调整" value="ADJUST" />
            </el-select>
          </el-form-item>
          <el-form-item label="数量">
            <el-input v-model="flowForm.changeAmount" style="width: 100px" />
          </el-form-item>
          <el-form-item label="原因">
            <el-input v-model="flowForm.reason" style="width: 180px" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="submitFlow">记录流水</el-button>
          </el-form-item>
        </el-form>
      </template>

      <el-table :data="inventoryItems">
        <el-table-column prop="name" label="物资" />
        <el-table-column prop="category" label="分类" />
        <el-table-column prop="quantity" label="库存" width="100" />
        <el-table-column prop="unit" label="单位" width="100" />
        <el-table-column prop="warningLine" label="预警线" width="100" />
      </el-table>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue';
import L from 'leaflet';
import markerIcon2x from 'leaflet/dist/images/marker-icon-2x.png';
import markerIcon from 'leaflet/dist/images/marker-icon.png';
import markerShadow from 'leaflet/dist/images/marker-shadow.png';
import { useUserStore } from '../stores/user';
import {
  claimFeedingTask,
  completeFeedingTask,
  createFeedingPoint,
  createFeedingRecord,
  createFeedingTask,
  createInventoryFlow,
  createInventoryItem,
  listFeedingPoints,
  listFeedingRecords,
  listFeedingTasks,
  listInventoryItems
} from '../api/feeding';

delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: markerIcon2x,
  iconUrl: markerIcon,
  shadowUrl: markerShadow
});

const userStore = useUserStore();
const mapRef = ref(null);
const points = ref([]);
const tasks = ref([]);
const records = ref([]);
const inventoryItems = ref([]);

const canManage = computed(() => ['ADMIN', 'VOLUNTEER'].includes(userStore.user?.role));
const pendingTaskCount = computed(() => tasks.value.filter((task) => task.status === 'PENDING').length);
const claimedTaskCount = computed(() => tasks.value.filter((task) => task.status === 'CLAIMED').length);
const completedTaskCount = computed(() => tasks.value.filter((task) => task.status === 'COMPLETED').length);
const lowStockCount = computed(() =>
  inventoryItems.value.filter((item) => Number(item.quantity) <= Number(item.warningLine || 0)).length
);

const pointForm = reactive({
  name: '',
  location: '',
  latitude: '',
  longitude: ''
});

const taskForm = reactive({
  pointId: null,
  title: '',
  taskDate: ''
});

const recordForm = reactive({
  taskId: null,
  catId: '',
  foodType: '',
  quantity: '',
  note: ''
});

const itemForm = reactive({
  name: '',
  category: '',
  unit: '',
  quantity: '',
  warningLine: ''
});

const flowForm = reactive({
  itemId: null,
  flowType: 'IN',
  changeAmount: '',
  reason: ''
});

let mapInstance;
let markerLayer;

const initMap = () => {
  if (mapInstance || !mapRef.value) return;
  mapInstance = L.map(mapRef.value).setView([31.2304, 121.4737], 14);
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; OpenStreetMap'
  }).addTo(mapInstance);
  markerLayer = L.layerGroup().addTo(mapInstance);
};

const renderMarkers = () => {
  if (!mapInstance || !markerLayer) return;
  markerLayer.clearLayers();
  if (!points.value.length) return;

  const latLngs = [];
  points.value.forEach((point) => {
    if (point.latitude == null || point.longitude == null) return;
    const latLng = [Number(point.latitude), Number(point.longitude)];
    latLngs.push(latLng);
    L.marker(latLng)
      .bindPopup(`<strong>${point.name}</strong><br/>${point.location}`)
      .addTo(markerLayer);
  });

  if (latLngs.length) {
    mapInstance.fitBounds(latLngs, { padding: [24, 24] });
  }
};

const loadPoints = async () => {
  points.value = await listFeedingPoints();
  renderMarkers();
};

const loadTasks = async () => {
  const data = await listFeedingTasks({ page: 0, size: 20 });
  tasks.value = data.content || [];
};

const loadRecords = async () => {
  const data = await listFeedingRecords({ page: 0, size: 20 });
  records.value = data.content || [];
};

const loadInventory = async () => {
  if (!canManage.value) {
    inventoryItems.value = [];
    return;
  }
  inventoryItems.value = await listInventoryItems();
};

const loadAll = async () => {
  await Promise.all([loadPoints(), loadTasks(), loadRecords(), loadInventory()]);
};

const submitPoint = async () => {
  await createFeedingPoint({
    name: pointForm.name,
    location: pointForm.location,
    latitude: Number(pointForm.latitude),
    longitude: Number(pointForm.longitude)
  });
  pointForm.name = '';
  pointForm.location = '';
  pointForm.latitude = '';
  pointForm.longitude = '';
  await loadPoints();
};

const submitTask = async () => {
  await createFeedingTask({
    pointId: taskForm.pointId,
    title: taskForm.title,
    taskDate: taskForm.taskDate
  });
  taskForm.pointId = null;
  taskForm.title = '';
  taskForm.taskDate = '';
  await loadTasks();
};

const claimTask = async (id) => {
  await claimFeedingTask(id);
  await loadTasks();
};

const completeTask = async (id) => {
  await completeFeedingTask(id);
  await loadTasks();
};

const submitRecord = async () => {
  await createFeedingRecord({
    taskId: recordForm.taskId,
    catId: recordForm.catId ? Number(recordForm.catId) : null,
    foodType: recordForm.foodType,
    quantity: recordForm.quantity ? Number(recordForm.quantity) : null,
    note: recordForm.note
  });
  recordForm.taskId = null;
  recordForm.catId = '';
  recordForm.foodType = '';
  recordForm.quantity = '';
  recordForm.note = '';
  await Promise.all([loadTasks(), loadRecords()]);
};

const submitItem = async () => {
  await createInventoryItem({
    name: itemForm.name,
    category: itemForm.category,
    unit: itemForm.unit,
    quantity: itemForm.quantity ? Number(itemForm.quantity) : 0,
    warningLine: itemForm.warningLine ? Number(itemForm.warningLine) : 0
  });
  itemForm.name = '';
  itemForm.category = '';
  itemForm.unit = '';
  itemForm.quantity = '';
  itemForm.warningLine = '';
  await loadInventory();
};

const submitFlow = async () => {
  await createInventoryFlow(flowForm.itemId, {
    flowType: flowForm.flowType,
    changeAmount: Number(flowForm.changeAmount),
    reason: flowForm.reason
  });
  flowForm.itemId = null;
  flowForm.flowType = 'IN';
  flowForm.changeAmount = '';
  flowForm.reason = '';
  await loadInventory();
};

onMounted(async () => {
  initMap();
  await loadAll();
});

onUnmounted(() => {
  if (mapInstance) {
    mapInstance.remove();
    mapInstance = null;
  }
});
</script>

<style scoped>
.feeding-page {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.feeding-hero {
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(320px, 460px);
  gap: 22px;
}

.hero-copy h2 {
  margin-top: 12px;
  font-size: clamp(1.8rem, 1.55rem + 0.8vw, 2.45rem);
}

.hero-copy p {
  margin-top: 14px;
  color: #6f6155;
}

.feeding-stats {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.stat-card {
  padding: 18px;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.62);
  border: 1px solid rgba(79, 59, 45, 0.08);
}

.stat-card span {
  display: block;
  color: #7d6959;
  font-weight: 600;
}

.stat-card strong {
  display: block;
  margin-top: 10px;
  font-size: 2rem;
  font-family: "STZhongsong", "Songti SC", "Noto Serif SC", serif;
}

.feeding-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(320px, 420px);
  gap: 18px;
}

.map-card,
.control-card {
  min-height: 100%;
}

.feeding-map {
  height: 480px;
  width: 100%;
  border-radius: 24px;
  border: 1px solid rgba(79, 59, 45, 0.1);
  overflow: hidden;
}

.control-stack {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.control-block {
  padding: 18px;
  border-radius: 24px;
  background: rgba(245, 238, 230, 0.72);
}

.control-block h4 {
  margin-bottom: 14px;
  font-size: 1rem;
}

.control-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 12px;
}

@media (max-width: 1180px) {
  .feeding-hero,
  .feeding-layout {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .feeding-stats,
  .control-grid {
    grid-template-columns: 1fr;
  }

  .feeding-map {
    height: 380px;
    border-radius: 20px;
  }
}
</style>
