<template>
  <div>
    <div class="page-card">
      <h3 class="page-title">专业管理</h3>
      <div class="toolbar">
        <el-input v-model="majorKeyword" placeholder="按专业代码或名称搜索" style="width: 240px" clearable @keyup.enter="loadMajors" />
        <el-button type="primary" :icon="Search" @click="loadMajors">查询</el-button>
        <div class="spacer"></div>
        <el-button type="primary" :icon="Plus" @click="openMajorDialog()">新增专业</el-button>
      </div>
      <el-table :data="majors" border stripe v-loading="loading">
        <el-table-column prop="majorCode" label="专业代码" width="120" />
        <el-table-column prop="majorName" label="专业名称" min-width="180" />
        <el-table-column prop="college" label="所属学院" min-width="160" />
        <el-table-column prop="duration" label="学制" width="90" align="center" />
        <el-table-column label="操作" width="160" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="openMajorDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="removeMajor(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="page-card">
      <h3 class="page-title">班级管理</h3>
      <div class="toolbar">
        <el-input v-model="classKeyword" placeholder="按班级名称搜索" style="width: 200px" clearable @keyup.enter="loadClasses" />
        <el-select v-model="majorFilter" placeholder="全部专业" clearable style="width: 180px" @change="loadClasses">
          <el-option v-for="item in majors" :key="item.id" :label="item.majorName" :value="item.id" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="loadClasses">查询</el-button>
        <div class="spacer"></div>
        <el-button type="primary" :icon="Plus" @click="openClassDialog()">新增班级</el-button>
      </div>
      <el-table :data="classRows" border stripe v-loading="loading">
        <el-table-column prop="className" label="班级名称" min-width="160" />
        <el-table-column prop="gradeYear" label="年级" width="90" align="center" />
        <el-table-column prop="majorName" label="所属专业" min-width="180" />
        <el-table-column prop="advisorName" label="班主任" width="110" />
        <el-table-column prop="studentCount" label="学生人数" width="100" align="center" />
        <el-table-column label="操作" width="160" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="openClassDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="removeClass(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="majorDialog" :title="majorForm.id ? '编辑专业' : '新增专业'" width="460px">
      <el-form :model="majorForm" label-width="90px">
        <el-form-item label="专业代码"><el-input v-model="majorForm.majorCode" /></el-form-item>
        <el-form-item label="专业名称"><el-input v-model="majorForm.majorName" /></el-form-item>
        <el-form-item label="所属学院"><el-input v-model="majorForm.college" /></el-form-item>
        <el-form-item label="学制">
          <el-input-number v-model="majorForm.duration" :min="2" :max="6" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="majorDialog = false">取消</el-button>
        <el-button type="primary" @click="saveMajor">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="classDialog" :title="classForm.id ? '编辑班级' : '新增班级'" width="460px">
      <el-form :model="classForm" label-width="90px">
        <el-form-item label="班级名称"><el-input v-model="classForm.className" /></el-form-item>
        <el-form-item label="年级">
          <el-input-number v-model="classForm.gradeYear" :min="2018" :max="2030" />
        </el-form-item>
        <el-form-item label="所属专业">
          <el-select v-model="classForm.majorId" style="width: 100%">
            <el-option v-for="item in majors" :key="item.id" :label="item.majorName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="班主任"><el-input v-model="classForm.advisorName" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="classDialog = false">取消</el-button>
        <el-button type="primary" @click="saveClass">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { basicApi } from '../../api'

const majors = ref([])
const classRows = ref([])
const loading = ref(false)
const majorKeyword = ref('')
const classKeyword = ref('')
const majorFilter = ref(null)
const majorDialog = ref(false)
const classDialog = ref(false)
const majorForm = reactive({})
const classForm = reactive({})

async function loadMajors() {
  loading.value = true
  try {
    majors.value = await basicApi.majors({ keyword: majorKeyword.value })
  } finally {
    loading.value = false
  }
}

async function loadClasses() {
  loading.value = true
  try {
    classRows.value = await basicApi.classes({ keyword: classKeyword.value, majorId: majorFilter.value })
  } finally {
    loading.value = false
  }
}

function openMajorDialog(row) {
  Object.keys(majorForm).forEach((key) => delete majorForm[key])
  Object.assign(majorForm, row ? { ...row } : { duration: 4 })
  majorDialog.value = true
}

async function saveMajor() {
  await basicApi.saveMajor({ ...majorForm })
  ElMessage.success('保存成功')
  majorDialog.value = false
  loadMajors()
}

async function removeMajor(row) {
  await ElMessageBox.confirm(`确认删除专业「${row.majorName}」吗？`, '删除确认', { type: 'warning' })
  await basicApi.deleteMajor(row.id)
  ElMessage.success('已删除')
  loadMajors()
}

function openClassDialog(row) {
  Object.keys(classForm).forEach((key) => delete classForm[key])
  Object.assign(classForm, row ? { ...row } : { gradeYear: new Date().getFullYear() })
  classDialog.value = true
}

async function saveClass() {
  await basicApi.saveClass({ ...classForm })
  ElMessage.success('保存成功')
  classDialog.value = false
  loadClasses()
}

async function removeClass(row) {
  await ElMessageBox.confirm(`确认删除班级「${row.className}」吗？`, '删除确认', { type: 'warning' })
  await basicApi.deleteClass(row.id)
  ElMessage.success('已删除')
  loadClasses()
}

onMounted(() => {
  loadMajors()
  loadClasses()
})
</script>
