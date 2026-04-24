<template>
  <el-card class="college-manage-card">
    <!-- 顶部标题 -->
    <template #header>
      <div class="flex justify-between items-center">
        <div class="flex items-center gap-2">
          <span class="text-lg font-semibold">学院管理</span>
        </div>
      </div>
    </template>

    <!-- 查询条件区域（仅学院名称） -->
    <div class="mb-4 flex flex-wrap items-center gap-4">
      <el-input
        v-model="searchForm.college_name"
        placeholder="请输入学院名称"
        clearable
        class="w-56"
      />

      <el-button type="primary" @click="handleSearch">搜索</el-button>
    </div>

    <!-- 操作按钮 -->
    <div class="mb-3 flex justify-between items-center">
      <div class="flex gap-2">
        <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
          批量删除
        </el-button>
        <el-button type="primary" @click="openCreateDialog">新建学院</el-button>
      </div>
    </div>

    <!-- 学院表格 -->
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
        prop="college_name"
        label="学院名称"
        min-width="180"
        align="center"
        header-align="center"
      />

      <el-table-column
        prop="dean"
        label="院长姓名"
        min-width="120"
        align="center"
        header-align="center"
      />

      <el-table-column
        prop="description"
        label="学院描述"
        min-width="240"
        align="center"
        header-align="center"
        show-overflow-tooltip
      >
        <template #default="{ row }">
          <span class="college-desc">{{ row.description || '-' }}</span>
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
        共 {{ total }} 个学院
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

    <!-- 新建/编辑学院弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogMode === 'create' ? '新建学院' : '修改学院'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="学院名称">
          <el-input v-model="form.college_name" placeholder="请输入学院名称" />
        </el-form-item>
        <el-form-item label="院长姓名">
          <el-input v-model="form.dean" placeholder="请输入院长姓名" />
        </el-form-item>
        <el-form-item label="学院描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请输入学院描述"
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

interface CollegeItem {
  id: number
  college_name: string
  dean: string
  description: string
  created_at?: string
  updated_at?: string
}

const adminStore = useAdminStore()

const loading = ref(false)
const tableData = ref<CollegeItem[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const searchForm = reactive<{
  college_name: string
}>({
  college_name: '',
})

const selectedIds = ref<number[]>([])

const headers = computed(() => ({
  'Content-Type': 'application/json',
  token: adminStore.token || '',
}))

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
const normalizeCollegeItem = (item: any): CollegeItem => ({
  id: item.id,
  college_name: item.collegeName ?? item.college_name ?? '',
  dean: item.dean ?? '',
  description: item.description ?? '',
  created_at: item.createdAt ?? item.created_at ?? item.createdat,
  updated_at: item.updatedAt ?? item.updated_at ?? item.updatedat,
})

const fetchColleges = async () => {
  loading.value = true
  try {
    const params: any = {
      page: page.value,
      pageSize: pageSize.value,
    }
    if (searchForm.college_name) params.college_name = searchForm.college_name

    const res = await axios.get('/api/admin/college/page', {
      headers: headers.value,
      params,
    })
    const body = res.data || {}
    const code = body.code
    const data = body.data
    const errMsg = body.message ?? body.msg ?? body.nsa ?? '获取学院列表失败'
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
    tableData.value = rawList.map((item: any) => normalizeCollegeItem(item))
  } catch (error: any) {
    const msg =
      error?.response?.data?.message ??
      error?.response?.data?.msg ??
      error?.message ??
      '获取学院列表失败'
    ElMessage.error(msg)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.value = 1
  fetchColleges()
}

const handleSelectionChange = (rows: CollegeItem[]) => {
  selectedIds.value = rows.map((row) => row.id)
}

const handlePageChange = (newPage: number) => {
  page.value = newPage
  fetchColleges()
}

const handleSizeChange = (newSize: number) => {
  pageSize.value = newSize
  page.value = 1
  fetchColleges()
}

const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除该学院吗？', '提示', {
      type: 'warning',
    })
  } catch {
    return
  }

  try {
    const res = await axios.post(
      '/api/admin/college/delete',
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
      fetchColleges()
    } else {
      ElMessage.error(msg || '删除失败')
    }
  } catch (error: any) {
    ElMessage.error(error?.message || '删除失败')
  }
}

const handleBatchDelete = async () => {
  if (!selectedIds.value.length) {
    ElMessage.warning('请先选择要删除的学院')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 个学院吗？`, '提示', {
      type: 'warning',
    })
  } catch {
    return
  }

  try {
    for (const id of selectedIds.value) {
      await axios.post(
        '/api/admin/college/delete',
        { id },
        {
          headers: headers.value,
        },
      )
    }
    ElMessage.success('批量删除成功')
    selectedIds.value = []
    fetchColleges()
  } catch (error: any) {
    ElMessage.error(error?.message || '批量删除失败')
  }
}

// 新建 / 编辑学院
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const dialogMode = ref<'create' | 'edit'>('create')
const currentId = ref<number | null>(null)

const form = reactive<{
  college_name: string
  dean: string
  description: string
}>({
  college_name: '',
  dean: '',
  description: '',
})

const resetForm = () => {
  form.college_name = ''
  form.dean = ''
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
    const res = await axios.get(`/api/admin/college/${id}`, {
      headers: headers.value,
    })
    const body = res.data || {}
    const code = body.code
    const data = body.data
    const errMsg = body.message ?? body.msg ?? body.nsa ?? '获取学院信息失败'
    const isSuccess = code === 200 || code === 0 || code === 1
    if (!isSuccess) {
      ElMessage.error(errMsg)
      return
    }
    if (data) {
      form.college_name = data.collegeName ?? data.college_name ?? ''
      form.dean = data.dean ?? ''
      form.description = data.description ?? ''
    }
  } catch (error: any) {
    ElMessage.error(error?.message || '获取学院信息失败')
  }
}

const submitForm = async () => {
  if (!form.college_name?.trim()) {
    ElMessage.warning('请输入学院名称')
    return
  }

  dialogLoading.value = true
  try {
    if (dialogMode.value === 'create') {
      const res = await axios.post(
        '/api/admin/college/add',
        {
          college_name: form.college_name.trim(),
          dean: form.dean.trim(),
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
        fetchColleges()
      } else {
        ElMessage.error(msg || '新增失败')
      }
    } else if (dialogMode.value === 'edit' && currentId.value != null) {
      const res = await axios.put(
        '/api/admin/college/update',
        {
          id: currentId.value,
          college_name: form.college_name.trim(),
          dean: form.dean.trim(),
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
        fetchColleges()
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
})
</script>

<style scoped>
.college-manage-card {
  padding-bottom: 16px;
}

.college-desc {
  font-size: 13px;
  line-height: 1.5;
  word-break: break-word;
}
</style>
