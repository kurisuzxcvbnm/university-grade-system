<template>
  <div class="login-page">
    <div class="login-hero">
      <div class="hero-inner">
        <div class="hero-badge">高校教务信息化平台 · 2026</div>
        <h1>大学成绩管理系统</h1>
        <p>覆盖院系、专业、班级、课程、选课、成绩录入与复核归档的全流程教务管理，面向管理员、任课教师与在校学生提供角色化工作台。</p>
        <div class="hero-features">
          <div><el-icon><Checked /></el-icon> Spring Boot 4 + Vue 3 前后端分离</div>
          <div><el-icon><Checked /></el-icon> 多角色权限隔离 · JWT 鉴权</div>
          <div><el-icon><Checked /></el-icon> 成绩权重自动核算 · 绩点排名</div>
          <div><el-icon><Checked /></el-icon> Docker 一键部署 · 响应式适配</div>
        </div>
      </div>
    </div>

    <div class="login-panel">
      <div class="login-card">
        <div class="login-title">欢迎登录</div>
        <div class="login-sub">请使用学号 / 工号 / 管理员账号登录系统</div>
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="submit">
          <el-form-item label="账号" prop="username">
            <el-input v-model="form.username" placeholder="请输入账号" size="large" clearable>
              <template #prefix><el-icon><User /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" size="large">
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="submit">
            登 录
          </el-button>
        </el-form>

        <div class="demo-box">
          <div class="demo-title">演示账号一键填充（密码均为 123456）</div>
          <div class="demo-buttons">
            <el-button size="small" @click="fill('admin')">教务管理员</el-button>
            <el-button size="small" @click="fill('T2026001')">任课教师</el-button>
            <el-button size="small" @click="fill('2023010101')">在校学生</el-button>
          </div>
        </div>
      </div>
      <div class="login-footer">江西理工大学工业软件学院 · Java Web 应用课程设计</div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../store/user'

const router = useRouter()
const store = useUserStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: 'admin', password: '123456' })
const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function fill(username) {
  form.username = username
  form.password = '123456'
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await store.login(form.username, form.password)
    await store.loadMeta()
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page { display: flex; min-height: 100vh; }
.login-hero {
  flex: 1.1;
  background: radial-gradient(circle at 20% 20%, #2563eb 0%, #1e3a8a 45%, #0f172a 100%);
  color: #fff;
  display: flex;
  align-items: center;
  padding: 48px 8%;
  position: relative;
  overflow: hidden;
}
.login-hero::after {
  content: ''; position: absolute; width: 520px; height: 520px; border-radius: 50%;
  border: 1px solid rgba(255,255,255,.08); right: -180px; bottom: -180px;
}
.hero-inner { max-width: 520px; position: relative; z-index: 1; }
.hero-badge {
  display: inline-block; padding: 6px 14px; border-radius: 999px;
  background: rgba(255,255,255,.12); font-size: 12px; letter-spacing: .5px; margin-bottom: 24px;
}
.hero-inner h1 { font-size: 40px; margin: 0 0 18px; letter-spacing: -1px; }
.hero-inner p { font-size: 15px; line-height: 1.9; color: #cbd5e1; margin: 0 0 32px; }
.hero-features { display: flex; flex-direction: column; gap: 12px; font-size: 14px; color: #e2e8f0; }
.hero-features div { display: flex; align-items: center; gap: 10px; }
.hero-features .el-icon { color: #38bdf8; }

.login-panel {
  flex: .9; display: flex; flex-direction: column; align-items: center; justify-content: center;
  padding: 32px; background: #f8fafc;
}
.login-card { width: 100%; max-width: 380px; }
.login-title { font-size: 28px; font-weight: 750; margin-bottom: 6px; }
.login-sub { font-size: 13px; color: var(--ugs-muted); margin-bottom: 28px; }
.submit-btn { width: 100%; margin-top: 6px; }
.demo-box {
  margin-top: 24px; padding: 14px 16px; border-radius: 10px;
  background: #eff6ff; border: 1px dashed #bfdbfe;
}
.demo-title { font-size: 12px; color: #1e40af; margin-bottom: 10px; }
.demo-buttons { display: flex; gap: 8px; flex-wrap: wrap; }
.login-footer { margin-top: 32px; font-size: 12px; color: #94a3b8; }

@media (max-width: 900px) {
  .login-page { flex-direction: column; }
  .login-hero { flex: none; padding: 32px 24px; }
  .hero-inner h1 { font-size: 28px; }
  .hero-features, .hero-inner p { display: none; }
  .hero-badge { margin-bottom: 0; }
  .login-panel { flex: 1; padding: 24px; }
}
</style>
