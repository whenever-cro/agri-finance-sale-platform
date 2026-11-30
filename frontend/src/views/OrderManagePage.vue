<template>
  <div class="page">
    <el-row :gutter="12" class="mb">
      <el-col :span="5"><el-card shadow="never"><div class="stat"><span>订单总数</span><b>{{ stats.totalOrders || 0 }}</b></div></el-card></el-col>
      <el-col :span="5"><el-card shadow="never"><div class="stat"><span>已完成</span><b>{{ stats.completedOrders || 0 }}</b></div></el-card></el-col>
      <el-col :span="6"><el-card shadow="never"><div class="stat"><span>累计营收</span><b>¥ {{ stats.totalRevenue || 0 }}</b></div></el-card></el-col>
      <el-col :span="8">
        <el-card shadow="never">
          <div class="stat-line">
            <el-tag v-for="s in stats.byStatus || []" :key="s.status" size="small" type="info" effect="plain">
              {{ s.statusText }} {{ s.count }}
            </el-tag>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never">
      <template #header>
        <div class="head">
          <b>店铺订单管理</b>
          <el-button size="small" @click="refresh">刷新</el-button>
        </div>
      </template>
      <div class="toolbar">
        <el-select v-model="query.status" clearable placeholder="全部状态" style="width:150px" @change="load(1)">
          <el-option v-for="(t, i) in statusText" :key="i" :label="t" :value="i" />
        </el-select>
        <el-button @click="load(1)">查询</el-button>
      </div>

      <el-table :data="list" v-loading="loading" row-key="orderId">
        <el-table-column type="expand">
          <template #default="s">
            <div class="expand">
              <el-table :data="s.row.items || []" size="small">
                <el-table-column prop="goodsName" label="商品" />
                <el-table-column prop="price" label="单价" width="120" />
                <el-table-column prop="quantity" label="数量" width="100" />
                <el-table-column prop="subtotal" label="小计" width="130" />
              </el-table>
              <p class="muted">收货地址：{{ s.row.address }}</p>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="buyerName" label="买家" width="120" />
        <el-table-column label="金额" width="130"><template #default="s">¥ {{ s.row.totalAmount }}</template></el-table-column>
        <el-table-column label="状态" width="110"><template #default="s"><el-tag :type="tagType(s.row.status)">{{ s.row.statusText }}</el-tag></template></el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="180" />
        <el-table-column label="操作" width="230" fixed="right">
          <template #default="s">
            <template v-if="s.row.status === 1">
              <el-button link type="primary" @click="accept(s.row, true)">接单</el-button>
              <el-button link type="danger" @click="accept(s.row, false)">拒单</el-button>
            </template>
            <el-button v-if="s.row.status === 2" link type="primary" @click="openShip(s.row)">发货</el-button>
            <el-button link @click="detail(s.row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && !list.length" description="暂无店铺订单" />
      <el-pagination v-if="total > 0" background layout="total, prev, pager, next" :total="total"
        :page-size="query.size" :current-page="query.page" style="margin-top:16px;justify-content:flex-end" @current-change="load" />
    </el-card>

    <el-dialog v-model="shipVisible" title="发货录入" width="460px">
      <el-form :model="shipForm" label-width="110px">
        <el-form-item label="订单ID"><el-input :model-value="String(shipForm.orderId)" disabled /></el-form-item>
        <el-form-item label="物流公司"><el-input v-model="shipForm.logisticsCompany" placeholder="平台物流" /></el-form-item>
        <el-form-item label="运单号"><el-input v-model="shipForm.trackingNo" placeholder="留空自动生成" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipVisible = false">取消</el-button>
        <el-button type="primary" :loading="shipping" @click="doShip">确认发货</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="drawer" title="订单详情" size="42%">
      <template v-if="current">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号" :span="2">{{ current.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="买家">{{ current.buyerName }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ current.statusText }}</el-descriptions-item>
          <el-descriptions-item label="订单金额">¥ {{ current.totalAmount }}</el-descriptions-item>
          <el-descriptions-item label="实付金额">¥ {{ current.payAmount || '未支付' }}</el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="2">{{ current.address }}</el-descriptions-item>
          <el-descriptions-item label="接单时间">{{ current.acceptTime || '—' }}</el-descriptions-item>
          <el-descriptions-item label="发货时间">{{ current.shipTime || '—' }}</el-descriptions-item>
          <el-descriptions-item label="物流公司">{{ current.logisticsCompany || '—' }}</el-descriptions-item>
          <el-descriptions-item label="运单号">{{ current.trackingNo || '—' }}</el-descriptions-item>
        </el-descriptions>
        <h4>商品明细</h4>
        <el-table :data="current.items || []" size="small">
          <el-table-column prop="goodsName" label="商品" />
          <el-table-column prop="price" label="单价" width="110" />
          <el-table-column prop="quantity" label="数量" width="90" />
          <el-table-column prop="subtotal" label="小计" width="110" />
        </el-table>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listOrders, listOrdersStats, updateOrdersAccept, updateOrdersShip } from '../api/modules/order.js'

const query = reactive({ status: null, page: 1, size: 10 })
const statusText = ['待付款', '待接单', '已接单', '已发货', '已完成', '已取消', '已拒单']
const list = ref([]), total = ref(0), loading = ref(false), stats = ref({})
const drawer = ref(false), current = ref(null)
const shipVisible = ref(false), shipping = ref(false)
const shipForm = reactive({ orderId: 0, logisticsCompany: '', trackingNo: '' })

function tagType(s) {
  return s === 4 ? 'success' : s === 5 || s === 6 ? 'info' : s === 3 ? 'warning' : 'primary'
}

async function load(page) {
  query.page = page || 1
  loading.value = true
  try {
    const params = { scope: 'seller', page: query.page, size: query.size }
    if (query.status !== null && query.status !== '') params.status = query.status
    const res = await listOrders(params)
    list.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) { list.value = [] } finally { loading.value = false }
}

async function loadStats() {
  try {
    const res = await listOrdersStats()
    stats.value = res.data || {}
  } catch (e) { stats.value = {} }
}

function refresh() { load(1); loadStats() }

async function accept(row, yes) {
  try {
    await ElMessageBox.confirm(yes ? '确定接收该订单吗？' : '确定拒绝该订单吗？库存将恢复。', '提示', { type: 'warning' })
    await updateOrdersAccept(row.orderId, { accept: yes ? 'true' : 'false' })
    ElMessage.success(yes ? '已接单' : '已拒单')
    refresh()
  } catch (e) { /* 取消或统一错误提示 */ }
}

function openShip(row) {
  shipForm.orderId = row.orderId
  shipForm.logisticsCompany = ''
  shipForm.trackingNo = ''
  shipVisible.value = true
}

async function doShip() {
  shipping.value = true
  try {
    await updateOrdersShip(shipForm.orderId, {
      logisticsCompany: shipForm.logisticsCompany,
      trackingNo: shipForm.trackingNo
    })
    ElMessage.success('发货成功')
    shipVisible.value = false
    refresh()
  } catch (e) { /* 统一错误提示 */ } finally { shipping.value = false }
}

function detail(row) {
  current.value = row
  drawer.value = true
}

onMounted(refresh)
</script>

<style scoped>
.page { padding: 20px; }
.head { display: flex; justify-content: space-between; align-items: center; }
.toolbar { display: flex; gap: 12px; margin-bottom: 16px; }
.mb { margin-bottom: 16px; }
h4 { margin: 20px 0 10px; color: #26332d; }
.muted { color: #7c8a83; font-size: 13px; }
.expand { padding: 10px 24px; }
.stat { display: flex; flex-direction: column; gap: 8px; }
.stat span { color: #7c8a83; font-size: 13px; }
.stat b { font-size: 24px; color: #2e7d5b; }
.stat-line { display: flex; flex-wrap: wrap; gap: 6px; min-height: 52px; align-items: center; }
</style>
