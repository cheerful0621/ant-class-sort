<template>
  <div class="space-y-6">
    <!-- 顶部欢迎与时间 -->
    <el-card>
      <div class="flex justify-between items-center">
        <div>
          <h2 class="text-xl font-bold mb-1">欢迎使用蚁睿课排智能排课系统</h2>
          <p class="text-gray-500 text-sm">
            当前位置：工作台 · 快速总览教室、学院、专业与教师资源情况
          </p>
        </div>
        <div class="text-right text-gray-500 text-sm">
          <div>{{ nowText }}</div>
        </div>
      </div>
    </el-card>

    <!-- 核心统计卡片 -->
    <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
      <el-card v-for="item in statsList" :key="item.key" class="text-center">
        <p class="text-gray-500 mb-2 text-sm">{{ item.label }}</p>
        <p class="text-3xl font-bold text-orange-500">
          <span v-if="!loading">{{ item.value }}</span>
          <el-skeleton v-else animated :rows="1" />
        </p>
      </el-card>
    </div>

    <!-- 快捷入口 -->
    <el-card>
      <template #header>
        <div class="flex justify-between items-center">
          <span class="font-semibold">快捷入口</span>
        </div>
      </template>
      <div class="grid grid-cols-1 md:grid-cols-3 lg:grid-cols-6 gap-4">
        <el-button
          v-for="entry in quickEntries"
          :key="entry.path"
          type="primary"
          plain
          class="!w-full !h-20 flex flex-col justify-center items-center"
          @click="go(entry.path)"
        >
          <span class="font-medium">{{ entry.label }}</span>
          <span class="text-xs text-gray-500 mt-1">{{ entry.desc }}</span>
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useAdminStore } from '../../stores/adminStore'

const router = useRouter()
const adminStore = useAdminStore()

const now = ref(new Date())
const loading = ref(false)

const classroomCount = ref(0)
const collegeCount = ref(0)
const majorCount = ref(0)
const teacherCount = ref(0)

const nowText = computed(() => {
  const d = now.value
  const dateStr = d.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
  })
  const timeStr = d.toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  })
  return `${dateStr} ${timeStr}`
})

const statsList = computed(() => [
  { key: 'classroom', label: '教室总数', value: classroomCount.value },
  { key: 'college', label: '学院总数', value: collegeCount.value },
  { key: 'major', label: '专业总数', value: majorCount.value },
  { key: 'teacher', label: '教师总数', value: teacherCount.value },
])

const quickEntries = [
  { path: '/admin/classroom', label: '教室管理', desc: '配置教学教室与容量' },
  { path: '/admin/college', label: '学院管理', desc: '维护学院基础信息' },
  { path: '/admin/major', label: '专业管理', desc: '维护专业与年级' },
  { path: '/admin/teacher', label: '教师管理', desc: '维护教师与授课能力' },
  { path: '/admin/course/schedule', label: '课程与排课', desc: '智能生成排课方案' },
  { path: '/admin/employee', label: '可操作人员', desc: '配置后台操作账号' },
]

const go = (path: string) => {
  router.push(path)
}

const fetchCounts = async () => {
  loading.value = true
  const headers = {
    'Content-Type': 'application/json',
    token: adminStore.token || '',
  }
  try {
    const [c1, c2, c3, c4] = await Promise.all([
      axios.get('/api/admin/classroom/count', { headers }),
      axios.get('/api/admin/college/count', { headers }),
      axios.get('/api/admin/major/count', { headers }),
      axios.get('/api/admin/teacher/count', { headers }),
    ])

    const parseValue = (res: any): number => {
      const data = res?.data?.data
      if (typeof data === 'number') return data
      const n = Number(data)
      return Number.isNaN(n) ? 0 : n
    }

    classroomCount.value = parseValue(c1)
    collegeCount.value = parseValue(c2)
    majorCount.value = parseValue(c3)
    teacherCount.value = parseValue(c4)
  } catch (error: any) {
    ElMessage.error(error?.message || '获取统计数据失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchCounts()
  setInterval(() => {
    now.value = new Date()
  }, 1000)
})
</script>

