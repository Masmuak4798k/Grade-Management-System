<template>
  <div class="page-card">
    <h3 class="page-title">课程管理</h3>
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="按课程代码或名称搜索" style="width: 230px" clearable @keyup.enter="load" />
      <el-select v-model="query.courseType" placeholder="全部性质" clearable style="width: 140px" @change="load">
        <el-option label="必修" value="必修" />
        <el-option label="限选" value="限选" />
        <el-option label="任选" value="任选" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      <div class="spacer"></div>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增课程</el-button>
    </div>

    <el-table :data="rows" v-loading="loading" border stripe>
      <el-table-column prop="courseCode" label="课程代码" width="110" />
      <el-table-column prop="courseName" label="课程名称" min-width="180" />
      <el-table-column prop="credit" label="学分" width="80" align="center" />
      <el-table-column prop="hours" label="学时" width="80" align="center" />
      <el-table-column prop="courseType" label="性质" width="80" align="center" />
      <el-table-column prop="college" label="开课学院" min-width="150" />
      <el-table-column label="平时占比" width="100" align="center">
        <template #default="{ row }">{{ Math.round((row.usualWeight || 0) * 100) }}%</template>
      </el-table-column>
      <el-table-column prop="offeringCount" label="教学班" width="90" align="center" />
      <el-table-column label="操作" width="150" align="center" fixed="right">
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑课程' : '新增课程'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="课程代码" prop="courseCode"><el-input v-model="form.courseCode" /></el-form-item>
        <el-form-item label="课程名称" prop="courseName"><el-input v-model="form.courseName" /></el-form-item>
        <el-form-item label="学分" prop="credit">
          <el-input-number v-model="form.credit" :min="0.5" :max="10" :step="0.5" :precision="1" />
        </el-form-item>
        <el-form-item label="学时">
          <el-input-number v-model="form.hours" :min="16" :max="128" :step="8" />
        </el-form-item>
        <el-form-item label="课程性质">
          <el-select v-model="form.courseType" style="width: 100%">
            <el-option label="必修" value="必修" />
            <el-option label="限选" value="限选" />
            <el-option label="任选" value="任选" />
          </el-select>
        </el-form-item>
        <el-form-item label="开课学院"><el-input v-model="form.college" /></el-form-item>
        <el-form-item label="平时占比">
          <el-slider v-model="weight" :min="0" :max="100" :step="5" show-input />
        </el-form-item>
        <el-form-item label="课程简介"><el-input v-model="form.description" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { courseApi } from '../../api'

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const formRef = ref()
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', courseType: null })
const form = reactive({})

const weight = computed({
  get: () => Math.round((form.usualWeight || 0.3) * 100),
  set: (value) => { form.usualWeight = value / 100 }
})

const rules = {
  courseCode: [{ required: true, message: '请输入课程代码', trigger: 'blur' }],
  courseName: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  credit: [{ required: true, message: '请输入学分', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const data = await courseApi.page({ ...query })
    rows.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  Object.keys(form).forEach((key) => delete form[key])
  Object.assign(form, row ? { ...row } : { courseType: '必修', usualWeight: 0.3, hours: 48, credit: 3 })
  dialogVisible.value = true
}

async function save() {
  await formRef.value.validate()
  await courseApi.save({ ...form })
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除课程「${row.courseName}」吗？`, '删除确认', { type: 'warning' })
  await courseApi.remove(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>
