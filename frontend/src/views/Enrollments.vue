<template>
  <div>
    <div class="page-header">
      <div>
        <h2 class="page-title">选课管理</h2>
        <p class="page-desc">查询教学班选课名单，教务管理员可添加或移除选课记录</p>
      </div>
      <el-button v-if="userStore.isAdmin" type="primary" @click="openAdd"><el-icon><Plus /></el-icon> 添加选课</el-button>
    </div>
    <div class="card">
      <div class="filter-bar">
        <el-select v-model="filters.teachingClassId" placeholder="全部教学班" clearable filterable @change="load(1)">
          <el-option v-for="t in teachingClasses" :key="t.id" :label="`${t.code} · ${t.course_name} · ${t.semester_name}`" :value="t.id" />
        </el-select>
        <el-input v-model="filters.keyword" placeholder="搜索姓名 / 学号" clearable @keyup.enter="load(1)" @clear="load(1)" />
        <el-button type="primary" @click="load(1)">查询</el-button>
      </div>
      <el-table :data="rows" v-loading="loading" stripe size="small">
        <el-table-column prop="teaching_class_code" label="教学班" width="100" />
        <el-table-column prop="course_name" label="课程" min-width="160" />
        <el-table-column prop="semester_name" label="学期" width="160" />
        <el-table-column prop="student_no" label="学号" width="120" />
        <el-table-column prop="student_name" label="姓名" width="90" />
        <el-table-column prop="class_name" label="行政班" width="170" />
        <el-table-column prop="teacher_name" label="任课教师" width="100" />
        <el-table-column prop="status" label="状态" width="80" align="center" />
        <el-table-column v-if="userStore.isAdmin" label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button link type="danger" size="small" @click="remove(row)">退选</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap">
        <el-pagination background layout="total, sizes, prev, pager, next" :total="total"
          v-model:current-page="page" v-model:page-size="size" :page-sizes="[10,20,50,100]"
          @current-change="load(page)" @size-change="load(1)" />
      </div>
    </div>

    <el-dialog v-model="addVisible" title="添加选课记录" width="460px">
      <el-form label-width="90px">
        <el-form-item label="教学班" required>
          <el-select v-model="addForm.teachingClassId" filterable style="width:100%">
            <el-option v-for="t in teachingClasses" :key="t.id" :label="`${t.code} · ${t.course_name} · ${t.semester_name}`" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学生" required>
          <el-select v-model="addForm.studentId" filterable style="width:100%">
            <el-option v-for="s in students" :key="s.id" :label="`${s.student_no} · ${s.name}`" :value="s.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAdd">确认添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../api'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const rows = ref([]), total = ref(0), page = ref(1), size = ref(20), loading = ref(false)
const teachingClasses = ref([]), students = ref([])
const filters = reactive({ teachingClassId: null, keyword: '' })
const addVisible = ref(false)
const addForm = reactive({ teachingClassId: null, studentId: null })

async function load(p = page.value) {
  loading.value = true
  page.value = p
  try {
    const res = await api.enrollments({ ...filters, page: p, size: size.value })
    rows.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}
async function openAdd() {
  addVisible.value = true
  if (!teachingClasses.value.length) teachingClasses.value = (await api.academicList('teaching-class', {})).data || []
  if (!students.value.length) students.value = (await api.academicList('student', { size: 500 })).data.list || []
}
async function saveAdd() {
  await api.enroll({ ...addForm })
  ElMessage.success('选课添加成功')
  addVisible.value = false
  load(1)
}
async function remove(row) {
  await ElMessageBox.confirm(`确认移除 ${row.student_name} 的《${row.course_name}》选课记录？`, '提示', { type: 'warning' })
  await api.unenroll(row.id)
  ElMessage.success('已移除')
  load()
}
onMounted(async () => {
  teachingClasses.value = (await api.academicList('teaching-class', {})).data || []
  if (userStore.isTeacher) filters.teachingClassId = teachingClasses.value.find(t => t.teacher_id === userStore.user?.teacherId)?.id || null
  await load(1)
})
</script>
