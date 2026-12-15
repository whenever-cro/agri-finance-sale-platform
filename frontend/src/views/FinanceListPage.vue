<template>
  <div class="page">
    <el-card shadow="never">
      <template #header>
        <div class="head"><b>我的融资申请</b><el-button type="primary" size="small" @click="router.push('/loan/apply')">+ 新建申请</el-button></div>
      </template>
      <div class="toolbar">
        <el-select v-model="query.status" clearable placeholder="全部状态" style="width:150px" @change="load(1)">
          <el-option v-for="(t,i) in statusText" :key="i" :label="t" :value="i" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="按用途搜索" clearable style="width:220px" @keyup.enter="load(1)" />
        <el-button @click="load(1)">查询</el-button>
      </div>
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="applyId" label="编号" width="80" />
        <el-table-column prop="purpose" label="用途" min-width="160" />
        <el-table-column prop="amount" label="金额" width="120"><template #default="s">¥ {{ s.row.amount }}</template></el-table-column>
        <el-table-column prop="term" label="期限" width="80"><template #default="s">{{ s.row.term }} 月</template></el-table-column>
        <el-table-column prop="creditScore" label="信用分" width="100" />
        <el-table-column label="状态" width="110"><template #default="s"><el-tag :type="tagType(s.row.status)">{{ s.row.statusText }}</el-tag></template></el-table-column>
        <el-table-column prop="submitTime" label="提交时间" width="180" />
        <el-table-column label="操作" width="290" fixed="right">
          <template #default="s">
            <el-button link type="primary" @click="detail(s.row.applyId)">详情</el-button>
            <el-button link type="primary" @click="router.push('/loan/match?applyId=' + s.row.applyId)">匹配</el-button>
            <el-button link type="danger" :disabled="s.row.status >= 3" @click="withdraw(s.row.applyId)">撤回</el-button>
            <el-button v-if="s.row.status === 4 || s.row.status === 6" link type="success" @click="resubmit(s.row.applyId)">重新提交</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && !list.length" description="暂无申请" />
      <el-pagination v-if="total > 0" background layout="total, prev, pager, next" :total="total"
        :page-size="query.size" :current-page="query.page" style="margin-top:16px;justify-content:flex-end" @current-change="load" />
    </el-card>

    <el-drawer v-model="drawer" title="申请详情" size="46%">
      <template v-if="current">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="编号">{{ current.applyId }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ current.statusText }}</el-descriptions-item>
          <el-descriptions-item label="金额">¥ {{ current.amount }}</el-descriptions-item>
          <el-descriptions-item label="期限">{{ current.term }} 月</el-descriptions-item>
          <el-descriptions-item label="用途" :span="2">{{ current.purpose }}</el-descriptions-item>
          <el-descriptions-item label="还款来源" :span="2">{{ current.repaySource || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="信用评分">{{ current.creditScore || '未评估' }}</el-descriptions-item>
          <el-descriptions-item label="授信额度">{{ current.creditLimit || '未评估' }}</el-descriptions-item>
          <el-descriptions-item label="申请人">{{ current.farmerName }}</el-descriptions-item>
          <el-descriptions-item label="所属区域">{{ current.region || '未填写' }}</el-descriptions-item>
        </el-descriptions>
        <h4>申请资料（{{ (current.materials || []).length }}）</h4>
        <el-table :data="current.materials || []" size="small">
          <el-table-column prop="fileName" label="文件名" min-width="160" show-overflow-tooltip />
          <el-table-column prop="uploadTime" label="上传时间" width="170" />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="s">
              <el-button link type="primary" @click="openFile(s.row.fileUrl)">查看 / 下载</el-button>
            </template>
          </el-table-column>
        </el-table>
        <h4>审核记录（{{ (current.auditRecords || []).length }}）</h4>
        <el-timeline v-if="(current.auditRecords || []).length">
          <el-timeline-item v-for="a in current.auditRecords" :key="a.auditId" :timestamp="a.auditTime">
            结果 {{ a.result }} · {{ a.opinion || '无意见' }}
          </el-timeline-item>
        </el-timeline>
        <el-empty v-else description="暂无审核记录" :image-size="60" />

        <template v-if="repayment">
          <h4>放款与还款计划</h4>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="贷款状态">
              <el-tag :type="repayment.loanStatus === 3 ? 'success' : repayment.loanStatus === 4 ? 'danger' : 'primary'">
                {{ repayment.loanStatusText }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="放款金额">¥ {{ repayment.loanAmount }}</el-descriptions-item>
            <el-descriptions-item label="应还总额">¥ {{ repayment.totalRepayment }}</el-descriptions-item>
            <el-descriptions-item label="已还 / 待还">¥ {{ repayment.paidAmount }} / ¥ {{ repayment.remainingAmount }}</el-descriptions-item>
          </el-descriptions>
          <el-table :data="repayment.plans || []" size="small" style="margin-top:10px">
            <el-table-column prop="periodNo" label="期次" width="70" />
            <el-table-column prop="dueDate" label="应还日期" width="120" />
            <el-table-column prop="principal" label="本金" width="110" />
            <el-table-column prop="interest" label="利息" width="100" />
            <el-table-column prop="total" label="合计" width="110" />
            <el-table-column label="状态" width="90">
              <template #default="s">
                <el-tag size="small" :type="s.row.repayStatus === 1 ? 'success' : s.row.repayStatus === 2 ? 'danger' : 'warning'">
                  {{ s.row.repayStatusText }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="repayTime" label="还款时间" width="170" />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="s">
                <el-button link type="primary" :disabled="s.row.repayStatus === 1 || !canRepay(s.row)"
                  @click="repay(current.applyId, s.row)">还款</el-button>
              </template>
            </el-table-column>
          </el-table>
        </template>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listFinanceList, getFinance, updateFinanceWithdraw, resubmitFinance } from '../api/modules/finance.js'
import { getLoanRepayment, repayLoan } from '../api/modules/loan.js'
import { fileUrl as resolveFileUrl } from '../api/modules/upload.js'

const router = useRouter()
const query = reactive({ status: null, keyword: '', page: 1, size: 10 })
const statusText = ['待评估', '待匹配', '待审核', '已通过', '已驳回', '已放款', '已撤回', '已结清']
const list = ref([]), total = ref(0), loading = ref(false), drawer = ref(false), current = ref(null)
const repayment = ref(null)

function openFile(url) {
  if (url) window.open(resolveFileUrl(url), '_blank')
}

function tagType(s) {
  return s === 3 || s === 5 ? 'success' : s === 4 || s === 6 ? 'info' : s === 2 ? 'warning' : 'primary'
}

async function load(page) {
  query.page = page || 1
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.status !== null && query.status !== '') params.status = query.status
    if (query.keyword) params.keyword = query.keyword
    const res = await listFinanceList(params)
    list.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) { list.value = [] } finally { loading.value = false }
}

async function detail(id) {
  try {
    const res = await getFinance(id)
    current.value = res.data
    repayment.value = null
    drawer.value = true
    if (current.value && current.value.status >= 5) {
      try {
        const r = await getLoanRepayment(id)
        repayment.value = r.data
      } catch (e) { repayment.value = null }
    }
  } catch (e) { /* 统一提示 */ }
}

function canRepay(row) {
  const plans = (repayment.value && repayment.value.plans) || []
  const firstUnpaid = plans.find(p => p.repayStatus !== 1)
  return !!firstUnpaid && firstUnpaid.planId === row.planId
}

async function repay(applyId, row) {
  try {
    await ElMessageBox.confirm(`确认偿还第 ${row.periodNo} 期（¥ ${row.total}）吗？`, '还款确认', { type: 'warning' })
    const res = await repayLoan(applyId, { planId: row.planId })
    repayment.value = res.data
    ElMessage.success((res.data && res.data.message) || '还款成功')
    const fresh = await getFinance(applyId)
    current.value = fresh.data
    load(query.page)
  } catch (e) { /* 取消或统一提示 */ }
}

async function withdraw(id) {
  try {
    await ElMessageBox.confirm('确定撤回该申请吗？', '提示', { type: 'warning' })
    await updateFinanceWithdraw(id, {})
    ElMessage.success('已撤回')
    load()
  } catch (e) { /* 取消或统一提示 */ }
}

async function resubmit(id) {
  try {
    await ElMessageBox.confirm('重新提交后该申请将回到「待评估」状态，确认提交吗？', '提示', { type: 'warning' })
    const res = await resubmitFinance(id, {})
    ElMessage.success((res.data && res.data.message) || '申请已重新提交')
    load()
  } catch (e) { /* 取消或统一提示 */ }
}
onMounted(() => load(1))
</script>

<style scoped>
.page { padding: 20px; }
.head { display:flex; justify-content:space-between; align-items:center; }
.toolbar { display:flex; gap:12px; margin-bottom:16px; }
h4 { margin: 20px 0 10px; color:#26332d; }
</style>
