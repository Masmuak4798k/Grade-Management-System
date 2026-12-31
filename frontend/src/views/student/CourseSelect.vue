<template>
  <div>
    <div class="page-card">
      <h3 class="page-title">可选课程</h3>
      <div class="toolbar">
        <el-select v-model="semesterId" placeholder="选择学期" style="width: 230px" @change="load">
          <el-option v-for="item in semesters" :key="item.id" :label="item.semesterName" :value="item.id" />
        </el-select>
        <el-tag type="info" effect="plain">仅显示面向本班级开放的教学班</el-tag>
      </div>
      <el-table :data="selectable" border stripe v-loading="loading">
        <el-table-column prop="courseCode" label="课程代码" width="110" />
        <el-table-column prop="courseName" label="课程名称" min-width="180" />
        <el-table-column prop="courseType" label="性质" width="80" align="center" />
        <el-table-column prop="credit" label="学分" width="80" align="center" />
        <el-table-column prop="teacherName" label="任课教师" width="110" />
        <el-table-column prop="schedule" label="上课时间" width="120" />
        <el-table-column prop="location" label="上课地点" width="110" />
        <el-table-column label="已选/容量" width="110" align="center">
          <template #default="{ row }">{{ row.studentCount }} / {{ row.maxStudents }}</template>
        </el-table-column>
        <el-table-column label="操作" width="110" align="center">
          <template #default="{ row }">
            <el-button v-if="!row.selected" link type="primary" @click="choose(row)">选课</el-button>
            <el-tag v-else type="success" size="small">已选</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="page-card">
      <h3 class="page-title">已选课程</h3>
      <el-table :data="selections" border stripe v-loading="loading">
        <el-table-column prop="courseCode" label="课程代码" width="110" />
        <el-table-column prop="courseName" label="课程名称" min-width="180" />
        <el-table-column prop="credit" label="学分" width="80" align="center" />
        <el-table-column prop="teacherName" label="任课教师" width="110" />
        <el-table-column prop="semesterName" label="学期" width="190" />
        <el-table-column label="成绩状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="row.scoreStatus === 2 ? 'success' : 'info'" size="small">
              {{ row.scoreStatus === 2 ? '已发布' : '未发布' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="110" align="center">
          <template #default="{ row }">
            <el-button link type="danger" :disabled="row.scoreStatus !== 0 && row.scoreStatus != null" @click="drop(row)">
              退课
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { basicApi, studentWorkApi } from '../../api'

const selectable = ref([])
const selections = ref([])
const semesters = ref([])
const semesterId = ref(null)
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    selectable.value = await studentWorkApi.selectable({ semesterId: semesterId.value })
    selections.value = await studentWorkApi.selections({ semesterId: semesterId.value })
  } finally {
    loading.value = false
  }
}

async function choose(row) {
  await ElMessageBox.confirm(`确认选修《${row.courseName}》吗？`, '选课确认', { type: 'info' })
  await studentWorkApi.select(row.offeringId)
  ElMessage.success('选课成功')
  load()
}

async function drop(row) {
  await ElMessageBox.confirm(`确认退出《${row.courseName}》吗？`, '退课确认', { type: 'warning' })
  await studentWorkApi.drop(row.id)
  ElMessage.success('已退课')
  load()
}

onMounted(async () => {
  semesters.value = await basicApi.semesters()
  const current = semesters.value.find((item) => item.isCurrent === 1)
  semesterId.value = current?.id ?? semesters.value[0]?.id
  await load()
})
</script>
