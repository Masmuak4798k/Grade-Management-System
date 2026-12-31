<template>
  <div class="page-card">
    <h3 class="page-title">学生管理</h3>
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="按学号或姓名搜索" style="width: 220px" clearable @keyup.enter="load" />
      <el-select v-model="query.classId" placeholder="全部班级" clearable style="width: 180px" @change="load">
        <el-option v-for="item in classes" :key="item.id" :label="item.className" :value="item.id" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      <div class="spacer"></div>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增学生</el-button>
    </div>

    <el-table :data="rows" v-loading="loading" border stripe>
      <el-table-column prop="studentNo" label="学号" width="130" />
      <el-table-column prop="name" label="姓名" width="100" />
      <el-table-column prop="gender" label="性别" width="70" align="center" />
      <el-table-column prop="className" label="班级" width="140" />
      <el-table-column prop="majorName" label="专业" min-width="150" />
      <el-table-column prop="enrollYear" label="入学年份" width="100" align="center" />
      <el-table-column prop="phone" label="联系电话" width="130" />
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '在读' : '离校' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="warning" @click="resetPassword(row)">重置密码</el-button>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑学生' : '新增学生'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="学号" prop="studentNo">
          <el-input v-model="form.studentNo" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio value="男">男</el-radio>
            <el-radio value="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="班级" prop="classId">
          <el-select v-model="form.classId" placeholder="请选择班级" style="width: 100%">
            <el-option v-for="item in classes" :key="item.id" :label="item.className" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="入学年份">
          <el-input-number v-model="form.enrollYear" :min="2018" :max="2030" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="在读" />
        </el-form-item>
      </el-form>
      <el-alert
        type="info"
        :closable="false"
        title="新增学生时会自动创建登录账号，账号为学号，初始密码为 123456"
      />
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { basicApi, studentApi } from '../../api'

const rows = ref([])
const classes = ref([])
const total = ref(0)
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const formRef = ref()
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', classId: null })
const form = reactive({})

const rules = {
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  classId: [{ required: true, message: '请选择班级', trigger: 'change' }]
}

async function load() {
  loading.value = true
  try {
    const data = await studentApi.page({ ...query })
    rows.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  Object.keys(form).forEach((key) => delete form[key])
  Object.assign(form, row ? { ...row } : { gender: '男', status: 1, enrollYear: new Date().getFullYear() })
  dialogVisible.value = true
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (form.id) {
      await studentApi.update(form)
    } else {
      await studentApi.create(form)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除学生「${row.name}」及其登录账号吗？`, '删除确认', { type: 'warning' })
  await studentApi.remove(row.id)
  ElMessage.success('已删除')
  load()
}

async function resetPassword(row) {
  await ElMessageBox.confirm(`将「${row.name}」的密码重置为 123456？`, '重置密码', { type: 'warning' })
  await studentApi.resetPassword(row.id)
  ElMessage.success('密码已重置为 123456')
}

onMounted(async () => {
  classes.value = await basicApi.classes()
  load()
})
</script>
