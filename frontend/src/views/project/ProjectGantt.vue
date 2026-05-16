<template>
  <div class="project-gantt">
    <!-- 面包屑 -->
    <div class="breadcrumb">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/projects' }">项目列表</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: `/projects/${projectId}` }">{{ projectName || '项目详情' }}</el-breadcrumb-item>
        <el-breadcrumb-item>甘特图</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <!-- 头部 -->
    <div class="gantt-header">
      <h2>甘特图</h2>
      <div class="header-info">
        <el-tag v-if="projectName">{{ projectName }}</el-tag>
        <el-button size="small" @click="navigateBack">返回</el-button>
        <el-button size="small" type="primary" @click="fetchData" :loading="loading">刷新</el-button>
      </div>
    </div>

    <!-- 加载中 -->
    <div v-if="loading" class="loading-wrapper">
      <el-skeleton :rows="8" animated />
    </div>

    <!-- 图例 -->
    <div v-else-if="tasks.length > 0" class="gantt-legend">
      <span class="legend-item">
        <span class="legend-color" style="background: #909399"></span> 待处理
      </span>
      <span class="legend-item">
        <span class="legend-color" style="background: #409eff"></span> 进行中
      </span>
      <span class="legend-item">
        <span class="legend-color" style="background: #e6a23c"></span> 已暂停
      </span>
      <span class="legend-item">
        <span class="legend-color" style="background: #67c23a"></span> 已完成
      </span>
      <span class="legend-item">
        <span class="legend-color" style="background: #f56c6c"></span> 已取消
      </span>
    </div>

    <!-- 甘特图 -->
    <div v-if="!loading" class="gantt-container">
      <el-empty v-if="tasks.length === 0" description="暂无甘特图数据" />

      <template v-else>
        <div class="gantt-wrapper" ref="ganttWrapper">
          <!-- 左侧面板: 任务名称 -->
          <div class="gantt-left" :style="{ width: leftPanelWidth + 'px' }">
            <div class="gantt-left-header" :style="{ height: headerHeight + 'px' }">任务名称</div>
            <div
              v-for="(task, index) in tasks"
              :key="task.id"
              class="gantt-row-name"
              :class="{ 'row-even': index % 2 === 0 }"
              :style="{ height: rowHeight + 'px', lineHeight: rowHeight + 'px' }"
              :title="task.taskName"
            >
              <span class="task-name-text">{{ task.taskName }}</span>
            </div>
          </div>

          <!-- 可滚动右侧面板: 时间线 -->
          <div class="gantt-right-scroll" @scroll="syncScroll">
            <div class="gantt-right" :style="{ width: timelineWidth + 'px' }">
              <!-- 时间线头部 -->
              <div class="gantt-timeline-header" :style="{ height: headerHeight + 'px', lineHeight: headerHeight + 'px' }">
                <div
                  v-for="(day, idx) in dayColumns"
                  :key="idx"
                  class="gantt-day-header"
                  :class="{ 'is-weekend': day.isWeekend, 'is-month-start': day.isMonthStart }"
                  :style="{ width: dayWidth + 'px' }"
                >
                  <span v-if="day.isMonthStart" class="month-label">{{ day.monthLabel }}</span>
                  <span class="day-label">{{ day.dayLabel }}</span>
                </div>
              </div>

              <!-- 任务行与条形图 -->
              <div
                v-for="(task, index) in tasks"
                :key="task.id"
                class="gantt-row"
                :class="{ 'row-even': index % 2 === 0 }"
                :style="{ height: rowHeight + 'px' }"
              >
                <!-- 网格线 -->
                <div
                  v-for="(day, dIdx) in dayColumns"
                  :key="dIdx"
                  class="gantt-grid-cell"
                  :class="{ 'is-weekend': day.isWeekend }"
                  :style="{ width: dayWidth + 'px' }"
                />

                <!-- 任务条形图 -->
                <div
                  v-if="task.barLeft !== null && task.barWidth !== null"
                  class="gantt-task-bar"
                  :class="'status-' + (task.status ?? 0)"
                  :style="{
                    left: task.barLeft + 'px',
                    width: Math.max(task.barWidth, 4) + 'px',
                    height: (rowHeight - 8) + 'px',
                    top: '4px'
                  }"
                  :title="`${task.taskName} (${task.planStartDate || '?'} ~ ${task.planEndDate || '?'})`"
                >
                  <!-- 进度填充 -->
                  <div
                    v-if="task.progress > 0"
                    class="gantt-bar-progress"
                    :style="{ width: task.progress + '%' }"
                  />
                  <!-- 标签 -->
                  <span v-if="task.barWidth > 60" class="gantt-bar-label">{{ task.taskName }}</span>
                </div>
              </div>

              <!-- 今天标记 -->
              <div
                v-if="todayLeft !== null"
                class="today-marker"
                :style="{ left: todayLeft + 'px' }"
              >
                <div class="today-marker-line"></div>
                <div class="today-marker-label">今天</div>
              </div>
            </div>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProject } from '@/api/project'
import { getProjectTasks } from '@/api/task'

const route = useRoute()
const router = useRouter()
const projectId = computed(() => route.params.id)

const loading = ref(true)
const projectName = ref('')
const tasks = ref([])
const ganttWrapper = ref(null)

// 甘特图布局常量
const rowHeight = 36
const headerHeight = 48
const dayWidth = 32
const leftPanelWidth = 280
const paddingDays = 7 // 在第一个任务之前和最后一个任务之后的缓冲天数

// 计算的时间线范围
const minDate = ref(null)
const maxDate = ref(null)
const dayColumns = ref([])
const timelineWidth = ref(0)
const todayLeft = ref(null)

// 任务状态颜色
const statusColors = {
  0: '#909399', // 待处理
  1: '#409eff', // 进行中
  2: '#e6a23c', // 已暂停
  3: '#67c23a', // 已完成
  4: '#f56c6c'  // 已取消
}

const navigateBack = () => {
  router.push(`/projects/${projectId.value}`)
}

// 格式化日期为 YYYY-MM-DD
const toDateStr = (d) => {
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

// 解析日期字符串为本地时间
const parseDate = (str) => {
  if (!str) return null
  const d = new Date(str)
  return isNaN(d.getTime()) ? null : d
}

// 两个日期之间的天数
const daysBetween = (start, end) => {
  const diff = end.getTime() - start.getTime()
  return Math.round(diff / (1000 * 60 * 60 * 24))
}

// 检查日期是否为周末
const isWeekend = (d) => {
  const day = d.getDay()
  return day === 0 || day === 6
}

// 月份名称
const monthNames = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']

const buildTimeline = () => {
  if (!minDate.value || !maxDate.value) return

  const start = new Date(minDate.value)
  const end = new Date(maxDate.value)
  const totalDays = daysBetween(start, end) + 1

  const columns = []
  for (let i = 0; i < totalDays; i++) {
    const date = new Date(start)
    date.setDate(date.getDate() + i)
    columns.push({
      date,
      dayLabel: date.getDate(),
      monthLabel: date.getDate() === 1 ? monthNames[date.getMonth()] : '',
      isWeekend: isWeekend(date),
      isMonthStart: date.getDate() === 1
    })
  }
  dayColumns.value = columns
  timelineWidth.value = totalDays * dayWidth

  // 计算今天标记的位置
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  const todayDate = new Date(start)
  todayDate.setHours(0, 0, 0, 0)
  if (today >= todayDate && today <= end) {
    const daysFromStart = daysBetween(todayDate, today)
    todayLeft.value = daysFromStart * dayWidth + dayWidth / 2
  } else {
    todayLeft.value = null
  }
}

const buildTaskBars = () => {
  if (!minDate.value || tasks.value.length === 0) return

  const start = new Date(minDate.value)
  start.setHours(0, 0, 0, 0)

  tasks.value.forEach((task) => {
    const planStart = parseDate(task.planStartDate)
    const planEnd = parseDate(task.planEndDate)

    if (planStart && planEnd) {
      const offsetStart = daysBetween(start, planStart)
      const duration = daysBetween(planStart, planEnd) + 1
      task.barLeft = offsetStart * dayWidth
      task.barWidth = duration * dayWidth
    } else {
      task.barLeft = null
      task.barWidth = null
    }
  })
}

const fetchData = async () => {
  loading.value = true
  try {
    // 获取项目名称
    const projRes = await getProject(projectId.value)
    projectName.value = projRes.data.projectName || ''

    // 获取任务
    const taskRes = await getProjectTasks(projectId.value)
    const rawTasks = taskRes.data.rows || taskRes.data.list || taskRes.data || []

    // 按WBS顺序排序任务（如有wbs字段则使用，否则按id）
    tasks.value = (Array.isArray(rawTasks) ? rawTasks : []).sort((a, b) => {
      if (a.wbs && b.wbs) return a.wbs.localeCompare(b.wbs)
      return (a.id || 0) - (b.id || 0)
    })

    // 计算日期范围
    let earliest = null
    let latest = null
    const today = new Date()
    today.setHours(0, 0, 0, 0)

    tasks.value.forEach((task) => {
      const start = parseDate(task.planStartDate)
      const end = parseDate(task.planEndDate)
      if (start && (!earliest || start < earliest)) earliest = new Date(start)
      if (end && (!latest || end > latest)) latest = new Date(end)
    })

    // 如果没有任务有日期，回退到今天
    if (!earliest) earliest = new Date(today)
    if (!latest) latest = new Date(today)

    // 添加缓冲
    earliest.setDate(earliest.getDate() - paddingDays)
    latest.setDate(latest.getDate() + paddingDays)

    minDate.value = earliest
    maxDate.value = latest

    // 构建时间线和条形图
    buildTimeline()
    buildTaskBars()
  } catch (err) {
    ElMessage.error(err.message || '加载甘特图数据失败')
  } finally {
    loading.value = false
  }
}

// 同步右侧面板的水平滚动
const syncScroll = (e) => {
  // 无需同步其他内容 —— 自然滚动即可
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.project-gantt {
  padding: 20px;
  height: calc(100vh - 100px);
  display: flex;
  flex-direction: column;
}

.breadcrumb {
  margin-bottom: 16px;
  flex-shrink: 0;
}

.gantt-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  flex-shrink: 0;
}

.gantt-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
}

.header-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.loading-wrapper {
  padding: 40px;
}

.gantt-legend {
  display: flex;
  gap: 20px;
  margin-bottom: 12px;
  padding: 8px 16px;
  background: #fff;
  border: 1px solid var(--el-border-color-light);
  border-radius: 4px;
  flex-shrink: 0;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.legend-color {
  display: inline-block;
  width: 14px;
  height: 14px;
  border-radius: 3px;
}

.gantt-container {
  flex: 1;
  overflow: hidden;
}

.gantt-wrapper {
  display: flex;
  border: 1px solid var(--el-border-color-light);
  border-radius: 4px;
  background: #fff;
  height: 100%;
  overflow: hidden;
}

/* 左侧面板 */
.gantt-left {
  flex-shrink: 0;
  border-right: 2px solid var(--el-border-color);
  overflow: hidden;
}

.gantt-left-header {
  display: flex;
  align-items: center;
  padding: 0 12px;
  font-weight: 600;
  font-size: 13px;
  color: var(--el-text-color-primary);
  background: #f5f7fa;
  border-bottom: 1px solid var(--el-border-color-light);
  white-space: nowrap;
}

.gantt-row-name {
  display: flex;
  align-items: center;
  padding: 0 10px;
  font-size: 12px;
  border-bottom: 1px solid var(--el-border-color-light);
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.task-name-text {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 带滚动的右侧面板 */
.gantt-right-scroll {
  flex: 1;
  overflow-x: auto;
  overflow-y: hidden;
}

.gantt-right {
  position: relative;
  min-height: 100%;
}

/* 时间线头部 */
.gantt-timeline-header {
  display: flex;
  background: #f5f7fa;
  border-bottom: 1px solid var(--el-border-color-light);
  position: sticky;
  top: 0;
  z-index: 2;
}

.gantt-day-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  color: var(--el-text-color-secondary);
  border-right: 1px solid var(--el-border-color-light);
  position: relative;
}

.gantt-day-header.is-weekend {
  background: #fafafa;
}

.gantt-day-header.is-month-start {
  border-left: 2px solid var(--el-border-color);
}

.month-label {
  font-size: 10px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  position: absolute;
  top: 2px;
}

.day-label {
  margin-top: 10px;
}

/* 任务行 */
.gantt-row {
  position: relative;
  display: flex;
  border-bottom: 1px solid var(--el-border-color-light);
}

.gantt-row.row-even {
  background: #fafafa;
}

.gantt-row-name.row-even {
  background: #fafafa;
}

.gantt-grid-cell {
  flex-shrink: 0;
  border-right: 1px solid var(--el-border-color-light);
}

.gantt-grid-cell.is-weekend {
  background: rgba(0, 0, 0, 0.02);
}

/* 任务条形图 */
.gantt-task-bar {
  position: absolute;
  border-radius: 4px;
  cursor: pointer;
  overflow: hidden;
  z-index: 1;
  transition: opacity 0.2s;
  display: flex;
  align-items: center;
}

.gantt-task-bar:hover {
  opacity: 0.85;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.gantt-task-bar.status-0 { background: #909399; }
.gantt-task-bar.status-1 { background: #409eff; }
.gantt-task-bar.status-2 { background: #e6a23c; }
.gantt-task-bar.status-3 { background: #67c23a; }
.gantt-task-bar.status-4 { background: #f56c6c; }

.gantt-bar-progress {
  position: absolute;
  left: 0;
  top: 0;
  height: 100%;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 4px 0 0 4px;
}

.gantt-bar-label {
  position: relative;
  z-index: 1;
  color: #fff;
  font-size: 11px;
  padding: 0 6px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 28px;
}

/* 今天标记 */
.today-marker {
  position: absolute;
  top: 0;
  height: 100%;
  z-index: 3;
  pointer-events: none;
}

.today-marker-line {
  width: 2px;
  height: 100%;
  background: #f56c6c;
  margin: 0 auto;
}

.today-marker-label {
  position: absolute;
  top: -2px;
  left: 50%;
  transform: translateX(-50%);
  background: #f56c6c;
  color: #fff;
  font-size: 10px;
  padding: 1px 6px;
  border-radius: 3px;
  white-space: nowrap;
}
</style>
