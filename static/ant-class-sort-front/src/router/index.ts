import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import AdminLayout from '../views/admin/AdminLayout.vue'
import Workbench from '../views/admin/Workbench.vue'
import Classroom from '../views/admin/ClassroomManage.vue'
import College from '../views/admin/CollegeManage.vue'
import Major from '../views/admin/MajorManage.vue'
import Teacher from '../views/admin/TeacherManage.vue'
import CourseSchedule from '../views/admin/CourseScheduleManage.vue'
import Employee from '../views/admin/EmployeeManage.vue'
import Login from '../views/Login.vue'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: () => {
      return localStorage.getItem('token') ? '/admin' : '/login'
    },
  },
  {
    path: '/login',
    name: 'Login',
    component: Login,
  },
  {
    path: '/admin',
    component: AdminLayout,
    children: [
      {
        path: '',
        name: 'Workbench',
        component: Workbench,
        meta: { title: '工作台' },
      },
      {
        path: 'classroom',
        name: 'ClassroomManage',
        component: Classroom,
        meta: { title: '教室管理' },
      },
      {
        path: 'college',
        name: 'CollegeManage',
        component: College,
        meta: { title: '学院管理' },
      },
      {
        path: 'major',
        name: 'MajorManage',
        component: Major,
        meta: { title: '专业管理' },
      },
      {
        path: 'teacher',
        name: 'TeacherManage',
        component: Teacher,
        meta: { title: '教师管理' },
      },
      {
        path: 'course/schedule',
        name: 'CourseScheduleManage',
        component: CourseSchedule,
        meta: { title: '课程与排课管理' },
      },
      {
        path: 'employee',
        name: 'EmployeeManage',
        component: Employee,
        meta: { title: '可操作人员管理' },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to) => {
  if (to.path.startsWith('/admin') && !localStorage.getItem('token')) {
    return '/login'
  }
  if (to.path === '/login' && localStorage.getItem('token')) {
    return '/admin'
  }
})

router.afterEach((to) => {
  const pageTitle = (to.meta?.title as string) || '工作台'
  document.title = `蚁睿课排 - ${pageTitle}`
})

export default router

