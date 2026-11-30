<template>
  <div class="page">
    <div class="topbar">
      <el-button link type="primary" @click="router.push('/loan/audit')">← 返回待审列表</el-button>
      <span class="title">融资审核详情 #{{ applyId }}</span>
    </div>

    <el-alert v-if="!canAudit" type="warning" :closable="false" show-icon
      title="当前账号无审核权限"
      description="融资审核接口仅允许投资方（角色 2）或管理员（角色 9）访问，请切换账号后重试。"
      style="margin-bottom:16px" />

    <el-row :gutter="16">
      <el-col :span="16">
        <el-card shadow="never" v-loading="loading">
          <template #header>
            <div class="head">
              <b>申请信息</b>
              <el-tag v-if="detail" :type="tagType(detail.status)">{{ detail.statusText }}</el-tag>
            </div>
          </template>
          <template v-if="detail">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="申请人">{{ detail.farmerName }}</el-descriptions-item>
              <el-descriptions-item label="所属区域">{{ detail.region || '未填写' }}</el-descriptions-item>
              <el-descriptions-item label="申请金额">¥ {{ detail.amount }}</el-descriptions-item>
              <el-descriptions-item label="融资期限">{{ detail.term }} 月</el-descriptions-item>
              <el-descriptions-item label="融资用途" :span="2">{{ detail.purpose }}</el-descriptions-item>
              <el-descriptions-item label="还款来源" :span="2">{{ detail.repaySource || '未填写' }}</el-descriptions-item>
              <el-descriptions-item label="信用评分">{{ detail.creditScore || '未评估' }}</el-descriptions-item>
              <el-descriptions-item label="授信额度">{{ detail.creditLimit || '未评估' }}</el-descriptions-item>
              <el-descriptions-item label="提交时间">{{ detail.submitTime }}</el-descriptions-item>
              <el-descriptions-item label="当前状态">{{ detail.statusText }}</el-descriptions-item>
            </el-descriptions>

            <h4>申请资料（{{ (detail.materials || []).length }}）</h4>
            <el-table :data="detail.materials || []" size="small">
              <el-table-column prop="fileName" label="文件名" min-width="160" show-overflow-tooltip />
              <el-table-column prop="uploadTime" label="上传时间" width="170" />
              <el-table-column label="操作" width="120" fixed="right">
                <template #default="s">
                  <el-button link type="primary" @click="openFile(s.row.fileUrl)">查看 / 下载</el-button>
                </template>
              </el-table-column>
            </el-table>
          </template>
          <el-empty v-else-if="!loading" description="未找到该融资申请" />
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card shadow="never" class="mb">
          <template #header><b>风控评分</b></template>
          <template v-if="detail && detail.risk">
            <div class="score">{{ detail.risk.creditScore }}<span> 分</span></div>
            <el-tag :type="riskType(detail.risk.riskLevel)" style="margin-bottom:10px">{{ detail.risk.riskLevel }}</el-tag>
            <p class="muted">建议授信额度：¥ {{ detail.risk.creditLimit }}</p>
            <ul class="factors">
              <li v-for="(f, i) in detail.risk.factors || []" :key="i">{{ f }}</li>
            </ul>
            <el-button size="small" :loading="riskLoading" @click="openRisk">查看完整风控画像</el-button>
          </template>
          <el-empty v-else description="暂无风控数据" :image-size="60" />
        </el-card>

        <el-card shadow="never">
          <template #header><b>审核决策</b></template>
          <el-form :model="form" label-width="92px">
            <el-form-item label="决策结果">
              <el-select v-model="form.decision" style="width:100%">
                <el-option label="通过" value="pass" />
                <el-option label="驳回" value="reject" />
                <el-option label="退回补材料" value="supplement" />
              </el-select>
            </el-form-item>
            <el-form-item v-if="form.decision === 'pass'" label="授信额度">
              <el-input-number v-model="form.creditLimit" :min="0" :precision="2" style="width:100%" />
            </el-form-item>
            <el-form-item label="审核意见">
              <el-input v-model="form.opinion" type="textarea" :rows="3" placeholder="请填写审核意见" />
            </el-form-item>
            <el-button type="primary" style="width:100%" :loading="submitting" :disabled="!canAudit" @click="submit">提交决策</el-button>
          </el-form>
        </el-card>
      </el-col>
    </el-row>

    <el-drawer v-model="riskDrawer" title="风控画像" size="46%">
      <template v-if="riskData">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="姓名">{{ riskData.realName }}</el-descriptions-item>
          <el-descriptions-item label="区域">{{ riskData.region || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="实名状态">{{ verifyText(riskData.verifyStatus) }}</el-descriptions-item>
          <el-descriptions-item label="经营规模等级">{{ riskData.scaleLevel }}</el-descriptions-item>
          <el-descriptions-item label="已完成销售订单">{{ riskData.completedOrderCount }}</el-descriptions-item>
          <el-descriptions-item label="累计销售额">¥ {{ riskData.totalSalesAmount }}</el-descriptions-item>
          <el-descriptions-item label="融资申请数">{{ riskData.financeApplyCount }}</el-descriptions-item>
          <el-descriptions-item label="累计放款">¥ {{ riskData.totalLoanAmount }}</el-descriptions-item>
          <el-descriptions-item label="逾期期数">{{ riskData.overduePeriods }}</el-descriptions-item>
          <el-descriptions-item label="信用评分">{{ riskData.credit && riskData.credit.creditScore }}</el-descriptions-item>
        </el-descriptions>
        <h4>交易流水（{{ (riskData.tradeFlows || []).length }}）</h4>
        <el-table :data="riskData.tradeFlows || []" size="small">
          <el-table-column prop="type" label="类型" width="100" />
          <el-table-column prop="orderNo" label="单号" min-width="140" />
          <el-table-column prop="amount" label="金额" width="120" />
          <el-table-column prop="time" label="时间" width="170" />
        </el-table>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../store/user.js'
import { getAudit, getAuditRisk, decision } from '../api/modules/audit.js'
import { fileUrl as resolveFileUrl } from '../api/modules/upload.js'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const applyId = computed(() => Number(route.params.id))
const canAudit = computed(() => store.role === 2 || store.role === 9)

const loading = ref(false), submitting = ref(false), riskLoading = ref(false)
const detail = ref(null), riskData = ref(null), riskDrawer = ref(false)
const form = reactive({ decision: 'pass', opinion: '', creditLimit: null })

function openFile(url) {
  if (url) window.open(resolveFileUrl(url), '_blank')
}

function tagType(s) {
  return s === 3 || s === 5 ? 'success' : s === 4 || s === 6 ? 'info' : s === 2 ? 'warning' : 'primary'
}
function riskType(level) {
  return level === '低风险' ? 'success' : level === '高风险' ? 'danger' : 'warning'
}
function verifyText(v) {
  return v === 2 ? '已认证' : v === 1 ? '待审核' : v === 3 ? '已驳回' : '未认证'
}

async function load() {
  loading.value = true
  try {
    const res = await getAudit(applyId.value)
    detail.value = res.data
    if (!form.creditLimit && res.data.creditLimit) form.creditLimit = Number(res.data.creditLimit)
  } catch (e) { detail.value = null } finally { loading.value = false }
}

async function openRisk() {
  riskLoading.value = true
  try {
    const res = await getAuditRisk(applyId.value)
    riskData.value = res.data
    riskDrawer.value = true
  } catch (e) { /* 统一错误提示 */ } finally { riskLoading.value = false }
}

async function submit() {
  submitting.value = true
  try {
    const data = { decision: form.decision, opinion: form.opinion }
    if (form.decision === 'pass' && form.creditLimit) data.creditLimit = form.creditLimit
    const res = await decision(applyId.value, data)
    ElMessage.success(res.data.message || '审核已提交')
    await load()
  } catch (e) { /* 统一错误提示 */ } finally { submitting.value = false }
}

onMounted(load)
</script>

<style scoped>
.page { padding: 20px; }
.topbar { display: flex; align-items: center; gap: 16px; margin-bottom: 16px; }
.title { font-size: 17px; font-weight: 600; color: #26332d; }
.head { display: flex; justify-content: space-between; align-items: center; }
.mb { margin-bottom: 16px; }
h4 { margin: 20px 0 10px; color: #26332d; }
.muted { color: #7c8a83; font-size: 13px; margin: 6px 0; }
.score { font-size: 34px; font-weight: 700; color: #2e7d5b; margin-bottom: 8px; }
.score span { font-size: 14px; font-weight: 400; }
.factors { padding-left: 18px; color: #5d6b64; font-size: 13px; line-height: 1.9; margin: 10px 0 14px; }
</style>
