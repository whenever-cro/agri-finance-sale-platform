<template>
  <div class="page">
    <el-button link type="primary" @click="router.push('/mall')">← 返回商城</el-button>
    <el-card v-loading="loading" shadow="never" style="margin-top: 12px">
      <template v-if="goods">
        <el-row :gutter="24">
          <el-col :span="10">
            <el-image v-if="goods.coverUrl" :src="goods.coverUrl" fit="contain" class="cover-img" />
            <div v-else class="cover-ph">{{ goods.category || '农产品' }}</div>
          </el-col>
          <el-col :span="14">
            <h2 class="title">{{ goods.name }}</h2>
            <div class="price">¥ {{ goods.price }} <span>/ {{ goods.unit || '斤' }}</span></div>
            <el-descriptions :column="1" border style="margin-top: 16px">
              <el-descriptions-item label="品类">{{ goods.category }}</el-descriptions-item>
              <el-descriptions-item label="产地">{{ goods.region || '待补充' }}</el-descriptions-item>
              <el-descriptions-item label="库存">{{ goods.stock }}</el-descriptions-item>
              <el-descriptions-item label="累计销量">{{ goods.sales || 0 }}</el-descriptions-item>
              <el-descriptions-item label="发布农户">{{ goods.sellerName }}</el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="goods.status === 1 ? 'success' : 'info'">{{ goods.status === 1 ? '已上架' : '已下架' }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="发布时间">{{ goods.createTime }}</el-descriptions-item>
            </el-descriptions>

            <!-- 购买区：登录用户可加入购物车或直接下单 -->
            <div class="buy-box" v-if="goods.status === 1">
              <div class="buy-line">
                <span class="buy-label">购买数量</span>
                <el-input-number v-model="buyQty" :min="1" :max="goods.stock || 999" size="default" />
                <span class="muted">库存 {{ goods.stock }} {{ goods.unit || '斤' }}</span>
                <span class="buy-sum">小计 ¥ {{ subtotal }}</span>
              </div>
              <div class="buy-btns">
                <el-button type="primary" plain :loading="adding" @click="addToCart">加入购物车</el-button>
                <el-button type="danger" :loading="buying" @click="openBuy">立即购买</el-button>
                <el-button link type="primary" @click="router.push('/cart')">查看购物车</el-button>
              </div>
              <div class="muted" v-if="isOwn" style="margin-top: 8px">提示：这是你发布的商品，仍可下单用于演示完整流程。</div>
            </div>
            <el-alert v-else title="该商品已下架，暂不可购买" type="info" :closable="false" style="margin-top: 16px" />

            <div class="actions" v-if="canManage">
              <el-button @click="router.push('/product/publish?id=' + goods.goodsId)">编辑商品</el-button>
              <el-button :type="goods.status === 1 ? 'warning' : 'success'" @click="toggleStatus">
                {{ goods.status === 1 ? '下架' : '上架' }}
              </el-button>
            </div>
          </el-col>
        </el-row>
        <el-divider />
        <h3>商品描述</h3>
        <p class="desc">{{ goods.description || '暂无描述' }}</p>
      </template>
      <el-empty v-else-if="!loading" description="商品不存在" />
    </el-card>

    <el-dialog v-model="buyVisible" title="确认购买" width="480px">
      <el-form label-width="90px">
        <el-form-item label="商品">{{ goods && goods.name }}</el-form-item>
        <el-form-item label="数量">{{ buyQty }} {{ goods && (goods.unit || '斤') }}</el-form-item>
        <el-form-item label="应付金额"><b class="total">¥ {{ subtotal }}</b></el-form-item>
        <el-form-item label="收货地址">
          <el-input v-model="buyAddress" type="textarea" :rows="2"
            placeholder="填写收货地址；留空则使用个人中心填写的区域" />
        </el-form-item>
      </el-form>
      <p class="muted">提交后直接生成一笔订单（状态：待付款），可在「我的订单」里点击「立即支付」完成付款。</p>
      <template #footer>
        <el-button @click="buyVisible = false">取消</el-button>
        <el-button type="danger" :loading="buying" @click="doBuy">提交订单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getGoods, updateGoodsStatus } from '../api/modules/goods.js'
import { cart as addCartApi, orders } from '../api/modules/order.js'
import { useUserStore } from '../store/user.js'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const id = route.params.id
const goods = ref(null)
const loading = ref(false)

const buyQty = ref(1)
const adding = ref(false), buying = ref(false)
const buyVisible = ref(false), buyAddress = ref('')

const canManage = computed(() => {
  if (!goods.value) return false
  return store.role === 9 || (store.role === 1 && Number(goods.value.sellerId) === Number(store.userId))
})
const isOwn = computed(() => goods.value && Number(goods.value.sellerId) === Number(store.userId))
const subtotal = computed(() => {
  if (!goods.value || goods.value.price == null) return '0.00'
  return (Number(goods.value.price) * buyQty.value).toFixed(2)
})

async function load() {
  loading.value = true
  try {
    const res = await getGoods(id)
    goods.value = res.data
  } catch (e) {
    goods.value = null
  } finally {
    loading.value = false
  }
}

function checkLogin() {
  if (store.token) return true
  ElMessage.warning('请先登录再购买')
  router.push('/login')
  return false
}

async function addToCart() {
  if (!checkLogin()) return
  adding.value = true
  try {
    await addCartApi({ goodsId: Number(id), quantity: buyQty.value })
    ElMessage.success('已加入购物车')
  } catch (e) { /* 统一错误提示 */ } finally { adding.value = false }
}

function openBuy() {
  if (!checkLogin()) return
  buyVisible.value = true
}

async function doBuy() {
  buying.value = true
  try {
    const res = await orders({ goodsId: Number(id), quantity: buyQty.value, address: buyAddress.value })
    const orderNo = res && res.data ? res.data.orderNo : ''
    ElMessage.success('下单成功' + (orderNo ? '，订单号 ' + orderNo : ''))
    buyVisible.value = false
    router.push('/order/list')
  } catch (e) { /* 统一错误提示 */ } finally { buying.value = false }
}

async function toggleStatus() {
  const next = goods.value.status === 1 ? 0 : 1
  try {
    const res = await updateGoodsStatus(id, { status: next })
    goods.value = res.data
    ElMessage.success(next === 1 ? '已上架' : '已下架')
  } catch (e) {
    // 统一错误提示
  }
}

onMounted(load)
</script>

<style scoped>
.page { padding: 20px; }
.title { margin: 0 0 12px; color: #26332d; }
.price { color: #c0392b; font-size: 26px; font-weight: 600; }
.price span { font-size: 13px; color: #8b978f; font-weight: 400; }
.cover-ph { height: 300px; display: flex; align-items: center; justify-content: center; background: #e8f1ea; color: #5b8a70; font-size: 22px; border-radius: 8px; }
.cover-img { width: 100%; height: auto; display: block; border-radius: 8px; overflow: hidden; background: #f7faf8; }
.cover-img :deep(img) { width: 100%; height: auto; object-fit: contain; display: block; }
.buy-box { margin-top: 16px; padding: 14px 16px; background: #f7faf8; border: 1px solid #e3ede7; border-radius: 8px; }
.buy-line { display: flex; align-items: center; gap: 14px; flex-wrap: wrap; }
.buy-label { font-size: 14px; color: #3c4a43; }
.buy-sum { margin-left: auto; font-size: 16px; font-weight: 600; color: #c0392b; }
.buy-btns { margin-top: 14px; display: flex; align-items: center; gap: 10px; flex-wrap: wrap; }
.muted { color: #7c8a83; font-size: 13px; }
.total { color: #c0392b; font-size: 17px; }
.actions { margin-top: 16px; }
.desc { color: #4a5a51; line-height: 1.8; white-space: pre-wrap; }
</style>
