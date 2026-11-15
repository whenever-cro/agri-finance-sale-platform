import { createRouter, createWebHistory } from 'vue-router'
import AppLayout from '../components/AppLayout.vue'

const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/LoginPage.vue'), meta: { title: '登录', public: true } },
  { path: '/register', name: 'Register', component: () => import('../views/RegisterPage.vue'), meta: { title: '注册', public: true } },
  {
    path: '/', component: AppLayout, redirect: '/mall',
    children: [
    { path: '/mall', name: 'GoodsListmall', component: () => import('../views/GoodsListPage.vue'), meta: { title: '商城首页' } },
    { path: '/product/:id', name: 'GoodsDetailproductid', component: () => import('../views/GoodsDetailPage.vue'), meta: { title: '商品详情' } },
    { path: '/product/publish', name: 'GoodsPublishproductpublish', component: () => import('../views/GoodsPublishPage.vue'), meta: { title: '商品发布' } },
    { path: '/cart', name: 'Cartcart', component: () => import('../views/CartPage.vue'), meta: { title: '购物车' } },
    { path: '/order/list', name: 'Orderorderlist', component: () => import('../views/OrderPage.vue'), meta: { title: '我的订单' } },
    { path: '/order/manage', name: 'OrderManageordermanage', component: () => import('../views/OrderManagePage.vue'), meta: { title: '订单管理' } },
    { path: '/loan/apply', name: 'FinanceApplyloanapply', component: () => import('../views/FinanceApplyPage.vue'), meta: { title: '融资申请' } },
    { path: '/loan/my', name: 'FinanceListloanmy', component: () => import('../views/FinanceListPage.vue'), meta: { title: '我的申请' } },
    { path: '/loan/match', name: 'MatchResultloanmatch', component: () => import('../views/MatchResultPage.vue'), meta: { title: '匹配结果' } },
    { path: '/loan/audit', name: 'AuditListloanaudit', component: () => import('../views/AuditListPage.vue'), meta: { title: '融资审核' } },
    { path: '/loan/audit/:id', name: 'AuditDetailloanauditid', component: () => import('../views/AuditDetailPage.vue'), meta: { title: '审核详情' } },
    { path: '/loan/detail/:id', name: 'FinanceListloandetailid', component: () => import('../views/FinanceListPage.vue'), meta: { title: '融资详情' } },
    { path: '/loan/manage', name: 'LoanManageloanmanage', component: () => import('../views/LoanManagePage.vue'), meta: { title: '放款管理' } },
    { path: '/purchase', name: 'PurchaseListpurchase', component: () => import('../views/PurchaseListPage.vue'), meta: { title: '采购需求' } },
    { path: '/purchase/publish', name: 'PurchasePublishpurchasepublish', component: () => import('../views/PurchasePublishPage.vue'), meta: { title: '发布采购需求' } },
    { path: '/article', name: 'KnowledgeListarticle', component: () => import('../views/KnowledgeListPage.vue'), meta: { title: '知识中心' } },
    { path: '/article/:id', name: 'KnowledgeDetailarticleid', component: () => import('../views/KnowledgeDetailPage.vue'), meta: { title: '文章详情' } },
    { path: '/qa', name: 'Questionqa', component: () => import('../views/QuestionPage.vue'), meta: { title: '专家问答' } },
    { path: '/expert', name: 'ExpertListexpert', component: () => import('../views/ExpertListPage.vue'), meta: { title: '专家列表' } },
    { path: '/appointment/book', name: 'Appointmentappointmentbook', component: () => import('../views/AppointmentPage.vue'), meta: { title: '预约申请' } },
    { path: '/profile', name: 'Profileprofile', component: () => import('../views/ProfilePage.vue'), meta: { title: '个人中心' } },
    { path: '/auth', name: 'Profileauth', component: () => import('../views/ProfilePage.vue'), meta: { title: '实名认证' } },
    { path: '/admin', name: 'Adminadmin', component: () => import('../views/AdminPage.vue'), meta: { title: '管理后台' } },
    { path: '/admin/users', name: 'Adminadminusers', component: () => import('../views/AdminPage.vue'), meta: { title: '用户管理' } },
    { path: '/admin/products', name: 'Adminadminproducts', component: () => import('../views/AdminPage.vue'), meta: { title: '商品管理' } },
    { path: '/admin/loans', name: 'Adminadminloans', component: () => import('../views/AdminPage.vue'), meta: { title: '融资管理' } },
    { path: '/admin/partners', name: 'Adminadminpartners', component: () => import('../views/AdminPage.vue'), meta: { title: '合作方管理' } },
    { path: '/admin/announcements', name: 'Adminadminannouncements', component: () => import('../views/AdminPage.vue'), meta: { title: '公告管理' } },
    { path: '/admin/stats', name: 'Adminadminstats', component: () => import('../views/AdminPage.vue'), meta: { title: '数据统计' } },
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/mall' }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to, from, next) => {
  document.title = (to.meta.title ? to.meta.title + ' · ' : '') + '融销通'
  const token = localStorage.getItem('rxt_token')
  if (!to.meta.public && !token) return next({ path: '/login', query: { redirect: to.fullPath } })
  next()
})

export default router
