<template>
  <div class="auth-wrap">
    <el-card class="auth-card" shadow="always">
      <div class="auth-title">注册账号</div>
      <div class="auth-sub">加入融销通 · 融资 + 销售 + 农技一体化</div>
      <el-form :model="form" label-width="80px" @keyup.enter="submit">
        <el-form-item label="账号">
          <el-input v-model="form.username" placeholder="3~32 位，登录用" clearable />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="6~64 位" clearable />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="form.confirm" type="password" show-password placeholder="再次输入密码" clearable />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" style="width: 100%">
            <el-option v-for="r in roles" :key="r.value" :label="r.label" :value="r.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.realName" placeholder="真实姓名（选填）" clearable />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="手机号（选填）" clearable />
        </el-form-item>
        <el-button type="primary" size="large" class="auth-btn" :loading="loading" @click="submit">注 册</el-button>
      </el-form>
      <div class="auth-tip">已有账号？<router-link to="/login">返回登录</router-link></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '../api/modules/auth.js'

const router = useRouter()
const loading = ref(false)
const roles = [
  { label: '农户（可发布商品）', value: 1 },
  { label: '投资方', value: 2 },
  { label: '合作方', value: 3 }
]
const form = reactive({ username: '', password: '', confirm: '', role: 1, realName: '', phone: '' })

async function submit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请填写账号和密码')
    return
  }
  if (form.password.length < 6) {
    ElMessage.warning('密码至少 6 位')
    return
  }
  if (form.password !== form.confirm) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  loading.value = true
  try {
    await register({
      username: form.username.trim(),
      password: form.password,
      role: form.role,
      realName: form.realName.trim(),
      phone: form.phone.trim()
    })
    ElMessage.success('注册成功，请登录')
    router.push({ path: '/login', query: { username: form.username.trim() } })
  } catch (e) {
    // 统一错误提示
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-wrap { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: #eef3f0; padding: 24px; }
.auth-card { width: 460px; padding: 16px 24px 8px; }
.auth-title { font-size: 24px; font-weight: 600; color: var(--rxt-primary); text-align: center; }
.auth-sub { text-align: center; color: #7c8a83; font-size: 13px; margin: 8px 0 24px; }
.auth-btn { width: 100%; margin-top: 8px; }
.auth-tip { text-align: center; margin: 16px 0 8px; font-size: 13px; color: #5f6b65; }
.auth-tip a { color: var(--rxt-primary); text-decoration: none; }
</style>
