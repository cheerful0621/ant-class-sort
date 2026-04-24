<template>
  <el-card class="employee-manage-card">
    <!-- 顶部标题 -->
    <template #header>
      <div class="flex justify-between items-center">
        <div class="flex items-center gap-2">
          <span class="text-lg font-semibold">可操作人员管理</span>
        </div>
      </div>
    </template>

    <!-- 查询条件区域 -->
    <div class="mb-4 flex flex-wrap items-center gap-4">
      <el-input
        v-model="searchForm.real_name"
        placeholder="可操作人员名称"
        clearable
        class="w-48"
      />

      <el-select
        v-model="searchForm.college_id"
        placeholder="所属学院"
        clearable
        filterable
        class="w-48"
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
        v-model="searchForm.user_type"
        placeholder="人员类型"
        clearable
        class="w-40"
      >
        <el-option :value="undefined" label="全部类型" />
        <el-option :value="1" label="管理员" />
        <el-option :value="2" label="辅导员" />
        <el-option :value="3" label="教师" />
        <el-option :value="4" label="学生" />
      </el-select>

      <el-button type="primary" @click="handleSearch">搜索</el-button>
    </div>

    <!-- 操作按钮 -->
    <div class="mb-3 flex justify-between items-center">
      <div class="flex gap-2">
        <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
          批量删除
        </el-button>
        <el-button type="primary" @click="openCreateDialog">新建可操作人员</el-button>
      </div>
    </div>

    <!-- 可操作人员表格 -->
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
        prop="real_name"
        label="可操作人员名称"
        min-width="160"
        align="center"
        header-align="center"
      />

      <el-table-column
        prop="user_type"
        label="人员类型"
        min-width="120"
        align="center"
        header-align="center"
      >
        <template #default="{ row }">
          {{ formatUserType(row.user_type) }}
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
        prop="status"
        label="状态"
        min-width="100"
        align="center"
        header-align="center"
      >
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>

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
        min-width="160"
        fixed="right"
        align="center"
        header-align="center"
      >
        <template #default="{ row }">
          <el-button type="primary" link @click="openEditDialog(row.id)">修改</el-button>
          <el-button type="danger" link @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="mt-4 flex justify-between items-center">
      <div class="text-sm text-gray-500">
        共 {{ total }} 个可操作人员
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

    <!-- 新建/编辑可操作人员弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogMode === 'create' ? '新建可操作人员' : '修改可操作人员'"
      width="560px"
    >
      <el-form :model="form" label-width="110px">
        <el-form-item label="用户名" v-if="dialogMode === 'create'" required>
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" v-if="dialogMode === 'create'" required>
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="真实姓名" required>
          <el-input v-model="form.real_name" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="人员类型" required>
          <el-select
            v-model="form.user_type"
            placeholder="请选择人员类型"
            class="w-full"
            @change="onUserTypeChange"
          >
            <el-option :value="1" label="管理员" />
            <el-option :value="2" label="辅导员" />
            <el-option :value="3" label="教师" disabled />
            <el-option :value="4" label="学生" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属学院" required>
          <el-select
            v-model="form.college_id"
            placeholder="请选择所属学院"
            class="w-full"
            filterable
            @change="onFormCollegeChange"
          >
            <el-option
              v-for="item in collegeOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <!-- 学生类型：额外信息（与后端 EmployeeDto 字段一致，JSON 使用 snake_case） -->
        <template v-if="isStudentType">
          <el-form-item label="学号" required>
            <el-input v-model="form.student_no" placeholder="请输入学号" />
          </el-form-item>
          <el-form-item label="性别" required>
            <el-radio-group v-model="form.gender">
              <el-radio :value="1">男</el-radio>
              <el-radio :value="0">女</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="专业" required>
            <el-select
              v-model="form.major_id"
              placeholder="请选择专业"
              class="w-full"
              filterable
              :disabled="!form.college_id"
              @change="onFormMajorChange"
            >
              <el-option
                v-for="item in formMajorOptions"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="班级" required>
            <el-select
              v-model="form.class_id"
              placeholder="请选择班级"
              class="w-full"
              filterable
              :disabled="!form.major_id"
            >
              <el-option
                v-for="item in formClassOptions"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
        </template>

        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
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

interface EmployeeItem {
  id: number
  username: string
  real_name: string
  user_type: number
  college_id: number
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

/** 班级选项固定 1-10，无需接口，结构保持一致即可 */
interface ClassOption {
  id: number
  name: string
}

const adminStore = useAdminStore()

const loading = ref(false)
const tableData = ref<EmployeeItem[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const searchForm = reactive<{
  real_name: string
  college_id: number | undefined
  user_type: number | undefined
}>({
  real_name: '',
  college_id: undefined,
  user_type: undefined,
})

const selectedIds = ref<number[]>([])

const headers = computed(() => ({
  'Content-Type': 'application/json',
  token: adminStore.token || '',
}))

// 学院选项
const collegeOptions = ref<CollegeOption[]>([])
// 学院名称映射
const collegeNameMap = ref<Record<number, string>>({})
/** 新建/编辑弹窗：学生类型下的专业、班级下拉 */
const formMajorOptions = ref<MajorOption[]>([])
const formClassOptions = ref<ClassOption[]>([])

/** 班级下拉固定 1-10 */
const initClassOptions = () => {
  formClassOptions.value = Array.from({ length: 10 }, (_, i) => ({
    id: i + 1,
    name: `${i + 1}班`,
  }))
}
initClassOptions()

/** 仅新建 + 学生类型时展示额外字段 */
const isStudentType = computed(() => dialogMode.value === 'create' && form.user_type === 4)

// 人员类型映射
const userTypeOptions = [
  { value: 1, label: '管理员' },
  { value: 2, label: '辅导员' },
  { value: 3, label: '教师' },
  { value: 4, label: '学生' },
]

const formatUserType = (type: number) => {
  const hit = userTypeOptions.find((item) => item.value === type)
  return hit ? hit.label : '未知类型'
}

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
const normalizeEmployeeItem = (item: any): EmployeeItem => ({
  id: item.id,
  username: item.username ?? '',
  real_name: item.realName ?? item.real_name ?? '',
  user_type: item.userType ?? item.user_type ?? 0,
  college_id: item.collegeId ?? item.college_id ?? 0,
  status: item.status ?? 1,
  created_at: item.createdAt ?? item.created_at ?? item.createdat,
  updated_at: item.updatedAt ?? item.updated_at ?? item.updatedat,
})

/** 根据学院ID获取学院名称 */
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

const getCollegeName = (collegeId: number) => {
  const name = collegeNameMap.value[collegeId]
  if (!name && collegeId) {
    ensureCollegeName(collegeId)
    return '加载中...'
  }
  return name || '-'
}

/** 获取学院列表（用于下拉选择） */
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

/** 获取可操作人员列表 */
const fetchEmployees = async () => {
  loading.value = true
  try {
    const params: any = {
      page: page.value,
      pageSize: pageSize.value,
    }
    if (searchForm.real_name) params.real_name = searchForm.real_name
    if (searchForm.college_id !== undefined) params.college_id = searchForm.college_id
    if (searchForm.user_type !== undefined) params.user_type = searchForm.user_type

    const res = await axios.get('/api/admin/employ/page', {
      headers: headers.value,
      params,
    })
    const body = res.data || {}
    const code = body.code
    const data = body.data
    const errMsg = body.message ?? body.msg ?? body.nsa ?? '获取可操作人员列表失败'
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
      0
    page.value = pageData.current_page ?? pageData.page ?? page.value
    pageSize.value = pageData.page_size ?? pageData.pageSize ?? pageSize.value
    const rawList = pageData.list || pageData.records || pageData.array || []
    tableData.value = rawList.map((item: any) => normalizeEmployeeItem(item))

    // 预加载当前页涉及到的学院名称
    const collegeIds = Array.from(
      new Set(tableData.value.map((t) => t.college_id).filter(Boolean))
    )
    await Promise.all(collegeIds.map((id) => ensureCollegeName(id)))
  } catch (error: any) {
    const msg =
      error?.response?.data?.message ??
      error?.response?.data?.msg ??
      error?.message ??
      '获取可操作人员列表失败'
    ElMessage.error(msg)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.value = 1
  fetchEmployees()
}

const handleSelectionChange = (rows: EmployeeItem[]) => {
  selectedIds.value = rows.map((row) => row.id)
}

const handlePageChange = (newPage: number) => {
  page.value = newPage
  fetchEmployees()
}

const handleSizeChange = (newSize: number) => {
  pageSize.value = newSize
  page.value = 1
  fetchEmployees()
}

/** 删除可操作人员 */
const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除该可操作人员吗？', '提示', {
      type: 'warning',
    })
  } catch {
    return
  }

  try {
    const res = await axios.post(
      '/api/admin/employ/delete',
      { id },
      {
        headers: headers.value,
      }
    )
    const body = res.data || {}
    const code = body.code
    const msg = body.message ?? body.msg ?? body.nsa
    if (code === 200 || code === 0 || code === 1) {
      ElMessage.success(msg || '删除成功')
      fetchEmployees()
    } else {
      ElMessage.error(msg || '删除失败')
    }
  } catch (error: any) {
    ElMessage.error(error?.message || '删除失败')
  }
}

/** 批量删除 */
const handleBatchDelete = async () => {
  if (!selectedIds.value.length) {
    ElMessage.warning('请先选择要删除的可操作人员')
    return
  }
  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedIds.value.length} 个可操作人员吗？`,
      '提示',
      {
        type: 'warning',
      }
    )
  } catch {
    return
  }

  try {
    for (const id of selectedIds.value) {
      await axios.post(
        '/api/admin/employ/delete',
        { id },
        {
          headers: headers.value,
        }
      )
    }
    ElMessage.success('批量删除成功')
    selectedIds.value = []
    fetchEmployees()
  } catch (error: any) {
    ElMessage.error(error?.message || '批量删除失败')
  }
}

// 新建/编辑可操作人员
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const dialogMode = ref<'create' | 'edit'>('create')
const currentId = ref<number | null>(null)

/**
 * 表单对象，对应后端 EmployeeDto（JSON 使用 snake_case）：
 *   username, password, user_type, real_name,
 *   college_id, status
 * + student_no, gender, major_id, class_id（仅 user_type === 4 时）
 */
const form = reactive<{
  username: string
  password: string
  real_name: string
  user_type: number | null
  college_id: number | null
  status: number
  student_no: string
  gender: number
  major_id: number | null
  class_id: number | null
}>({
  username: '',
  password: '',
  real_name: '',
  user_type: null,
  college_id: null,
  status: 1,
  student_no: '',
  gender: 1,
  major_id: null,
  class_id: null,
})

const resetForm = () => {
  form.username = ''
  form.password = ''
  form.real_name = ''
  form.user_type = null
  form.college_id = null
  form.status = 1
  form.student_no = ''
  form.gender = 1
  form.major_id = null
  form.class_id = null
  formMajorOptions.value = []
  initClassOptions()
}

/** 人员类型变化：重置学生相关字段 */
const onUserTypeChange = async () => {
  form.student_no = ''
  form.gender = 1
  form.major_id = null
  form.class_id = null
  formMajorOptions.value = []
  initClassOptions()
  // 若已选学院再切到学生，需按学院拉专业
  if (form.user_type === 4 && form.college_id) {
    await fetchMajorsByCollege(form.college_id)
  }
}

/** 学院选择变化：联动加载该学院下的专业列表（班级固定 1-10，勿清空） */
const onFormCollegeChange = async () => {
  form.major_id = null
  form.class_id = null
  initClassOptions()
  if (form.college_id) {
    await fetchMajorsByCollege(form.college_id)
  } else {
    formMajorOptions.value = []
  }
}

/** 专业选择变化：重置班级（班级固定 1-10，无需请求接口） */
const onFormMajorChange = () => {
  form.class_id = null
}

/**
 * 根据学院 ID 查询专业列表（不分页）
 * GET /admin/major/list?college_id=xxx ，data 为数组
 */
const fetchMajorsByCollege = async (collegeId: number) => {
  formMajorOptions.value = []
  try {
    const res = await axios.get('/api/admin/major/list', {
      headers: headers.value,
      params: { college_id: collegeId },
    })
    const body = res.data || {}
    const code = body.code
    const data = body.data
    const errMsg = body.message ?? body.msg ?? '获取专业列表失败'
    if (code !== 200 && code !== 0 && code !== 1) {
      ElMessage.error(errMsg)
      return
    }
    const rawList = Array.isArray(data) ? data : data?.list || data?.records || []
    formMajorOptions.value = rawList.map((item: any) => ({
      id: item.id,
      name: item.major_name ?? item.majorName ?? '',
    }))
    if (formMajorOptions.value.length === 0) {
      ElMessage.warning('该学院下暂无专业数据')
    }
  } catch (error: any) {
    const msg =
      error?.response?.data?.message ??
      error?.response?.data?.msg ??
      error?.message ??
      '获取专业列表失败'
    ElMessage.error(msg)
    console.error('fetch majors failed', error)
  }
}

const openCreateDialog = async () => {
  dialogMode.value = 'create'
  currentId.value = null
  resetForm()
  // 如果学院选项为空，先加载学院列表
  if (collegeOptions.value.length === 0) {
    await fetchColleges()
  }
  dialogVisible.value = true
}

const openEditDialog = async (id: number) => {
  dialogMode.value = 'edit'
  currentId.value = id
  dialogVisible.value = true

  try {
    const res = await axios.get(`/api/admin/employ/${id}`, {
      headers: headers.value,
    })
    const body = res.data || {}
    const code = body.code
    const data = body.data
    const errMsg = body.message ?? body.msg ?? body.nsa ?? '获取可操作人员信息失败'
    const isSuccess = code === 200 || code === 0 || code === 1
    if (!isSuccess) {
      ElMessage.error(errMsg)
      return
    }
    if (data) {
      form.real_name = data.realName ?? data.real_name ?? ''
      form.user_type = data.userType ?? data.user_type ?? null
      form.college_id = data.collegeId ?? data.college_id ?? null
      form.status = data.status ?? 1

      // 如果学院选项为空，先加载学院列表
      if (collegeOptions.value.length === 0) {
        await fetchColleges()
      }

      // 预加载学院名称
      if (form.college_id) {
        ensureCollegeName(form.college_id)
      }
    }
  } catch (error: any) {
    ElMessage.error(error?.message || '获取可操作人员信息失败')
  }
}

const submitForm = async () => {
  if (!form.real_name?.trim()) {
    ElMessage.warning('请输入真实姓名')
    return
  }
  if (form.user_type === null) {
    ElMessage.warning('请选择人员类型')
    return
  }
  if (!form.college_id) {
    ElMessage.warning('请选择所属学院')
    return
  }

  // 学生类型额外字段校验
  if (form.user_type === 4) {
    if (!form.student_no?.trim()) {
      ElMessage.warning('请输入学号')
      return
    }
    if (form.major_id === null) {
      ElMessage.warning('请选择专业')
      return
    }
    if (form.class_id === null) {
      ElMessage.warning('请选择班级')
      return
    }
  }

  dialogLoading.value = true
  try {
    if (dialogMode.value === 'create') {
      if (!form.username?.trim()) {
        ElMessage.warning('请输入用户名')
        return
      }
      if (!form.password?.trim()) {
        ElMessage.warning('请输入密码')
        return
      }

      /** 按后端 EmployeeDto 使用 snake_case */
      const payload: any = {
        username: form.username.trim(),
        password: form.password.trim(),
        user_type: form.user_type,
        real_name: form.real_name.trim(),
        college_id: form.college_id,
        status: form.status,
      }
      /** 学生类型额外字段 */
      if (form.user_type === 4) {
        payload.student_no = form.student_no.trim()
        payload.gender = form.gender
        payload.major_id = form.major_id
        payload.class_id = form.class_id
      }

      const res = await axios.post('/api/admin/employ/add', payload, {
        headers: headers.value,
      })
      const body = res.data || {}
      const code = body.code
      const msg = body.message ?? body.msg ?? body.nsa
      if (code === 200 || code === 0 || code === 1) {
        ElMessage.success(msg || '新增成功')
        dialogVisible.value = false
        fetchEmployees()
      } else {
        ElMessage.error(msg || '新增失败')
      }
    } else if (dialogMode.value === 'edit' && currentId.value != null) {
      const res = await axios.put(
        '/api/admin/employ/update',
        {
          id: currentId.value,
          real_name: form.real_name.trim(),
          college_id: form.college_id,
          user_type: form.user_type,
          status: form.status,
        },
        {
          headers: headers.value,
        }
      )
      const body = res.data || {}
      const code = body.code
      const msg = body.message ?? body.msg ?? body.nsa
      if (code === 200 || code === 0 || code === 1) {
        ElMessage.success(msg || '修改成功')
        dialogVisible.value = false
        fetchEmployees()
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

onMounted(async () => {
  // 先加载学院列表（用于搜索下拉和表单下拉）
  await fetchColleges()
  // 再加载可操作人员列表
  fetchEmployees()
})
</script>

<style scoped>
.employee-manage-card {
  padding-bottom: 16px;
}
</style>
