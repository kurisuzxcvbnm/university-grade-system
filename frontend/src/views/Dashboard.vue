<template>
  <div>
    <div class="page-header">
      <div>
        <h2 class="page-title">{{ greeting }}，{{ userStore.user?.realName }}</h2>
        <p class="page-desc">{{ roleDesc }} · 数据实时来自教务业务库</p>
      </div>
      <el-tag type="primary" effect="dark" size="large">{{ userStore.roleLabel }}</el-tag>
    </div>

    <!-- 管理员工作台 -->
    <template v-if="userStore.isAdmin && data">
      <div class="stat-grid">
        <div class="stat-card"><div class="stat-icon"><User /></div><div class="stat-label">在校学生</div><div class="stat-value">{{ data.studentCount }}</div><div class="stat-sub">覆盖全部行政班级</div></div>
        <div class="stat-card"><div class="stat-icon"><School /></div><div class="stat-label">任课教师</div><div class="stat-value">{{ data.teacherCount }}</div><div class="stat-sub">跨 4 个院系</div></div>
        <div class="stat-card"><div class="stat-icon"><Notebook /></div><div class="stat-label">开课教学班</div><div class="stat-value">{{ data.teachingClassCount }}</div><div class="stat-sub">{{ data.courseCount }} 门课程</div></div>
        <div class="stat-card"><div class="stat-icon"><EditPen /></div><div class="stat-label">成绩记录</div><div class="stat-value">{{ data.gradeCount }}</div><div class="stat-sub">平均总评 {{ data.avgScore ?? '-' }} 分</div></div>
        <div class="stat-card"><div class="stat-icon"><TrendCharts /></div><div class="stat-label">总体及格率</div><div class="stat-value" style="color:var(--ugs-success)">{{ data.passRate }}%</div><div class="stat-sub">不及格 {{ data.failCount ?? 0 }} 人次</div></div>
        <div class="stat-card"><div class="stat-icon"><Warning /></div><div class="stat-label">待处理复核</div><div class="stat-value" style="color:var(--ugs-warning)">{{ data.pendingAppeals }}</div><div class="stat-sub">学生成绩申诉</div></div>
      </div>

      <div class="chart-grid">
        <div class="card">
          <div class="card-title">成绩分数段分布</div>
          <Chart :option="distOption" />
        </div>
        <div class="card">
          <div class="card-title">各学期平均分与及格率</div>
          <Chart :option="semesterOption" />
        </div>
      </div>

      <div class="chart-grid" style="margin-top:16px">
        <div class="card">
          <div class="card-title">成绩审核状态</div>
          <Chart :option="statusOption" />
        </div>
        <div class="card">
          <div class="card-title">绩点排名 TOP 8</div>
          <el-table :data="data.topStudents || []" size="small" stripe>
            <el-table-column type="index" label="#" width="48" />
            <el-table-column prop="student_name" label="姓名" />
            <el-table-column prop="class_name" label="班级" show-overflow-tooltip />
            <el-table-column prop="gpa" label="GPA" width="80" align="center" />
          </el-table>
        </div>
      </div>

      <div class="card">
        <div class="card-title">最近系统操作</div>
        <el-table :data="data.recentLogs || []" size="small" stripe>
          <el-table-column prop="create_time" label="时间" width="170" />
          <el-table-column prop="operator_name" label="操作人" width="130" />
          <el-table-column prop="action" label="动作" width="140" />
          <el-table-column prop="target" label="对象" width="140" />
          <el-table-column prop="detail" label="详情" show-overflow-tooltip />
        </el-table>
      </div>
    </template>

    <!-- 教师工作台 -->
    <template v-else-if="userStore.isTeacher && data">
      <div class="stat-grid">
        <div class="stat-card"><div class="stat-icon"><Reading /></div><div class="stat-label">我的教学班</div><div class="stat-value">{{ data.teachingClassCount }}</div><div class="stat-sub">本学期及历史开课</div></div>
        <div class="stat-card"><div class="stat-icon"><User /></div><div class="stat-label">授课学生</div><div class="stat-value">{{ data.studentCount }}</div><div class="stat-sub">选课人次合计</div></div>
        <div class="stat-card"><div class="stat-icon"><EditPen /></div><div class="stat-label">草稿成绩</div><div class="stat-value" style="color:var(--ugs-warning)">{{ data.draftCount }}</div><div class="stat-sub">待完善并提交</div></div>
        <div class="stat-card"><div class="stat-icon"><Promotion /></div><div class="stat-label">待审核成绩</div><div class="stat-value" style="color:var(--ugs-primary)">{{ data.submittedCount }}</div><div class="stat-sub">已提交教务处</div></div>
        <div class="stat-card"><div class="stat-icon"><CircleCheck /></div><div class="stat-label">已复核归档</div><div class="stat-value" style="color:var(--ugs-success)">{{ data.reviewedCount }}</div><div class="stat-sub">成绩已生效</div></div>
      </div>
      <div class="card">
        <div class="card-title">我的开课列表</div>
        <el-table :data="data.teachingClasses || []" stripe>
          <el-table-column prop="code" label="教学班" width="120" />
          <el-table-column prop="course_name" label="课程名称" min-width="160" />
          <el-table-column prop="semester_name" label="学期" width="180" />
          <el-table-column prop="class_time" label="上课时间" width="130" />
          <el-table-column prop="location" label="地点" width="120" />
          <el-table-column prop="enrolled_count" label="选课人数" width="100" align="center" />
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button link type="primary" @click="$router.push({ path: '/grades', query: { teachingClassId: row.id } })">录入成绩</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </template>

    <!-- 学生工作台 -->
    <template v-else-if="userStore.isStudent && data">
      <div class="stat-grid">
        <div class="stat-card"><div class="stat-icon"><Trophy /></div><div class="stat-label">累计平均绩点 GPA</div><div class="stat-value" style="color:var(--ugs-primary)">{{ data.gpa }}</div><div class="stat-sub">4.0 分制加权平均</div></div>
        <div class="stat-card"><div class="stat-icon"><Notebook /></div><div class="stat-label">已修课程门数</div><div class="stat-value">{{ data.courseCount }}</div><div class="stat-sub">含各学期修读记录</div></div>
        <div class="stat-card"><div class="stat-icon"><Collection /></div><div class="stat-label">已获学分</div><div class="stat-value">{{ data.totalCredits }}</div><div class="stat-sub">已复核成绩合计</div></div>
        <div class="stat-card"><div class="stat-icon"><Warning /></div><div class="stat-label">复核申请</div><div class="stat-value">{{ data.pendingAppeals }}</div><div class="stat-sub">可前往成绩复核查看</div></div>
      </div>
      <div class="card">
        <div class="card-title">我的最新成绩</div>
        <el-table :data="data.recentGrades || []" stripe size="small">
          <el-table-column prop="semester_name" label="学期" width="170" />
          <el-table-column prop="course_name" label="课程" min-width="150" />
          <el-table-column prop="credits" label="学分" width="70" align="center" />
          <el-table-column prop="total_score" label="总评" width="80" align="center">
            <template #default="{ row }"><span :class="row.total_score >= 60 ? 'score-pass' : 'score-fail'">{{ row.total_score }}</span></template>
          </el-table-column>
          <el-table-column prop="letter_grade" label="等级" width="110" align="center" />
          <el-table-column prop="status" label="状态" width="90" align="center" />
        </el-table>
        <div style="margin-top:14px">
          <el-button type="primary" plain @click="$router.push('/transcript')">查看完整成绩单</el-button>
        </div>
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
const data = ref(null)
const greeting = computed(() => {
  const h = new Date().getHours()
  return h < 11 ? '早上好' : h < 14 ? '中午好' : h < 18 ? '下午好' : '晚上好'
})
const roleDesc = computed(() => ({
  ADMIN: '统筹全校教学运行与成绩审核',
  TEACHER: '教学班成绩录入、提交与学情分析',
  STUDENT: '成绩查询、绩点核算与复核申请'
})[userStore.user?.role] || '')

const distOption = computed(() => {
  const rows = data.value?.distribution || []
  const order = ['0-59', '60-69', '70-79', '80-89', '90-100']
  const map = Object.fromEntries(rows.map(r => [r.bucket, r.cnt]))
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 24, bottom: 30 },
    xAxis: { type: 'category', data: order, axisLabel: { color: '#64748b' } },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#e2e8f0' } } },
    series: [{
      type: 'bar', barWidth: '48%',
      data: order.map(k => map[k] || 0),
      itemStyle: { borderRadius: [6, 6, 0, 0], color: p => ['#ef4444','#f59e0b','#38bdf8','#3b82f6','#22c55e'][p.dataIndex] },
      label: { show: true, position: 'top', color: '#475569' }
    }]
  }
})
const semesterOption = computed(() => {
  const rows = data.value?.bySemester || []
  return {
    tooltip: { trigger: 'axis' },
    legend: { data: ['平均分', '及格率(%)'], bottom: 0, textStyle: { color: '#64748b' } },
    grid: { left: 40, right: 40, top: 24, bottom: 44 },
    xAxis: { type: 'category', data: rows.map(r => r.semester_name.replace('学年', '\n')), axisLabel: { color: '#64748b', fontSize: 11 } },
    yAxis: [{ type: 'value', min: 50, max: 100 }, { type: 'value', min: 0, max: 100 }],
    series: [
      { name: '平均分', type: 'bar', data: rows.map(r => r.avg_score), barWidth: '32%', itemStyle: { color: '#3b82f6', borderRadius: [5,5,0,0] } },
      { name: '及格率(%)', type: 'line', yAxisIndex: 1, data: rows.map(r => r.pass_rate), smooth: true, itemStyle: { color: '#16a34a' }, lineStyle: { width: 3 } }
    ]
  }
})
const statusOption = computed(() => {
  const rows = data.value?.statusCounts || []
  const colors = { '已复核': '#16a34a', '已提交': '#3b82f6', '草稿': '#f59e0b' }
  return {
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, textStyle: { color: '#64748b' } },
    series: [{
      type: 'pie', radius: ['45%', '70%'], center: ['50%', '44%'],
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { formatter: '{b}: {c}' },
      data: rows.map(r => ({ name: r.status, value: r.cnt, itemStyle: { color: colors[r.status] || '#94a3b8' } }))
    }]
  }
})

onMounted(async () => {
  const res = await api.dashboard()
  data.value = res.data
})
</script>
