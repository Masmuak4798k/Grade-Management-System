<template>
  <div>
    <div class="stat-grid">
      <div v-for="item in cards" :key="item.label" class="stat-card">
        <div class="label">{{ item.label }}</div>
        <div class="value">
          {{ item.value }}<span class="unit">{{ item.unit }}</span>
        </div>
      </div>
    </div>

    <div class="row" :class="{ single: userStore.isStudent }">
      <div class="page-card chart-card">
        <h3 class="page-title">{{ userStore.isStudent ? '我的各课程成绩' : '各课程平均分对比' }}</h3>
        <div ref="barRef" class="chart"></div>
      </div>
      <div v-if="!userStore.isStudent" class="page-card list-card">
        <h3 class="page-title">不及格预警名单</h3>
        <el-table :data="warnings" size="small" height="300">
          <el-table-column prop="studentNo" label="学号" width="110" />
          <el-table-column prop="studentName" label="姓名" width="80" />
          <el-table-column prop="courseName" label="课程" />
          <el-table-column prop="totalScore" label="成绩" width="70" align="center">
            <template #default="{ row }">
              <el-tag type="danger" size="small">{{ row.totalScore }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <div v-if="userStore.isStudent" class="page-card">
      <h3 class="page-title">我的学业情况</h3>
      <el-descriptions :column="4" border>
        <el-descriptions-item label="已修课程">{{ summary.courseCount || 0 }}</el-descriptions-item>
        <el-descriptions-item label="平均分">{{ summary.avgScore || 0 }}</el-descriptions-item>
        <el-descriptions-item label="平均绩点">{{ summary.gpa || 0 }}</el-descriptions-item>
        <el-descriptions-item label="已获学分">{{ summary.earnedCredit || 0 }} / {{ summary.totalCredit || 0 }}</el-descriptions-item>
      </el-descriptions>
    </div>

    <div v-if="userStore.isTeacher" class="page-card">
      <h3 class="page-title">我的教学班</h3>
      <el-table :data="myOfferings" size="small">
        <el-table-column prop="offeringCode" label="教学班编号" min-width="200" />
        <el-table-column prop="courseName" label="课程" />
        <el-table-column prop="className" label="班级" width="140" />
        <el-table-column prop="schedule" label="上课时间" width="120" />
        <el-table-column prop="studentCount" label="选课人数" width="100" align="center" />
        <el-table-column prop="scoredCount" label="已录入" width="90" align="center" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, nextTick } from 'vue'
import * as echarts from 'echarts'
import { statsApi, teacherWorkApi, studentWorkApi } from '../api'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const overview = ref({})
const warnings = ref([])
const courseAvg = ref([])
const myScores = ref([])
const myOfferings = ref([])
const summary = ref({})
const barRef = ref()
let chart = null

const cards = computed(() => {
  if (userStore.isStudent) {
    return [
      { label: '已修课程数', value: summary.value.courseCount || 0, unit: '门' },
      { label: '平均分', value: summary.value.avgScore || 0, unit: '分' },
      { label: '平均绩点', value: summary.value.gpa || 0, unit: '' },
      { label: '不及格门数', value: summary.value.failCount || 0, unit: '门' }
    ]
  }
  return [
    { label: '在读学生', value: overview.value.studentCount || 0, unit: '人' },
    { label: '任课教师', value: overview.value.teacherCount || 0, unit: '人' },
    { label: '课程总数', value: overview.value.courseCount || 0, unit: '门' },
    { label: '行政班级', value: overview.value.classCount || 0, unit: '个' },
    { label: '教学班', value: overview.value.offeringCount || 0, unit: '个' },
    { label: '平均分', value: overview.value.avgScore || 0, unit: '分' },
    { label: '不及格率', value: overview.value.failRate || 0, unit: '%' },
    { label: '待审核成绩', value: overview.value.pendingAudit || 0, unit: '条' }
  ]
})

function renderBar() {
  if (!barRef.value) return
  chart = echarts.init(barRef.value)
  const source = userStore.isStudent
    ? myScores.value.map((item) => ({ name: item.courseName, value: item.totalScore }))
    : [...courseAvg.value]
        .sort((a, b) => a.avgScore - b.avgScore)
        .slice(-10)
        .map((item) => ({ name: item.courseName, value: item.avgScore }))
  const names = source.map((item) => item.name)
  const values = source.map((item) => item.value)
  chart.setOption({
    grid: { left: 8, right: 60, top: 20, bottom: 24, containLabel: true },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: { type: 'value', min: 50, max: 100, splitLine: { lineStyle: { color: '#eef0f4' } } },
    yAxis: {
      type: 'category',
      data: names,
      axisLabel: { fontSize: 12, width: 96, overflow: 'truncate' },
      axisTick: { show: false }
    },
    series: [
      {
        type: 'bar',
        data: values,
        barWidth: 14,
        itemStyle: { borderRadius: [0, 6, 6, 0], color: '#2f6fed' },
        label: { show: true, position: 'right', fontSize: 11, color: '#606266' }
      }
    ]
  })
}

function handleResize() {
  chart?.resize()
}

onMounted(async () => {
  if (userStore.isStudent) {
    summary.value = await studentWorkApi.summary()
    const all = await studentWorkApi.scores({})
    myScores.value = all.filter((item) => item.totalScore != null)
  } else {
    overview.value = await statsApi.overview()
    courseAvg.value = await statsApi.courseAverage()
    warnings.value = await statsApi.failWarning({ limit: 10 })
  }
  if (userStore.isTeacher) {
    myOfferings.value = await teacherWorkApi.offerings()
  }
  await nextTick()
  renderBar()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chart?.dispose()
})
</script>

<style scoped>
.row {
  display: grid;
  grid-template-columns: 1.4fr 1fr;
  gap: 16px;
  margin: 16px 0;
}

.chart {
  height: 320px;
}

.chart-card,
.list-card {
  min-width: 0;
}

.page-card {
  margin-bottom: 16px;
}

.row.single {
  grid-template-columns: 1fr;
}

@media (max-width: 1000px) {
  .row {
    grid-template-columns: 1fr;
  }
}
</style>
