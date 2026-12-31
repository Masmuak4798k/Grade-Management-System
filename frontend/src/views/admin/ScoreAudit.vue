<template>
  <div class="page-card">
    <h3 class="page-title">成绩审核</h3>
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="按学号/姓名/课程搜索" style="width: 230px" clearable @keyup.enter="load" />
      <el-radio-group v-model="query.status" @change="load">
        <el-radio-button :value="1">待审核</el-radio-button>
        <el-radio-button :value="2">已通过</el-radio-button>
        <el-radio-button :value="3">已驳回</el-radio-button>
        <el-radio-button :value="null">全部</el-radio-button>
      </el-radio-group>
      <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      <div class="spacer"></div>
      <el-tag type="warning" effect="plain">待审核 {{ pending }} 条</el-tag>
    </div>

    <el-table :data="rows" v-loading="loading" border stripe>
      <el-table-column prop="studentNo" label="学号" width="110" />
      <el-table-column prop="studentName" label="姓名" width="90" />
      <el-table-column prop="className" label="班级" width="136" />
      <el-table-column prop="courseName" label="课程" min-width="150" />
      <el-table-column prop="teacherName" label="任课教师" width="110" />
      <el-table-column prop="usualScore" label="平时" width="80" align="center" />
      <el-table-column prop="examScore" label="期末" width="80" align="center" />
      <el-table-column prop="totalScore" label="总评" width="90" align="center">
        <template #default="{ row }">
          <span :class="{ fail: row.totalScore < 60 }">{{ row.totalScore }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="gradePoint" label="绩点" width="70" align="center" />
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" align="center" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 1" link type="success" @click="audit(row, 'APPROVE')">通过</el-button>
          <el-button v-if="row.status === 1" link type="danger" @click="audit(row, 'REJECT')">驳回</el-button>
          <el-button link type="primary" @click="showLogs(row)">审核记录</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        background
        @change="load"
      />
    </div>

    <el-dialog v-model="logVisible" title="成绩审核记录" width="560px">
      <el-table :data="logs" size="small" border>
        <el-table-column prop="auditorName" label="审核人" width="110" />
        <el-table-column label="结果" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.action === 'APPROVE' ? 'success' : 'danger'" size="small">
              {{ row.action === 'APPROVE' ? '通过' : '驳回' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="审核意见" min-width="180" />
        <el-table-column prop="auditTime" label="时间" width="160">
          <template #default="{ row }">{{ (row.auditTime || '').replace('T', ' ') }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { scoreApi } from '../../api'

const rows = ref([])
const total = ref(0)
const pending = ref(0)
const loading = ref(false)
const logVisible = ref(false)
const logs = ref([])
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: 1 })

function statusText(status) {
  return { 0: '草稿', 1: '待审核', 2: '已通过', 3: '已驳回' }[status] || '未知'
}

function statusType(status) {
  return { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }[status] || 'info'
}

async function load() {
  loading.value = true
  try {
    const data = await scoreApi.auditPage({ ...query })
    rows.value = data.records
    total.value = data.total
    if (query.status === 1) pending.value = data.total
  } finally {
    loading.value = false
  }
}

async function audit(row, action) {
  let remark = ''
  if (action === 'REJECT') {
    const result = await ElMessageBox.prompt('请输入驳回原因（将反馈给任课教师）', '驳回成绩', {
      inputPlaceholder: '例如：期末卷面分与平时分比例不符',
      inputValidator: (value) => (value && value.trim().length > 0) || '驳回原因不能为空'
    })
    remark = result.value
  } else {
    await ElMessageBox.confirm(
      `确认通过 ${row.studentName} 的《${row.courseName}》成绩（总评 ${row.totalScore}）？`,
      '审核确认',
      { type: 'warning' }
    )
    remark = '成绩核对无误'
  }
  await scoreApi.audit(row.id, { action, remark })
  ElMessage.success(action === 'APPROVE' ? '已通过并发布' : '已驳回')
  load()
}

async function showLogs(row) {
  logs.value = await scoreApi.logs(row.id)
  logVisible.value = true
}

onMounted(load)
</script>

<style scoped>
.fail {
  color: #f56c6c;
  font-weight: 600;
}
</style>
