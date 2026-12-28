<template>
  <div>
    <div class="page-header">
      <div>
        <h2 class="page-title">系统操作日志</h2>
        <p class="page-desc">记录登录、成绩录入/提交/复核、基础数据维护等关键操作</p>
      </div>
    </div>
    <div class="card">
      <el-table :data="rows" v-loading="loading" stripe size="small">
        <el-table-column prop="id" label="#" width="70" />
        <el-table-column prop="create_time" label="操作时间" width="180" />
        <el-table-column prop="operator_name" label="操作人" width="140" />
        <el-table-column prop="action" label="操作类型" width="140" />
        <el-table-column prop="target" label="目标对象" width="140" />
        <el-table-column prop="detail" label="详情" min-width="250" show-overflow-tooltip />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { api } from '../api'
const rows = ref([]), loading = ref(false)
onMounted(async () => {
  loading.value = true
  try { rows.value = (await api.logs(100)).data || [] }
  finally { loading.value = false }
})
</script>
