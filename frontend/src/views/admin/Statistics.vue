<template>
  <div>
    <div class="page-card">
      <h3 class="page-title">成绩统计</h3>
      <div class="toolbar">
        <el-select v-model="semesterId" placeholder="全部学期" clearable style="width: 220px" @change="loadAll">
          <el-option v-for="item in semesters" :key="item.id" :label="item.semesterName" :value="item.id" />
        </el-select>
        <el-select v-model="classId" placeholder="选择班级查看排名" style="width: 190px" @change="loadRanking">
          <el-option v-for="item in classes" :key="item.id" :label="item.className" :value="item.id" />
        </el-select>
        <el-select v-model="offeringId" placeholder="选择教学班查看成绩分布" filterable style="width: 300px" @change="loadDistribution">
          <el-option
            v-for="item in offerings"
            :key="item.id"
            :label="`${item.courseName} - ${item.className}`"
            :value="item.id"
          />
        </el-select>
      </div>

      <div class="charts">
        <div class="chart-box">
          <h4>课程平均分对比</h4>
          <div ref="barRef" class="chart"></div>
        </div>
        <div class="chart-box">
          <h4>教学班成绩分布</h4>
          <div v-if="emptyDist" class="chart-empty">该教学班暂无审核通过的成绩</div>
          <div ref="pieRef" class="chart"></div>
        </div>
      </div>
    </div>

    <div class="page-card">
      <h3 class="page-title">班级成绩排名</h3>
      <el-table :data="ranking" border stripe>
        <el-table-column type="index" label="排名" width="70" align="center" />
        <el-table-column prop="studentNo" label="学号" width="130" />
        <el-table-column prop="studentName" label="姓名" width="100" />
        <el-table-column prop="courseCount" label="已出成绩课程" width="130" align="center" />
        <el-table-column prop="avgScore" label="平均分" width="100" align="center" />
        <el-table-column prop="gpa" label="平均绩点" width="110" align="center" />
        <el-table-column label="不及格门数" width="110" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.failCount > 0" type="danger" size="small">{{ row.failCount }}</el-tag>
            <span v-else>0</span>
          </template>
        </el-table-column>
        <el-table-column label="综合评价" min-width="160" align="center">
          <template #default="{ row }">
            <el-tag :type="evaluate(row).type" effect="light" size="small">{{ evaluate(row).text }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="page-card">
      <h3 class="page-title">不及格预警（成绩低于 60 分）</h3>
      <el-table :data="warnings" border stripe size="small">
        <el-table-column prop="studentNo" label="学号" width="130" />
        <el-table-column prop="studentName" label="姓名" width="100" />
        <el-table-column prop="className" label="班级" width="150" />
        <el-table-column prop="courseName" label="课程" min-width="160" />
        <el-table-column prop="teacherName" label="任课教师" width="110" />
        <el-table-column prop="totalScore" label="总评" width="90" align="center" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { basicApi, offeringApi, statsApi } from '../../api'

const semesters = ref([])
const classes = ref([])
const offerings = ref([])
const ranking = ref([])
const warnings = ref([])
const courseAvg = ref([])
const semesterId = ref(null)
const classId = ref(null)
const offeringId = ref(null)
const emptyDist = ref(false)
const barRef = ref()
const pieRef = ref()
let barChart = null
let pieChart = null

async function loadAll() {
  courseAvg.value = await statsApi.courseAverage(semesterId.value)
  warnings.value = await statsApi.failWarning({ semesterId: semesterId.value, limit: 20 })
  offerings.value = []
  const data = await offeringApi.page({ pageNum: 1, pageSize: 100, semesterId: semesterId.value })
  offerings.value = data.records
  renderBar()
  if (offerings.value.length) {
    offeringId.value = await pickOfferingWithScore()
    await loadDistribution()
  } else {
    offeringId.value = null
    emptyDist.value = true
  }
}

// 默认选中已发布成绩的教学班，避免图表全为空
async function pickOfferingWithScore() {
  const candidates = offerings.value.filter((item) => item.scoredCount > 0).slice(0, 12)
  const pool = candidates.length ? candidates : offerings.value.slice(0, 3)
  for (const item of pool) {
    const detail = await statsApi.distribution(item.id)
    if (detail.some((seg) => seg.count > 0)) {
      return item.id
    }
  }
  return pool[0].id
}

function evaluate(row) {
  if (row.failCount > 0) return { text: '需重点关注', type: 'danger' }
  if (Number(row.avgScore) >= 85) return { text: '优秀', type: 'success' }
  if (Number(row.avgScore) >= 75) return { text: '良好', type: 'primary' }
  return { text: '合格', type: 'info' }
}

async function loadRanking() {
  if (!classId.value) {
    ranking.value = []
    return
  }
  ranking.value = await statsApi.classRanking(classId.value)
}

async function loadDistribution() {
  if (!offeringId.value) return
  const data = await statsApi.distribution(offeringId.value)
  emptyDist.value = !data.some((seg) => seg.count > 0)
  const colors = ['#2f6fed', '#36cfc9', '#f7b731', '#ff9f43', '#f56c6c']
  pieChart?.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} 人 ({d}%)' },
    legend: { bottom: 0, itemWidth: 12, itemHeight: 12, textStyle: { fontSize: 12 } },
    series: [
      {
        type: 'pie',
        radius: ['40%', '64%'],
        center: ['50%', '44%'],
        data: data
          .map((item, index) => ({
            name: item.segment,
            value: item.count,
            itemStyle: { color: colors[index % colors.length] }
          }))
          .filter((item) => item.value > 0),
        label: {
          formatter: (params) => (params.value > 0 ? `${params.name}\n${params.value} 人` : ''),
          fontSize: 11
        },
        labelLine: { show: true, length: 8, length2: 8 }
      }
    ]
  }, true)
}

function renderBar() {
  barChart?.setOption({
    grid: { left: 50, right: 20, top: 24, bottom: 70 },
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: courseAvg.value.map((item) => item.courseName),
      axisLabel: { rotate: 28, fontSize: 11 }
    },
    yAxis: { type: 'value', min: 50, max: 100 },
    series: [
      {
        type: 'bar',
        data: courseAvg.value.map((item) => item.avgScore),
        barWidth: 24,
        itemStyle: { borderRadius: [6, 6, 0, 0], color: '#409eff' },
        label: { show: true, position: 'top', fontSize: 11 }
      }
    ]
  })
}

function resize() {
  barChart?.resize()
  pieChart?.resize()
}

onMounted(async () => {
  semesters.value = await basicApi.semesters()
  classes.value = await basicApi.classes()
  const current = semesters.value.find((item) => item.isCurrent === 1)
  semesterId.value = current ? current.id : semesters.value[0]?.id
  classId.value = classes.value[0]?.id
  await nextTick()
  barChart = echarts.init(barRef.value)
  pieChart = echarts.init(pieRef.value)
  renderBar()
  await loadAll()
  await loadRanking()
  window.addEventListener('resize', resize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  barChart?.dispose()
  pieChart?.dispose()
})
</script>

<style scoped>
.charts {
  display: grid;
  grid-template-columns: 1.3fr 1fr;
  gap: 18px;
}

.chart-box {
  position: relative;
}

.chart-box h4 {
  margin: 0 0 6px;
  color: #606266;
  font-weight: 500;
  font-size: 14px;
}

.chart {
  height: 300px;
}

.chart-empty {
  position: absolute;
  margin-top: 130px;
  width: 100%;
  text-align: center;
  color: #c0c4cc;
  font-size: 13px;
}

.page-card {
  margin-bottom: 16px;
}

@media (max-width: 960px) {
  .charts {
    grid-template-columns: 1fr;
  }
}
</style>
