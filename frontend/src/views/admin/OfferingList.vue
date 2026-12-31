<template>
  <div class="page-card">
    <h3 class="page-title">教学班管理</h3>
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="按课程/教师/编号搜索" style="width: 220px" clearable @keyup.enter="load" />
      <el-select v-model="query.semesterId" placeholder="全部学期" clearable style="width: 210px" @change="load">
        <el-option v-for="item in semesters" :key="item.id" :label="item.semesterName" :value="item.id" />
      </el-select>
      <el-select v-model="query.classId" placeholder="全部班级" clearable style="width: 160px" @change="load">
        <el-option v-for="item in classes" :key="item.id" :label="item.className" :value="item.id" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      <div class="spacer"></div>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增教学班</el-button>
    </div>

    <el-table :data="rows" v-loading="loading" border stripe>
      <el-table-column prop="offeringCode" label="教学班编号" min-width="210" />
      <el-table-column prop="courseName" label="课程" min-width="160" />
      <el-table-column prop="teacherName" label="任课教师" width="110" />
      <el-table-column prop="className" label="班级" width="150" />
      <el-table-column prop="schedule" label="上课时间" width="120" />
      <el-table-column prop="location" label="地点" width="110" />
      <el-table-column label="选课/容量" width="110" align="center">
        <template #default="{ row }">{{ row.studentCount }} / {{ row.maxStudents }}</template>
      </el-table-column>
      <el-table-column label="操作" width="170" align="center" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑教学班' : '新增教学班'" width="520px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="课程">
          <el-select v-model="form.courseId" filterable style="width: 100%">
            <el-option v-for="item in courses" :key="item.id" :label="`${item.courseCode} ${item.courseName}`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="任课教师">
          <el-select v-model="form.teacherId" filterable style="width: 100%">
            <el-option v-for="item in teachers" :key="item.id" :label="`${item.name}（${item.title}）`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="行政班级">
          <el-select v-model="form.classId" filterable style="width: 100%">
            <el-option v-for="item in classes" :key="item.id" :label="item.className" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学期">
          <el-select v-model="form.semesterId" style="width: 100%">
            <el-option v-for="item in semesters" :key="item.id" :label="item.semesterName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="上课时间"><el-input v-model="form.schedule" placeholder="如 周一3-4节" /></el-form-item>
        <el-form-item label="上课地点"><el-input v-model="form.location" /></el-form-item>
        <el-form-item label="容量上限">
          <el-input-number v-model="form.maxStudents" :min="10" :max="200" />
        </el-form-item>
        <el-form-item label="开放选课">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { basicApi, courseApi, offeringApi, teacherApi } from '../../api'

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const semesters = ref([])
const classes = ref([])
const courses = ref([])
const teachers = ref([])
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', semesterId: null, classId: null })
const form = reactive({})

async function load() {
  loading.value = true
  try {
    const data = await offeringApi.page({ ...query })
    rows.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  Object.keys(form).forEach((key) => delete form[key])
  Object.assign(form, row ? { ...row } : { status: 1, maxStudents: 60, semesterId: query.semesterId || semesters.value[0]?.id })
  dialogVisible.value = true
}

async function save() {
  await offeringApi.save({ ...form })
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除教学班「${row.offeringCode}」吗？`, '删除确认', { type: 'warning' })
  await offeringApi.remove(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => {
  semesters.value = await basicApi.semesters()
  classes.value = await basicApi.classes()
  courses.value = await courseApi.all()
  teachers.value = await teacherApi.all()
  const current = semesters.value.find((item) => item.isCurrent === 1)
  if (current) query.semesterId = current.id
  load()
})
</script>
