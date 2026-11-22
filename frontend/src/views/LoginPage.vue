<template>
  <div class="auth-wrap">
    <el-card class="auth-card" shadow="always">
      <div class="auth-title">融销通</div>
      <div class="auth-sub">农产品融销一体平台 · 账号登录</div>
      <el-form :model="form" @keyup.enter="submit">
        <el-form-item>
          <el-input v-model="form.username" placeholder="请输入账号" size="large" clearable />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" size="large" clearable />
        </el-form-item>
        <el-button type="primary" size="large" class="auth-btn" :loading="loading" @click="submit">登 录</el-button>
      </el-form>
      <div class="auth-tip">还没有账号？<router-link to="/register">立即注册</router-link></div>
      <div class="auth-demo">提示：注册时选择「农户」角色即可发布商品</div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../api/modules/auth.js'
import { useUserStore } from '../store/user.js'

const router = useRouter()
const route = useRoute()
const store = useUserStore()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

async function submit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    const res = await login({ username: form.username.trim(), password: form.password })
    const data = res.data || {}
    const user = data.user || {}
    store.setSession(data.token, user.role, user.username, user.userId)
    ElMessage.success('登录成功')
    router.push(route.query.redirect || '/mall')
  } catch (e) {
    // 错误提示由 request.js 统一弹出
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-wrap { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: #eef3f0; }
.auth-card { width: 400px; padding: 16px 24px 8px; }
.auth-title { font-size: 28px; font-weight: 600; color: var(--rxt-primary); text-align: center; }
.auth-sub { text-align: center; color: #7c8a83; font-size: 13px; margin: 8px 0 24px; }
.auth-btn { width: 100%; margin-top: 4px; }
.auth-tip { text-align: center; margin-top: 16px; font-size: 13px; color: #5f6b65; }
.auth-tip a { color: var(--rxt-primary); text-decoration: none; }
.auth-demo { text-align: center; margin-top: 10px; font-size: 12px; color: #9aa8a1; }
</style>
