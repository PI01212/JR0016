<template>
  <div class="dashboard-container">
    <!-- 1. 顶部概览卡片 -->
    <el-row :gutter="20" class="overview-cards">
      <el-col :span="6" v-for="(item, index) in overviewData" :key="index">
        <el-card shadow="hover" class="stat-card">
          <div class="card-content">
            <div class="icon-box" :style="{ backgroundColor: item.color + '20' }">
              <el-icon :size="24" :color="item.color"><component :is="item.icon" /></el-icon>
            </div>
            <div class="text-info">
              <div class="label">{{ item.label }}</div>
              <div class="value">{{ item.value }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 2. 图表区域 -->
    <el-row :gutter="20" class="chart-row">
      <!-- 左侧：三个饼图 -->
      <el-col :span="8" class="chart-col">
        <el-card shadow="always">
          <template #header><span>📚 资料状态分布</span></template>
          <div ref="materialsChartRef" class="echart-instance"></div>
        </el-card>
      </el-col>
      
      <el-col :span="8" class="chart-col">
        <el-card shadow="always">
          <template #header><span>📅 学习计划状态</span></template>
          <div ref="planChartRef" class="echart-instance"></div>
        </el-card>
      </el-col>

      <el-col :span="8" class="chart-col">
        <el-card shadow="always">
          <template #header><span>❓ 问题状态分布</span></template>
          <div ref="questionChartRef" class="echart-instance"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <!-- 右侧下方：两个柱状图 -->
      <el-col :span="16">
        <el-card shadow="always">
          <template #header><span>📈 近7天学习活跃度趋势</span></template>
          <div ref="trendChartRef" class="echart-instance-large"></div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card shadow="always">
          <template #header><span>⭐ 用户评分分布</span></template>
          <div ref="scoreChartRef" class="echart-instance-large"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue';
import * as echarts from 'echarts';
import axios from 'axios';
import { Document, Calendar, QuestionFilled, Timer } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';

// ================= 配置区 =================
// 🔴 设置为 false 以连接真实后端接口
const USE_MOCK_DATA = true; 
const API_URL = '/stats/dashboard'; 

// ================= 响应式数据 =================
const overviewData = ref([
  { label: '学习资料总数', value: 0, icon: 'Document', color: '#409EFF' },
  { label: '学习计划总数', value: 0, icon: 'Calendar', color: '#67C23A' },
  { label: '累计学习时长', value: '0 分钟', icon: 'Timer', color: '#E6A23C' },
  { label: '平均评分', value: '0.0', icon: 'QuestionFilled', color: '#F56C6C' },
]);

// Chart Refs
const materialsChartRef = ref(null);
const planChartRef = ref(null);
const questionChartRef = ref(null);
const trendChartRef = ref(null);
const scoreChartRef = ref(null);

let charts = []; // 存储图表实例以便销毁和重绘

// ================= 方法定义 =================

/**
 * 初始化饼图 (通用)
 */
const initPieChart = (dom, title, data) => {
  if (!dom) return;
  const chart = echarts.init(dom);
  const option = {
    tooltip: { trigger: 'item' },
    legend: { top: '5%', left: 'center' },
    series: [
      {
        name: title,
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: false, position: 'center' },
        emphasis: {
          label: { show: true, fontSize: 20, fontWeight: 'bold' }
        },
        data: data.map((item, index) => ({
          value: item.value,
          name: item.name,
          itemStyle: { color: getColorByIndex(index) }
        }))
      }
    ]
  };
  chart.setOption(option);
  charts.push(chart);
};

/**
 * 初始化柱状图 (通用)
 */
const initBarChart = (dom, title, categories, values, isLarge = false) => {
  if (!dom) return;
  const chart = echarts.init(dom);
  const option = {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: categories,
      axisLabel: { rotate: isLarge ? 0 : 45, interval: 0 }
    },
    yAxis: { type: 'value' },
    series: [
      {
        name: title,
        type: 'bar',
        barWidth: '60%',
        data: values,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#83bff6' },
            { offset: 0.5, color: '#188df0' },
            { offset: 1, color: '#188df0' }
          ])
        },
        showBackground: true,
        backgroundStyle: { color: 'rgba(180, 180, 180, 0.2)' }
      }
    ]
  };
  chart.setOption(option);
  charts.push(chart);
};

// 简单的颜色生成器
const getColorByIndex = (index) => {
  const colors = ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de', '#3ba272'];
  return colors[index % colors.length];
};

/**
 * 获取数据并渲染
 */
const fetchDataAndRender = async () => {
  let data;

  if (USE_MOCK_DATA) {
    // --- 模拟数据 (演示用) ---
    await new Promise(r => setTimeout(r, 500)); // 模拟网络延迟
    data = {
      totalMaterials: 128,
      totalPlans: 45,
      totalStudyMinutes: 3240,
      avgFeedbackScore: 4.6,
      materialsStatusChart: {
        categories: ['已上架', '未上架/审核中'],
        values: [100, 28]
      },
      planStatusChart: {
        categories: ['学习中', '已完成', '已放弃'],
        values: [20, 15, 10]
      },
      questionStatusChart: {
        categories: ['待审核', '已上架', '已下架'],
        values: [5, 30, 2]
      },
      studyTrendChart: {
        categories: ['03-07', '03-08', '03-09', '03-10', '03-11', '03-12', '03-13'],
        values: [12, 15, 8, 22, 18, 25, 30]
      },
      scoreDistributionChart: {
        categories: ['1星', '2星', '3星', '4星', '5星'],
        values: [1, 2, 5, 15, 40]
      }
    };
  } else {
    // --- 真实请求 ---
    try {
      const res = await axios.get(API_URL);
      // 假设后端返回结构是 { code: 200, data: { ... } }
      data = res.data.code === 200 ? res.data.data : null;
      if (!data) throw new Error('数据格式错误');
    } catch (error) {
      ElMessage.error('获取统计数据的失败：' + error.message);
      return;
    }
  }

  // 1. 更新顶部卡片
  overviewData.value = [
    { label: '学习资料总数', value: data.totalMaterials, icon: 'Document', color: '#409EFF' },
    { label: '学习计划总数', value: data.totalPlans, icon: 'Calendar', color: '#67C23A' },
    { label: '累计学习时长', value: `${data.totalStudyMinutes} 分钟`, icon: 'Timer', color: '#E6A23C' },
    { label: '平均评分', value: data.avgFeedbackScore.toFixed(1), icon: 'QuestionFilled', color: '#F56C6C' },
  ];

  // 2. 渲染图表
  // 清除旧图表防止内存泄漏
  charts.forEach(c => c.dispose());
  charts = [];

  // 扇形图
  const matData = data.materialsStatusChart.categories.map((name, i) => ({ name, value: data.materialsStatusChart.values[i] }));
  initPieChart(materialsChartRef.value, '资料状态', matData);

  const planData = data.planStatusChart.categories.map((name, i) => ({ name, value: data.planStatusChart.values[i] }));
  initPieChart(planChartRef.value, '计划状态', planData);

  const quesData = data.questionStatusChart.categories.map((name, i) => ({ name, value: data.questionStatusChart.values[i] }));
  initPieChart(questionChartRef.value, '问题状态', quesData);

  // 柱状图
  initBarChart(trendChartRef.value, '学习记录数', data.studyTrendChart.categories, data.studyTrendChart.values, true);
  initBarChart(scoreChartRef.value, '评价数量', data.scoreDistributionChart.categories, data.scoreDistributionChart.values, true);
};

// ================= 生命周期与事件 =================

onMounted(() => {
  fetchDataAndRender();
  
  // 监听窗口大小变化，自适应重绘
  window.addEventListener('resize', handleResize);
});

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize);
  charts.forEach(c => c.dispose());
});

const handleResize = () => {
  charts.forEach(c => c.resize());
};
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.overview-cards {
  margin-bottom: 20px;
}

.stat-card {
  height: 100%;
  border-radius: 8px;
}

.card-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.icon-box {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.text-info {
  text-align: right;
}

.text-info .label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 5px;
}

.text-info .value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.chart-row {
  margin-bottom: 20px;
}

.echart-instance {
  height: 300px;
  width: 100%;
}

.echart-instance-large {
  height: 350px;
  width: 100%;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .chart-col {
    margin-bottom: 20px;
  }
}
</style>