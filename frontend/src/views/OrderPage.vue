<template>
  <div class="page">
    <el-card shadow="never">
      <template #header>
        <div class="head">
          <b>我的订单</b>
          <el-button size="small" @click="load(1)">刷新</el-button>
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
        <el-table-column prop="sellerName" label="卖家" width="120" />
        <el-table-column label="订单金额" width="130"><template #default="s">¥ {{ s.row.totalAmount }}</template></el-table-column>
        <el-table-column label="状态" width="110"><template #default="s"><el-tag :type="tagType(s.row.status)">{{ s.row.statusText }}</el-tag></template></el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="180" />
        <el-table-column label="操作" width="230" fixed="right">
          <template #default="s">
            <el-button v-if="s.row.status === 0" link type="primary" @click="doAction(s.row, 'pay')">立即支付</el-button>
            <el-button v-if="s.row.status === 0 || s.row.status === 1" link type="danger" @click="doAction(s.row, 'cancel')">取消订单</el-button>
            <el-button v-if="s.row.status === 3" link type="primary" @click="doAction(s.row, 'confirm')">确认收货</el-button>
            <el-button link @click="detail(s.row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && !list.length" description="暂无订单">
        <el-button type="primary" @click="router.push('/mall')">去商城下单</el-button>
      </el-empty>
      <el-pagination v-if="total > 0" background layout="total, prev, pager, next" :total="total"
        :page-size="query.size" :current-page="query.page" style="margin-top:16px;justify-content:flex-end" @current-change="load" />
    </el-card>

    <el-drawer v-model="drawer" title="订单详情" size="42%">
      <template v-if="current">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号" :span="2">{{ current.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="卖家">{{ current.sellerName }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ current.statusText }}</el-descriptions-item>
          <el-descriptions-item label="订单金额">¥ {{ current.totalAmount }}</el-descriptions-item>
          <el-descriptions-item label="实付金额">¥ {{ current.payAmount || '未支付' }}</el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="2">{{ current.address }}</el-descriptions-item>
          <el-descriptions-item label="支付时间">{{ current.payTime || '—' }}</el-descriptions-item>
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
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listOrders, pay, updateOrdersCancel, updateOrdersConfirm } from '../api/modules/order.js'

const router = useRouter()
const query = reactive({ status: null, page: 1, size: 10 })
const statusText = ['待付款', '待接单', '已接单', '已发货', '已完成', '已取消', '已拒单']
const list = ref([]), total = ref(0), loading = ref(false), drawer = ref(false), current = ref(null)

function tagType(s) {
  return s === 4 ? 'success' : s === 5 || s === 6 ? 'info' : s === 3 ? 'warning' : 'primary'
}

async function load(page) {
  query.page = page || 1
  loading.value = true
  try {
    const params = { scope: 'buyer', page: query.page, size: query.size }
    if (query.status !== null && query.status !== '') params.status = query.status
    const res = await listOrders(params)
    list.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) { list.value = [] } finally { loading.value = false }
}

async function doAction(row, action) {
  try {
    const text = action === 'pay' ? '确定模拟支付该订单吗？'
      : action === 'cancel' ? '确定取消该订单吗？已扣库存将恢复。'
        : '确认已收到货物吗？'
    await ElMessageBox.confirm(text, '提示', { type: 'warning' })
    if (action === 'pay') await pay(row.orderId, {})
    else if (action === 'cancel') await updateOrdersCancel(row.orderId, {})
    else await updateOrdersConfirm(row.orderId, {})
    ElMessage.success('操作成功')
    load()
  } catch (e) { /* 取消或统一错误提示 */ }
}

function detail(row) {
  current.value = row
  drawer.value = true
}

onMounted(() => load(1))
</script>

<style scoped>
.page { padding: 20px; }
.head { display: flex; justify-content: space-between; align-items: center; }
.toolbar { display: flex; gap: 12px; margin-bottom: 16px; }
h4 { margin: 20px 0 10px; color: #26332d; }
.muted { color: #7c8a83; font-size: 13px; }
.expand { padding: 10px 24px; }
</style>
