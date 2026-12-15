<template>
  <div class="page">
    <el-alert type="info" :closable="false" show-icon style="margin-bottom:16px"
      title="角色分工提示"
      description="合作方发布采购需求并采纳报价；农户浏览需求并提交报价；管理员可操作全部环节。" />

    <el-card shadow="never">
      <template #header>
        <div class="head">
          <b>采购需求</b>
          <el-button type="primary" size="small" @click="router.push('/purchase/publish')">+ 发布需求</el-button>
        </div>
      </template>
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="按品类 / 描述搜索" clearable style="width:200px" @keyup.enter="load(1)" />
        <el-input v-model="query.category" placeholder="品类" clearable style="width:130px" @keyup.enter="load(1)" />
        <el-input v-model="query.region" placeholder="区域" clearable style="width:130px" @keyup.enter="load(1)" />
        <el-select v-model="query.status" clearable placeholder="全部状态" style="width:130px" @change="load(1)">
          <el-option label="进行中" :value="0" />
          <el-option label="已匹配" :value="1" />
          <el-option label="已关闭" :value="2" />
        </el-select>
        <el-button @click="load(1)">查询</el-button>
      </div>

      <el-table :data="list" v-loading="loading">
        <el-table-column prop="demandId" label="ID" width="70" />
        <el-table-column prop="buyerName" label="发布方" width="120" />
        <el-table-column prop="category" label="品类" width="110" />
        <el-table-column label="采购量" width="130"><template #default="s">{{ s.row.quantity }} {{ s.row.unit || '' }}</template></el-table-column>
        <el-table-column label="目标价" width="120"><template #default="s">{{ s.row.price ? '¥ ' + s.row.price : '面议' }}</template></el-table-column>
        <el-table-column prop="region" label="区域" width="110" />
        <el-table-column prop="deadline" label="截止日期" width="120" />
        <el-table-column prop="responseCount" label="报价数" width="90" />
        <el-table-column label="状态" width="100">
          <template #default="s"><el-tag :type="s.row.status === 1 ? 'success' : s.row.status === 2 ? 'info' : 'primary'">{{ s.row.statusText }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="330" fixed="right">
          <template #default="s">
            <el-button link type="primary" @click="showMatch(s.row)">智能匹配</el-button>
            <el-button link type="primary" @click="showResponses(s.row)">报价({{ s.row.responseCount }})</el-button>
            <el-button link :disabled="s.row.status !== 0 || !canRespond" @click="openRespond(s.row)">我要报价</el-button>
            <el-button v-if="s.row.status === 0 && canClose(s.row)" link type="danger" @click="close(s.row)">关闭</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && !list.length" description="暂无采购需求" />
      <el-pagination v-if="total > 0" background layout="total, prev, pager, next" :total="total"
        :page-size="query.size" :current-page="query.page" style="margin-top:16px;justify-content:flex-end" @current-change="load" />
    </el-card>

    <el-drawer v-model="matchDrawer" title="智能匹配商品" size="44%">
      <p class="muted">{{ matchData.message || '按品类、区域与销量排序的在售商品' }}</p>
      <el-table :data="matchData.goods || []" size="small">
        <el-table-column prop="name" label="商品" min-width="130" />
        <el-table-column prop="category" label="品类" width="100" />
        <el-table-column label="单价" width="110"><template #default="s">¥ {{ s.row.price }}</template></el-table-column>
        <el-table-column prop="stock" label="库存" width="90" />
        <el-table-column prop="sellerName" label="农户" width="110" />
        <el-table-column prop="matchScore" label="匹配度" width="90" />
      </el-table>
      <el-empty v-if="!(matchData.goods || []).length" description="暂无匹配商品" :image-size="60" />
    </el-drawer>

    <el-drawer v-model="responseDrawer" title="报价列表" size="50%">
      <p class="muted" v-if="currentDemand">需求 #{{ currentDemand.demandId }} · {{ currentDemand.category }} · {{ currentDemand.statusText }}</p>
      <el-table :data="responses" size="small">
        <el-table-column prop="farmerName" label="报价农户" width="120" />
        <el-table-column label="单价" width="110"><template #default="s">¥ {{ s.row.price }}</template></el-table-column>
        <el-table-column prop="quantity" label="可供量" width="100" />
        <el-table-column prop="note" label="备注" min-width="130" show-overflow-tooltip />
        <el-table-column label="状态" width="90">
          <template #default="s"><el-tag size="small" :type="s.row.status === 1 ? 'success' : s.row.status === 2 ? 'info' : 'primary'">{{ s.row.status === 1 ? '已采纳' : s.row.status === 2 ? '未采纳' : '待选择' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="createTime" label="报价时间" width="170" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="s">
            <el-button link type="primary" :disabled="!currentDemand || currentDemand.status !== 0 || s.row.status === 1" @click="adopt(s.row)">采纳</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!responses.length" description="暂无报价" :image-size="60" />
    </el-drawer>

    <el-dialog v-model="respondVisible" title="提交报价" width="460px">
      <el-form :model="respondForm" label-width="100px">
        <el-form-item label="需求ID"><el-input :model-value="String(respondForm.demandId)" disabled /></el-form-item>
        <el-form-item label="报价单价"><el-input-number v-model="respondForm.price" :min="0" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item label="可供数量"><el-input-number v-model="respondForm.quantity" :min="0" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item label="关联商品ID"><el-input-number v-model="respondForm.goodsId" :min="0" style="width:100%" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="respondForm.note" type="textarea" :rows="2" placeholder="品种、交付时间等说明" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="respondVisible = false">取消</el-button>
        <el-button type="primary" :loading="responding" @click="doRespond">提交报价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../store/user.js'
import { listPurchase, getPurchaseMatch, respond, listResponses, adoptResponse, closePurchase } from '../api/modules/purchase.js'

const router = useRouter()
const store = useUserStore()
const canRespond = computed(() => store.role === 1 || store.role === 9)

const query = reactive({ keyword: '', category: '', region: '', status: null, page: 1, size: 10 })
const list = ref([]), total = ref(0), loading = ref(false)

const matchDrawer = ref(false), matchData = ref({})
const responseDrawer = ref(false), responses = ref([]), currentDemand = ref(null)
const respondVisible = ref(false), responding = ref(false)
const respondForm = reactive({ demandId: 0, price: 0, quantity: 0, goodsId: null, note: '' })

async function load(page) {
  query.page = page || 1
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.keyword) params.keyword = query.keyword
    if (query.category) params.category = query.category
    if (query.region) params.region = query.region
    if (query.status !== null && query.status !== '') params.status = query.status
    const res = await listPurchase(params)
    list.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) { list.value = [] } finally { loading.value = false }
}

async function showMatch(row) {
  matchData.value = {}
  matchDrawer.value = true
  try {
    const res = await getPurchaseMatch(row.demandId)
    matchData.value = res.data || {}
  } catch (e) { /* 统一错误提示 */ }
}

async function showResponses(row) {
  currentDemand.value = row
  responses.value = []
  responseDrawer.value = true
  await reloadResponses(row.demandId)
}

async function reloadResponses(id) {
  try {
    const res = await listResponses(id)
    responses.value = res.data.list || []
  } catch (e) { responses.value = [] }
}

async function adopt(row) {
  try {
    await ElMessageBox.confirm('确定采纳该报价吗？其余报价将标记为未采纳，需求状态更新为已匹配。', '提示', { type: 'warning' })
    await adoptResponse(currentDemand.value.demandId, row.responseId, {})
    ElMessage.success('已采纳报价')
    await reloadResponses(currentDemand.value.demandId)
    load()
  } catch (e) { /* 取消或统一错误提示 */ }
}

function canClose(row) {
  return userStore.role === 9 || row.buyerId === userStore.userId
}

async function close(row) {
  try {
    await ElMessageBox.confirm('关闭后该需求不再接受报价，确认关闭吗？', '提示', { type: 'warning' })
    const res = await closePurchase(row.demandId)
    ElMessage.success((res.data && res.data.message) || '采购需求已关闭')
    load()
  } catch (e) { /* 取消或统一错误提示 */ }
}

function openRespond(row) {  respondForm.demandId = row.demandId
  respondForm.price = Number(row.price || 0)
  respondForm.quantity = Number(row.quantity || 0)
  respondForm.goodsId = null
  respondForm.note = ''
  respondVisible.value = true
}

async function doRespond() {
  responding.value = true
  try {
    const data = {
      price: respondForm.price,
      quantity: respondForm.quantity,
      note: respondForm.note
    }
    if (respondForm.goodsId) data.goodsId = respondForm.goodsId
    const res = await respond(respondForm.demandId, data)
    ElMessage.success(res.data.message || '报价已提交')
    respondVisible.value = false
    load()
  } catch (e) { /* 统一错误提示 */ } finally { responding.value = false }
}

onMounted(() => load(1))
</script>

<style scoped>
.page { padding: 20px; }
.head { display: flex; justify-content: space-between; align-items: center; }
.toolbar { display: flex; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; }
.muted { color: #7c8a83; font-size: 13px; margin: 0 0 12px; }
</style>
