<template>
  <el-container class="layout">
    <el-header class="header">
      <div class="brand">融销通 <span>农产品融销一体平台</span></div>
      <div class="header-right">
        <el-tag size="small" type="success">{{ roleLabel }}</el-tag>
        <span class="username">{{ store.username || '未登录' }}</span>
        <el-button link type="primary" @click="logout">退出</el-button>
      </div>
    </el-header>
    <el-container>
      <el-aside width="220px" class="aside">
        <!-- 按角色显示菜单：与后端 @RequireRole / BizUtil.requireRole 保持一致 -->
        <el-menu :default-active="$route.path" router>
          <el-menu-item index="/mall">商城首页</el-menu-item>
          <el-menu-item v-if="can([1])" index="/product/publish">发布商品</el-menu-item>

          <el-menu-item-group title="融资服务">
            <el-menu-item v-if="can([1, 9])" index="/loan/apply">融资申请</el-menu-item>
            <el-menu-item v-if="can([1, 9])" index="/loan/my">我的申请</el-menu-item>
            <el-menu-item v-if="can([1, 9])" index="/loan/match">匹配结果</el-menu-item>
            <el-menu-item v-if="can([2, 9])" index="/loan/audit">融资审核</el-menu-item>
            <el-menu-item v-if="can([2, 9])" index="/loan/manage">放款管理</el-menu-item>
          </el-menu-item-group>

          <el-menu-item-group title="销售服务">
            <el-menu-item index="/order/list">我的订单</el-menu-item>
            <el-menu-item index="/cart">购物车</el-menu-item>
            <el-menu-item v-if="can([1, 9])" index="/order/manage">订单管理</el-menu-item>
            <el-menu-item v-if="can([1, 3, 9])" index="/purchase">采购需求</el-menu-item>
            <el-menu-item v-if="can([3, 9])" index="/purchase/publish">发布采购</el-menu-item>
          </el-menu-item-group>

          <el-menu-item-group title="农技服务">
            <el-menu-item index="/article">知识中心</el-menu-item>
            <el-menu-item index="/qa">专家问答</el-menu-item>
            <el-menu-item index="/expert">专家列表</el-menu-item>
            <el-menu-item index="/appointment/book">预约咨询</el-menu-item>
          </el-menu-item-group>

          <el-menu-item-group title="系统">
            <el-menu-item index="/profile">个人中心</el-menu-item>
            <el-menu-item v-if="can([9])" index="/admin">管理后台</el-menu-item>
          </el-menu-item-group>
        </el-menu>
      </el-aside>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
    <el-footer class="footer">融销通 · 课程项目框架 · 融资 + 销售 + 农技一体化</el-footer>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user.js'
import { logout as logoutApi } from '../api/modules/auth.js'

const store = useUserStore()
const router = useRouter()
const roleMap = { 1: '农户', 2: '投资方', 3: '合作方', 9: '管理员' }
const roleLabel = computed(() => roleMap[store.role] || '未登录')

/** 菜单可见性：与后端 RBAC 角色保持一致，避免点到必然 403 的页面。 */
function can(roles) {
  return roles.includes(store.role)
}

async function logout() {
  try { await logoutApi({}) } catch (e) { /* 无状态令牌，忽略服务端结果 */ }
  store.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout { min-height: 100vh; }
.header {
  display: flex; align-items: center; justify-content: space-between;
  background: #2e7d5b; color: #fff; height: 60px;
}
.brand { font-size: 20px; font-weight: 600; }
.brand span { font-size: 12px; font-weight: 400; opacity: .8; margin-left: 8px; }
.header-right { display: flex; align-items: center; gap: 12px; font-size: 14px; }
.header-right :deep(.el-button--primary) { color: #fff; }
.aside { background: #fff; border-right: 1px solid #e6ebe8; }
.main { padding: 0; background: #f5f7f6; }
.footer { display: flex; align-items: center; justify-content: center; color: #7c8a83; font-size: 12px; }
</style>
