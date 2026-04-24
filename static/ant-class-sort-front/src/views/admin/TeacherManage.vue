<template>
  <el-card class="teacher-manage-card">
    <!-- 顶部标题 -->
    <template #header>
      <div class="flex justify-between items-center">
        <div class="flex items-center gap-2">
          <span class="text-lg font-semibold">教师管理</span>
        </div>
      </div>
    </template>

    <!-- 查询条件区域 -->
    <div class="mb-4 flex flex-wrap items-center gap-4">
      <el-input
        v-model="searchForm.name"
        placeholder="教师名称"
        clearable
        class="w-56"
      />

      <el-select
        v-model="searchForm.college_id"
        placeholder="所属学院"
        clearable
        filterable
        class="w-56"
        @change="handleCollegeChange"
      >
        <el-option :value="undefined" label="全部学院" />
        <el-option
          v-for="item in collegeOptions"
          :key="item.id"
          :label="item.name"
          :value="item.id"
        />
      </el-select>

      <el-select
        v-model="searchForm.major_id"
        placeholder="所属专业"
        clearable
        filterable
        class="w-56"
      >
        <el-option :value="undefined" label="全部专业" />
        <el-option
          v-for="item in majorOptions"
          :key="item.id"
          :label="item.name"
          :value="item.id"
        />
      </el-select>

      <el-button type="primary" @click="handleSearch">搜索</el-button>
    </div>

    <!-- 操作按钮 -->
    <div class="mb-3 flex justify-between items-center">
      <div class="flex gap-2">
        <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
          批量删除
        </el-button>
        <el-button type="primary" @click="openCreateDialog">新建教师</el-button>
      </div>
    </div>

    <!-- 教师表格 -->
    <el-table
      v-loading="loading"
      :data="tableData"
      border
      stripe
      class="w-full"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" align="center" />

      <el-table-column
        prop="name"
        label="教师名称"
        min-width="120"
        align="center"
        header-align="center"
      />

      <el-table-column
        prop="gender"
        label="性别"
        min-width="80"
        align="center"
        header-align="center"
      >
        <template #default="{ row }">
          {{ row.gender === 1 ? '男' : '女' }}
        </template>
      </el-table-column>

      <el-table-column
        prop="college_id"
        label="所属学院"
        min-width="160"
        align="center"
        header-align="center"
      >
        <template #default="{ row }">
          {{ getCollegeName(row.college_id) }}
        </template>
      </el-table-column>

      <el-table-column
        prop="major_id"
        label="所属专业"
        min-width="160"
        align="center"
        header-align="center"
      >
        <template #default="{ row }">
          {{ getMajorName(row.major_id) }}
        </template>
      </el-table-column>

      <el-table-column
        prop="title"
        label="职称"
        min-width="100"
        align="center"
        header-align="center"
      />

      <el-table-column
        prop="updated_at"
        label="最后操作时间"
        min-width="180"
        align="center"
        header-align="center"
      >
        <template #default="{ row }">
          {{ formatTime(row.updated_at || row.created_at) }}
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
          <el-button type="primary" link @click="openEditDialog(row.id)">修改</el-button>
          <el-button type="danger" link @click="handleDelete(row.id)">删除</el-button>
          <el-button
            :type="row.status === 1 ? 'warning' : 'success'"
            link
            @click="handleToggleStatus(row)"
          >
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="mt-4 flex justify-between items-center">
      <div class="text-sm text-gray-500">
        共 {{ total }} 位教师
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

    <!-- 新建/编辑教师弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogMode === 'create' ? '新建教师' : '修改教师'" width="560px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="教师名称" required>
          <el-input v-model="form.name" placeholder="请输入教师名称" />
        </el-form-item>
        <el-form-item label="性别" required>
          <el-radio-group v-model="form.gender">
            <el-radio :value="0">女</el-radio>
            <el-radio :value="1">男</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="所属学院" required>
          <el-select v-model="form.college_id" placeholder="请选择所属学院" class="w-full" filterable @change="handleFormCollegeChange">
            <el-option
              v-for="item in collegeOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="所属专业" required>
          <el-select v-model="form.major_id" placeholder="请选择所属专业" class="w-full" filterable>
            <el-option
              v-for="item in formMajorOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="职称" required>
          <el-input v-model="form.title" placeholder="请输入职称" />
        </el-form-item>
        <el-form-item label="手机号码">
          <el-input v-model="form.phone" placeholder="请输入手机号码" />
        </el-form-item>
        <el-form-item label="电子邮箱">
          <el-input v-model="form.email" placeholder="请输入电子邮箱" />
        </el-form-item>
        <el-form-item label="是否班主任">
          <el-radio-group v-model="form.is_instructor">
            <el-radio :value="0">否</el-radio>
            <el-radio :value="1">是</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">禁用</el-radio>
            <el-radio :value="1">启用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="dialogLoading" @click="submitForm">
            确认
          </el-button>
        </span>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref, computed } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAdminStore } from '../../stores/adminStore'

interface TeacherItem {
  id: number
  name: string
  gender: number
  college_id: number
  major_id: number
  title: string
  phone: string
  email: string
  is_instructor: number
  status: number
  created_at?: string
  updated_at?: string
}

interface CollegeOption {
  id: number
  name: string
}

interface MajorOption {
  id: number
  name: string
}

const adminStore = useAdminStore()

const loading = ref(false)
const tableData = ref<TeacherItem[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const searchForm = reactive<{
  name: string
  college_id: number | undefined
  major_id: number | undefined
}>({
  name: '',
  college_id: undefined,
  major_id: undefined,
})

const selectedIds = ref<number[]>([])

const headers = computed(() => ({
  'Content-Type': 'application/json',
  token: adminStore.token || '',
}))

// 学院和专业选项（用于下拉选择）
const collegeOptions = ref<CollegeOption[]>([])
const majorOptions = ref<MajorOption[]>([])
const formMajorOptions = ref<MajorOption[]>([])

// 名称映射（用于表格显示转换）
const collegeNameMap = ref<Record<number, string>>({})
const majorNameMap = ref<Record<number, string>>({})

const formatTime = (timeStr?: string) => {
  if (!timeStr) return '-'
  const date = new Date(timeStr)
  if (Number.isNaN(date.getTime())) return timeStr
  const pad = (n: number) => n.toString().padStart(2, '0')
  const y = date.getFullYear()
  const m = pad(date.getMonth() + 1)
  const d = pad(date.getDate())
  const hh = pad(date.getHours())
  const mm = pad(date.getMinutes())
  return `${y}-${m}-${d} ${hh}:${mm}`
}

/** 兼容后端字段命名风格 */
const normalizeTeacherItem = (item: any): TeacherItem => ({
  id: item.id,
  name: item.name ?? '',
  gender: item.gender ?? 0,
  college_id: item.collegeId ?? item.college_id ?? 0,
  major_id: item.majorId ?? item.major_id ?? 0,
  title: item.title ?? '',
  phone: item.phone ?? '',
  email: item.email ?? '',
  is_instructor: item.isInstructor ?? item.is_instructor ?? 0,
  status: item.status ?? 1,
  created_at: item.createdAt ?? item.created_at ?? item.createdat,
  updated_at: item.updatedAt ?? item.updated_at ?? item.updatedat,
})

// 根据学院ID获取学院名称（调用接口转换）
const ensureCollegeName = async (collegeId: number) => {
  if (!collegeId) return
  if (collegeNameMap.value[collegeId]) return
  try {
    const res = await axios.get(`/api/admin/college/name/${collegeId}`, {
      headers: headers.value,
    })
    const body = res.data || {}
    const code = body.code
    const data = body.data
    const isSuccess = code === 200 || code === 0 || code === 1
    if (!isSuccess) return
    if (typeof data === 'string') {
      collegeNameMap.value[collegeId] = data
    }
  } catch (error) {
    console.error('fetch college name failed', error)
  }
}

// 根据专业ID获取专业名称（调用接口转换）
const ensureMajorName = async (majorId: number) => {
  if (!majorId) return
  if (majorNameMap.value[majorId]) return
  try {
    const res = await axios.get(`/api/admin/major/name/${majorId}`, {
      headers: headers.value,
    })
    const body = res.data || {}
    const code = body.code
    const data = body.data
    const isSuccess = code === 200 || code === 0 || code === 1
    if (!isSuccess) return
    if (typeof data === 'string') {
      majorNameMap.value[majorId] = data
    }
  } catch (error) {
    console.error('fetch major name failed', error)
  }
}

// 表格显示用的转换函数
const getCollegeName = (collegeId: number) => {
  const name = collegeNameMap.value[collegeId]
  if (!name && collegeId) {
    ensureCollegeName(collegeId)
    return '加载中...'
  }
  return name || '-'
}

const getMajorName = (majorId: number) => {
  const name = majorNameMap.value[majorId]
  if (!name && majorId) {
    ensureMajorName(majorId)
    return '加载中...'
  }
  return name || '-'
}

// 获取学院列表（用于下拉选择）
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
    const pageData = data || {}
    const rawList = pageData.list || pageData.records || pageData.array || []
    collegeOptions.value = rawList.map((item: any) => ({
      id: item.id,
      name: item.collegeName ?? item.college_name ?? '',
    }))
  } catch (error) {
    console.error('fetch colleges failed', error)
  }
}

// 获取专业列表（用于搜索下拉或弹窗表单下拉，统一按学院筛选）
const fetchMajors = async (collegeId?: number, target: 'search' | 'form' = 'search') => {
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
    const pageData = data || {}
    const rawList = pageData.list || pageData.records || pageData.array || []
    const majors = rawList.map((item: any) => ({
      id: item.id,
      name: item.majorName ?? item.major_name ?? '',
    }))
    if (target === 'form') {
      formMajorOptions.value = majors
    } else {
      majorOptions.value = majors
    }
  } catch (error) {
    console.error('fetch majors failed', error)
  }
}

// 学院选择变化时更新专业选项
const handleCollegeChange = () => {
  searchForm.major_id = undefined
  if (searchForm.college_id) {
    fetchMajors(searchForm.college_id)
  } else {
    fetchMajors()
  }
}

const handleFormCollegeChange = () => {
  form.major_id = null
  if (form.college_id) {
    fetchMajors(form.college_id, 'form')
  } else {
    formMajorOptions.value = []
  }
}

// 获取教师列表
const fetchTeachers = async () => {
  loading.value = true
  try {
    const params: any = {
      page: page.value,
      pageSize: pageSize.value,
    }
    if (searchForm.name) params.name = searchForm.name
    if (searchForm.college_id !== undefined) params.college_id = searchForm.college_id
    if (searchForm.major_id !== undefined) params.major_id = searchForm.major_id

    const res = await axios.get('/api/admin/teacher/page', {
      headers: headers.value,
      params,
    })
    const body = res.data || {}
    const code = body.code
    const data = body.data
    const errMsg = body.message ?? body.msg ?? body.nsa ?? '获取教师列表失败'
    const isSuccess = code === 200 || code === 0 || code === 1
    if (!isSuccess) {
      ElMessage.error(errMsg)
      return
    }
    const pageData = data || {}
    total.value =
      pageData.total ??
      pageData.total_count ??
      pageData.totalCount ??
      (Array.isArray(pageData.list) ? pageData.list.length : 0)
    page.value = pageData.current_page ?? page.value
    pageSize.value = pageData.page_size ?? pageSize.value
    const rawList = pageData.list || pageData.records || pageData.array || []
    tableData.value = rawList.map((item: any) => normalizeTeacherItem(item))

    // 预加载当前页涉及到的学院和专业名称（调用根据id查询名称的接口）
    const collegeIds = Array.from(new Set(tableData.value.map((t) => t.college_id).filter(Boolean)))
    const majorIds = Array.from(new Set(tableData.value.map((t) => t.major_id).filter(Boolean)))
    await Promise.all([
      ...collegeIds.map((id) => ensureCollegeName(id)),
      ...majorIds.map((id) => ensureMajorName(id)),
    ])
  } catch (error: any) {
    const msg =
      error?.response?.data?.message ??
      error?.response?.data?.msg ??
      error?.message ??
      '获取教师列表失败'
    ElMessage.error(msg)
  } finally {
    loading.value = false
  }
}

const handleSearch = async () => {
  page.value = 1
  // 如果搜索下拉框没有选项，则先加载
  if (collegeOptions.value.length === 0) {
    await fetchColleges()
  }
  if (majorOptions.value.length === 0) {
    await fetchMajors(searchForm.college_id)
  }
  fetchTeachers()
}

const handleSelectionChange = (rows: TeacherItem[]) => {
  selectedIds.value = rows.map((row) => row.id)
}

const handlePageChange = (newPage: number) => {
  page.value = newPage
  fetchTeachers()
}

const handleSizeChange = (newSize: number) => {
  pageSize.value = newSize
  page.value = 1
  fetchTeachers()
}

// 删除教师
const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除该教师吗？', '提示', {
      type: 'warning',
    })
  } catch {
    return
  }

  try {
    const res = await axios.post(
      '/api/admin/teacher/delete',
      { id },
      {
        headers: headers.value,
      },
    )
    const body = res.data || {}
    const code = body.code
    const msg = body.message ?? body.msg ?? body.nsa
    if (code === 200 || code === 0 || code === 1) {
      ElMessage.success(msg || '删除成功')
      fetchTeachers()
    } else {
      ElMessage.error(msg || '删除失败')
    }
  } catch (error: any) {
    ElMessage.error(error?.message || '删除失败')
  }
}

// 批量删除
const handleBatchDelete = async () => {
  if (!selectedIds.value.length) {
    ElMessage.warning('请先选择要删除的教师')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 位教师吗？`, '提示', {
      type: 'warning',
    })
  } catch {
    return
  }

  try {
    for (const id of selectedIds.value) {
      await axios.post(
        '/api/admin/teacher/delete',
        { id },
        {
          headers: headers.value,
        },
      )
    }
    ElMessage.success('批量删除成功')
    selectedIds.value = []
    fetchTeachers()
  } catch (error: any) {
    ElMessage.error(error?.message || '批量删除失败')
  }
}

// 启用/禁用教师
const handleToggleStatus = async (row: TeacherItem) => {
  const newStatus = row.status === 1 ? 0 : 1
  const actionText = newStatus === 1 ? '启用' : '禁用'
  try {
    await ElMessageBox.confirm(`确定要${actionText}该教师吗？`, '提示', {
      type: 'warning',
    })
  } catch {
    return
  }

  try {
    const res = await axios.post(
      `/api/admin/teacher/status/${newStatus}`,
      null,
      {
        headers: headers.value,
        params: { id: row.id },
      },
    )
    const body = res.data || {}
    const code = body.code
    const msg = body.message ?? body.msg ?? body.nsa
    if (code === 200 || code === 0 || code === 1) {
      ElMessage.success(msg || '操作成功')
      fetchTeachers()
    } else {
      ElMessage.error(msg || '操作失败')
    }
  } catch (error: any) {
    ElMessage.error(error?.message || '操作失败')
  }
}

// 新建/编辑教师
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const dialogMode = ref<'create' | 'edit'>('create')
const currentId = ref<number | null>(null)

const form = reactive<{
  name: string
  gender: number
  college_id: number | null
  major_id: number | null
  title: string
  phone: string
  email: string
  is_instructor: number
  status: number
}>({
  name: '',
  gender: 1,
  college_id: null,
  major_id: null,
  title: '',
  phone: '',
  email: '',
  is_instructor: 0,
  status: 1,
})

const resetForm = () => {
  form.name = ''
  form.gender = 1
  form.college_id = null
  form.major_id = null
  form.title = ''
  form.phone = ''
  form.email = ''
  form.is_instructor = 0
  form.status = 1
}

const openCreateDialog = async () => {
  dialogMode.value = 'create'
  currentId.value = null
  resetForm()
  // 如果学院选项为空，先加载学院列表
  if (collegeOptions.value.length === 0) {
    await fetchColleges()
  }
  // 如果专业选项为空，加载全部专业
  if (majorOptions.value.length === 0) {
    await fetchMajors()
  }
  formMajorOptions.value = majorOptions.value
  dialogVisible.value = true
}

const openEditDialog = async (id: number) => {
  dialogMode.value = 'edit'
  currentId.value = id
  dialogVisible.value = true

  try {
    const res = await axios.get(`/api/admin/teacher/${id}`, {
      headers: headers.value,
    })
    const body = res.data || {}
    const code = body.code
    const data = body.data
    const errMsg = body.message ?? body.msg ?? body.nsa ?? '获取教师信息失败'
    const isSuccess = code === 200 || code === 0 || code === 1
    if (!isSuccess) {
      ElMessage.error(errMsg)
      return
    }
    if (data) {
      form.name = data.name ?? ''
      form.gender = data.gender ?? 1
      form.college_id = data.collegeId ?? data.college_id ?? null
      form.major_id = data.majorId ?? data.major_id ?? null
      form.title = data.title ?? ''
      form.phone = data.phone ?? ''
      form.email = data.email ?? ''
      form.is_instructor = data.isInstructor ?? data.is_instructor ?? 0
      form.status = data.status ?? 1
      
      // 如果学院选项为空，先加载学院列表
      if (collegeOptions.value.length === 0) {
        await fetchColleges()
      }
      
      // 如果有学院，加载该学院的专业列表
      if (form.college_id) {
        await fetchMajors(form.college_id)
        formMajorOptions.value = majorOptions.value
      }
      
      // 预加载学院和专业名称
      if (form.college_id) {
        ensureCollegeName(form.college_id)
      }
      if (form.major_id) {
        ensureMajorName(form.major_id)
      }
    }
  } catch (error: any) {
    ElMessage.error(error?.message || '获取教师信息失败')
  }
}

const submitForm = async () => {
  if (!form.name?.trim()) {
    ElMessage.warning('请输入教师名称')
    return
  }
  if (!form.college_id) {
    ElMessage.warning('请选择所属学院')
    return
  }
  if (!form.major_id) {
    ElMessage.warning('请选择所属专业')
    return
  }
  if (!form.title?.trim()) {
    ElMessage.warning('请输入职称')
    return
  }

  dialogLoading.value = true
  try {
    if (dialogMode.value === 'create') {
      const res = await axios.post(
        '/api/admin/teacher/add',
        {
          name: form.name.trim(),
          gender: form.gender,
          college_id: form.college_id,
          major_id: form.major_id,
          title: form.title.trim(),
          phone: form.phone?.trim() || '',
          email: form.email?.trim() || '',
          is_instructor: form.is_instructor,
          status: form.status,
        },
        {
          headers: headers.value,
        },
      )
      const body = res.data || {}
      const code = body.code
      const msg = body.message ?? body.msg ?? body.nsa
      if (code === 200 || code === 0 || code === 1) {
        ElMessage.success(msg || '新增成功')
        dialogVisible.value = false
        fetchTeachers()
      } else {
        ElMessage.error(msg || '新增失败')
      }
    } else if (dialogMode.value === 'edit' && currentId.value != null) {
      const res = await axios.put(
        '/api/admin/teacher/update',
        {
          id: currentId.value,
          name: form.name.trim(),
          gender: form.gender,
          college_id: form.college_id,
          major_id: form.major_id,
          title: form.title.trim(),
          phone: form.phone?.trim() || '',
          email: form.email?.trim() || '',
          is_instructor: form.is_instructor,
          status: form.status,
        },
        {
          headers: headers.value,
        },
      )
      const body = res.data || {}
      const code = body.code
      const msg = body.message ?? body.msg ?? body.nsa
      if (code === 200 || code === 0 || code === 1) {
        ElMessage.success(msg || '修改成功')
        dialogVisible.value = false
        fetchTeachers()
      } else {
        ElMessage.error(msg || '修改失败')
      }
    }
  } catch (error: any) {
    ElMessage.error(error?.message || '保存失败')
  } finally {
    dialogLoading.value = false
  }
}

onMounted(() => {
  fetchColleges()
  fetchTeachers()
})
</script>

<style scoped>
.teacher-manage-card {
  padding-bottom: 16px;
}
</style>
