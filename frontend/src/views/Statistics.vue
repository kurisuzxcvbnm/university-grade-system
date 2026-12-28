<template>
  <div>
    <div class="page-header">
      <div>
        <h2 class="page-title">成绩统计分析</h2>
        <p class="page-desc">多维度分析教学质量、分数分布、课程难度与班级表现</p>
      </div>
      <el-select v-if="userStore.isTeacher" v-model="selectedTc" placeholder="选择教学班" filterable style="width:320px" @change="loadTeacher">
        <el-option v-for="t in myClasses" :key="t.id" :label="`${t.code} · ${t.course_name} · ${t.semester_name}`" :value="t.id" />
      </el-select>
    </div>

    <template v-if="userStore.isAdmin && overview">
      <div class="stat-grid">
        <div class="stat-card"><div class="stat-label">成绩总数</div><div class="stat-value">{{ overview.gradeCount }}</div></div>
        <div class="stat-card"><div class="stat-label">全校均分</div><div class="stat-value" style="color:var(--ugs-primary)">{{ overview.avgScore }}</div></div>
        <div class="stat-card"><div class="stat-label">最高分 / 最低分</div><div class="stat-value" style="font-size:20px">{{ overview.maxScore }} / {{ overview.minScore }}</div></div>
        <div class="stat-card"><div class="stat-label">及格率</div><div class="stat-value" style="color:var(--ugs-success)">{{ overview.passRate }}%</div></div>
      </div>
      <div class="chart-grid">
        <div class="card"><div class="card-title">分数段分布</div><Chart :option="distOption" /></div>
        <div class="card"><div class="card-title">学期均分趋势</div><Chart :option="semOption" /></div>
        <div class="card"><div class="card-title">各班级平均分 TOP 10</div><Chart :option="classOption" /></div>
        <div class="card"><div class="card-title">课程不及格率 TOP 10（重点关注）</div><Chart :option="courseOption" /></div>
      </div>
      <div class="card" style="margin-top:16px">
        <div class="card-title">全校绩点排名 TOP 10</div>
        <el-table :data="overview.topStudents || []" stripe size="small">
          <el-table-column type="index" label="名次" width="70" align="center" />
          <el-table-column prop="student_no" label="学号" width="120" />
          <el-table-column prop="student_name" label="姓名" width="90" />
          <el-table-column prop="class_name" label="班级" min-width="180" />
          <el-table-column prop="gpa" label="GPA" width="90" align="center" />
          <el-table-column prop="avg_score" label="平均分" width="90" align="center" />
          <el-table-column prop="course_count" label="课程数" width="90" align="center" />
        </el-table>
      </div>
    </template>

    <template v-if="userStore.isTeacher && teacherData">
      <div class="stat-grid">
        <div class="stat-card"><div class="stat-label">修读人数</div><div class="stat-value">{{ teacherData.count }}</div></div>
        <div class="stat-card"><div class="stat-label">平均分</div><div class="stat-value" style="color:var(--ugs-primary)">{{ teacherData.avgScore }}</div></div>
        <div class="stat-card"><div class="stat-label">最高 / 最低分</div><div class="stat-value" style="font-size:20px">{{ teacherData.maxScore }} / {{ teacherData.minScore }}</div></div>
        <div class="stat-card"><div class="stat-label">及格率</div><div class="stat-value" style="color:var(--ugs-success)">{{ teacherData.passRate }}%</div></div>
      </div>
      <div class="card">
        <div class="card-title">{{ teacherData.teachingClass?.course_name }} · 分数段分布</div>
        <Chart :option="teacherDistOption" />
      </div>
      <div class="card">
        <div class="card-title">学生成绩明细</div>
        <el-table :data="teacherData.grades || []" stripe size="small" max-height="420">
          <el-table-column prop="student_no" label="学号" width="120" />
          <el-table-column prop="student_name" label="姓名" width="90" />
          <el-table-column prop="class_name" label="班级" width="180" />
          <el-table-column prop="total_score" label="总评" width="80" align="center" />
          <el-table-column prop="grade_point" label="绩点" width="70" align="center" />
          <el-table-column prop="letter_grade" label="等级" width="100" align="center" />
          <el-table-column prop="status" label="状态" width="90" align="center" />
        </el-table>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { api } from '../api'
import { useUserStore } from '../store/user'
import Chart from '../utils/Chart.vue'

const userStore = useUserStore()
const overview = ref(null)
const teacherData = ref(null)
const myClasses = ref([])
const selectedTc = ref(null)

const distOption = computed(() => {
  const order = ['0-59', '60-69', '70-79', '80-89', '90-100']
  const map = Object.fromEntries((overview.value?.distribution || []).map(r => [r.bucket, r.cnt]))
  return {
    tooltip: { trigger: 'axis' }, grid: { left: 40, right: 20, top: 24, bottom: 30 },
    xAxis: { type: 'category', data: order }, yAxis: { type: 'value' },
    series: [{ type: 'bar', barWidth: '48%', data: order.map(k => map[k] || 0),
      itemStyle: { borderRadius: [5,5,0,0], color: p => ['#ef4444','#f59e0b','#38bdf8','#3b82f6','#22c55e'][p.dataIndex] },
      label: { show: true, position: 'top' } }]
  }
})
const semOption = computed(() => {
  const rows = overview.value?.bySemester || []
  return {
    tooltip: { trigger: 'axis' }, grid: { left: 40, right: 20, top: 24, bottom: 45 },
    xAxis: { type: 'category', data: rows.map(r => r.semester_name.replace('学年', '\n')) },
    yAxis: { type: 'value', min: 60, max: 95 },
    series: [{ name: '平均分', type: 'line', smooth: true, symbolSize: 9,
      data: rows.map(r => r.avg_score), lineStyle: { width: 3, color: '#1d4ed8' }, itemStyle: { color: '#1d4ed8' },
      areaStyle: { color: 'rgba(29,78,216,.12)' }, label: { show: true } }]
  }
})
const classOption = computed(() => {
  const rows = (overview.value?.byClass || []).slice(0, 10).reverse()
  return {
    tooltip: { trigger: 'axis' }, grid: { left: 150, right: 30, top: 16, bottom: 24 },
    xAxis: { type: 'value', min: 60, max: 100 },
    yAxis: { type: 'category', data: rows.map(r => r.class_name), axisLabel: { fontSize: 11, color: '#475569' } },
    series: [{ type: 'bar', data: rows.map(r => r.avg_score), barWidth: '60%',
      itemStyle: { color: '#0ea5e9', borderRadius: [0,5,5,0] }, label: { show: true, position: 'right' } }]
  }
})
const courseOption = computed(() => {
  const rows = (overview.value?.byCourse || []).slice(0, 10).reverse()
  return {
    tooltip: { trigger: 'axis' }, grid: { left: 160, right: 30, top: 16, bottom: 24 },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: rows.map(r => r.course_name), axisLabel: { fontSize: 11, color: '#475569' } },
    series: [{ type: 'bar', data: rows.map(r => r.fail_rate), barWidth: '60%',
      itemStyle: { color: '#f97316', borderRadius: [0,5,5,0] }, label: { show: true, position: 'right', formatter: '{c}%' } }]
  }
})
const teacherDistOption = computed(() => {
  const d = teacherData.value?.distribution || {}
  const order = ['0-59', '60-69', '70-79', '80-89', '90-100']
  return {
    tooltip: { trigger: 'axis' }, grid: { left: 40, right: 20, top: 24, bottom: 30 },
    xAxis: { type: 'category', data: order }, yAxis: { type: 'value' },
    series: [{ type: 'bar', barWidth: '46%', data: order.map(k => d[k] || 0),
      itemStyle: { borderRadius: [5,5,0,0], color: '#2563eb' }, label: { show: true, position: 'top' } }]
  }
})

async function loadTeacher() {
  if (!selectedTc.value) return
  const res = await api.teacherAnalysis(selectedTc.value)
  teacherData.value = res.data
}

onMounted(async () => {
  if (userStore.isAdmin) {
    const res = await api.statisticsOverview()
    overview.value = res.data
  } else if (userStore.isTeacher) {
    const res = await api.academicList('teaching-class', {})
    myClasses.value = (res.data || []).filter(t => t.teacher_id === userStore.user?.teacherId)
    if (myClasses.value.length) {
      selectedTc.value = myClasses.value[0].id
      await loadTeacher()
    }
  }
})
</script>
