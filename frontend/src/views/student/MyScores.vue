<template>
  <div class="page-card">
    <h3 class="page-title">我的成绩</h3>
    <div class="toolbar">
      <el-select v-model="semesterId" placeholder="全部学期" clearable style="width: 230px" @change="load">
        <el-option v-for="item in semesters" :key="item.id" :label="item.semesterName" :value="item.id" />
      </el-select>
      <div class="spacer"></div>
      <el-tag type="success" effect="plain">平均分 {{ summary.avgScore || 0 }}</el-tag>
      <el-tag type="primary" effect="plain">平均绩点 {{ summary.gpa || 0 }}</el-tag>
      <el-tag type="warning" effect="plain">
        学分 {{ summary.earnedCredit || 0 }} / {{ summary.totalCredit || 0 }}
      </el-tag>
    </div>

    <el-table :data="rows" border stripe v-loading="loading">
      <el-table-column prop="semesterName" label="学期" width="190" />
      <el-table-column prop="courseCode" label="课程代码" width="110" />
      <el-table-column prop="courseName" label="课程名称" min-width="170" />
      <el-table-column prop="courseType" label="性质" width="80" align="center" />
      <el-table-column prop="credit" label="学分" width="80" align="center" />
      <el-table-column prop="teacherName" label="任课教师" width="110" />
      <el-table-column label="平时" width="80" align="center">
        <template #default="{ row }">{{ row.usualScore ?? '—' }}</template>
      </el-table-column>
      <el-table-column label="期末" width="80" align="center">
        <template #default="{ row }">{{ row.examScore ?? '—' }}</template>
      </el-table-column>
      <el-table-column label="总评" width="90" align="center">
        <template #default="{ row }">
          <b v-if="row.totalScore != null" :class="{ fail: row.totalScore < 60 }">{{ row.totalScore }}</b>
          <span v-else class="muted">待发布</span>
        </template>
      </el-table-column>
      <el-table-column label="绩点" width="80" align="center">
        <template #default="{ row }">{{ row.gradePoint ?? '—' }}</template>
      </el-table-column>
    </el-table>

    <el-alert
      class="tip"
      type="info"
      :closable="false"
      title="成绩需经教务审核通过后才会显示，未发布的课程在成绩栏显示为「待发布」。"
    />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { basicApi, studentWorkApi } from '../../api'

const rows = ref([])
const semesters = ref([])
const summary = ref({})
const semesterId = ref(null)
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    rows.value = await studentWorkApi.scores({ semesterId: semesterId.value })
    summary.value = await studentWorkApi.summary()
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  semesters.value = await basicApi.semesters()
  const current = semesters.value.find((item) => item.isCurrent === 1)
  semesterId.value = current?.id ?? null
  await load()
})
</script>

<style scoped>
.fail {
  color: #f56c6c;
}

.muted {
  color: #c0c4cc;
}

.tip {
  margin-top: 12px;
}
</style>
