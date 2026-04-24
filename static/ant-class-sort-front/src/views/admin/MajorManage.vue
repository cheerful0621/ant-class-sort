<template>
  <el-card class="major-manage-card">
    <!-- 顶部标题 -->
    <template #header>
      <div class="flex justify-between items-center">
        <div class="flex items-center gap-2">
          <span class="text-lg font-semibold">专业管理</span>
        </div>
      </div>
    </template>

    <!-- 查询条件区域 -->
    <div class="mb-4 flex flex-wrap items-center gap-4">
      <el-input
        v-model="searchForm.major_name"
        placeholder="专业名称"
        clearable
        class="w-56"
      />

      <el-select
        v-model="searchForm.college_id"
        placeholder="所属学院"
        clearable
        filterable
        class="w-56"
      >
        <el-option :value="undefined" label="全部学院" />
        <el-option
          v-for="item in collegeOptions"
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
        <el-button type="primary" @click="openCreateDialog">新建专业</el-button>
      </div>
    </div>

    <!-- 专业表格 -->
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
        prop="major_name"
        label="专业名称"
        min-width="160"
        align="center"
        header-align="center"
      />

      <el-table-column
        prop="major_code"
        label="专业代码"
        min-width="120"
        align="center"
        header-align="center"
      />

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
        prop="study_duration"
        label="学制年限（年）"
        min-width="140"
        align="center"
        header-align="center"
      />

      <el-table-column
        prop="updated_at"
        label="最后操作时间"
        min-width="200"
        align="center"
        header-align="center"
      >
        <template #default="{ row }">
          {{ formatTime(row.updated_at || row.created_at) }}
        </template>
      </el-table-column>

      <el-table-column
        label="操作"
        min-width="180"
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
        共 {{ total }} 个专业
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

    <!-- 新建/编辑专业弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogMode === 'create' ? '新建专业' : '修改专业'" width="520px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="专业名称">
          <el-input v-model="form.major_name" placeholder="请输入专业名称" />
        </el-form-item>
        <el-form-item label="专业代码">
          <el-input v-model="form.major_code" placeholder="请输入专业代码" />
        </el-form-item>
        <el-form-item label="所属学院">
          <el-select v-model="form.college_id" placeholder="请选择所属学院" class="w-full" filterable>
            <el-option
              v-for="item in collegeOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="学制年限（年）">
          <el-input
            v-model.number="form.study_duration"
            type="number"
            placeholder="请输入学制年限，例如 4"
          />
        </el-form-item>
        <el-form-item label="专业描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请输入专业描述"
          />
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

interface MajorItem {
  id: number
  major_name: string
  major_code: string
  college_id: number
  study_duration: number
  description: string
  created_at?: string
  updated_at?: string
}

interface CollegeOption {
  id: number
  name: string
}

const adminStore = useAdminStore()

const loading = ref(false)
const tableData = ref<MajorItem[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const searchForm = reactive<{
  major_name: string
  college_id: number | undefined
}>({
  major_name: '',
  college_id: undefined,
})

const selectedIds = ref<number[]>([])

const headers = computed(() => ({
  'Content-Type': 'application/json',
  token: adminStore.token || '',
}))

const collegeOptions = ref<CollegeOption[]>([])
const collegeNameMap = ref<Record<number, string>>({})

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
const normalizeMajorItem = (item: any): MajorItem => ({
  id: item.id,
  major_name: item.majorName ?? item.major_name ?? '',
  major_code: item.majorCode ?? item.major_code ?? '',
  college_id: item.collegeId ?? item.college_id ?? 0,
  study_duration: item.studyDuration ?? item.study_duration ?? 0,
  description: item.description ?? '',
  created_at: item.createdAt ?? item.created_at ?? item.createdat,
  updated_at: item.updatedAt ?? item.updated_at ?? item.updatedat,
})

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
    const msg = body.message ?? body.msg ?? body.nsa
    const isSuccess = code === 200 || code === 0 || code === 1
    if (!isSuccess) {
      ElMessage.error(msg || '获取学院名称失败')
      return
    }
    if (typeof data === 'string') {
      collegeNameMap.value[collegeId] = data
      if (!collegeOptions.value.some((c) => c.id === collegeId)) {
        collegeOptions.value.push({ id: collegeId, name: data })
      }
    }
  } catch (error: any) {
    // 单个名称失败不阻塞整体
    console.error('fetch college name failed', error)
  }
}

const getCollegeName = (collegeId: number) => {
  const name = collegeNameMap.value[collegeId]
  if (!name && collegeId) {
    ensureCollegeName(collegeId)
  }
  return name || `ID:${collegeId}`
}

const fetchMajors = async () => {
  loading.value = true
  try {
    const params: any = {
      page: page.value,
      pageSize: pageSize.value,
    }
    if (searchForm.major_name) params.major_name = searchForm.major_name
    if (searchForm.college_id !== undefined) params.college_id = searchForm.college_id

    const res = await axios.get('/api/admin/major/page', {
      headers: headers.value,
      params,
    })
    const body = res.data || {}
    const code = body.code
    const data = body.data
    const errMsg = body.message ?? body.msg ?? body.nsa ?? '获取专业列表失败'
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
    tableData.value = rawList.map((item: any) => normalizeMajorItem(item))

    // 预加载当前页涉及到的学院名称
    const ids = Array.from(new Set(tableData.value.map((m) => m.college_id).filter(Boolean)))
    await Promise.all(ids.map((id) => ensureCollegeName(id)))
  } catch (error: any) {
    const msg =
      error?.response?.data?.message ??
      error?.response?.data?.msg ??
      error?.message ??
      '获取专业列表失败'
    ElMessage.error(msg)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.value = 1
  fetchMajors()
}

const handleSelectionChange = (rows: MajorItem[]) => {
  selectedIds.value = rows.map((row) => row.id)
}

const handlePageChange = (newPage: number) => {
  page.value = newPage
  fetchMajors()
}

const handleSizeChange = (newSize: number) => {
  pageSize.value = newSize
  page.value = 1
  fetchMajors()
}

const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除该专业吗？', '提示', {
      type: 'warning',
    })
  } catch {
    return
  }

  try {
    const res = await axios.post(
      '/api/admin/major/delete',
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
      fetchMajors()
    } else {
      ElMessage.error(msg || '删除失败')
    }
  } catch (error: any) {
    ElMessage.error(error?.message || '删除失败')
  }
}

const handleBatchDelete = async () => {
  if (!selectedIds.value.length) {
    ElMessage.warning('请先选择要删除的专业')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 个专业吗？`, '提示', {
      type: 'warning',
    })
  } catch {
    return
  }

  try {
    for (const id of selectedIds.value) {
      await axios.post(
        '/api/admin/major/delete',
        { id },
        {
          headers: headers.value,
        },
      )
    }
    ElMessage.success('批量删除成功')
    selectedIds.value = []
    fetchMajors()
  } catch (error: any) {
    ElMessage.error(error?.message || '批量删除失败')
  }
}

// 新建 / 编辑专业
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const dialogMode = ref<'create' | 'edit'>('create')
const currentId = ref<number | null>(null)

const form = reactive<{
  major_name: string
  major_code: string
  college_id: number | null
  study_duration: number | null
  description: string
}>({
  major_name: '',
  major_code: '',
  college_id: null,
  study_duration: null,
  description: '',
})

const resetForm = () => {
  form.major_name = ''
  form.major_code = ''
  form.college_id = null
  form.study_duration = null
  form.description = ''
}

const openCreateDialog = () => {
  dialogMode.value = 'create'
  currentId.value = null
  resetForm()
  dialogVisible.value = true
}

const openEditDialog = async (id: number) => {
  dialogMode.value = 'edit'
  currentId.value = id
  dialogVisible.value = true

  try {
    const res = await axios.get(`/api/admin/major/${id}`, {
      headers: headers.value,
    })
    const body = res.data || {}
    const code = body.code
    const data = body.data
    const errMsg = body.message ?? body.msg ?? body.nsa ?? '获取专业信息失败'
    const isSuccess = code === 200 || code === 0 || code === 1
    if (!isSuccess) {
      ElMessage.error(errMsg)
      return
    }
    if (data) {
      form.major_name = data.majorName ?? data.major_name ?? ''
      form.major_code = data.majorCode ?? data.major_code ?? ''
      form.college_id = data.collegeId ?? data.college_id ?? null
      form.study_duration = data.studyDuration ?? data.study_duration ?? null
      form.description = data.description ?? ''
      if (form.college_id) {
        ensureCollegeName(form.college_id)
      }
    }
  } catch (error: any) {
    ElMessage.error(error?.message || '获取专业信息失败')
  }
}

const submitForm = async () => {
  if (!form.major_name?.trim()) {
    ElMessage.warning('请输入专业名称')
    return
  }
  if (!form.major_code?.trim()) {
    ElMessage.warning('请输入专业代码')
    return
  }
  if (!form.college_id) {
    ElMessage.warning('请选择所属学院')
    return
  }
  if (!form.study_duration) {
    ElMessage.warning('请输入学制年限')
    return
  }

  dialogLoading.value = true
  try {
    if (dialogMode.value === 'create') {
      const res = await axios.post(
        '/api/admin/major/add',
        {
          major_name: form.major_name.trim(),
          major_code: form.major_code.trim(),
          college_id: form.college_id,
          study_duration: form.study_duration,
          description: form.description.trim(),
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
        fetchMajors()
      } else {
        ElMessage.error(msg || '新增失败')
      }
    } else if (dialogMode.value === 'edit' && currentId.value != null) {
      const res = await axios.put(
        '/api/admin/major/update',
        {
          id: currentId.value,
          major_name: form.major_name.trim(),
          major_code: form.major_code.trim(),
          college_id: form.college_id,
          study_duration: form.study_duration,
          description: form.description.trim(),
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
        fetchMajors()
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
  fetchMajors()
})
</script>

<style scoped>
.major-manage-card {
  padding-bottom: 16px;
}
</style>

