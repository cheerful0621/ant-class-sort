<template>
  <el-card>
    <!-- 顶部标题 + 操作按钮 -->
    <template #header>
      <div class="flex justify-between items-center">
        <span class="text-lg font-semibold">课程与排课管理</span>
        <el-button type="primary" @click="openCreateDialog">新建排课任务</el-button>
      </div>
    </template>

    <!-- 查询条件区域 -->
    <div class="mb-4 flex items-center gap-4">
      <el-select
        v-model="searchForm.college_id"
        placeholder="全部学院"
        clearable
        filterable
        class="w-56"
        @change="handleCollegeChange"
      >
        <el-option
          v-for="item in collegeOptions"
          :key="item.id"
          :label="item.name"
          :value="item.id"
        />
      </el-select>

      <el-button type="primary" @click="handleSearch">搜索</el-button>
    </div>

    <!-- 排课记录表格 -->
    <el-table
      v-loading="loading"
      :data="tableData"
      border
      stripe
      class="w-full"
    >
      <el-table-column
        prop="name"
        label="任务名称"
        min-width="200"
        align="center"
        header-align="center"
      />

      <el-table-column
        prop="class_time"
        label="学期"
        min-width="180"
        align="center"
        header-align="center"
      />

      <el-table-column
        prop="college_name"
        label="学院"
        min-width="160"
        align="center"
        header-align="center"
      />

      <el-table-column
        prop="major_name"
        label="专业"
        min-width="160"
        align="center"
        header-align="center"
      />

      <el-table-column
        prop="created_at"
        label="创建时间"
        min-width="160"
        align="center"
        header-align="center"
      >
        <template #default="{ row }">
          {{ formatTime(row.created_at) }}
        </template>
      </el-table-column>

      <el-table-column
        label="操作"
        min-width="200"
        fixed="right"
        align="center"
        header-align="center"
      >
        <template #default="{ row }">
          <el-button type="primary" link @click="openTimetableDialog(row)">查看课表</el-button>
          <el-button type="danger" link @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="mt-4 flex justify-between items-center">
      <div class="text-sm text-gray-500">
        共 {{ total }} 条记录
      </div>
      <el-pagination
        background
        layout="total, prev, pager, next, jumper"
        :total="total"
        v-model:current-page="page"
        v-model:page-size="pageSize"
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      />
    </div>

    <!-- 新建/编辑排课任务弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      title="新建排课任务"
      width="780px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" label-width="110px">
        <div class="grid grid-cols-2 gap-x-4">
          <el-form-item label="任务名称" required>
            <el-input v-model="form.rask_name" placeholder="请输入排课任务名称" />
          </el-form-item>
          <el-form-item label="学年学期" required>
            <el-input v-model="form.class_time" placeholder="如：2025-2026学年第一学期" />
          </el-form-item>
          <el-form-item label="所属学院" required>
            <el-select
              v-model="form.colleges_id"
              placeholder="请选择学院"
              class="w-full"
              filterable
              @change="handleFormCollegeChange"
            >
              <el-option
                v-for="item in collegeOptions"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="所属专业" required>
            <el-select
              v-model="form.major_id"
              placeholder="请先选择学院"
              class="w-full"
              filterable
              :disabled="!form.colleges_id"
            >
              <el-option
                v-for="item in formMajorOptions"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
        </div>

        <!-- 课程列表 -->
        <el-form-item label="课程安排" required>
          <div class="w-full">
            <div class="mb-2 flex items-center gap-2 text-sm text-gray-600">
              <span class="flex-1 min-w-0">课程名称</span>
              <span class="w-24 text-center">任课教师</span>
              <span class="w-20 text-center">课时/周</span>
              <span class="w-16 text-center">起始周</span>
              <span class="w-16 text-center">结束周</span>
              <span class="w-24 text-center">教室类型</span>
              <span class="w-16 text-center">考查课</span>
              <span class="w-8"></span>
            </div>

            <div
              v-for="(cls, index) in form.classes"
              :key="index"
              class="mb-2 flex items-center gap-2"
            >
              <el-input
                v-model="cls.class_name"
                placeholder="课程名"
                class="flex-1 min-w-0"
              />
              <el-select
                v-model="cls.teacher_id"
                placeholder="教师"
                class="w-24"
                filterable
                clearable
              >
                <el-option
                  v-for="t in teacherOptions"
                  :key="t.id"
                  :label="t.name"
                  :value="t.id"
                />
              </el-select>
              <el-input-number
                v-model="cls.weekly_sessions"
                :min="1"
                :max="10"
                class="w-20"
                controls-position="right"
              />
              <el-input-number
                v-model="cls.start_week"
                :min="1"
                :max="20"
                class="w-16"
                controls-position="right"
              />
              <el-input-number
                v-model="cls.end_week"
                :min="1"
                :max="20"
                class="w-16"
                controls-position="right"
              />
              <el-select v-model="cls.class_room_type" class="w-24" placeholder="类型">
                <el-option :value="0" label="普通" />
                <el-option :value="1" label="机房" />
                <el-option :value="2" label="物理实验" />
                <el-option :value="3" label="智慧" />
                <el-option :value="4" label="数电" />
              </el-select>
              <el-checkbox v-model="cls.test_type" class="w-16 text-center" />
              <el-button
                type="danger"
                link
                :disabled="form.classes.length <= 1"
                @click="removeClass(index)"
              >
                删除
              </el-button>
            </div>

            <el-button type="primary" plain @click="addClass" class="mt-1">
              + 添加课程
            </el-button>
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="dialogLoading" @click="submitForm">
            确认发起排课
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 查看课表弹窗 -->
    <el-dialog
      v-model="timetableVisible"
      :title="`课表详情 - ${currentRecord?.name || ''}`"
      width="900px"
      top="2vh"
    >
      <div v-loading="timetableLoading" class="timetable-wrapper">
        <!-- 班级选择器 -->
        <div class="mb-4 flex items-center gap-3">
          <span class="text-sm text-gray-600">选择班级：</span>
          <el-select
            v-model="selectedClassId"
            placeholder="请选择班级"
            class="w-64"
            clearable
            filterable
            @change="handleClassChange"
          >
            <el-option
              v-for="cls in classOptions"
              :key="cls.id"
              :label="cls.className"
              :value="cls.id"
            />
          </el-select>
          <el-button
            v-if="selectedClassId"
            type="primary"
            :loading="timetableLoading"
            @click="fetchTimetable"
          >
            查询课表
          </el-button>
        </div>

        <div v-if="timetableData.length === 0 && !timetableLoading && selectedClassId" class="text-center text-gray-400 py-8">
          暂无课程安排
        </div>
        <div v-else-if="!selectedClassId" class="text-center text-gray-400 py-8">
          请先选择班级
        </div>
        <table v-else class="timetable-table">
          <thead>
            <tr>
              <th class="th-slot">节次</th>
              <th v-for="day in weekDays" :key="day.value" class="th-day">{{ day.label }}</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="slot in timeSlots" :key="slot.value">
              <td class="td-slot">{{ slot.label }}</td>
              <td
                v-for="day in weekDays"
                :key="day.value"
                class="td-course"
              >
                <div
                  v-for="item in getCourseAt(slot.value, day.value)"
                  :key="item.id"
                  class="course-cell"
                >
                  <div class="course-name">{{ item.courseName }}</div>
                  <div class="course-detail">{{ item.teacherName }}</div>
                  <div class="course-detail">{{ item.roomName }}</div>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref, computed } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAdminStore } from '../../stores/adminStore'

// ---------- 类型 ----------
interface ScheduleRecord {
  id: number
  name: string
  class_time: string
  college_id: number
  college_name: string
  major_id: number
  major_name: string
  created_at: string
}

interface CollegeOption {
  id: number
  name: string
}

interface MajorOption {
  id: number
  name: string
}

interface TeacherOption {
  id: number
  name: string
}

interface ClassOption {
  id: number
  className: string
}

interface ClassItem {
  class_name: string
  teacher_id: number | null
  weekly_sessions: number
  start_week: number
  end_week: number
  class_room_type: number
  test_type: boolean
}

interface CourseSchedule {
  id: number
  courseName: string
  weekDay: number
  timeSlot: number
  teacherName: string
  roomName: string
}

// ---------- Store & Headers ----------
const adminStore = useAdminStore()
const headers = computed(() => ({
  'Content-Type': 'application/json',
  token: adminStore.token || '',
}))

// ---------- 搜索 & 列表 ----------
const loading = ref(false)
const tableData = ref<ScheduleRecord[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const searchForm = reactive({
  college_id: null as number | null,
})

const collegeOptions = ref<CollegeOption[]>([])
const collegeNameMap = ref<Record<number, string>>({})

// ---------- 课表弹窗 ----------
const timetableVisible = ref(false)
const timetableLoading = ref(false)
const currentRecord = ref<ScheduleRecord | null>(null)
const timetableData = ref<CourseSchedule[]>([])
const classOptions = ref<ClassItem[]>([])
const selectedClassId = ref<number | null>(null)

const weekDays = [
  { value: 1, label: '周一' },
  { value: 2, label: '周二' },
  { value: 3, label: '周三' },
  { value: 4, label: '周四' },
  { value: 5, label: '周五' },
]

const timeSlots = [
  { value: 1, label: '1-2节' },
  { value: 2, label: '3-4节' },
  { value: 3, label: '5-6节' },
  { value: 4, label: '7-8节' },
  { value: 5, label: '9-10节' },
]

// ---------- 新建弹窗 ----------
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formMajorOptions = ref<MajorOption[]>([])
const teacherOptions = ref<TeacherOption[]>([])

const defaultClassItem = (): ClassItem => ({
  class_name: '',
  teacher_id: null,
  weekly_sessions: 2,
  start_week: 1,
  end_week: 16,
  class_room_type: 0,
  test_type: false,
})

const form = reactive<{
  rask_name: string
  class_time: string
  colleges_id: number | null
  major_id: number | null
  classes: ClassItem[]
}>({
  rask_name: '',
  class_time: '',
  colleges_id: null,
  major_id: null,
  classes: [defaultClassItem()],
})

const resetForm = () => {
  form.rask_name = ''
  form.class_time = ''
  form.colleges_id = null
  form.major_id = null
  form.classes = [defaultClassItem()]
}

// ---------- 工具函数 ----------
const formatTime = (timeStr?: string) => {
  if (!timeStr) return '-'
  const date = new Date(timeStr)
  if (Number.isNaN(date.getTime())) return timeStr
  const pad = (n: number) => n.toString().padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

const normalizeItem = (item: any): ScheduleRecord => ({
  id: item.id ?? 0,
  name: item.name ?? '',
  class_time: item.classTime ?? item.class_time ?? '',
  college_id: item.collegeId ?? item.college_id ?? 0,
  college_name: item.collegeName ?? item.college_name ?? '',
  major_id: item.majorId ?? item.major_id ?? 0,
  major_name: item.majorName ?? item.major_name ?? '',
  created_at: item.createdAt ?? item.created_at ?? '',
})

// 课表格子辅助：获取指定节次+星期对应的课程
const getCourseAt = (slot: number, day: number): CourseSchedule[] => {
  return timetableData.value.filter(
    (item) => item.timeSlot === slot && item.weekDay === day
  )
}

// ---------- 学院 & 专业 ----------
const fetchColleges = async () => {
  try {
    const res = await axios.get('/api/admin/college/page', {
      headers: headers.value,
      params: { page: 1, pageSize: 1000 },
    })
    const body = res.data || {}
    const code = body.code
    const data = body.data
    const isSuccess = code === 200 || code === 0 || code === 1
    if (!isSuccess) return
    const list = (data?.list || data?.records || data?.array || []) as any[]
    collegeOptions.value = list.map((item: any) => ({
      id: item.id,
      name: item.collegeName ?? item.college_name ?? '',
    }))
  } catch (error) {
    console.error('fetch colleges failed', error)
  }
}

const fetchMajors = async (collegeId: number | null, target: 'form' | 'search' = 'search') => {
  try {
    const params: any = { page: 1, pageSize: 1000 }
    if (collegeId) params.college_id = collegeId
    const res = await axios.get('/api/admin/major/page', {
      headers: headers.value,
      params,
    })
    const body = res.data || {}
    const code = body.code
    const data = body.data
    const isSuccess = code === 200 || code === 0 || code === 1
    if (!isSuccess) return
    const list = (data?.list || data?.records || data?.array || []) as any[]
    const majors = list.map((item: any) => ({
      id: item.id,
      name: item.majorName ?? item.major_name ?? '',
    }))
    if (target === 'form') {
      formMajorOptions.value = majors
    }
  } catch (error) {
    console.error('fetch majors failed', error)
  }
}

const fetchTeachers = async () => {
  try {
    const res = await axios.get('/api/admin/teacher/page', {
      headers: headers.value,
      params: { page: 1, pageSize: 1000 },
    })
    const body = res.data || {}
    const code = body.code
    const data = body.data
    const isSuccess = code === 200 || code === 0 || code === 1
    if (!isSuccess) return
    const list = (data?.list || data?.records || data?.array || []) as any[]
    teacherOptions.value = list.map((item: any) => ({
      id: item.id,
      name: item.name ?? '',
    }))
  } catch (error) {
    console.error('fetch teachers failed', error)
  }
}

const handleCollegeChange = () => {
  fetchMajors(searchForm.college_id)
}

const handleFormCollegeChange = () => {
  form.major_id = null
  formMajorOptions.value = []
  if (form.colleges_id) {
    fetchMajors(form.colleges_id, 'form')
  }
}

// ---------- 列表 ----------
const fetchRecords = async () => {
  loading.value = true
  try {
    const params: any = {
      page: page.value,
      page_size: pageSize.value,
    }
    if (searchForm.college_id) params.college_id = searchForm.college_id

    const res = await axios.get('/api/admin/sortclass/page', {
      headers: headers.value,
      params,
    })
    const body = res.data || {}
    const code = body.code
    const data = body.data
    const errMsg = body.message ?? body.msg ?? '获取排课记录失败'
    const isSuccess = code === 200 || code === 0 || code === 1
    if (!isSuccess) {
      ElMessage.error(errMsg)
      return
    }
    const pageData = data || {}
    total.value = pageData.total ?? 0
    const list = pageData.list || pageData.records || pageData.array || []
    tableData.value = list.map((item: any) => normalizeItem(item))
  } catch (error: any) {
    ElMessage.error(error?.message ?? '获取排课记录失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.value = 1
  if (collegeOptions.value.length === 0) {
    fetchColleges().then(() => fetchRecords())
  } else {
    fetchRecords()
  }
}

const handlePageChange = (newPage: number) => {
  page.value = newPage
  fetchRecords()
}

const handleSizeChange = (newSize: number) => {
  pageSize.value = newSize
  page.value = 1
  fetchRecords()
}

// ---------- 删除 ----------
const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除该排课记录吗？', '提示', { type: 'warning' })
  } catch {
    return
  }

  try {
    const res = await axios.delete(`/api/admin/sortclass/delete/${id}`, {
      headers: headers.value,
    })
    const body = res.data || {}
    const code = body.code
    const msg = body.message ?? body.msg ?? ''
    if (code === 200 || code === 0 || code === 1) {
      ElMessage.success(msg || '删除成功')
      fetchRecords()
    } else {
      ElMessage.error(msg || '删除失败')
    }
  } catch (error: any) {
    ElMessage.error(error?.message ?? '删除失败')
  }
}

// ---------- 新建 ----------
const addClass = () => {
  form.classes.push(defaultClassItem())
}

const removeClass = (index: number) => {
  form.classes.splice(index, 1)
}

const openCreateDialog = async () => {
  resetForm()
  dialogVisible.value = true
  if (collegeOptions.value.length === 0) {
    await fetchColleges()
  }
  if (teacherOptions.value.length === 0) {
    await fetchTeachers()
  }
}

const submitForm = async () => {
  if (!form.rask_name?.trim()) {
    ElMessage.warning('请输入任务名称')
    return
  }
  if (!form.class_time?.trim()) {
    ElMessage.warning('请输入学年学期')
    return
  }
  if (!form.colleges_id) {
    ElMessage.warning('请选择学院')
    return
  }
  if (!form.major_id) {
    ElMessage.warning('请选择专业')
    return
  }
  const validClasses = form.classes.filter((c) => c.class_name?.trim())
  if (validClasses.length === 0) {
    ElMessage.warning('请至少添加一门课程')
    return
  }

  dialogLoading.value = true
  try {
    const res = await axios.post(
      '/api/admin/sortclass/sort',
      {
        rask_name: form.rask_name.trim(),
        class_time: form.class_time.trim(),
        colleges_id: form.colleges_id,
        major_id: form.major_id,
        classes: form.classes.map((c) => ({
          class_name: c.class_name.trim(),
          teacher_id: c.teacher_id ?? 0,
          weekly_sessions: c.weekly_sessions ?? 2,
          start_week: c.start_week ?? 1,
          end_week: c.end_week ?? 16,
          class_room_type: c.class_room_type ?? 0,
          test_type: c.test_type ?? false,
        })),
      },
      { headers: headers.value }
    )
    const body = res.data || {}
    const code = body.code
    const msg = body.message ?? body.msg ?? ''
    if (code === 200 || code === 0 || code === 1) {
      ElMessage.success(msg || '排课任务发起成功')
      dialogVisible.value = false
      fetchRecords()
    } else {
      ElMessage.error(msg || '发起排课失败')
    }
  } catch (error: any) {
    ElMessage.error(error?.message ?? '发起排课失败')
  } finally {
    dialogLoading.value = false
  }
}

// ---------- 查看课表 ----------
const openTimetableDialog = async (record: ScheduleRecord) => {
  currentRecord.value = record
  timetableData.value = []
  selectedClassId.value = null
  classOptions.value = []
  timetableVisible.value = true
  timetableLoading.value = true

  try {
    const res = await axios.get('/api/admin/sortclass/classes', {
      headers: headers.value,
      params: { majorId: record.major_id },
    })
    const body = res.data || {}
    const code = body.code
    const data = body.data
    const isSuccess = code === 200 || code === 0 || code === 1
    if (isSuccess && Array.isArray(data)) {
      classOptions.value = data.map((item: any) => ({
        id: item.id,
        className: item.className ?? item.class_name ?? '',
      }))
    }
  } catch (error) {
    console.error('fetch classes failed', error)
  } finally {
    timetableLoading.value = false
  }
}

const handleClassChange = () => {
  timetableData.value = []
}

const fetchTimetable = async () => {
  if (!currentRecord.value || !selectedClassId.value) return
  timetableLoading.value = true

  try {
    const res = await axios.get('/api/admin/sortclass/timetable', {
      headers: headers.value,
      params: {
        schedule_record_id: currentRecord.value.id,
        class_id: selectedClassId.value,
      },
    })
    const body = res.data || {}
    const code = body.code
    const data = body.data
    const isSuccess = code === 200 || code === 0 || code === 1
    if (isSuccess && Array.isArray(data)) {
      timetableData.value = data.map((item: any) => ({
        id: item.id ?? 0,
        courseName: item.courseName ?? item.course_name ?? '',
        weekDay: item.weekDay ?? item.week_day ?? 1,
        timeSlot: item.timeSlot ?? item.time_slot ?? 1,
        teacherName: item.teacherName ?? item.teacher_name ?? '',
        roomName: item.roomName ?? item.room_name ?? '',
      }))
    }
  } catch (error: any) {
    ElMessage.error(error?.message ?? '获取课表失败')
  } finally {
    timetableLoading.value = false
  }
}

// ---------- 初始化 ----------
onMounted(() => {
  fetchColleges().then(() => fetchRecords())
})
</script>

<style scoped>
/* 课表表格 */
.timetable-wrapper {
  overflow-x: auto;
}

.timetable-table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
  min-width: 700px;
}

.timetable-table th,
.timetable-table td {
  border: 1px solid #e4e7ed;
  text-align: center;
  vertical-align: top;
  padding: 6px 4px;
}

.th-slot,
.td-slot {
  width: 80px;
  background: #f5f7fa;
  font-weight: 600;
  color: #606266;
  font-size: 13px;
}

.th-day {
  background: #f5f7fa;
  font-weight: 600;
  color: #606266;
  font-size: 13px;
  min-width: 120px;
}

.td-slot {
  font-size: 13px;
}

.td-course {
  min-height: 60px;
}

.course-cell {
  background: #ecf5ff;
  border-radius: 4px;
  padding: 4px 6px;
  margin-bottom: 4px;
  text-align: left;
  border-left: 3px solid #409eff;
}

.course-name {
  font-size: 12px;
  font-weight: 600;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.course-detail {
  font-size: 11px;
  color: #909399;
  margin-top: 1px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
