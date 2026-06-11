<template>
  <div class="dashboard-page">
    <section class="page-card dashboard-hero">
      <div class="hero-copy">
        <span class="page-kicker">Care Observatory</span>
        <h2>校园流浪猫关怀总览</h2>
        <p>
          把猫咪档案、投喂协作、救助进度和领养审核汇总在一个视图里，方便老师、志愿者和管理端快速判断系统运行状态。
        </p>
      </div>
      <div class="hero-note">
        <span class="hero-label">同接口 · 新界面</span>
        <p>数据依然来自原有后端接口，这次改造只重塑展示方式、信息层级和视觉氛围。</p>
      </div>
    </section>

    <section class="metric-grid">
      <article v-for="item in metricCards" :key="item.label" class="metric-card" :class="`metric-${item.tone}`">
        <span>{{ item.label }}</span>
        <strong>{{ item.value }}</strong>
        <small>{{ item.caption }}</small>
      </article>
    </section>

    <section class="chart-grid">
      <div class="page-card chart-card">
        <div class="panel-head">
          <div>
            <span class="panel-kicker">Cats</span>
            <h3>猫咪状态分布</h3>
          </div>
          <span class="panel-note">档案维度</span>
        </div>
        <div ref="catsChartRef" class="chart-box"></div>
      </div>

      <div class="page-card chart-card">
        <div class="panel-head">
          <div>
            <span class="panel-kicker">Feeding</span>
            <h3>投喂任务进度</h3>
          </div>
          <span class="panel-note">执行维度</span>
        </div>
        <div ref="feedingChartRef" class="chart-box"></div>
      </div>

      <div class="page-card chart-card">
        <div class="panel-head">
          <div>
            <span class="panel-kicker">Rescue</span>
            <h3>健康救助任务</h3>
          </div>
          <span class="panel-note">救助维度</span>
        </div>
        <div ref="rescueChartRef" class="chart-box"></div>
      </div>

      <div class="page-card chart-card">
        <div class="panel-head">
          <div>
            <span class="panel-kicker">Adoption</span>
            <h3>领养审核结果</h3>
          </div>
          <span class="panel-note">审核维度</span>
        </div>
        <div ref="adoptionChartRef" class="chart-box"></div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, onUnmounted, reactive, ref } from 'vue';
import { init, use } from 'echarts/core';
import { PieChart, BarChart, LineChart } from 'echarts/charts';
import { CanvasRenderer } from 'echarts/renderers';
import { TooltipComponent, LegendComponent, GridComponent } from 'echarts/components';
import {
  getDashboardAdoption,
  getDashboardCats,
  getDashboardFeeding,
  getDashboardRescue
} from '../api/dashboard';

use([PieChart, BarChart, LineChart, CanvasRenderer, TooltipComponent, LegendComponent, GridComponent]);

const catsChartRef = ref(null);
const feedingChartRef = ref(null);
const rescueChartRef = ref(null);
const adoptionChartRef = ref(null);

const cats = reactive({
  totalCats: 0,
  normalCats: 0,
  rescuedCats: 0,
  adoptedCats: 0,
  pendingReports: 0
});

const feeding = reactive({
  pointCount: 0,
  taskPending: 0,
  taskClaimed: 0,
  taskCompleted: 0,
  recordCount: 0,
  lowStockCount: 0
});

const rescue = reactive({
  taskPending: 0,
  taskInProgress: 0,
  taskCompleted: 0,
  rescueRecordCount: 0,
  medicalRecordCount: 0,
  totalExpense: 0
});

const adoption = reactive({
  postPublished: 0,
  postClosed: 0,
  applicationPending: 0,
  applicationApproved: 0,
  applicationRejected: 0,
  reviewCount: 0
});

const metricCards = computed(() => [
  {
    label: '猫咪档案总数',
    value: cats.totalCats,
    caption: `${cats.pendingReports} 条待处理上报`,
    tone: 'amber'
  },
  {
    label: '投喂点位',
    value: feeding.pointCount,
    caption: `${feeding.taskCompleted} 个任务已完成`,
    tone: 'sage'
  },
  {
    label: '累计救助费用',
    value: `¥ ${Number(rescue.totalExpense || 0).toLocaleString('zh-CN')}`,
    caption: `${rescue.rescueRecordCount} 条救助记录`,
    tone: 'clay'
  },
  {
    label: '领养审核数',
    value: adoption.reviewCount,
    caption: `${adoption.applicationApproved} 条已通过`,
    tone: 'ink'
  }
]);

const chartStyle = {
  axisColor: '#8a7463',
  splitColor: 'rgba(79, 59, 45, 0.08)'
};

let catsChart;
let feedingChart;
let rescueChart;
let adoptionChart;

const buildBarOption = (categories, values, color) => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 24, right: 12, top: 18, bottom: 18, containLabel: true },
  xAxis: {
    type: 'category',
    data: categories,
    axisLine: { lineStyle: { color: chartStyle.axisColor } },
    axisLabel: { color: chartStyle.axisColor }
  },
  yAxis: {
    type: 'value',
    splitLine: { lineStyle: { color: chartStyle.splitColor } },
    axisLabel: { color: chartStyle.axisColor }
  },
  series: [
    {
      type: 'bar',
      data: values,
      barWidth: 24,
      itemStyle: {
        color,
        borderRadius: [12, 12, 4, 4]
      }
    }
  ]
});

const buildLineOption = (categories, values, color) => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 24, right: 12, top: 18, bottom: 18, containLabel: true },
  xAxis: {
    type: 'category',
    data: categories,
    axisLine: { lineStyle: { color: chartStyle.axisColor } },
    axisLabel: { color: chartStyle.axisColor }
  },
  yAxis: {
    type: 'value',
    splitLine: { lineStyle: { color: chartStyle.splitColor } },
    axisLabel: { color: chartStyle.axisColor }
  },
  series: [
    {
      type: 'line',
      smooth: true,
      symbolSize: 8,
      data: values,
      lineStyle: { width: 4, color },
      itemStyle: { color },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: `${color}66` },
            { offset: 1, color: `${color}08` }
          ]
        }
      }
    }
  ]
});

const buildPieOption = () => ({
  tooltip: { trigger: 'item' },
  legend: {
    bottom: 0,
    icon: 'circle',
    textStyle: { color: chartStyle.axisColor }
  },
  series: [
    {
      type: 'pie',
      radius: ['44%', '72%'],
      center: ['50%', '44%'],
      itemStyle: {
        borderRadius: 12,
        borderColor: '#fff',
        borderWidth: 4
      },
      label: {
        color: chartStyle.axisColor,
        formatter: '{b}\n{c}'
      },
      data: [
        { value: cats.normalCats, name: '正常', itemStyle: { color: '#355d50' } },
        { value: cats.rescuedCats, name: '已救助', itemStyle: { color: '#c4683b' } },
        { value: cats.adoptedCats, name: '已领养', itemStyle: { color: '#60789f' } }
      ]
    }
  ]
});

const initChart = (target) =>
  init(target, null, {
    renderer: 'canvas'
  });

const renderCharts = () => {
  if (!catsChartRef.value || !feedingChartRef.value || !rescueChartRef.value || !adoptionChartRef.value) {
    return;
  }

  catsChart = initChart(catsChartRef.value);
  feedingChart = initChart(feedingChartRef.value);
  rescueChart = initChart(rescueChartRef.value);
  adoptionChart = initChart(adoptionChartRef.value);

  catsChart.setOption(buildPieOption());
  feedingChart.setOption(
    buildBarOption(['待认领', '已认领', '已完成'], [feeding.taskPending, feeding.taskClaimed, feeding.taskCompleted], '#c4683b')
  );
  rescueChart.setOption(
    buildLineOption(['待处理', '处理中', '已完成'], [rescue.taskPending, rescue.taskInProgress, rescue.taskCompleted], '#355d50')
  );
  adoptionChart.setOption(
    buildBarOption(['待审核', '已通过', '已拒绝'], [adoption.applicationPending, adoption.applicationApproved, adoption.applicationRejected], '#60789f')
  );
};

const handleResize = () => {
  catsChart?.resize();
  feedingChart?.resize();
  rescueChart?.resize();
  adoptionChart?.resize();
};

const disposeCharts = () => {
  catsChart?.dispose();
  feedingChart?.dispose();
  rescueChart?.dispose();
  adoptionChart?.dispose();
  catsChart = null;
  feedingChart = null;
  rescueChart = null;
  adoptionChart = null;
};

const loadDashboard = async () => {
  const [catsData, feedingData, rescueData, adoptionData] = await Promise.all([
    getDashboardCats(),
    getDashboardFeeding(),
    getDashboardRescue(),
    getDashboardAdoption()
  ]);

  Object.assign(cats, catsData || {});
  Object.assign(feeding, feedingData || {});
  Object.assign(rescue, rescueData || {});
  Object.assign(adoption, adoptionData || {});

  await nextTick();
  disposeCharts();
  renderCharts();
};

onMounted(async () => {
  await loadDashboard();
  window.addEventListener('resize', handleResize);
});

onUnmounted(() => {
  window.removeEventListener('resize', handleResize);
  disposeCharts();
});
</script>

<style scoped>
.dashboard-page {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.dashboard-hero {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) 320px;
  gap: 20px;
  align-items: center;
}

.hero-copy h2 {
  margin-top: 12px;
  font-size: clamp(1.8rem, 1.55rem + 0.8vw, 2.5rem);
}

.hero-copy p {
  margin-top: 14px;
  color: #6f6155;
}

.hero-note {
  padding: 20px;
  border-radius: 24px;
  background: rgba(53, 93, 80, 0.08);
  color: #244538;
}

.hero-label {
  display: inline-flex;
  align-items: center;
  min-height: 32px;
  padding: 0 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.68);
  font-size: 0.78rem;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.hero-note p {
  margin-top: 12px;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
}

.metric-card {
  padding: 22px;
  border-radius: 28px;
  border: 1px solid rgba(79, 59, 45, 0.08);
  background: rgba(255, 255, 255, 0.72);
  box-shadow: 0 22px 48px rgba(79, 59, 45, 0.08);
}

.metric-card span,
.metric-card small {
  display: block;
}

.metric-card span {
  color: #7c6757;
  font-weight: 700;
}

.metric-card strong {
  display: block;
  margin-top: 12px;
  font-size: 1.95rem;
  line-height: 1.2;
}

.metric-card small {
  margin-top: 8px;
  color: #877363;
}

.metric-amber {
  background: linear-gradient(180deg, rgba(255, 247, 240, 0.92), rgba(255, 255, 255, 0.72));
}

.metric-sage {
  background: linear-gradient(180deg, rgba(240, 247, 243, 0.92), rgba(255, 255, 255, 0.72));
}

.metric-clay {
  background: linear-gradient(180deg, rgba(250, 244, 240, 0.92), rgba(255, 255, 255, 0.72));
}

.metric-ink {
  background: linear-gradient(180deg, rgba(242, 245, 250, 0.92), rgba(255, 255, 255, 0.72));
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.chart-card {
  padding-bottom: 20px;
}

.chart-box {
  height: 320px;
}

@media (max-width: 1080px) {
  .dashboard-hero,
  .metric-grid,
  .chart-grid {
    grid-template-columns: 1fr;
  }
}
</style>
