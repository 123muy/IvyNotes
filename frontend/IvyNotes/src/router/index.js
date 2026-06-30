import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/login' },
    { path: '/login', name: 'login', component: () => import('@/views/student/Login.vue') },
    { path: '/register', name: 'register', component: () => import('@/views/student/Register.vue') },
    { path: '/home', name: 'home', component: () => import('@/views/student/Home.vue') },
    { path: '/plaza', name: 'plaza', component: () => import('@/views/student/Plaza.vue') },
    { path: '/notes', name: 'myNotes', component: () => import('@/views/student/MyNotes.vue') },
    { path: '/detail/:id', name: 'noteDetail', component: () => import('@/views/student/NoteDetail.vue') },
    { path: '/editor', name: 'editor', component: () => import('@/views/student/NoteEditor.vue') },
    { path: '/messages', name: 'messages', component: () => import('@/views/student/Messages.vue') },
    { path: '/profile', name: 'profile', component: () => import('@/views/student/Profile.vue') },
    { path: '/profile/edit', name: 'editProfile', component: () => import('@/views/student/EditProfile.vue') },
    { path: '/profile/password', name: 'changePwd', component: () => import('@/views/student/ChangePwd.vue') },
    { path: '/user/:id', name: 'userProfile', component: () => import('@/views/student/UserProfile.vue') },
    { path: '/class/:id', name: 'classDetail', component: () => import('@/views/student/ClassView.vue') },
    { path: '/teacher/login', name: 'teacherLogin', component: () => import('@/views/teacher/Login.vue') },
    { path: '/teacher/register', name: 'teacherRegister', component: () => import('@/views/teacher/Register.vue') },
    { path: '/teacher/dashboard', name: 'dashboard', component: () => import('@/views/teacher/Dashboard.vue') },
    { path: '/teacher/students', name: 'students', component: () => import('@/views/teacher/Students.vue') },
    { path: '/teacher/plaza', name: 'teacherPlaza', component: () => import('@/views/teacher/Plaza.vue') },
    { path: '/teacher/editor', name: 'teacherEditor', component: () => import('@/views/teacher/NoteEditor.vue') },
    { path: '/teacher/messages', name: 'teacherMessages', component: () => import('@/views/teacher/Messages.vue') },
    { path: '/teacher/profile', name: 'teacherProfile', component: () => import('@/views/teacher/Profile.vue') },
    { path: '/teacher/active-today', name: 'activeToday', component: () => import('@/views/teacher/ActiveToday.vue') },
    { path: '/:pathMatch(.*)*', name: 'notFound', component: () => import('@/views/shared/NotFound.vue') }
  ]
})

const whiteList = ['/login', '/register', '/teacher/login', '/teacher/register']

router.beforeEach(async (to, _from, next) => {
  const userStore = useUserStore()
  if (userStore.token) {
    if (to.path === '/login' || to.path === '/teacher/login') {
      next(userStore.isTeacher ? '/teacher/dashboard' : '/home')
    } else {
      if (!userStore.userInfo) {
        try { await userStore.fetchUserInfo() } catch { userStore.logout(); next('/login'); return }
      }
      if (to.path.startsWith('/teacher') && !userStore.isTeacher) {
        next('/'); return
      }
      next()
    }
  } else {
    whiteList.includes(to.path) ? next() : next('/login')
  }
})

export default router
