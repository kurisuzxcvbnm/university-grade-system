<template>
  <div>
    <div class="page-header">
      <div>
        <h2 class="page-title">成绩单与绩点排名</h2>
        <p class="page-desc">按学期汇总课程成绩、学分绩点与班级排名</p>
      </div>
      <div style="display:flex;gap:10px">
        <el-select v-if="userStore.isAdmin" v-model="studentId" filterable placeholder="选择学生" style="width:260px" @change="load">
          <el-option v-for="s in students" :key="s.id" :label="`${s.student_no} · ${s.name}`" :value="s.id" />
        </el-select>
        <el-button type="primary" plain @click="printPage"><el-icon><Printer /></el-icon> 打印成绩单</el-button>
      </div>
    </div>

    <template v-if="data">
      <div class="card">
        <div class="transcript-head">
          <div>
            <div style="font-size:19px;font-weight:700">{{ data.student?.name }} · 成绩单</div>
            <div style="font-size:13px;color:var(--ugs-muted);margin-top:6px">
              学号：{{ data.student?.student_no }} ｜ 班级：{{ data.student?.class_name }} ｜ 专业：{{ data.student?.major_name }} ｜ 院系：{{ data.student?.department_name }}
            </div>
          </div>
          <div class="gpa-badge">
            <div style="font-size:12px;color:#93c5fd">累计平均绩点 GPA</div>
            <div style="font-size:28px;font-weight:750">{{ data.gpa }}</div>
          </div>
        </div>
        <div class="stat-grid" style="margin:16px 0 0">
          <div class="stat-card"><div class="stat-label">已获学分</div><div class="stat-value">{{ data.totalCredits }}</div></div>
          <div class="stat-card"><div class="stat-label">总学分绩点</div><div class="stat-value">{{ data.totalCreditPoints }}</div></div>
          <div class="stat-card"><div class="stat-label">班级排名</div><div class="stat-value">{{ data.classRank > 0 ? data.classRank : '-' }} <span style="font-size:14px;color:var(--ugs-muted)">/ {{ data.classSize }}</span></div></div>
          <div class="stat-card"><div class="stat-label">修读课程</div><div class="stat-value">{{ data.grades?.length || 0 }}</div></div>
        </div>
      </div>

      <div class="card">
        <div class="card-title">学期汇总</div>
        <el-table :data="data.semesters || []" stripe size="small">
          <el-table-column prop="semester_name" label="学期" min-width="180" />
          <el-table-column prop="course_count" label="课程门数" width="100" align="center" />
          <el-table-column prop="earned_credits" label="获得学分" width="100" align="center" />
          <el-table-column prop="avg_score" label="平均分" width="100" align="center" />
          <el-table-column prop="gpa" label="学期 GPA" width="110" align="center" />
        </el-table>
      </div>

      <div class="card">
        <div class="card-title">全部课程成绩明细</div>
        <el-table :data="data.grades || []" stripe size="small" max-height="480">
          <el-table-column prop="semester_name" label="学期" width="150" />
          <el-table-column prop="course_code" label="课程代码" width="100" />
          <el-table-column prop="course_name" label="课程名称" min-width="160" />
          <el-table-column prop="course_type" label="类别" width="75" align="center" />
          <el-table-column prop="credits" label="学分" width="65" align="center" />
          <el-table-column prop="total_score" label="总评" width="75" align="center">
            <template #default="{ row }"><span :class="row.total_score >= 60 ? 'score-pass' : 'score-fail'">{{ row.total_score }}</span></template>
          </el-table-column>
          <el-table-column prop="grade_point" label="绩点" width="65" align="center" />
          <el-table-column prop="credit_point" label="学分绩点" width="90" align="center" />
          <el-table-column prop="letter_grade" label="等级" width="100" align="center" />
          <el-table-column prop="status" label="状态" width="90" align="center" />
        </el-table>
      </div>

      <div class="card">
        <div class="card-title">班级 GPA 排名（前 20）</div>
        <el-table :data="data.ranking || []" stripe size="small">
          <el-table-column type="index" label="名次" width="70" align="center" />
          <el-table-column prop="student_no" label="学号" width="130" />
          <el-table-column prop="student_name" label="姓名" width="100" />
          <el-table-column prop="gpa" label="GPA" width="100" align="center" />
          <el-table-column prop="avg_score" label="平均分" width="100" align="center" />
        </el-table>
      </div>
    </template>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { api } from '../api'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const data = ref(null)
const studentId = ref(null)
const students = ref([])

async function load() {
  const res = await api.transcript(studentId.value)
  data.value = res.data
}
function printPage() { window.print() }

onMounted(async () => {
  if (userStore.isAdmin) {
    const res = await api.academicList('student', { size: 500 })
    students.value = res.data.list || []
    studentId.value = students.value[0]?.id
  }
  await load()
})
</script>

<style scoped>
.transcript-head { display: flex; justify-content: space-between; align-items: center; gap: 16px; flex-wrap: wrap; }
.gpa-badge {
  background: linear-gradient(135deg, #1d4ed8, #0ea5e9);
  color: #fff; padding: 12px 22px; border-radius: 12px; text-align: center; min-width: 150px;
}
@media print {
  .page-header, .el-button, .el-select { display: none !important; }
  .card { box-shadow: none; border: none; break-inside: avoid; }
}
</style>
