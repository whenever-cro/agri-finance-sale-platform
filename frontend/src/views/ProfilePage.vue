<template>
  <div class="page">
    <el-card shadow="never">
      <template #header><b>个人中心</b></template>
      <el-descriptions :column="2" border v-loading="loading">
        <el-descriptions-item label="登录账号">{{ profile.username }}</el-descriptions-item>
        <el-descriptions-item label="角色">{{ roleLabel }}</el-descriptions-item>
        <el-descriptions-item label="真实姓名">{{ profile.realName || '未填写' }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ profile.phone || '未填写' }}</el-descriptions-item>
        <el-descriptions-item label="实名认证">
          <el-tag :type="verifyTag">{{ verifyText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="账号状态">{{ profile.status === 1 ? '正常' : '禁用' }}</el-descriptions-item>
        <el-descriptions-item label="所属区域">{{ profile.region || '未填写' }}</el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ profile.createdAt || '-' }}</el-descriptions-item>
      </el-descriptions>

      <el-tabs v-model="tab" style="margin-top: 20px">
        <el-tab-pane label="修改资料" name="profile">
          <el-form :model="profileForm" label-width="100px" style="max-width: 560px">
            <el-form-item label="真实姓名"><el-input v-model="profileForm.realName" /></el-form-item>
            <el-form-item label="手机号"><el-input v-model="profileForm.phone" /></el-form-item>
            <el-form-item label="所属区域"><el-input v-model="profileForm.region" placeholder="如：桂林灵川县大圩镇" /></el-form-item>
            <el-form-item label="经营规模">
              <el-select v-model="profileForm.scaleLevel" style="width: 200px">
                <el-option label="小型" :value="1" />
                <el-option label="中型" :value="2" />
                <el-option label="大型" :value="3" />
              </el-select>
            </el-form-item>
            <el-form-item><el-button type="primary" :loading="saving" @click="saveProfile">保存资料</el-button></el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="实名认证" name="verify">
          <el-form :model="verifyForm" label-width="100px" style="max-width: 560px">
            <el-form-item label="真实姓名"><el-input v-model="verifyForm.realName" /></el-form-item>
            <el-form-item label="身份证号"><el-input v-model="verifyForm.idCard" placeholder="提交后仅保存脱敏信息" /></el-form-item>
            <el-form-item><el-button type="primary" :loading="saving" @click="submitVerify">提交认证</el-button></el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="修改密码" name="password">
          <el-form :model="pwdForm" label-width="100px" style="max-width: 560px">
            <el-form-item label="原密码"><el-input v-model="pwdForm.oldPassword" type="password" show-password /></el-form-item>
            <el-form-item label="新密码"><el-input v-model="pwdForm.newPassword" type="password" show-password /></el-form-item>
            <el-form-item><el-button type="primary" :loading="saving" @click="changePassword">修改密码</el-button></el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  listUserProfile, updateUserProfile, verify, updateUserPassword
} from '../api/modules/user.js'
import { useUserStore } from '../store/user.js'

const store = useUserStore()
const tab = ref('profile')
const loading = ref(false)
const saving = ref(false)
const profile = ref({})
const profileForm = reactive({ realName: '', phone: '', region: '', scaleLevel: 1 })
const verifyForm = reactive({ realName: '', idCard: '' })
const pwdForm = reactive({ oldPassword: '', newPassword: '' })

const roleMap = { 1: '农户', 2: '投资方', 3: '合作方', 9: '管理员' }
const roleLabel = computed(() => roleMap[store.role] || '未登录')
const verifyText = computed(() => ({ 0: '未认证', 1: '待审核', 2: '已认证', 3: '已驳回' })[profile.value.verifyStatus] || '未认证')
const verifyTag = computed(() => profile.value.verifyStatus === 2 ? 'success' : 'warning')

function fillForm(p) {
  profileForm.realName = p.realName || ''
  profileForm.phone = p.phone || ''
  profileForm.region = p.region || ''
  profileForm.scaleLevel = p.scaleLevel || 1
  verifyForm.realName = p.realName || ''
}

async function load() {
  loading.value = true
  try {
    const res = await listUserProfile()
    profile.value = res.data || {}
    fillForm(profile.value)
  } catch (e) {
    // 统一错误提示
  } finally {
    loading.value = false
  }
}

async function saveProfile() {
  saving.value = true
  try {
    const res = await updateUserProfile({ ...profileForm })
    profile.value = res.data || profile.value
    ElMessage.success('资料已保存')
  } catch (e) {
  } finally {
    saving.value = false
  }
}

async function submitVerify() {
  saving.value = true
  try {
    const res = await verify({ ...verifyForm })
    profile.value = res.data || profile.value
    ElMessage.success('实名认证资料已提交')
    verifyForm.idCard = ''
  } catch (e) {
  } finally {
    saving.value = false
  }
}

async function changePassword() {
  saving.value = true
  try {
    await updateUserPassword({ ...pwdForm })
    ElMessage.success('密码修改成功')
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
  } catch (e) {
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.page { padding: 20px; }
</style>
