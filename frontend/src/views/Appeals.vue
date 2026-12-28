<template>
  <div>
    <div class="page-header">
      <div>
        <h2 class="page-title">成绩复核申请</h2>
        <p class="page-desc">学生发起复核，任课教师与教务管理员分级处理并留存意见</p>
      </div>
      <el-select v-model="status" placeholder="全部状态" clearable style="width:160px" @change="load">
        <el-option label="待处理" value="待处理" />
        <el-option label="已通过" value="已通过" />
        <el-option label="已驳回" value="已驳回" />
      </el-select>
    </div>
    <div class="card">
      <el-table :data="rows" v-loading="loading" stripe size="small">
        <el-table-column prop="id" label="#" width="60" />
        <el-table-column prop="student_no" label="学号" width="120" />
        <el-table-column prop="student_name" label="学生" width="90" />
        <el-table-column prop="class_name" label="班级" width="170" show-overflow-tooltip />
        <el-table-column prop="course_name" label="课程" min-width="150" />
        <el-table-column prop="total_score" label="当前总评" width="90" align="center" />
        <el-table-column prop="reason" label="复核理由" min-width="220" show-overflow-tooltip />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === '待处理' ? 'warning' : row.status === '已通过' ? 'success' : 'info'" size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="handle_remark" label="处理意见" min-width="180" show-overflow-tooltip />
        <el-table-column prop="create_time" label="申请时间" width="160" />
        <el-table-column v-if="userStore.isAdmin || userStore.isTeacher" label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === '待处理'" link type="primary" size="small" @click="openHandle(row)">处理</el-button>
            <span v-else style="color:var(--ugs-muted);font-size:12px">{{ row.handler_name || '—' }}</span>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="handleVisible" title="处理成绩复核申请" width="460px">
      <p style="font-size:13px;color:var(--ugs-muted);margin-top:0">
        {{ current?.student_name }} · {{ current?.course_name }} · 当前成绩 {{ current?.total_score }}
      </p>
      <p style="font-size:13px;background:#f8fafc;padding:10px;border-radius:8px">{{ current?.reason }}</p>
      <el-form label-width="80px">
        <el-form-item label="处理结果">
          <el-radio-group v-model="handleForm.status">
            <el-radio value="已通过">已通过</el-radio>
            <el-radio value="已驳回">已驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处理意见"><el-input v-model="handleForm.handleRemark" type="textarea" :rows="3" placeholder="填写核查结论" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleVisible = false">取消</el-button>
        <el-button type="primary" @click="submitHandle">确认提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const rows = ref([])
const loading = ref(false)
const status = ref('')
const handleVisible = ref(false)
const current = ref(null)
const handleForm = reactive({ status: '已通过', handleRemark: '' })

async function load() {
  loading.value = true
  try { rows.value = (await api.appeals(status.value || undefined)).data || [] }
  finally { loading.value = false }
}
function openHandle(row) {
  current.value = row
  handleForm.status = '已通过'
  handleForm.handleRemark = ''
  handleVisible.value = true
}
async function submitHandle() {
  await api.handleAppeal(current.value.id, { ...handleForm })
  ElMessage.success('处理完成')
  handleVisible.value = false
  load()
}
onMounted(load)
</script>
