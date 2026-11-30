<template>
  <div class="page">
    <el-alert v-if="!canManage" type="warning" :closable="false" show-icon
      title="当前账号无放款管理权限"
      description="放款登记、进度与还款计划接口仅允许投资方（角色 2）或管理员（角色 9）访问。"
      style="margin-bottom:16px" />

    <el-card shadow="never" class="mb">
      <template #header>
        <div class="head">
          <b>待放款申请（审核已通过）</b>
          <el-button size="small" @click="loadPending(1)">刷新</el-button>
        </div>
      </template>
      <el-table :data="pending" v-loading="pendingLoading">
        <el-table-column prop="applyId" label="申请ID" width="90" />
        <el-table-column prop="farmerName" label="申请人" width="120" />
        <el-table-column prop="purpose" label="融资用途" min-width="150" show-overflow-tooltip />
        <el-table-column label="申请金额" width="120"><template #default="s">¥ {{ s.row.amount }}</template></el-table-column>
        <el-table-column label="建议放款" width="120"><template #default="s">¥ {{ s.row.suggestAmount }}</template></el-table-column>
        <el-table-column label="期限" width="90"><template #default="s">{{ s.row.term }} 月</template></el-table-column>
        <el-table-column prop="submitTime" label="提交时间" width="180" />
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="s">
            <el-button link type="primary" @click="openDisburse(s.row)">放款登记</el-button>
            <el-button link @click="showDetail(s.row.applyId, 'progress')">进度</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!pendingLoading && !pending.length" description="暂无待放款申请（需先完成融资审核）" />
      <el-pagination v-if="pendingTotal > 0" background layout="total, prev, pager, next" :total="pendingTotal"
        :page-size="pq.size" :current-page="pq.page" style="margin-top:16px;justify-content:flex-end" @current-change="loadPending" />
    </el-card>

    <el-card shadow="never">
      <template #header>
        <div class="head">
          <b>放款订单记录</b>
          <el-button size="small" @click="loadLoans(1)">刷新</el-button>
        </div>
      </template>
      <el-table :data="loans" v-loading="loansLoading">
        <el-table-column prop="loanId" label="放款ID" width="90" />
        <el-table-column prop="applyId" label="申请ID" width="90" />
        <el-table-column prop="farmerName" label="农户" width="120" />
        <el-table-column label="放款金额" width="130"><template #default="s">¥ {{ s.row.loanAmount }}</template></el-table-column>
        <el-table-column prop="interestRate" label="年利率(%)" width="110" />
        <el-table-column prop="term" label="期数" width="80" />
        <el-table-column prop="trackStatus" label="状态" width="100" />
        <el-table-column prop="disburseTime" label="放款时间" width="180" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="s">
            <el-button link type="primary" @click="showDetail(s.row.applyId, 'repayment')">还款计划</el-button>
            <el-button link @click="showDetail(s.row.applyId, 'progress')">进度</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loansLoading && !loans.length" description="暂无放款订单" />
      <el-pagination v-if="loanTotal > 0" background layout="total, prev, pager, next" :total="loanTotal"
        :page-size="lq.size" :current-page="lq.page" style="margin-top:16px;justify-content:flex-end" @current-change="loadLoans" />
    </el-card>

    <el-dialog v-model="disburseVisible" title="放款登记" width="480px">
      <el-form :model="disburseForm" label-width="110px">
        <el-form-item label="申请ID"><el-input :model-value="String(disburseForm.applyId)" disabled /></el-form-item>
        <el-form-item label="放款金额"><el-input-number v-model="disburseForm.loanAmount" :min="0" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item label="年利率(%)"><el-input-number v-model="disburseForm.interestRate" :min="0" :max="100" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item label="期数(月)"><el-input-number v-model="disburseForm.term" :min="1" :max="120" style="width:100%" /></el-form-item>
        <el-form-item label="放款渠道"><el-input v-model="disburseForm.disburseChannel" placeholder="平台转账" /></el-form-item>
      </el-form>
      <p class="muted">提交后将自动生成等额本金还款计划，并把融资申请状态更新为「已放款」。</p>
      <template #footer>
        <el-button @click="disburseVisible = false">取消</el-button>
        <el-button type="primary" :loading="disbursing" @click="doDisburse">确认放款</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="detailVisible" :title="detailTitle" size="52%">
      <template v-if="progress">
        <h4>流程进度</h4>
        <el-timeline>
          <el-timeline-item v-for="(n, i) in progress.nodes || []" :key="i"
            :type="n.done ? 'success' : 'info'" :timestamp="n.time || '—'">
            {{ n.step }} · {{ n.done ? '已完成' : '待进行' }}
          </el-timeline-item>
        </el-timeline>
        <el-descriptions :column="2" border v-if="progress.loan" style="margin-top:16px">
          <el-descriptions-item label="放款单号">{{ progress.loan.loanId }}</el-descriptions-item>
          <el-descriptions-item label="放款金额">¥ {{ progress.loan.loanAmount }}</el-descriptions-item>
          <el-descriptions-item label="投资方">{{ progress.loan.investorName }}</el-descriptions-item>
          <el-descriptions-item label="放款时间">{{ progress.loan.disburseTime }}</el-descriptions-item>
        </el-descriptions>
        <el-empty v-else description="该申请尚未放款" :image-size="60" />
      </template>

      <template v-if="repayment">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="放款金额">¥ {{ repayment.loanAmount }}</el-descriptions-item>
          <el-descriptions-item label="应还总额">¥ {{ repayment.totalRepayment }}</el-descriptions-item>
          <el-descriptions-item label="已还金额">¥ {{ repayment.paidAmount }}</el-descriptions-item>
          <el-descriptions-item label="待还金额">¥ {{ repayment.remainingAmount }}</el-descriptions-item>
        </el-descriptions>
        <h4>还款计划（{{ (repayment.plans || []).length }} 期）</h4>
        <el-table :data="repayment.plans || []" size="small">
          <el-table-column prop="periodNo" label="期次" width="70" />
          <el-table-column prop="dueDate" label="到期日" width="120" />
          <el-table-column prop="principal" label="本金" />
          <el-table-column prop="interest" label="利息" />
          <el-table-column prop="total" label="应还" />
          <el-table-column prop="repayStatusText" label="状态" width="90" />
        </el-table>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../store/user.js'
import { listLoanPending, listAdminList, disburse, getLoanProgress, getLoanRepayment } from '../api/modules/loan.js'

const store = useUserStore()
const canManage = computed(() => store.role === 2 || store.role === 9)

const pending = ref([]), pendingTotal = ref(0), pendingLoading = ref(false)
const loans = ref([]), loanTotal = ref(0), loansLoading = ref(false)
const pq = reactive({ page: 1, size: 10 }), lq = reactive({ page: 1, size: 10 })

const disburseVisible = ref(false), disbursing = ref(false)
const disburseForm = reactive({ applyId: 0, loanAmount: 0, interestRate: 6, term: 12, disburseChannel: '平台转账' })

const detailVisible = ref(false), detailTitle = ref(''), progress = ref(null), repayment = ref(null)

async function loadPending(page) {
  pq.page = page || 1
  pendingLoading.value = true
  try {
    const res = await listLoanPending({ page: pq.page, size: pq.size })
    pending.value = res.data.list || []
    pendingTotal.value = res.data.total || 0
  } catch (e) { pending.value = [] } finally { pendingLoading.value = false }
}

async function loadLoans(page) {
  lq.page = page || 1
  loansLoading.value = true
  try {
    const res = await listAdminList({ page: lq.page, size: lq.size })
    loans.value = res.data.list || []
    loanTotal.value = res.data.total || 0
  } catch (e) { loans.value = [] } finally { loansLoading.value = false }
}

function openDisburse(row) {
  disburseForm.applyId = row.applyId
  disburseForm.loanAmount = Number(row.suggestAmount || row.amount || 0)
  disburseForm.term = row.term || 12
  disburseVisible.value = true
}

async function doDisburse() {
  disbursing.value = true
  try {
    const res = await disburse({ ...disburseForm })
    ElMessage.success(res.data.message || '放款登记成功')
    disburseVisible.value = false
    loadPending(1)
    loadLoans(1)
  } catch (e) { /* 统一错误提示 */ } finally { disbursing.value = false }
}

async function showDetail(applyId, mode) {
  progress.value = null
  repayment.value = null
  detailVisible.value = true
  detailTitle.value = (mode === 'repayment' ? '还款计划' : '放款进度') + ' · 申请 #' + applyId
  try {
    if (mode === 'repayment') {
      const res = await getLoanRepayment(applyId)
      repayment.value = res.data
    } else {
      const res = await getLoanProgress(applyId)
      progress.value = res.data
    }
  } catch (e) { /* 统一错误提示 */ }
}

onMounted(() => { loadPending(1); loadLoans(1) })
</script>

<style scoped>
.page { padding: 20px; }
.head { display: flex; justify-content: space-between; align-items: center; }
.mb { margin-bottom: 16px; }
h4 { margin: 8px 0 14px; color: #26332d; }
.muted { color: #7c8a83; font-size: 13px; line-height: 1.7; }
</style>
