<template>
  <div class="catalog-page">
    <section class="page-card catalog-hero">
      <div class="catalog-copy">
        <span class="page-kicker">Cat Atlas</span>
        <h2>校园猫咪档案</h2>
        <p>
          用更直观的方式浏览校园内已建档猫咪，快速查看状态、性别、位置，并进入详情页继续追踪记录与互动。
        </p>
      </div>

      <div class="catalog-overview">
        <article class="overview-card">
          <span>档案总数</span>
          <strong>{{ total }}</strong>
          <small>当前检索条件下的总条目</small>
        </article>
        <article class="overview-card">
          <span>当前页数量</span>
          <strong>{{ currentCount }}</strong>
          <small>本页已加载猫咪数量</small>
        </article>
        <article class="overview-card">
          <span>正常状态</span>
          <strong>{{ statusSummary.NORMAL }}</strong>
          <small>当前页统计</small>
        </article>
        <article class="overview-card">
          <span>已救助 / 已领养</span>
          <strong>{{ statusSummary.RESCUED + statusSummary.ADOPTED }}</strong>
          <small>当前页统计</small>
        </article>
      </div>
    </section>

    <section class="page-card">
      <div class="panel-head">
        <div>
          <span class="panel-kicker">Filter Cats</span>
          <h3>按状态和位置筛选</h3>
        </div>
        <el-button @click="resetFilters">重置筛选</el-button>
      </div>

      <el-form :inline="true" :model="filters" class="inline-form">
        <el-form-item label="状态">
          <el-select v-model="filters.status" clearable placeholder="全部状态" style="width: 180px">
            <el-option label="正常" value="NORMAL" />
            <el-option label="已救助" value="RESCUED" />
            <el-option label="已领养" value="ADOPTED" />
          </el-select>
        </el-form-item>
        <el-form-item label="位置关键词">
          <el-input v-model="filters.location" placeholder="例如：宿舍区 / 图书馆附近" style="width: 240px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">查询档案</el-button>
        </el-form-item>
      </el-form>
    </section>

    <section v-if="cats.length" class="catalog-grid">
      <article
        v-for="cat in cats"
        :key="cat.id"
        class="cat-card"
        role="button"
        tabindex="0"
        @click="goDetail(cat)"
        @keyup.enter="goDetail(cat)"
      >
        <div class="cat-card-head">
          <div class="cat-avatar">{{ (cat.name || '猫').slice(0, 1) }}</div>
          <div class="cat-identity">
            <span class="cat-code">CAT {{ cat.id }}</span>
            <h3>{{ cat.name || `未命名猫咪 ${cat.id}` }}</h3>
          </div>
          <span class="status-pill" :class="statusToneClass(cat.status)">{{ formatStatus(cat.status) }}</span>
        </div>

        <div class="cat-meta-grid">
          <div class="meta-item">
            <span>性别</span>
            <strong>{{ formatGender(cat.gender) }}</strong>
          </div>
          <div class="meta-item">
            <span>位置</span>
            <strong>{{ cat.location || '待补充' }}</strong>
          </div>
        </div>

        <div class="cat-card-foot">
          <p>{{ describeCat(cat) }}</p>
          <span class="card-link">查看详情</span>
        </div>
      </article>
    </section>

    <section v-else class="page-card">
      <el-empty description="没有找到符合条件的猫咪档案" />
    </section>

    <div class="page-card pagination-card">
      <el-pagination
        :current-page="page"
        :page-size="size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { listCats } from '../api/cats';

const router = useRouter();
const cats = ref([]);
const page = ref(1);
const size = ref(10);
const total = ref(0);

const filters = reactive({
  status: '',
  location: ''
});

const statusMap = {
  NORMAL: '正常',
  RESCUED: '已救助',
  ADOPTED: '已领养'
};

const genderMap = {
  MALE: '公',
  FEMALE: '母'
};

const currentCount = computed(() => cats.value.length);
const statusSummary = computed(() =>
  cats.value.reduce(
    (summary, cat) => {
      const key = cat.status || 'UNKNOWN';
      if (!summary[key]) {
        summary[key] = 0;
      }
      summary[key] += 1;
      return summary;
    },
    { NORMAL: 0, RESCUED: 0, ADOPTED: 0, UNKNOWN: 0 }
  )
);

const loadCats = async () => {
  const data = await listCats({
    page: page.value - 1,
    size: size.value,
    status: filters.status || undefined,
    location: filters.location || undefined
  });
  cats.value = data.content || [];
  total.value = data.totalElements || 0;
};

const search = async () => {
  page.value = 1;
  await loadCats();
};

const resetFilters = async () => {
  filters.status = '';
  filters.location = '';
  page.value = 1;
  await loadCats();
};

const handlePageChange = (val) => {
  page.value = val;
  loadCats();
};

const goDetail = (row) => {
  router.push(`/cats/${row.id}`);
};

const formatStatus = (status) => statusMap[status] || '状态待定';
const formatGender = (gender) => genderMap[gender] || '未标注';

const statusToneClass = (status) => {
  if (status === 'NORMAL') return 'status-normal';
  if (status === 'RESCUED') return 'status-rescued';
  if (status === 'ADOPTED') return 'status-adopted';
  return 'status-unknown';
};

const describeCat = (cat) => {
  const fragments = [];
  fragments.push(`状态：${formatStatus(cat.status)}`);
  fragments.push(`性别：${formatGender(cat.gender)}`);
  fragments.push(`位置：${cat.location || '待补充'}`);
  return fragments.join(' · ');
};

onMounted(loadCats);
</script>

<style scoped>
.catalog-page {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.catalog-hero {
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(320px, 520px);
  gap: 22px;
}

.catalog-copy h2 {
  margin-top: 12px;
  font-size: clamp(1.8rem, 1.55rem + 0.8vw, 2.5rem);
}

.catalog-copy p {
  margin-top: 14px;
  max-width: 620px;
  color: #6f6155;
}

.catalog-overview {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.overview-card {
  padding: 18px;
  border-radius: 22px;
  border: 1px solid rgba(79, 59, 45, 0.08);
  background: rgba(255, 255, 255, 0.62);
}

.overview-card span,
.overview-card small {
  display: block;
}

.overview-card span {
  color: #7c6757;
  font-weight: 600;
}

.overview-card strong {
  display: block;
  margin-top: 10px;
  font-size: 2rem;
  font-family: "STZhongsong", "Songti SC", "Noto Serif SC", serif;
}

.overview-card small {
  margin-top: 8px;
  color: #867264;
}

.catalog-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 18px;
}

.cat-card {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 18px;
  min-height: 244px;
  padding: 24px;
  border-radius: 28px;
  border: 1px solid rgba(79, 59, 45, 0.08);
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.86), rgba(255, 249, 243, 0.76));
  box-shadow: 0 22px 52px rgba(79, 59, 45, 0.08);
  cursor: pointer;
  transition:
    transform 0.22s ease,
    box-shadow 0.22s ease,
    border-color 0.22s ease;
}

.cat-card:hover,
.cat-card:focus-visible {
  transform: translateY(-4px);
  box-shadow: 0 28px 56px rgba(79, 59, 45, 0.13);
  border-color: rgba(196, 104, 59, 0.26);
  outline: none;
}

.cat-card-head {
  display: grid;
  grid-template-columns: 56px minmax(0, 1fr) auto;
  gap: 14px;
  align-items: center;
}

.cat-avatar {
  display: grid;
  place-items: center;
  width: 56px;
  height: 56px;
  border-radius: 22px;
  background: linear-gradient(145deg, #f1cfb2, #d88b5f);
  color: #4a3123;
  font-size: 1.2rem;
  font-weight: 700;
}

.cat-code {
  display: inline-flex;
  align-items: center;
  height: 28px;
  padding: 0 10px;
  border-radius: 999px;
  background: rgba(53, 93, 80, 0.08);
  color: #2e5649;
  font-size: 0.74rem;
  font-weight: 700;
  letter-spacing: 0.06em;
}

.cat-identity h3 {
  margin-top: 10px;
  font-size: 1.18rem;
}

.status-pill {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 34px;
  padding: 0 14px;
  border-radius: 999px;
  font-size: 0.82rem;
  font-weight: 700;
  white-space: nowrap;
}

.status-normal {
  background: rgba(53, 93, 80, 0.12);
  color: #2f5d50;
}

.status-rescued {
  background: rgba(196, 104, 59, 0.14);
  color: #a14c2f;
}

.status-adopted {
  background: rgba(82, 105, 146, 0.12);
  color: #4c6289;
}

.status-unknown {
  background: rgba(116, 96, 79, 0.12);
  color: #705e50;
}

.cat-meta-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.meta-item {
  padding: 14px;
  border-radius: 20px;
  background: rgba(245, 238, 230, 0.72);
}

.meta-item span {
  display: block;
  color: #8a7463;
  font-size: 0.82rem;
}

.meta-item strong {
  display: block;
  margin-top: 8px;
  font-size: 1rem;
}

.cat-card-foot {
  margin-top: auto;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 12px;
}

.cat-card-foot p {
  color: #6b5d52;
  font-size: 0.92rem;
}

.card-link {
  color: #a14c2f;
  font-weight: 700;
  white-space: nowrap;
}

.pagination-card {
  padding-top: 10px;
  padding-bottom: 10px;
}

@media (max-width: 1080px) {
  .catalog-hero {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .catalog-overview,
  .cat-meta-grid {
    grid-template-columns: 1fr;
  }

  .cat-card-head {
    grid-template-columns: 56px minmax(0, 1fr);
  }

  .status-pill {
    grid-column: 1 / -1;
    width: fit-content;
  }
}
</style>
