<template>
  <div class="page">
    <el-row :gutter="16">
      <el-col :span="9">
        <el-card shadow="never">
          <template #header><b>预约专家咨询</b></template>
          <el-form :model="form" label-width="100px">
            <el-form-item label="选择专家">
              <el-select v-model="form.expertId" placeholder="请选择专家" style="width:100%">
                <el-option v-for="e in experts" :key="e.expertId"
                  :label="e.name + ' · ' + (e.field || '综合农技')" :value="e.expertId" />
              </el-select>
            </el-form-item>
            <el-form-item label="预约时间">
              <el-date-picker v-model="form.appointTime" type="datetime"
                value-format="YYYY-MM-DDTHH:mm:ss" placeholder="留空则默认明天此时" style="width:100%" />
            </el-form-item>
            <el-form-item label="咨询内容">
              <el-input v-model="form.description" type="textarea" :rows="4" placeholder="简要描述需要咨询的问题" />
            </el-form-item>
            <el-button type="primary" style="width:100%" :loading="submitting" @click="submit">提交预约</el-button>
          </el-form>
          <el-empty v-if="!experts.length" description="暂无可预约专家" :image-size="60" />
        </el-card>
      </el-col>

      <el-col :span="15">
        <el-card shadow="never">
          <template #header>
            <div class="head">
              <b>预约记录</b>
              <el-button size="small" @click="load(1)">刷新</el-button>
            </div>
          </template>
          <div class="toolbar">
            <el-select v-model="query.status" clearable placeholder="全部状态" style="width:140px" @change="load(1)">
              <el-option v-for="(t, i) in statusText" :key="i" :label="t" :value="i" />
            </el-select>
            <el-button @click="load(1)">查询</el-button>
          </div>
          <el-table :data="list" v-loading="loading">
            <el-table-column prop="appointmentId" label="ID" width="70" />
            <el-table-column prop="expertName" label="专家" width="120" />
            <el-table-column prop="expertField" label="领域" width="110" />
            <el-table-column prop="appointTime" label="预约时间" width="180" />
            <el-table-column prop="topic" label="咨询内容" min-width="150" show-overflow-tooltip />
            <el-table-column label="状态" width="100">
              <template #default="s"><el-tag :type="tagType(s.row.status)">{{ s.row.statusText }}</el-tag></template>
            </el-table-column>
            <el-table-column label="操作" width="170" fixed="right">
              <template #default="s">
                <template v-if="s.row.status === 0">
                  <el-button v-if="canHandle(s.row)" link type="primary" @click="confirm(s.row, true)">确认</el-button>
                  <el-button v-if="canHandle(s.row)" link type="danger" @click="confirm(s.row, false)">拒绝</el-button>
                  <el-button v-if="canCancel(s.row)" link type="warning" @click="cancel(s.row)">取消</el-button>
                  <span v-if="!canHandle(s.row) && !canCancel(s.row)" class="muted">待处理</span>
                </template>
                <template v-else-if="s.row.status === 1">
                  <el-button v-if="canHandle(s.row)" link type="primary" @click="complete(s.row)">完成</el-button>
                  <el-button v-if="canCancel(s.row)" link type="warning" @click="cancel(s.row)">取消</el-button>
                  <span v-if="!canHandle(s.row) && !canCancel(s.row)" class="muted">已确认</span>
                </template>
                <span v-else class="muted">已处理</span>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!loading && !list.length" description="暂无预约记录" />
          <el-pagination v-if="total > 0" background layout="total, prev, pager, next" :total="total"
            :page-size="query.size" :current-page="query.page" style="margin-top:16px;justify-content:flex-end" @current-change="load" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { appointment, listAppointment, updateAppointmentConfirm, completeAppointment, cancelAppointment } from '../api/modules/appointment.js'
import { listExpert } from '../api/modules/expert.js'
import { useUserStore } from '../store/user.js'

const route = useRoute()
const userStore = useUserStore()
const statusText = ['待确认', '已确认', '已拒绝', '已完成', '已取消']

const experts = ref([])
const form = reactive({ expertId: null, appointTime: '', description: '' })
const submitting = ref(false)

const query = reactive({ status: null, page: 1, size: 10 })
const list = ref([]), total = ref(0), loading = ref(false)

if (route.query.expertId) form.expertId = Number(route.query.expertId)

function tagType(s) {
  return s === 1 || s === 3 ? 'success' : s === 2 || s === 4 ? 'info' : 'warning'
}

async function loadExperts() {
  try {
    const res = await listExpert({ size: 100 })
    experts.value = res.data.list || []
  } catch (e) { experts.value = [] }
}

async function load(page) {
  query.page = page || 1
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.status !== null && query.status !== '') params.status = query.status
    const res = await listAppointment(params)
    list.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) { list.value = [] } finally { loading.value = false }
}

async function submit() {
  submitting.value = true
  try {
    const data = { expertId: form.expertId, description: form.description }
    if (form.appointTime) data.appointTime = form.appointTime
    await appointment(data)
    ElMessage.success('预约申请已提交')
    form.description = ''
    form.appointTime = ''
    load(1)
  } catch (e) { /* 统一错误提示 */ } finally { submitting.value = false }
}

async function confirm(row, yes) {
  try {
    await ElMessageBox.confirm(yes ? '确认通过该预约吗？' : '确定拒绝该预约吗？', '提示', { type: 'warning' })
    const res = await updateAppointmentConfirm(row.appointmentId, { confirm: yes ? 'true' : 'false' })
    ElMessage.success(res.data.message || '已处理')
    load()
  } catch (e) { /* 取消或统一错误提示 */ }
}

function canHandle(row) {
  return userStore.role === 9 || (row.expertUserId && row.expertUserId === userStore.userId)
}

function canCancel(row) {
  return userStore.role === 9 || row.farmerId === userStore.userId
}

async function complete(row) {
  try {
    await ElMessageBox.confirm('确认该预约咨询已完成吗？', '提示', { type: 'warning' })
    const res = await completeAppointment(row.appointmentId)
    ElMessage.success(res.data.message || '预约已完成')
    load()
  } catch (e) { /* 取消或统一错误提示 */ }
}

async function cancel(row) {
  try {
    await ElMessageBox.confirm('确定取消该预约吗？', '提示', { type: 'warning' })
    const res = await cancelAppointment(row.appointmentId)
    ElMessage.success(res.data.message || '预约已取消')
    load()
  } catch (e) { /* 取消或统一错误提示 */ }
}

onMounted(() => { loadExperts(); load(1) })
</script>

<style scoped>
.page { padding: 20px; }
.head { display: flex; justify-content: space-between; align-items: center; }
.toolbar { display: flex; gap: 12px; margin-bottom: 16px; }
.muted { color: #7c8a83; font-size: 13px; }
</style>
