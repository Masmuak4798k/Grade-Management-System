<template>
  <div class="profile">
    <div class="page-card">
      <h3 class="page-title">个人信息</h3>
      <div class="info">
        <el-avatar :size="64">{{ (userStore.realName || 'U').slice(0, 1) }}</el-avatar>
        <div class="detail">
          <div class="name">{{ userStore.realName }}</div>
          <div class="meta">
            <el-tag size="small" :type="tagType">{{ roleText }}</el-tag>
            <span class="account">账号：{{ userStore.info?.username }}</span>
            <span v-if="userStore.info?.refNo" class="account">编号：{{ userStore.info.refNo }}</span>
          </div>
        </div>
      </div>

      <el-descriptions v-if="student" :column="3" border class="desc">
        <el-descriptions-item label="学号">{{ student.studentNo }}</el-descriptions-item>
        <el-descriptions-item label="班级">{{ student.className }}</el-descriptions-item>
        <el-descriptions-item label="专业">{{ student.majorName }}</el-descriptions-item>
        <el-descriptions-item label="入学年份">{{ student.enrollYear }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ student.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ student.email || '-' }}</el-descriptions-item>
      </el-descriptions>
    </div>

    <div class="page-card">
      <h3 class="page-title">修改密码</h3>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" class="pwd-form">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="form.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="form.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirm">
          <el-input v-model="form.confirm" type="password" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="submit">保存修改</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { authApi, studentWorkApi } from '../api'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const formRef = ref()
const saving = ref(false)
const student = ref(null)
const form = reactive({ oldPassword: '', newPassword: '', confirm: '' })

const roleText = computed(() => ({ ADMIN: '教务管理员', TEACHER: '教师', STUDENT: '学生' }[userStore.role] || '访客'))
const tagType = computed(() => ({ ADMIN: 'danger', TEACHER: 'warning', STUDENT: 'success' }[userStore.role] || 'info'))

const rules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不少于 6 位', trigger: 'blur' }
  ],
  confirm: [
    {
      validator: (rule, value, callback) => {
        if (value !== form.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

async function submit() {
  await formRef.value.validate()
  saving.value = true
  try {
    await authApi.changePassword({ oldPassword: form.oldPassword, newPassword: form.newPassword })
    ElMessage.success('密码修改成功，请重新登录')
    userStore.logout()
    location.hash = '#/login'
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  if (userStore.isStudent) {
    student.value = await studentWorkApi.profile()
  }
})
</script>

<style scoped>
.profile {
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  gap: 16px;
}

.info {
  display: flex;
  align-items: center;
  gap: 18px;
  margin-bottom: 18px;
}

.name {
  font-size: 20px;
  font-weight: 600;
}

.meta {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-top: 8px;
  color: #909399;
  font-size: 13px;
}

.pwd-form {
  max-width: 420px;
}

@media (max-width: 900px) {
  .profile {
    grid-template-columns: 1fr;
  }
}
</style>
