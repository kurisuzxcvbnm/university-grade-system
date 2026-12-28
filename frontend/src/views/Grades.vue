<template>
  <div>
    <div class="page-header">
      <div>
        <h2 class="page-title">成绩管理</h2>
        <p class="page-desc">按角色权限进行成绩录入、提交、复核、查询与导出</p>
      </div>
      <div class="header-actions">
        <el-button v-if="!userStore.isStudent" type="success" plain @click="doExport">
          <el-icon><Download /></el-icon> 导出 CSV
        </el-button>
        <el-button v-if="userStore.isAdmin || userStore.isTeacher" type="primary" @click="openEntry">
          <el-icon><Plus /></el-icon> 录入成绩
        </el-button>
      </div>
    </div>

    <div class="card">
      <div class="filter-bar">
        <el-select v-model="filters.semesterId" placeholder="全部学期" clearable @change="load(1)">
          <el-option v-for="s in meta.semesters || []" :key="s.id" :label="s.name" :value="s.id" />
        </el-select>
        <el-select v-if="userStore.isAdmin" v-model="filters.classId" placeholder="全部班级" clearable filterable @change="load(1)">
          <el-option v-for="c in meta.classes || []" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-select v-if="!userStore.isStudent" v-model="filters.teachingClassId" placeholder="全部教学班" clearable filterable @change="load(1)">
          <el-option v-for="t in teachingClasses" :key="t.id" :label="`${t.code} · ${t.course_name} · ${t.teacher_name}`" :value="t.id" />
        </el-select>
        <el-select v-model="filters.status" placeholder="审核状态" clearable @change="load(1)">
          <el-option label="草稿" value="草稿" />
          <el-option label="已提交" value="已提交" />
          <el-option label="已复核" value="已复核" />
        </el-select>
        <el-select v-model="filters.passStatus" placeholder="通过情况" clearable @change="load(1)">
          <el-option label="通过" value="通过" />
          <el-option label="不通过" value="不通过" />
        </el-select>
        <el-input v-model="filters.keyword" class="wide" placeholder="搜索姓名 / 学号 / 课程" clearable @keyup.enter="load(1)" @clear="load(1)" />
        <el-button type="primary" @click="load(1)">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </div>

      <div class="table-toolbar">
        <span style="font-size:13px;color:var(--ugs-muted)">共 {{ total }} 条成绩记录</span>
        <div v-if="userStore.isAdmin || userStore.isTeacher">
          <el-button v-if="userStore.isTeacher" type="primary" size="small" :disabled="!selected.length" @click="submitSelected">
            提交审核（{{ selected.length }}）
          </el-button>
          <template v-if="userStore.isAdmin">
            <el-button type="success" size="small" :disabled="!selected.length" @click="reviewSelected('通过')">复核通过</el-button>
            <el-button type="warning" size="small" :disabled="!selected.length" @click="reviewSelected('驳回')">驳回修改</el-button>
          </template>
        </div>
      </div>

      <el-table :data="rows" v-loading="loading" stripe border size="small" @selection-change="v => selected = v" :row-key="r => r.id">
        <el-table-column v-if="userStore.isAdmin || userStore.isTeacher" type="selection" width="42" />
        <el-table-column prop="semester_name" label="学期" width="150" show-overflow-tooltip />
        <el-table-column prop="student_no" label="学号" width="115" />
        <el-table-column prop="student_name" label="姓名" width="80" />
        <el-table-column prop="class_name" label="班级" width="170" show-overflow-tooltip />
        <el-table-column prop="course_name" label="课程" min-width="150" show-overflow-tooltip />
        <el-table-column prop="teaching_class_code" label="教学班" width="95" />
        <el-table-column prop="credits" label="学分" width="60" align="center" />
        <el-table-column prop="regular_score" label="平时" width="62" align="center" />
        <el-table-column prop="midterm_score" label="期中" width="62" align="center" />
        <el-table-column prop="final_score" label="期末" width="62" align="center" />
        <el-table-column prop="lab_score" label="实验" width="62" align="center" />
        <el-table-column label="总评" width="70" align="center">
          <template #default="{ row }">
            <span :class="row.total_score >= 60 ? 'score-pass' : 'score-fail'">{{ row.total_score }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="grade_point" label="绩点" width="60" align="center" />
        <el-table-column prop="letter_grade" label="等级" width="95" align="center" />
        <el-table-column label="状态" width="88" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small" effect="light">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column v-if="userStore.isStudent" label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openAppeal(row)">申请复核</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination background layout="total, sizes, prev, pager, next, jumper"
          :total="total" v-model:current-page="page" v-model:page-size="size"
          :page-sizes="[10, 20, 50, 100]" @current-change="load(page)" @size-change="load(1)" />
      </div>
    </div>

    <!-- 成绩录入弹窗 -->
    <el-dialog v-model="entryVisible" title="录入 / 修改成绩" width="520px" destroy-on-close>
      <el-form :model="entry" label-width="90px">
        <el-form-item label="教学班" required>
          <el-select v-model="entry.teachingClassId" filterable placeholder="选择教学班" style="width:100%" @change="onTcChange">
            <el-option v-for="t in myTeachingClasses" :key="t.id" :label="`${t.code} · ${t.course_name} · ${t.semester_name}`" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学生" required>
          <el-select v-model="entry.studentId" filterable placeholder="选择选课学生" style="width:100%">
            <el-option v-for="e in classStudents" :key="e.student_id" :label="`${e.student_no} · ${e.student_name}`" :value="e.student_id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="10">
          <el-col :span="12"><el-form-item label="平时成绩"><el-input-number v-model="entry.regularScore" :min="0" :max="100" :step="1" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="期中成绩"><el-input-number v-model="entry.midtermScore" :min="0" :max="100" :step="1" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="期末成绩" required><el-input-number v-model="entry.finalScore" :min="0" :max="100" :step="1" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="实验成绩"><el-input-number v-model="entry.labScore" :min="0" :max="100" :step="1" style="width:100%" placeholder="可留空" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="备注"><el-input v-model="entry.remark" placeholder="选填" /></el-form-item>
        <el-alert :closable="false" type="info" :title="`实时总评预估：${previewTotal} 分（平时 30% + 期中 20% + 期末 ${entry.labScore !== null && entry.labScore !== undefined ? '40% + 实验 10%' : '50%'}）`" />
      </el-form>
      <template #footer>
        <el-button @click="entryVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveEntry">保存成绩</el-button>
      </template>
    </el-dialog>

    <!-- 复核申请弹窗 -->
    <el-dialog v-model="appealVisible" title="提交成绩复核申请" width="460px">
      <p style="font-size:13px;color:var(--ugs-muted);margin-top:0">
        课程：{{ appealTarget?.course_name }} · 当前总评：{{ appealTarget?.total_score }} 分
      </p>
      <el-input v-model="appealReason" type="textarea" :rows="4" placeholder="请详细说明复核理由（如阅卷、登分、权重计算等）" />
      <template #footer>
        <el-button @click="appealVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAppeal">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../api'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const meta = computed(() => userStore.meta || {})
const rows = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(20)
const loading = ref(false)
const selected = ref([])
const filters = reactive({ semesterId: null, classId: null, teachingClassId: null, status: '', passStatus: '', keyword: '' })
const teachingClasses = ref([])
const myTeachingClasses = ref([])
const classStudents = ref([])

const entryVisible = ref(false)
const saving = ref(false)
const entry = reactive({ teachingClassId: null, studentId: null, regularScore: 90, midtermScore: 85, finalScore: 85, labScore: null, remark: '' })
const appealVisible = ref(false)
const appealTarget = ref(null)
const appealReason = ref('')

const previewTotal = computed(() => {
  const r = Number(entry.regularScore || 0), m = Number(entry.midtermScore || 0), f = Number(entry.finalScore || 0)
  const total = entry.labScore !== null && entry.labScore !== undefined
    ? r * .3 + m * .2 + f * .4 + Number(entry.labScore) * .1
    : r * .3 + m * .2 + f * .5
  return Math.round(total * 10) / 10
})

function statusType(s) {
  return s === '已复核' ? 'success' : s === '已提交' ? 'primary' : 'warning'
}

async function load(p = page.value) {
  loading.value = true
  page.value = p
  try {
    const res = await api.grades({ ...filters, page: p, size: size.value })
    rows.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

function resetFilters() {
  Object.assign(filters, { semesterId: null, classId: null, teachingClassId: null, status: '', passStatus: '', keyword: '' })
  load(1)
}

async function loadTeachingClasses() {
  const res = await api.academicList('teaching-class', {})
  teachingClasses.value = res.data || []
  myTeachingClasses.value = userStore.isTeacher
    ? teachingClasses.value.filter(t => t.teacher_id === userStore.user?.teacherId)
    : teachingClasses.value
}

async function onTcChange() {
  if (!entry.teachingClassId) { classStudents.value = []; return }
  const res = await api.enrollments({ teachingClassId: entry.teachingClassId, status: '正常', size: 200 })
  classStudents.value = res.data.list || []
}

async function openEntry() {
  Object.assign(entry, { teachingClassId: null, studentId: null, regularScore: 90, midtermScore: 85, finalScore: 85, labScore: null, remark: '' })
  await loadTeachingClasses()
  entryVisible.value = true
}

async function saveEntry() {
  if (!entry.teachingClassId || !entry.studentId) return ElMessage.warning('请选择教学班与学生')
  saving.value = true
  try {
    await api.saveGrade({
      teachingClassId: entry.teachingClassId, studentId: entry.studentId,
      regularScore: entry.regularScore, midtermScore: entry.midtermScore,
      finalScore: entry.finalScore, labScore: entry.labScore, remark: entry.remark
    })
    ElMessage.success('成绩保存成功')
    entryVisible.value = false
    load(1)
  } finally { saving.value = false }
}

async function submitSelected() {
  await api.submitGrades({ ids: selected.value.map(r => r.id) })
  ElMessage.success('已提交教务审核')
  load()
}

async function reviewSelected(action) {
  await api.reviewGrades({ ids: selected.value.map(r => r.id), action })
  ElMessage.success(`已${action} ${selected.value.length} 条成绩`)
  load()
}

function doExport() {
  const url = api.exportGradesUrl({ ...filters })
  window.open(url, '_blank')
}

function openAppeal(row) {
  appealTarget.value = row
  appealReason.value = ''
  appealVisible.value = true
}

async function submitAppeal() {
  if (!appealReason.value.trim()) return ElMessage.warning('请填写复核理由')
  await api.createAppeal({ gradeId: appealTarget.value.id, reason: appealReason.value.trim() })
  ElMessage.success('复核申请已提交')
  appealVisible.value = false
}

watch(() => userStore.meta?.currentSemester, () => {
  if (!filters.semesterId && userStore.meta?.currentSemester) filters.semesterId = userStore.meta.currentSemester.id
}, { immediate: true })

onMounted(async () => {
  await loadTeachingClasses()
  if (userStore.meta?.currentSemester && !filters.semesterId) filters.semesterId = userStore.meta.currentSemester.id
  if (userStore.isStudent) filters.semesterId = null
  if (userStore.isTeacher && !filters.teachingClassId) {
    const mine = myTeachingClasses.value.filter(t => t.semester_id === filters.semesterId)
    if (mine.length) filters.teachingClassId = mine[0].id
  }
  await load(1)
})
</script>
