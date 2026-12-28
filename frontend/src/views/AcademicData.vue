<template>
  <div>
    <div class="page-header">
      <div>
        <h2 class="page-title">基础数据管理</h2>
        <p class="page-desc">统一维护院系、专业、班级、师生档案、课程、学期与开课信息</p>
      </div>
    </div>

    <el-tabs v-model="active" type="card" @tab-change="onTab">
      <el-tab-pane v-for="t in tabs" :key="t.key" :label="t.label" :name="t.key" />
    </el-tabs>

    <div class="card">
      <div class="table-toolbar">
        <el-input v-model="keyword" placeholder="搜索关键字" clearable style="width:240px" @keyup.enter="load" @clear="load" />
        <el-button type="primary" @click="load">查询</el-button>
        <el-button type="primary" @click="openAdd"><el-icon><Plus /></el-icon> 新增{{ currentTab.label }}</el-button>
      </div>
      <el-table :data="rows" v-loading="loading" stripe size="small" border>
        <el-table-column v-for="c in currentTab.columns" :key="c.prop" :prop="c.prop" :label="c.label"
          :width="c.width || 130" :min-width="c.minWidth" show-overflow-tooltip align="center" />
        <el-table-column label="操作" width="140" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="(form.id ? '编辑' : '新增') + currentTab.label" width="600px" destroy-on-close>
      <el-form :model="form" label-width="110px">
        <el-row :gutter="12">
          <el-col v-for="f in currentTab.fields" :key="f.name" :span="f.span || 12">
            <el-form-item :label="f.label" :required="f.required">
              <el-select v-if="f.type === 'select'" v-model="form[f.name]" filterable clearable style="width:100%" :placeholder="`请选择${f.label}`">
                <el-option v-for="o in options(f.source)" :key="o.value" :label="o.label" :value="o.value" />
              </el-select>
              <el-input v-else-if="f.type === 'textarea'" v-model="form[f.name]" type="textarea" :rows="2" />
              <el-input v-else-if="f.type === 'password'" v-model="form[f.name]" type="password" show-password :placeholder="form.id ? '留空则不修改密码' : '默认 123456'" />
              <el-input-number v-else-if="f.type === 'number'" v-model="form[f.name]" :min="0" :step="f.step || 1" style="width:100%" />
              <el-input v-else v-model="form[f.name]" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../api'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const meta = computed(() => userStore.meta || {})
const active = ref('department')
const keyword = ref('')
const rows = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const form = reactive({})

const tabs = [
  { key: 'department', label: '院系', columns: [{prop:'code',label:'代码'},{prop:'name',label:'名称',minWidth:150},{prop:'dean',label:'院长'},{prop:'office',label:'办公室',minWidth:150}],
    fields: [{name:'code',label:'院系代码',required:true},{name:'name',label:'院系名称',required:true},{name:'dean',label:'院长'},{name:'office',label:'办公地点'}] },
  { key: 'major', label: '专业', columns: [{prop:'code',label:'专业代码'},{prop:'name',label:'专业名称',minWidth:180},{prop:'department_name',label:'所属院系',minWidth:150},{prop:'degree',label:'学位'},{prop:'duration_years',label:'学制'}],
    fields: [{name:'code',label:'专业代码',required:true},{name:'name',label:'专业名称',required:true},{name:'departmentId',label:'所属院系',type:'select',source:'departments',required:true},{name:'degree',label:'授予学位'},{name:'durationYears',label:'学制(年)',type:'number'}] },
  { key: 'class', label: '行政班级', columns: [{prop:'code',label:'班级代码'},{prop:'name',label:'班级名称',minWidth:190},{prop:'major_name',label:'专业',minWidth:170},{prop:'grade',label:'年级'},{prop:'student_count',label:'学生数'},{prop:'head_teacher_name',label:'班主任'}],
    fields: [{name:'code',label:'班级代码',required:true},{name:'name',label:'班级名称',required:true},{name:'majorId',label:'所属专业',type:'select',source:'majors',required:true},{name:'grade',label:'入学年级',type:'number',required:true},{name:'classSize',label:'核定人数',type:'number'},{name:'headTeacherId',label:'班主任',type:'select',source:'teachers'}] },
  { key: 'teacher', label: '教师', columns: [{prop:'teacher_no',label:'工号'},{prop:'name',label:'姓名'},{prop:'gender',label:'性别'},{prop:'title',label:'职称'},{prop:'department_name',label:'院系',minWidth:150},{prop:'phone',label:'电话'},{prop:'username',label:'登录账号'}],
    fields: [{name:'teacherNo',label:'工号',required:true},{name:'name',label:'姓名',required:true},{name:'gender',label:'性别',type:'select',source:'genders'},{name:'title',label:'职称',type:'select',source:'titles'},{name:'departmentId',label:'所属院系',type:'select',source:'departments',required:true},{name:'phone',label:'电话'},{name:'email',label:'邮箱'},{name:'password',label:'初始密码',type:'password'}] },
  { key: 'student', label: '学生', columns: [{prop:'student_no',label:'学号'},{prop:'name',label:'姓名'},{prop:'gender',label:'性别'},{prop:'class_name',label:'行政班',minWidth:180},{prop:'major_name',label:'专业',minWidth:170},{prop:'enrollment_year',label:'年级'},{prop:'status',label:'状态'},{prop:'username',label:'登录账号'}],
    fields: [{name:'studentNo',label:'学号',required:true},{name:'name',label:'姓名',required:true},{name:'gender',label:'性别',type:'select',source:'genders'},{name:'birthday',label:'出生日期'},{name:'classId',label:'行政班',type:'select',source:'classes',required:true},{name:'majorId',label:'专业',type:'select',source:'majors'},{name:'departmentId',label:'院系',type:'select',source:'departments'},{name:'enrollmentYear',label:'入学年份',type:'number'},{name:'phone',label:'电话'},{name:'email',label:'邮箱'},{name:'status',label:'学籍状态',type:'select',source:'stuStatus'},{name:'password',label:'初始密码',type:'password'}] },
  { key: 'course', label: '课程', columns: [{prop:'code',label:'课程代码'},{prop:'name',label:'课程名称',minWidth:180},{prop:'credits',label:'学分'},{prop:'hours',label:'学时'},{prop:'course_type',label:'类别'},{prop:'department_name',label:'开课院系',minWidth:150},{prop:'teacher_name',label:'负责人'}],
    fields: [{name:'code',label:'课程代码',required:true},{name:'name',label:'课程名称',required:true},{name:'credits',label:'学分',type:'number',step:0.5,required:true},{name:'hours',label:'总学时',type:'number'},{name:'theoryHours',label:'理论学时',type:'number'},{name:'labHours',label:'实验学时',type:'number'},{name:'courseType',label:'课程类别',type:'select',source:'courseTypes'},{name:'departmentId',label:'开课院系',type:'select',source:'departments'},{name:'teacherId',label:'课程负责人',type:'select',source:'teachers'},{name:'description',label:'课程简介',type:'textarea',span:24}] },
  { key: 'semester', label: '学期', columns: [{prop:'code',label:'学期代码'},{prop:'name',label:'学期名称',minWidth:200},{prop:'start_date',label:'开始日期'},{prop:'end_date',label:'结束日期'},{prop:'is_current',label:'当前学期'}],
    fields: [{name:'code',label:'学期代码',required:true},{name:'name',label:'学期名称',required:true},{name:'startDate',label:'开始日期'},{name:'endDate',label:'结束日期'},{name:'isCurrent',label:'是否当前(0/1)',type:'number'}] },
  { key: 'teaching-class', label: '开课教学班', columns: [{prop:'code',label:'教学班'},{prop:'course_name',label:'课程',minWidth:170},{prop:'teacher_name',label:'教师'},{prop:'semester_name',label:'学期',minWidth:170},{prop:'class_time',label:'上课时间'},{prop:'location',label:'地点'},{prop:'enrolled_count',label:'已选'},{prop:'capacity',label:'容量'}],
    fields: [{name:'code',label:'教学班代码',required:true},{name:'courseId',label:'课程',type:'select',source:'courses',required:true},{name:'teacherId',label:'任课教师',type:'select',source:'teachers',required:true},{name:'semesterId',label:'学期',type:'select',source:'semesters',required:true},{name:'classTime',label:'上课时间'},{name:'location',label:'上课地点'},{name:'capacity',label:'容量',type:'number'},{name:'weekRange',label:'周次'},{name:'targetClassIds',label:'面向班级ID',span:24}] },
  { key: 'user', label: '系统账号', columns: [{prop:'username',label:'账号'},{prop:'real_name',label:'姓名'},{prop:'role',label:'角色'},{prop:'phone',label:'电话'},{prop:'email',label:'邮箱',minWidth:160},{prop:'status',label:'状态'}],
    fields: [{name:'username',label:'账号',required:true},{name:'password',label:'密码',type:'password'},{name:'realName',label:'姓名',required:true},{name:'role',label:'角色',type:'select',source:'roles',required:true},{name:'phone',label:'电话'},{name:'email',label:'邮箱'},{name:'status',label:'状态',type:'select',source:'userStatus'}] }
]

const currentTab = computed(() => tabs.find(t => t.key === active.value) || tabs[0])

function options(source) {
  const map = {
    departments: (meta.value.departments || []).map(x => ({ label: x.name, value: x.id })),
    majors: (meta.value.majors || []).map(x => ({ label: x.name, value: x.id })),
    classes: (meta.value.classes || []).map(x => ({ label: x.name, value: x.id })),
    teachers: (meta.value.teachers || []).map(x => ({ label: `${x.name}(${x.teacher_no})`, value: x.id })),
    courses: (meta.value.courses || []).map(x => ({ label: `${x.code} ${x.name}`, value: x.id })),
    semesters: (meta.value.semesters || []).map(x => ({ label: x.name, value: x.id })),
    genders: [{label:'男',value:'男'},{label:'女',value:'女'}],
    titles: ['教授','副教授','讲师','助教'].map(x => ({label:x,value:x})),
    stuStatus: ['在读','休学','毕业'].map(x => ({label:x,value:x})),
    courseTypes: ['必修','选修','实践'].map(x => ({label:x,value:x})),
    roles: ['ADMIN','TEACHER','STUDENT'].map(x => ({label:x,value:x})),
    userStatus: [{label:'正常',value:'正常'},{label:'停用',value:'停用'}]
  }
  return map[source] || []
}

async function load() {
  loading.value = true
  try {
    const res = await api.academicList(active.value, active.value === 'student' || active.value === 'user' ? { keyword: keyword.value, size: 100 } : { keyword: keyword.value })
    rows.value = Array.isArray(res.data) ? res.data : (res.data.list || [])
  } finally { loading.value = false }
}
function onTab() { keyword.value = ''; load() }
function openAdd() {
  Object.keys(form).forEach(k => delete form[k])
  dialogVisible.value = true
}
function openEdit(row) {
  Object.keys(form).forEach(k => delete form[k])
  Object.assign(form, row)
  if (active.value === 'user') form.password = ''
  delete form.create_time
  delete form.password // 编辑用户时不回显密文，留空则不修改
  dialogVisible.value = true
}
async function save() {
  if (active.value === 'user' && !form.id) {
    if (!form.password) form.password = '123456'
  }
  if (form.id) await api.academicUpdate(active.value, form)
  else await api.academicSave(active.value, form)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  await userStore.loadMeta()
  load()
}
async function remove(row) {
  await ElMessageBox.confirm(`确认删除该${currentTab.value.label}记录？`, '提示', { type: 'warning' })
  await api.academicDelete(active.value, row.id)
  ElMessage.success('已删除')
  await userStore.loadMeta()
  load()
}
onMounted(load)
</script>
