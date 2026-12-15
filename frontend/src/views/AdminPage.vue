<template>
  <div class="page">
    <el-alert v-if="!isAdmin" type="warning" :closable="false" show-icon style="margin-bottom:16px"
      title="需要管理员账号"
      description="管理后台接口要求角色 9（管理员）。当前账号调用会返回 403，请切换账号后重试。" />

    <el-card shadow="never" v-loading="loading">
      <el-tabs v-model="tab" @tab-change="onTabChange">

        <!-- 运营概览 -->
        <el-tab-pane label="运营概览" name="overview">
          <el-row :gutter="12">
            <el-col :span="6" v-for="c in overviewCards" :key="c.label" class="col">
              <el-card shadow="never"><div class="stat"><span>{{ c.label }}</span><b>{{ c.value }}</b></div></el-card>
            </el-col>
          </el-row>
          <h4>融资申请状态分布</h4>
          <el-table :data="ov.applyDistribution || []" size="small" style="max-width:520px">
            <el-table-column prop="statusText" label="状态" />
            <el-table-column prop="count" label="申请数" />
          </el-table>
          <p class="muted" style="margin-top:12px">统计生成时间：{{ ov.generatedAt || '—' }}</p>
        </el-tab-pane>

        <!-- 用户管理 -->
        <el-tab-pane label="用户管理" name="users">
          <div class="toolbar">
            <el-select v-model="userFilter.role" clearable placeholder="全部角色" style="width:140px" @change="loadTab('users', 1)">
              <el-option label="农户" :value="1" /><el-option label="投资方" :value="2" />
              <el-option label="合作方" :value="3" /><el-option label="管理员" :value="9" />
            </el-select>
            <el-select v-model="userFilter.status" clearable placeholder="全部状态" style="width:140px" @change="loadTab('users', 1)">
              <el-option label="正常" :value="1" /><el-option label="禁用" :value="0" />
            </el-select>
            <el-input v-model="userFilter.keyword" placeholder="账号 / 姓名" clearable style="width:200px" @keyup.enter="loadTab('users', 1)" />
            <el-button @click="loadTab('users', 1)">查询</el-button>
          </div>
          <el-table :data="rows" size="small">
            <el-table-column prop="userId" label="ID" width="70" />
            <el-table-column prop="username" label="账号" width="130" />
            <el-table-column prop="realName" label="姓名" width="110" />
            <el-table-column prop="roleName" label="角色" width="100" />
            <el-table-column prop="phone" label="手机号" width="140" />
            <el-table-column prop="region" label="区域" width="120" />
            <el-table-column prop="verifyStatusText" label="实名" width="100" />
            <el-table-column label="状态" width="90">
              <template #default="s"><el-tag size="small" :type="s.row.status === 1 ? 'success' : 'info'">{{ s.row.status === 1 ? '正常' : '禁用' }}</el-tag></template>
            </el-table-column>
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="s">
                <el-button link :type="s.row.status === 1 ? 'danger' : 'primary'" @click="toggleUser(s.row)">{{ s.row.status === 1 ? '禁用' : '启用' }}</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!rows.length" description="暂无用户" />
          <el-pagination v-if="total > 0" background layout="total, prev, pager, next" :total="total"
            :page-size="pq.size" :current-page="pq.page" style="margin-top:16px;justify-content:flex-end" @current-change="p => loadTab('users', p)" />
        </el-tab-pane>

        <!-- 商品管理 -->
        <el-tab-pane label="商品管理" name="goods">
          <div class="toolbar">
            <el-select v-model="goodsFilter.status" clearable placeholder="全部状态" style="width:140px" @change="loadTab('goods', 1)">
              <el-option label="上架" :value="1" /><el-option label="下架" :value="0" /><el-option label="违规下架" :value="2" />
            </el-select>
            <el-input v-model="goodsFilter.keyword" placeholder="商品名称" clearable style="width:200px" @keyup.enter="loadTab('goods', 1)" />
            <el-button @click="loadTab('goods', 1)">查询</el-button>
          </div>
          <el-table :data="rows" size="small">
            <el-table-column prop="goodsId" label="ID" width="70" />
            <el-table-column prop="name" label="商品" min-width="150" show-overflow-tooltip />
            <el-table-column prop="sellerName" label="农户" width="120" />
            <el-table-column prop="category" label="品类" width="110" />
            <el-table-column label="单价" width="110"><template #default="s">¥ {{ s.row.price }}</template></el-table-column>
            <el-table-column prop="stock" label="库存" width="90" />
            <el-table-column prop="sales" label="销量" width="90" />
            <el-table-column prop="statusText" label="状态" width="100" />
            <el-table-column label="操作" width="110" fixed="right">
              <template #default="s">
                <el-button link :type="s.row.status === 1 ? 'danger' : 'primary'" @click="toggleGoods(s.row)">{{ s.row.status === 1 ? '下架' : '上架' }}</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!rows.length" description="暂无商品" />
          <el-pagination v-if="total > 0" background layout="total, prev, pager, next" :total="total"
            :page-size="pq.size" :current-page="pq.page" style="margin-top:16px;justify-content:flex-end" @current-change="p => loadTab('goods', p)" />
        </el-tab-pane>

        <!-- 融资监控 -->
        <el-tab-pane label="融资监控" name="finance">
          <div class="toolbar">
            <el-select v-model="financeFilter.status" clearable placeholder="全部状态" style="width:150px" @change="loadTab('finance', 1)">
              <el-option v-for="(t, i) in applyStatusText" :key="i" :label="t" :value="i" />
            </el-select>
            <el-button @click="loadTab('finance', 1)">查询</el-button>
          </div>
          <el-table :data="rows" size="small">
            <el-table-column prop="applyId" label="申请ID" width="90" />
            <el-table-column prop="farmerName" label="申请人" width="120" />
            <el-table-column prop="purpose" label="用途" min-width="150" show-overflow-tooltip />
            <el-table-column label="金额" width="120"><template #default="s">¥ {{ s.row.amount }}</template></el-table-column>
            <el-table-column prop="term" label="期限" width="80" />
            <el-table-column prop="creditScore" label="信用分" width="90" />
            <el-table-column label="授信额度" width="120"><template #default="s">{{ s.row.creditLimit || '—' }}</template></el-table-column>
            <el-table-column prop="statusText" label="状态" width="100" />
            <el-table-column label="放款" width="120"><template #default="s">{{ s.row.loanAmount ? '¥ ' + s.row.loanAmount : '未放款' }}</template></el-table-column>
            <el-table-column prop="submitTime" label="提交时间" width="180" />
          </el-table>
          <el-empty v-if="!rows.length" description="暂无融资申请" />
          <el-pagination v-if="total > 0" background layout="total, prev, pager, next" :total="total"
            :page-size="pq.size" :current-page="pq.page" style="margin-top:16px;justify-content:flex-end" @current-change="p => loadTab('finance', p)" />
        </el-tab-pane>

        <!-- 合作方审核 -->
        <el-tab-pane label="合作方审核" name="partners">
          <div class="toolbar">
            <el-select v-model="partnerFilter.verifyStatus" clearable placeholder="全部认证状态" style="width:160px" @change="loadTab('partners', 1)">
              <el-option label="未认证" :value="0" /><el-option label="待审核" :value="1" />
              <el-option label="已认证" :value="2" /><el-option label="已驳回" :value="3" />
            </el-select>
            <el-button @click="loadTab('partners', 1)">查询</el-button>
          </div>
          <el-table :data="rows" size="small">
            <el-table-column prop="userId" label="ID" width="70" />
            <el-table-column prop="username" label="账号" width="130" />
            <el-table-column prop="realName" label="企业名称 / 姓名" min-width="150" />
            <el-table-column prop="phone" label="手机号" width="140" />
            <el-table-column prop="region" label="区域" width="130" />
            <el-table-column prop="verifyStatusText" label="认证状态" width="110" />
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="s">
                <el-button link type="primary" :disabled="s.row.verifyStatus === 2" @click="auditPartner(s.row, 2)">通过</el-button>
                <el-button link type="danger" :disabled="s.row.verifyStatus === 3" @click="auditPartner(s.row, 3)">驳回</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!rows.length" description="暂无合作方账号" />
          <el-pagination v-if="total > 0" background layout="total, prev, pager, next" :total="total"
            :page-size="pq.size" :current-page="pq.page" style="margin-top:16px;justify-content:flex-end" @current-change="p => loadTab('partners', p)" />
        </el-tab-pane>

        <!-- 公告管理 -->
        <el-tab-pane label="公告管理" name="notice">
          <div class="toolbar">
            <el-button type="primary" size="small" @click="openNotice()">+ 发布公告</el-button>
          </div>
          <el-table :data="rows" size="small">
            <el-table-column prop="noticeId" label="ID" width="70" />
            <el-table-column prop="title" label="标题" min-width="160" />
            <el-table-column prop="content" label="正文" min-width="220" show-overflow-tooltip />
            <el-table-column label="状态" width="90"><template #default="s"><el-tag size="small" :type="s.row.status === 1 ? 'success' : s.row.status === 2 ? 'danger' : 'info'">{{ s.row.status === 1 ? '已发布' : s.row.status === 2 ? '已下线' : '草稿' }}</el-tag></template></el-table-column>
            <el-table-column prop="publishTime" label="发布时间" width="180" />
            <el-table-column label="操作" width="140" fixed="right">
              <template #default="s">
                <el-button link type="primary" @click="openNotice(s.row)">编辑</el-button>
                <el-button link type="danger" @click="removeNotice(s.row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!rows.length" description="暂无公告" />
          <el-pagination v-if="total > 0" background layout="total, prev, pager, next" :total="total"
            :page-size="pq.size" :current-page="pq.page" style="margin-top:16px;justify-content:flex-end" @current-change="p => loadTab('notice', p)" />
        </el-tab-pane>

        <!-- 实名审核 -->
        <el-tab-pane label="实名审核" name="verify">
          <div class="toolbar">
            <el-select v-model="verifyFilter.verifyStatus" clearable placeholder="全部认证状态" style="width:150px" @change="loadTab('verify', 1)">
              <el-option label="待审核" :value="1" /><el-option label="已认证" :value="2" />
              <el-option label="已驳回" :value="3" /><el-option label="未认证" :value="0" />
            </el-select>
            <el-select v-model="verifyFilter.role" clearable placeholder="全部角色" style="width:140px" @change="loadTab('verify', 1)">
              <el-option label="农户" :value="1" /><el-option label="投资方" :value="2" /><el-option label="合作方" :value="3" />
            </el-select>
            <el-button @click="loadTab('verify', 1)">查询</el-button>
          </div>
          <el-table :data="rows" size="small">
            <el-table-column prop="userId" label="ID" width="70" />
            <el-table-column prop="username" label="账号" width="130" />
            <el-table-column prop="roleName" label="角色" width="90" />
            <el-table-column prop="realName" label="姓名" width="120" />
            <el-table-column prop="phone" label="手机号" width="130" />
            <el-table-column label="认证状态" width="100">
              <template #default="s">
                <el-tag size="small" :type="s.row.verifyStatus === 2 ? 'success' : s.row.verifyStatus === 3 ? 'danger' : s.row.verifyStatus === 1 ? 'warning' : 'info'">
                  {{ s.row.verifyStatusText }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="140" fixed="right">
              <template #default="s">
                <el-button link type="primary" :disabled="s.row.verifyStatus !== 1" @click="auditVerify(s.row, 2)">通过</el-button>
                <el-button link type="danger" :disabled="s.row.verifyStatus !== 1" @click="auditVerify(s.row, 3)">驳回</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!rows.length" description="暂无符合条件的用户" />
          <el-pagination v-if="total > 0" background layout="total, prev, pager, next" :total="total"
            :page-size="pq.size" :current-page="pq.page" style="margin-top:16px;justify-content:flex-end" @current-change="p => loadTab('verify', p)" />
        </el-tab-pane>

        <!-- 专家管理 -->
        <el-tab-pane label="专家管理" name="experts">
          <div class="toolbar">
            <el-select v-model="expertFilter.status" clearable placeholder="全部状态" style="width:140px" @change="loadTab('experts', 1)">
              <el-option label="正常" :value="1" /><el-option label="已停用" :value="0" />
            </el-select>
            <el-button @click="loadTab('experts', 1)">查询</el-button>
          </div>
          <el-table :data="rows" size="small">
            <el-table-column prop="expertId" label="ID" width="70" />
            <el-table-column prop="name" label="姓名" width="120" />
            <el-table-column prop="field" label="领域" min-width="130" />
            <el-table-column prop="title" label="职称" min-width="120" />
            <el-table-column prop="answeredCount" label="已答" width="80" />
            <el-table-column label="状态" width="100">
              <template #default="s"><el-tag size="small" :type="s.row.status === 1 ? 'success' : 'info'">{{ s.row.statusText }}</el-tag></template>
            </el-table-column>
            <el-table-column label="操作" width="110" fixed="right">
              <template #default="s">
                <el-button v-if="s.row.status === 1" link type="danger" @click="toggleExpert(s.row, 0)">停用</el-button>
                <el-button v-else link type="success" @click="toggleExpert(s.row, 1)">启用</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!rows.length" description="暂无专家" />
          <el-pagination v-if="total > 0" background layout="total, prev, pager, next" :total="total"
            :page-size="pq.size" :current-page="pq.page" style="margin-top:16px;justify-content:flex-end" @current-change="p => loadTab('experts', p)" />
        </el-tab-pane>

        <!-- 数据统计 -->
        <el-tab-pane label="数据统计" name="stats">
          <el-row :gutter="12" class="mb">
            <el-col :span="8"><el-card shadow="never"><div class="stat"><span>有效订单</span><b>{{ sales.validOrders || 0 }}</b></div></el-card></el-col>
            <el-col :span="8"><el-card shadow="never"><div class="stat"><span>成交总额</span><b>¥ {{ sales.totalAmount || 0 }}</b></div></el-card></el-col>
            <el-col :span="8"><el-card shadow="never"><div class="stat"><span>统计时间</span><b class="small">{{ sales.generatedAt || '—' }}</b></div></el-card></el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="8">
              <h4>品类成交额</h4>
              <el-table :data="sales.byCategory || []" size="small">
                <el-table-column prop="category" label="品类" />
                <el-table-column prop="amount" label="金额" width="110" />
                <el-table-column prop="orderCount" label="订单" width="80" />
              </el-table>
            </el-col>
            <el-col :span="8">
              <h4>近 7 日趋势</h4>
              <el-table :data="sales.dailyTrend || []" size="small" max-height="300">
                <el-table-column prop="date" label="日期" width="120" />
                <el-table-column prop="orderCount" label="订单" width="70" />
                <el-table-column prop="amount" label="金额" width="100" />
              </el-table>
            </el-col>
            <el-col :span="8">
              <h4>销量排行</h4>
              <el-table :data="sales.topGoods || []" size="small">
                <el-table-column prop="name" label="商品" min-width="120" show-overflow-tooltip />
                <el-table-column prop="sales" label="销量" width="80" />
              </el-table>
            </el-col>
          </el-row>
        </el-tab-pane>

        <!-- 风控查询 -->
        <el-tab-pane label="风控查询" name="risk">
          <div class="toolbar">
            <el-input-number v-model="riskForm.farmerId" :min="1" placeholder="农户ID" style="width:160px" />
            <el-input-number v-model="riskForm.amount" :min="0" :precision="2" placeholder="申请金额" style="width:180px" />
            <el-button type="primary" @click="queryCredit">授信评估</el-button>
            <el-button @click="queryProfile">风控画像</el-button>
          </div>
          <el-row :gutter="16">
            <el-col :span="10">
              <h4>信用评分</h4>
              <template v-if="creditData">
                <div class="score">{{ creditData.creditScore }}<span> 分</span></div>
                <el-tag :type="creditData.riskLevel === '低风险' ? 'success' : creditData.riskLevel === '高风险' ? 'danger' : 'warning'">{{ creditData.riskLevel }}</el-tag>
                <p class="muted">建议授信额度：¥ {{ creditData.creditLimit }}</p>
                <ul class="factors"><li v-for="(f, i) in creditData.factors || []" :key="i">{{ f }}</li></ul>
              </template>
              <el-empty v-else description="请点击「授信评估」" :image-size="60" />
            </el-col>
            <el-col :span="14">
              <h4>风控画像</h4>
              <el-descriptions :column="2" border v-if="profileData">
                <el-descriptions-item label="姓名">{{ profileData.realName }}</el-descriptions-item>
                <el-descriptions-item label="区域">{{ profileData.region || '未填写' }}</el-descriptions-item>
                <el-descriptions-item label="实名状态">{{ profileData.verifyStatus }}</el-descriptions-item>
                <el-descriptions-item label="经营规模">{{ profileData.scaleLevel }}</el-descriptions-item>
                <el-descriptions-item label="已完成订单">{{ profileData.completedOrderCount }}</el-descriptions-item>
                <el-descriptions-item label="累计销售额">¥ {{ profileData.totalSalesAmount }}</el-descriptions-item>
                <el-descriptions-item label="融资申请数">{{ profileData.financeApplyCount }}</el-descriptions-item>
                <el-descriptions-item label="逾期期数">{{ profileData.overduePeriods }}</el-descriptions-item>
              </el-descriptions>
              <el-empty v-else description="请点击「风控画像」" :image-size="60" />
            </el-col>
          </el-row>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog v-model="noticeVisible" :title="noticeForm.noticeId ? '编辑公告' : '发布公告'" width="520px">
      <el-form :model="noticeForm" label-width="80px">
        <el-form-item label="标题"><el-input v-model="noticeForm.title" /></el-form-item>
        <el-form-item label="正文"><el-input v-model="noticeForm.content" type="textarea" :rows="4" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="noticeForm.status" style="width:100%">
            <el-option label="已发布" :value="1" /><el-option label="草稿" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="noticeVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingNotice" @click="saveNotice">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../store/user.js'
import { listAdminUsers, updateUsersStatus, listAdminGoods, updateGoodsTakedown,
  listAdminFinance, listAdminPartners, updatePartnersAudit,
  listAdminVerify, updateVerifyAudit, listAdminExperts, updateExpertStatus } from '../api/modules/admin.js'
import { listNotice, listAllNotices, notice, updateNotice, deleteNotice } from '../api/modules/notice.js'
import { overview, salesStats, credit, riskProfile } from '../api/modules/analytics.js'

const route = useRoute()
const store = useUserStore()
const isAdmin = computed(() => store.role === 9)
const applyStatusText = ['待评估', '待匹配', '待审核', '已通过', '已驳回', '已放款', '已撤回', '已结清']

const pathTab = {
  '/admin': 'overview', '/admin/users': 'users', '/admin/products': 'goods',
  '/admin/loans': 'finance', '/admin/partners': 'partners',
  '/admin/announcements': 'notice', '/admin/stats': 'stats'
}
const tab = ref(pathTab[route.path] || 'overview')

const loading = ref(false)
const rows = ref([]), total = ref(0)
const pq = reactive({ page: 1, size: 10 })
const ov = ref({}), sales = ref({})
const creditData = ref(null), profileData = ref(null)
const riskForm = reactive({ farmerId: 1, amount: 0 })

const userFilter = reactive({ role: null, status: null, keyword: '' })
const goodsFilter = reactive({ status: null, keyword: '' })
const financeFilter = reactive({ status: null })
const partnerFilter = reactive({ verifyStatus: null })
const verifyFilter = reactive({ verifyStatus: null, role: null })
const expertFilter = reactive({ status: null })

const noticeVisible = ref(false), savingNotice = ref(false)
const noticeForm = reactive({ noticeId: null, title: '', content: '', status: 1 })

const overviewCards = computed(() => {
  const d = ov.value || {}
  return [
    { label: '注册用户', value: d.totalUsers || 0 },
    { label: '农户 / 投资方 / 合作方', value: `${d.farmers || 0} / ${d.investors || 0} / ${d.partners || 0}` },
    { label: '在售商品', value: d.onSaleGoods || 0 },
    { label: '成交 GMV', value: '¥ ' + (d.gmv || 0) },
    { label: '融资申请', value: d.totalFinanceApplies || 0 },
    { label: '申请总额', value: '¥ ' + (d.appliedAmount || 0) },
    { label: '放款笔数', value: d.totalLoans || 0 },
    { label: '放款总额', value: '¥ ' + (d.loanAmount || 0) }
  ]
})

function baseParams(page) {
  pq.page = page || 1
  return { page: pq.page, size: pq.size }
}

async function loadOverview() {
  const res = await overview()
  ov.value = res.data || {}
}

async function loadUsers(page) {
  const params = baseParams(page)
  if (userFilter.role !== null && userFilter.role !== '') params.role = userFilter.role
  if (userFilter.status !== null && userFilter.status !== '') params.status = userFilter.status
  if (userFilter.keyword) params.keyword = userFilter.keyword
  const res = await listAdminUsers(params)
  rows.value = res.data.list || []; total.value = res.data.total || 0
}

async function loadGoods(page) {
  const params = baseParams(page)
  if (goodsFilter.status !== null && goodsFilter.status !== '') params.status = goodsFilter.status
  if (goodsFilter.keyword) params.keyword = goodsFilter.keyword
  const res = await listAdminGoods(params)
  rows.value = res.data.list || []; total.value = res.data.total || 0
}

async function loadFinance(page) {
  const params = baseParams(page)
  if (financeFilter.status !== null && financeFilter.status !== '') params.status = financeFilter.status
  const res = await listAdminFinance(params)
  rows.value = res.data.list || []; total.value = res.data.total || 0
}

async function loadPartners(page) {
  const params = baseParams(page)
  if (partnerFilter.verifyStatus !== null && partnerFilter.verifyStatus !== '') params.verifyStatus = partnerFilter.verifyStatus
  const res = await listAdminPartners(params)
  rows.value = res.data.list || []; total.value = res.data.total || 0
}

async function loadVerify(page) {
  const params = baseParams(page)
  if (verifyFilter.verifyStatus !== null && verifyFilter.verifyStatus !== '') params.verifyStatus = verifyFilter.verifyStatus
  if (verifyFilter.role !== null && verifyFilter.role !== '') params.role = verifyFilter.role
  const res = await listAdminVerify(params)
  rows.value = res.data.list || []; total.value = res.data.total || 0
}

async function loadExperts(page) {
  const params = baseParams(page)
  if (expertFilter.status !== null && expertFilter.status !== '') params.status = expertFilter.status
  const res = await listAdminExperts(params)
  rows.value = res.data.list || []; total.value = res.data.total || 0
}

async function auditVerify(row, result) {
  try {
    await ElMessageBox.confirm(result === 2 ? `确认通过「${row.username}」的实名认证吗？` : `确认驳回「${row.username}」的实名认证吗？`, '提示', { type: 'warning' })
    const res = await updateVerifyAudit(row.userId, { result })
    ElMessage.success((res.data && res.data.message) || '已处理')
    loadTab('verify', pq.page)
  } catch (e) { /* 取消或统一错误提示 */ }
}

async function toggleExpert(row, status) {
  try {
    await ElMessageBox.confirm(status === 1 ? `确认启用专家「${row.name}」吗？` : `停用后该专家不可被预约与回答，确认停用「${row.name}」吗？`, '提示', { type: 'warning' })
    const res = await updateExpertStatus(row.expertId, { status })
    ElMessage.success((res.data && res.data.message) || '已处理')
    loadTab('experts', pq.page)
  } catch (e) { /* 取消或统一错误提示 */ }
}

async function loadNotice(page) {
  const params = baseParams(page)
  const res = await listAllNotices(params)
  rows.value = res.data.list || []; total.value = res.data.total || 0
}

async function loadSales() {
  const res = await salesStats()
  sales.value = res.data || {}
}

const loaders = {
  overview: loadOverview, users: loadUsers, goods: loadGoods,
  finance: loadFinance, partners: loadPartners, notice: loadNotice, stats: loadSales,
  verify: loadVerify, experts: loadExperts
}

async function loadTab(name, page) {
  const loader = loaders[name]
  if (!loader) return
  loading.value = true
  try {
    await loader(page || 1)
  } catch (e) {
    rows.value = []; total.value = 0
  } finally { loading.value = false }
}

function onTabChange(name) {
  rows.value = []
  total.value = 0
  pq.page = 1
  loadTab(name, 1)
}

async function toggleUser(row) {
  try {
    const next = row.status === 1 ? 0 : 1
    await ElMessageBox.confirm(next === 0 ? '确定禁用该用户吗？' : '确定启用该用户吗？', '提示', { type: 'warning' })
    await updateUsersStatus(row.userId, { status: next })
    ElMessage.success('用户状态已更新')
    loadTab('users')
  } catch (e) { /* 取消或统一错误提示 */ }
}

async function toggleGoods(row) {
  try {
    const next = row.status === 1 ? 2 : 1
    await ElMessageBox.confirm(next === 2 ? '确定下架该商品吗？' : '确定重新上架该商品吗？', '提示', { type: 'warning' })
    await updateGoodsTakedown(row.goodsId, { status: next, reason: '管理端操作' })
    ElMessage.success('商品状态已更新')
    loadTab('goods')
  } catch (e) { /* 取消或统一错误提示 */ }
}

async function auditPartner(row, result) {
  try {
    await ElMessageBox.confirm(result === 2 ? '确定通过该合作方认证吗？' : '确定驳回该合作方认证吗？', '提示', { type: 'warning' })
    await updatePartnersAudit(row.userId, { result, opinion: '管理端审核' })
    ElMessage.success('合作方审核已提交')
    loadTab('partners')
  } catch (e) { /* 取消或统一错误提示 */ }
}

function openNotice(row) {
  noticeForm.noticeId = row ? row.noticeId : null
  noticeForm.title = row ? row.title : ''
  noticeForm.content = row ? row.content : ''
  noticeForm.status = row ? row.status : 1
  noticeVisible.value = true
}

async function saveNotice() {
  savingNotice.value = true
  try {
    const data = { title: noticeForm.title, content: noticeForm.content, status: noticeForm.status }
    if (noticeForm.noticeId) await updateNotice(noticeForm.noticeId, data)
    else await notice(data)
    ElMessage.success('公告已保存')
    noticeVisible.value = false
    loadTab('notice')
  } catch (e) { /* 统一错误提示 */ } finally { savingNotice.value = false }
}

async function removeNotice(row) {
  try {
    await ElMessageBox.confirm(`确定删除公告「${row.title}」吗？`, '提示', { type: 'warning' })
    await deleteNotice(row.noticeId)
    ElMessage.success('公告已删除')
    loadTab('notice')
  } catch (e) { /* 取消或统一错误提示 */ }
}

async function queryCredit() {
  try {
    const params = { farmerId: riskForm.farmerId }
    if (riskForm.amount) params.amount = riskForm.amount
    const res = await credit(params)
    creditData.value = res.data
  } catch (e) { /* 统一错误提示 */ }
}

async function queryProfile() {
  try {
    const res = await riskProfile({ farmerId: riskForm.farmerId })
    profileData.value = res.data
  } catch (e) { /* 统一错误提示 */ }
}

onMounted(() => loadTab(tab.value, 1))
</script>

<style scoped>
.page { padding: 20px; }
.toolbar { display: flex; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; }
.col { margin-bottom: 12px; }
.mb { margin-bottom: 16px; }
h4 { margin: 16px 0 10px; color: #26332d; }
.muted { color: #7c8a83; font-size: 13px; }
.stat { display: flex; flex-direction: column; gap: 8px; }
.stat span { color: #7c8a83; font-size: 13px; }
.stat b { font-size: 22px; color: #2e7d5b; }
.stat b.small { font-size: 14px; }
.score { font-size: 32px; font-weight: 700; color: #2e7d5b; margin-bottom: 8px; }
.score span { font-size: 14px; font-weight: 400; }
.factors { padding-left: 18px; color: #5d6b64; font-size: 13px; line-height: 1.9; }
</style>
