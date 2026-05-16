<template>
  <div class="dashboard">
    <h2>欢迎回来，{{ userStore.realName || userStore.username }}</h2>
    <div class="date-info">{{ currentDate }}</div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6" v-for="card in statCards" :key="card.label">
        <div class="stat-card" :style="{ borderLeft: `4px solid ${card.color}` }">
          <div class="stat-value">{{ card.value }}</div>
          <div class="stat-label">{{ card.label }}</div>
          <el-icon :size="32" class="stat-icon" :color="card.color">
            <component :is="card.icon" />
          </el-icon>
        </div>
      </el-col>
    </el-row>

    <!-- 图表 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <div class="chart-card">
          <h3>项目状态</h3>
          <div ref="projectChartRef" style="height: 300px"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <h3>任务状态</h3>
          <div ref="taskChartRef" style="height: 300px"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 最近任务 -->
    <div class="chart-card">
      <h3>最近任务</h3>
      <el-table :data="recentTasks" stripe v-loading="loading" empty-text="暂无任务">
        <el-table-column prop="taskName" label="任务" min-width="200" />
        <el-table-column prop="projectName" label="项目" width="150" />
        <el-table-column prop="assigneeName" label="负责人" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="planEndDate" label="截止日期" width="120" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { useUserStore } from '@/store/user'
import { getStats } from '@/api/dashboard'
import { getTasks } from '@/api/task'
import * as echarts from 'echarts'
import { FolderOpened, VideoPlay, Warning, Document } from '@element-plus/icons-vue'

const userStore = useUserStore()
const loading = ref(false)
const recentTasks = ref([])
const projectChartRef = ref(null)
const taskChartRef = ref(null)

const statusType = (status) => {
  switch (status) {
    case 2: return 'success'
    case 1: return 'warning'
    case 3: return 'info'
    case 0: return 'danger'
    default: return 'info'
  }
}

const statusLabel = (status) => {
  switch (status) {
    case 2: return '已完成'
    case 1: return '进行中'
    case 3: return '已关闭'
    case 0: return '待办'
    case 4: return '已取消'
    default: return '未知'
  }
}

const currentDate = computed(() => {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
})

const statCards = reactive([
  { label: '项目总数', value: 0, color: '#409eff', icon: FolderOpened },
  { label: '进行中', value: 0, color: '#67c23a', icon: VideoPlay },
  { label: '未关闭缺陷', value: 0, color: '#f56c6c', icon: Warning },
  { label: '待处理需求', value: 0, color: '#e6a23c', icon: Document }
])

const taskChartData = ref([])

onMounted(async () => {
  loading.value = true
  try {
    const [statsRes, taskRes] = await Promise.all([
      getStats(),
      getTasks({ page: 1, pageSize: 5 })
    ])
    if (statsRes.data) {
      statCards[0].value = statsRes.data.totalProjects ?? 0
      statCards[1].value = statsRes.data.inProgressProjects ?? 0
      statCards[2].value = statsRes.data.openDefects ?? 0
      statCards[3].value = statsRes.data.pendingRequirements ?? 0
      taskChartData.value = statsRes.data.taskStatusChart ?? []
    }
    recentTasks.value = taskRes.data?.records ?? []
  } catch (e) {
    console.error('Dashboard data load failed:', e)
  }
  loading.value = false

  nextTick(() => {
    initProjectChart()
    initTaskChart()
  })
})

const initProjectChart = () => {
  if (!projectChartRef.value) return
  const total = statCards[0].value || 1
  const inProgress = statCards[1].value || 0
  const others = total - inProgress
  const chart = echarts.init(projectChartRef.value)
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: '5%' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { show: true, formatter: '{b}: {c}' },
      data: [
        { value: inProgress, name: '进行中', itemStyle: { color: '#67c23a' } },
        { value: others, name: '其他', itemStyle: { color: '#909399' } }
      ]
    }]
  })
}

const initTaskChart = () => {
  if (!taskChartRef.value) return
  const statusMap = { 0: '待办', 1: '进行中', 2: '已完成' }
  const colorMap = { 0: '#909399', 1: '#409eff', 2: '#67c23a' }
  const data = [0, 1, 2].map(s => {
    const found = taskChartData.value.find(d => d.status === s)
    return {
      value: found ? found.count : 0,
      itemStyle: { color: colorMap[s] }
    }
  })
  const chart = echarts.init(taskChartRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: ['待办', '进行中', '已完成'] },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      type: 'bar',
      barWidth: '40%',
      itemStyle: { borderRadius: [4, 4, 0, 0] },
      data
    }]
  })
}
</script>

<style scoped>
.dashboard h2 { margin-bottom: 8px; }
.date-info { color: #909399; font-size: 14px; margin-bottom: 24px; }
.stat-cards { margin-bottom: 20px; }
.stat-card { position: relative; background: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 1px 4px rgba(0,0,0,0.05); }
.stat-value { font-size: 32px; font-weight: 700; color: #303133; }
.stat-label { font-size: 14px; color: #909399; margin-top: 4px; }
.stat-icon { position: absolute; right: 20px; top: 20px; }
.chart-row { margin-bottom: 20px; }
.chart-card { background: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 1px 4px rgba(0,0,0,0.05); }
.chart-card h3 { margin-bottom: 16px; font-size: 16px; }
</style>
