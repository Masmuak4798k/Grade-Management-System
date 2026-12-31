<template>
  <div class="page-card">
    <h3 class="page-title">成绩录入</h3>
    <div class="toolbar">
      <el-select v-model="offeringId" placeholder="选择教学班" filterable style="width: 380px" @change="loadStudents">
        <el-option
          v-for="item in offerings"
          :key="item.id"
          :label="`${item.courseName} · ${item.className} · ${item.semesterName}`"
          :value="item.id"
        />
      </el-select>
      <el-tag v-if="current" type="info" effect="plain">
        平时占比 {{ Math.round((current.usualWeight || 0.3) * 100) }}%
      </el-tag>
      <div class="spacer"></div>
      <el-button :disabled="!rows.length" @click="save(false)">保存草稿</el-button>
      <el-button type="primary" :disabled="!rows.length" :loading="submitting" @click="save(true)">提交审核</el-button>
    </div>

    <el-alert
      v-if="rows.length"
      class="tip"
      type="info"
      :closable="false"
      title="总评成绩 = 平时成绩 × 权重 + 期末成绩 ×（1 - 权重），绩点按（总评 - 50）/ 10 计算，低于 60 分绩点为 0；已审核通过的记录不可再修改。"
    />

    <el-table :data="rows" border stripe v-loading="loading">
      <el-table-column type="index" label="序号" width="70" align="center" />
      <el-table-column prop="studentNo" label="学号" width="130" />
      <el-table-column prop="studentName" label="姓名" width="100" />
      <el-table-column prop="className" label="班级" width="150" />
      <el-table-column label="平时成绩" width="150">
        <template #default="{ row }">
          <el-input-number
            v-model="row.usualScore"
            :min="0"
            :max="100"
            :step="1"
            :precision="1"
            size="small"
            :disabled="row.scoreStatus === 2"
            @change="recalc(row)"
          />
        </template>
      </el-table-column>
      <el-table-column label="期末成绩" width="150">
        <template #default="{ row }">
          <el-input-number
            v-model="row.examScore"
            :min="0"
            :max="100"
            :step="1"
            :precision="1"
            size="small"
            :disabled="row.scoreStatus === 2"
            @change="recalc(row)"
          />
        </template>
      </el-table-column>
      <el-table-column label="总评" width="90" align="center">
        <template #default="{ row }">
          <b :class="{ fail: row.previewTotal < 60 }">{{ row.previewTotal ?? '-' }}</b>
        </template>
      </el-table-column>
      <el-table-column label="绩点" width="80" align="center">
        <template #default="{ row }">{{ row.previewPoint ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="statusType(row.scoreStatus)" size="small">{{ statusText(row.scoreStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="scoreRemark" label="审核意见" min-width="180">
        <template #default="{ row }">{{ row.scoreRemark || '-' }}</template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!offeringId" description="请先选择左侧的教学班" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { teacherWorkApi } from '../../api'

const offerings = ref([])
const rows = ref([])
const current = ref(null)
const offeringId = ref(null)
const loading = ref(false)
const submitting = ref(false)

function statusText(status) {
  return { 0: '草稿', 1: '待审核', 2: '已通过', 3: '已驳回', null: '未录入' }[status] ?? '未录入'
}

function statusType(status) {
  return { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }[status] || 'info'
}

function recalc(row) {
  const weight = current.value?.usualWeight ?? 0.3
  const usual = Number(row.usualScore ?? 0)
  const exam = Number(row.examScore ?? 0)
  const total = Math.round((usual * weight + exam * (1 - weight)) * 100) / 100
  row.previewTotal = total
  row.previewPoint = total < 60 ? 0 : Math.min(5, Math.round((total - 50) / 10 * 10) / 10)
}

async function loadStudents() {
  loading.value = true
  try {
    current.value = offerings.value.find((item) => item.id === offeringId.value)
    const data = await teacherWorkApi.students(offeringId.value)
    rows.value = data.map((item) => {
      const row = { ...item, usualScore: item.usualScore ?? 80, examScore: item.examScore ?? 80 }
      recalc(row)
      return row
    })
  } finally {
    loading.value = false
  }
}

async function save(submit) {
  if (submit) {
    await ElMessageBox.confirm('提交后成绩将进入教务审核，审核期间不能修改，确认提交？', '提交审核', { type: 'warning' })
  }
  submitting.value = true
  try {
    const items = rows.value
      .filter((row) => row.scoreStatus !== 2)
      .map((row) => ({ selectionId: row.id, usualScore: row.usualScore, examScore: row.examScore }))
    if (!items.length) {
      ElMessage.warning('没有可保存的记录')
      return
    }
    const count = await teacherWorkApi.saveScores({ offeringId: offeringId.value, submit, items })
    ElMessage.success(`已${submit ? '提交' : '保存'} ${count} 条成绩`)
    loadStudents()
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  offerings.value = await teacherWorkApi.offerings()
  if (offerings.value.length) {
    offeringId.value = offerings.value[0].id
    loadStudents()
  }
})
</script>

<style scoped>
.tip {
  margin-bottom: 12px;
}

.fail {
  color: #f56c6c;
}
</style>
