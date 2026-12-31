<template>
  <div class="login-page">
    <div class="brand">
      <h1>大学成绩管理系统</h1>
      <p class="sub">University Grade Management System</p>
      <ul>
        <li>成绩录入 · 教务审核 · 学生查询全流程线上化</li>
        <li>多角色、多专业、多班级、多课程统一管理</li>
        <li>课程成绩分布、班级排名、不及格预警一屏掌握</li>
      </ul>
    </div>

    <div class="form-wrap">
      <div class="form-card">
        <h2>账号登录</h2>
        <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="submit">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="学号 / 工号 / 管理员账号" :prefix-icon="User" clearable />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="登录密码" :prefix-icon="Lock" show-password />
          </el-form-item>
          <el-button type="primary" class="submit" :loading="loading" @click="submit">登 录</el-button>
        </el-form>

        <div class="demo">
          <span>演示账号（密码均为 123456）：</span>
          <div class="demo-tags">
            <el-tag v-for="item in demoAccounts" :key="item.username" class="tag" effect="plain" @click="fill(item)">
              {{ item.label }}
            </el-tag>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../store/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

const demoAccounts = [
  { label: '教务管理员', username: 'admin', password: '123456' },
  { label: '教师 刘廷苍', username: 'T1001', password: '123456' },
  { label: '学生 赵浩然', username: '2023010101', password: '123456' }
]

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function fill(item) {
  form.username = item.username
  form.password = item.password
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    const data = await userStore.login({ ...form })
    ElMessage.success(`欢迎回来，${data.realName}`)
    router.push('/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  height: 100vh;
  display: flex;
  background: linear-gradient(120deg, #1b3a8f 0%, #2f6fed 55%, #55a0ff 100%);
}

.brand {
  flex: 1.2;
  color: #fff;
  padding: 90px 70px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.brand h1 {
  font-size: 40px;
  margin: 0 0 10px;
  letter-spacing: 2px;
}

.brand .sub {
  color: rgba(255, 255, 255, 0.75);
  letter-spacing: 1px;
  margin-bottom: 34px;
}

.brand ul {
  list-style: none;
  padding: 0;
  line-height: 2.4;
  color: rgba(255, 255, 255, 0.9);
  font-size: 15px;
}

.brand li::before {
  content: '✔';
  margin-right: 10px;
  color: #9ed0ff;
}

.form-wrap {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 30px;
}

.form-card {
  width: 380px;
  background: #fff;
  border-radius: 14px;
  padding: 34px 32px 26px;
  box-shadow: 0 18px 50px rgba(6, 25, 70, 0.28);
}

.form-card h2 {
  margin: 0 0 22px;
  font-size: 22px;
  color: #1f2d3d;
}

.submit {
  width: 100%;
  margin-top: 4px;
}

.demo {
  margin-top: 22px;
  font-size: 12px;
  color: #909399;
}

.demo-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 8px;
}

.tag {
  cursor: pointer;
}

@media (max-width: 900px) {
  .login-page {
    flex-direction: column;
  }

  .brand {
    padding: 40px 24px 10px;
    flex: none;
  }

  .brand h1 {
    font-size: 26px;
  }

  .brand ul {
    display: none;
  }

  .form-wrap {
    flex: 1;
    padding: 16px;
  }

  .form-card {
    width: 100%;
    max-width: 420px;
  }
}
</style>
