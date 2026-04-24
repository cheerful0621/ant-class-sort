<template>
  <el-card class="classroom-manage-card">
    <!-- 顶部标题 -->
    <template #header>
      <div class="flex justify-between items-center">
        <div class="flex items-center gap-2">
          <span class="text-lg font-semibold">教室管理</span>
        </div>
      </div>
    </template>

    <!-- 查询条件区域 -->
    <div class="mb-4 flex flex-wrap items-center gap-4">
      <el-input
        v-model="searchForm.classroom_name"
        placeholder="教室名称"
        clearable
        class="w-56"
      />

      <el-input
        v-model.number="searchForm.capacity"
        type="number"
        placeholder="要求最少容量"
        clearable
        class="w-48"
      />

      <el-select
        v-model="searchForm.classroom_type"
        placeholder="教室类型"
        clearable
        class="w-48"
      >
        <el-option :value="undefined" label="全部类型" />
        <el-option
          v-for="item in classroomTypeOptions"
          :key="item.value"
          :label="item.label"
          :value="item.value"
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
        <el-button type="primary" @click="openCreateDialog">新建教室</el-button>
      </div>
    </div>

    <!-- 教室表格 -->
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
        prop="classroom_name"
        label="教室名称"
        min-width="160"
        align="center"
        header-align="center"
      />

      <el-table-column
        prop="capacity"
        label="教室容量"
        min-width="120"
        align="center"
        header-align="center"
      />

      <el-table-column
        prop="classroom_type"
        label="教室类型"
        min-width="140"
        align="center"
        header-align="center"
      >
        <template #default="{ row }">
          {{ formatClassroomType(row.classroom_type) }}
        </template>
      </el-table-column>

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
        共 {{ total }} 个教室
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

    <!-- 新建/编辑教室弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogMode === 'create' ? '新建教室' : '修改教室'" width="480px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="教室名称">
          <el-input v-model="form.classroom_name" placeholder="请输入教室名称" />
        </el-form-item>
        <el-form-item label="教室容量">
          <el-input v-model.number="form.capacity" type="number" placeholder="请输入容量" />
        </el-form-item>
        <el-form-item label="教室类型">
          <el-select v-model="form.classroom_type" placeholder="请选择教室类型" class="w-full">
            <el-option
              v-for="item in classroomTypeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" placeholder="请选择状态" class="w-full">
            <el-option :value="1" label="启用" />
            <el-option :value="0" label="停用" />
          </el-select>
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

interface ClassroomItem {
  id: number
  classroom_name: string
  capacity: number
  classroom_type: number
  status: number
  created_at?: string
  updated_at?: string
}

const adminStore = useAdminStore()

const classroomTypeOptions = [
  { value: 0, label: '普通' },
  { value: 1, label: '机房' },
  { value: 2, label: '物理实验' },
  { value: 3, label: '智慧教室' },
  { value: 4, label: '数电教室' },
]

const loading = ref(false)
const tableData = ref<ClassroomItem[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const searchForm = reactive<{
  classroom_name: string
  capacity: number | undefined
  classroom_type: number | undefined
}>({
  classroom_name: '',
  capacity: undefined,
  classroom_type: undefined,
})

const selectedIds = ref<number[]>([])

const headers = computed(() => ({
  'Content-Type': 'application/json',
  token: adminStore.token || '',
}))

const formatClassroomType = (type: number) => {
  const hit = classroomTypeOptions.find((item) => item.value === type)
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

/** 兼容后端驼峰命名、下划线命名及全小写 */
const normalizeClassroomItem = (item: any): ClassroomItem => ({
  id: item.id,
  classroom_name: item.classroomName ?? item.classroom_name,
  capacity: item.capacity,
  classroom_type: item.classroomType ?? item.classroom_type,
  status: item.status,
  created_at: item.createdAt ?? item.created_at ?? item.createdat,
  updated_at: item.updatedAt ?? item.updated_at ?? item.updatedat,
})

const fetchClassrooms = async () => {
  loading.value = true
  try {
    const params: any = {
      page: page.value,
      pageSize: pageSize.value,
    }
    if (searchForm.classroom_name) params.classroom_name = searchForm.classroom_name
    if (searchForm.capacity && searchForm.capacity > 0) params.capacity = searchForm.capacity
    if (searchForm.classroom_type !== undefined) params.classroom_type = searchForm.classroom_type

    const res = await axios.get('/api/admin/classroom/page', {
      headers: headers.value,
      params,
    })
    const body = res.data || {}
    const code = body.code
    const data = body.data
    const errMsg = body.message ?? body.msg ?? body.nsa ?? '获取教室列表失败'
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
    tableData.value = rawList.map((item: any) => normalizeClassroomItem(item))
  } catch (error: any) {
    const msg =
      error?.response?.data?.message ??
      error?.response?.data?.msg ??
      error?.message ??
      '获取教室列表失败'
    ElMessage.error(msg)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.value = 1
  fetchClassrooms()
}

const handleSelectionChange = (rows: ClassroomItem[]) => {
  selectedIds.value = rows.map((row) => row.id)
}

const handlePageChange = (newPage: number) => {
  page.value = newPage
  fetchClassrooms()
}

const handleSizeChange = (newSize: number) => {
  pageSize.value = newSize
  page.value = 1
  fetchClassrooms()
}

const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除该教室吗？', '提示', {
      type: 'warning',
    })
  } catch {
    return
  }

  try {
    const res = await axios.post(
      '/api/admin/classroom/delete',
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
      fetchClassrooms()
    } else {
      ElMessage.error(msg || '删除失败')
    }
  } catch (error: any) {
    ElMessage.error(error?.message || '删除失败')
  }
}

const handleBatchDelete = async () => {
  if (!selectedIds.value.length) {
    ElMessage.warning('请先选择要删除的教室')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 个教室吗？`, '提示', {
      type: 'warning',
    })
  } catch {
    return
  }

  try {
    for (const id of selectedIds.value) {
      await axios.post(
        '/api/admin/classroom/delete',
        { id },
        {
          headers: headers.value,
        },
      )
    }
    ElMessage.success('批量删除成功')
    selectedIds.value = []
    fetchClassrooms()
  } catch (error: any) {
    ElMessage.error(error?.message || '批量删除失败')
  }
}

// 新建 / 编辑教室
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const dialogMode = ref<'create' | 'edit'>('create')
const currentId = ref<number | null>(null)

const form = reactive<{
  classroom_name: string
  capacity: number | null
  classroom_type: number | null
  status: number | null
}>({
  classroom_name: '',
  capacity: null,
  classroom_type: null,
  status: 1,
})

const resetForm = () => {
  form.classroom_name = ''
  form.capacity = null
  form.classroom_type = null
  form.status = 1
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
    const res = await axios.get(`/api/admin/classroom/${id}`, {
      headers: headers.value,
    })
    const body = res.data || {}
    const code = body.code
    const data = body.data
    const errMsg = body.message ?? body.msg ?? body.nsa ?? '获取教室信息失败'
    const isSuccess = code === 200 || code === 0 || code === 1
    if (!isSuccess) {
      ElMessage.error(errMsg)
      return
    }
    if (data) {
      form.classroom_name = data.classroomName ?? data.classroom_name ?? ''
      form.capacity = data.capacity ?? null
      form.classroom_type = data.classroomType ?? data.classroom_type ?? null
      form.status = data.status ?? 1
    }
  } catch (error: any) {
    ElMessage.error(error?.message || '获取教室信息失败')
  }
}

const submitForm = async () => {
  if (!form.classroom_name || !form.capacity || form.classroom_type === null || form.status === null) {
    ElMessage.warning('请完整填写教室信息')
    return
  }

  dialogLoading.value = true
  try {
    if (dialogMode.value === 'create') {
      const res = await axios.post(
        '/api/admin/classroom/add',
        {
          classroom_name: form.classroom_name,
          capacity: form.capacity,
          classroom_type: form.classroom_type,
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
        fetchClassrooms()
      } else {
        ElMessage.error(msg || '新增失败')
      }
    } else if (dialogMode.value === 'edit' && currentId.value != null) {
      const res = await axios.put(
        '/api/admin/classroom/update',
        {
          id: currentId.value,
          classroom_name: form.classroom_name,
          capacity: form.capacity,
          classroom_type: form.classroom_type,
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
        fetchClassrooms()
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
  fetchClassrooms()
})
</script>

<style scoped>
.classroom-manage-card {
  padding-bottom: 16px;
}
</style>

