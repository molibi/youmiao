import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/user/home' },
  {
    path: '/user/login',
    name: 'UserLogin',
    component: () => import('@/views/user/Login.vue'),
    meta: { title: '登录', role: 'user' }
  },
  {
    path: '/user',
    component: () => import('@/layouts/UserLayout.vue'),
    redirect: '/user/home',
    meta: { role: 'user' },
    children: [
      { path: 'home', name: 'Home', component: () => import('@/views/user/Home.vue'), meta: { title: '首页' } },
      { path: 'products', name: 'Products', component: () => import('@/views/user/Products.vue'), meta: { title: '宠物好物' } },
      { path: 'product/:id', name: 'ProductDetail', component: () => import('@/views/user/ProductDetail.vue'), meta: { title: '商品详情' } },
      { path: 'services', name: 'Services', component: () => import('@/views/user/Services.vue'), meta: { title: '护理套餐' } },
      { path: 'service/:id', name: 'ServiceDetail', component: () => import('@/views/user/ServiceDetail.vue'), meta: { title: '护理套餐详情' } },
      { path: 'cart', name: 'Cart', component: () => import('@/views/user/Cart.vue'), meta: { title: '购物车', requiresAuth: true } },
      { path: 'checkout', name: 'Checkout', component: () => import('@/views/user/Checkout.vue'), meta: { title: '确认订单', requiresAuth: true } },
      { path: 'orders', name: 'Orders', component: () => import('@/views/user/Orders.vue'), meta: { title: '我的订单', requiresAuth: true } },
      { path: 'order/:id', name: 'OrderDetail', component: () => import('@/views/user/OrderDetail.vue'), meta: { title: '订单详情', requiresAuth: true } },
      { path: 'address', name: 'Address', component: () => import('@/views/user/Address.vue'), meta: { title: '收货地址', requiresAuth: true } },
      { path: 'profile', name: 'Profile', component: () => import('@/views/user/Profile.vue'), meta: { title: '个人中心', requiresAuth: true } }
    ]
  },
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('@/views/admin/AdminLogin.vue'),
    meta: { title: '管理端登录', role: 'admin' }
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    meta: { role: 'admin', requiresAuth: true },
    children: [
      { path: 'dashboard', name: 'AdminDashboard', component: () => import('@/views/admin/Dashboard.vue'), meta: { title: '工作台', role: 'admin', requiresAuth: true } },
      { path: 'products', name: 'AdminProducts', component: () => import('@/views/admin/Products.vue'), meta: { title: '商品管理', role: 'admin', requiresAuth: true } },
      { path: 'services', name: 'AdminServices', component: () => import('@/views/admin/Services.vue'), meta: { title: '护理套餐', role: 'admin', requiresAuth: true } },
      { path: 'categories', name: 'AdminCategories', component: () => import('@/views/admin/Categories.vue'), meta: { title: '分类管理', role: 'admin', requiresAuth: true } },
      { path: 'orders', name: 'AdminOrders', component: () => import('@/views/admin/Orders.vue'), meta: { title: '订单管理', role: 'admin', requiresAuth: true } },
      { path: 'users', name: 'AdminUsers', component: () => import('@/views/admin/Users.vue'), meta: { title: '用户管理', role: 'admin', requiresAuth: true } },
      { path: 'employees', name: 'AdminEmployees', component: () => import('@/views/admin/Employees.vue'), meta: { title: '员工管理', role: 'admin', requiresAuth: true } }
    ]
  },
  { path: '/:pathMatch(.*)*', name: 'NotFound', component: () => import('@/views/NotFound.vue'), meta: { title: '页面走丢了' } }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    if (to.hash) return { el: to.hash, behavior: 'smooth', top: 80 }
    return { top: 0 }
  }
})

router.beforeEach((to) => {
  const role = to.meta.role
  const requiresAuth = to.matched.some((r) => r.meta.requiresAuth)
  if (role === 'admin' || to.path.startsWith('/admin')) {
    if (requiresAuth && !localStorage.getItem('youmiao_admin_token')) {
      return { path: '/admin/login', query: { redirect: to.fullPath } }
    }
  } else if (role === 'user' || to.path.startsWith('/user')) {
    if (requiresAuth && !localStorage.getItem('youmiao_user_token')) {
      return { path: '/user/login', query: { redirect: to.fullPath } }
    }
  }
  return true
})

router.afterEach((to) => {
  const base = '友喵 YOUMIAO'
  document.title = to.meta.title ? `${to.meta.title} · ${base}` : base
})

export default router
