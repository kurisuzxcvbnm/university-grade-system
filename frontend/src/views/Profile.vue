<template>
  <div>
    <div class="page-header">
      <div>
        <h2 class="page-title">个人中心</h2>
        <p class="page-desc">查看当前账号身份信息并修改登录密码</p>
      </div>
    </div>
    <div class="card" style="max-width:600px">
      <div class="card-title">账号信息</div>
      <el-descriptions :column="2" border size="small">
        <el-descriptions-item label="姓名">{{ user?.realName }}</el-descriptions-item>
        <el-descriptions-item label="角色">{{ userStore.roleLabel }}</el-descriptions-item>
        <el-descriptions-item label="登录账号">{{ user?.username }}</el-descriptions-item>
        <el-descriptions-item label="学号 / 工号">{{ user?.studentNo || user?.teacherNo || '—' }}</el-descriptions-item>
        <el-descriptions-item label="院系">{{ user?.departmentName || '—' }}</el-descriptions-item>
        <el-descriptions-item label="班级 / 职称">{{ user?.className || user?.title || '—' }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ user?.phone || '—' }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ user?.email || '—' }}</el-descriptions-item>
      </el-descriptions>
    </div>
    <div class="card" style="max-width:600px">
      <div class="card-title">修改密码</div>
      <el-form label-width="100px" style="max-width:420px">
        <el-form-item label="原密码"><el-input v-model="pw.oldPassword" type="password" show-password /></el-form-item>
        <el-form-item label="新密码"><el-input v-model="pw.newPassword" type="password" show-password placeholder="不少于 6 位" /></el-form-item>
        <el-form-item label="确认密码"><el-input v-model="pw.confirm" type="password" show-password /></el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submit">确认修改</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const user = ref(userStore.user)
const pw = reactive({ oldPassword: '', newPassword: '', confirm: '' })

async function submit() {
  if (pw.newPassword.length < 6) return ElMessage.warning('新密码不少于 6 位')
  if (pw.newPassword !== pw.confirm) return ElMessage.warning('两次输入的新密码不一致')
  await api.changePassword({ oldPassword: pw.oldPassword, newPassword: pw.newPassword })
  ElMessage.success('密码修改成功，请重新登录')
  pw.oldPassword = pw.newPassword = pw.confirm = ''
  userStore.logout()
  window.location.href = '/login'
}
</script>
