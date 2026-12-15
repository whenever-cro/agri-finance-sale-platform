<template>
  <div class="page">
    <el-card v-if="notices.length" class="notice-card" shadow="never">
      <div class="notice-head">平台公告</div>
      <div v-for="n in notices" :key="n.noticeId" class="notice-item">
        <b>{{ n.title }}</b><span>{{ n.content }}</span>
      </div>
    </el-card>

    <el-card shadow="never">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="搜索商品 / 产地 / 描述" clearable style="width: 260px" @keyup.enter="load(1)" />
        <el-select v-model="query.category" placeholder="全部品类" clearable style="width: 140px">
          <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
        </el-select>
        <el-select v-model="query.sort" style="width: 160px">
          <el-option label="最新发布" value="newest" />
          <el-option label="销量优先" value="sales" />
          <el-option label="价格从低到高" value="price_asc" />
          <el-option label="价格从高到低" value="price_desc" />
        </el-select>
        <el-button type="primary" @click="load(1)">搜索</el-button>
        <el-button v-if="store.role === 1" type="success" @click="router.push('/product/publish')">发布商品</el-button>
      </div>

      <div v-loading="loading" class="goods-grid">
        <el-row :gutter="16">
          <el-col v-for="g in list" :key="g.goodsId" :xs="24" :sm="12" :md="8" :lg="6">
            <el-card class="goods-card" shadow="hover" @click="router.push('/product/' + g.goodsId)">
              <div class="cover">
                <el-image v-if="g.coverUrl" :src="g.coverUrl" fit="contain" class="cover-img" />
                <div v-else class="cover-ph">{{ g.category || '农产品' }}</div>
              </div>
              <div class="g-name">{{ g.name }}</div>
              <div class="g-meta">{{ g.region || '产地待补充' }} · 销量 {{ g.sales || 0 }} · 库存 {{ g.stock }}</div>
              <div class="g-bottom">
                <div class="g-price">¥ {{ g.price }} <span>/ {{ g.unit || '斤' }}</span></div>
                <el-button v-if="g.status !== 0" size="small" type="primary" plain @click.stop="quickAdd(g)">加入购物车</el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <el-empty v-if="!loading && !list.length" description="暂无商品，去发布第一件吧" />
      </div>

      <el-pagination
        v-if="total > 0"
        background layout="total, prev, pager, next"
        :total="total" :page-size="query.size" :current-page="query.page"
        style="margin-top: 16px; justify-content: flex-end"
        @current-change="load" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { listGoods } from '../api/modules/goods.js'
import { listNotice } from '../api/modules/notice.js'
import { cart as addCartApi } from '../api/modules/order.js'
import { useUserStore } from '../store/user.js'

const router = useRouter()
const store = useUserStore()
const categories = ['粮食', '蔬菜', '水果', '畜禽', '水产', '其他']
const query = reactive({ keyword: '', category: '', sort: 'newest', page: 1, size: 8 })
const list = ref([])
const total = ref(0)
const loading = ref(false)
const notices = ref([])

async function load(page) {
  query.page = page || 1
  loading.value = true
  try {
    const params = { page: query.page, size: query.size, sort: query.sort }
    if (query.keyword) params.keyword = query.keyword
    if (query.category) params.category = query.category
    const res = await listGoods(params)
    list.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    list.value = []
  } finally {
    loading.value = false
  }
}

async function quickAdd(g) {
  if (!store.token) {
    ElMessage.warning('请先登录再购买')
    router.push('/login')
    return
  }
  try {
    await addCartApi({ goodsId: g.goodsId, quantity: 1 })
    ElMessage.success('已加入购物车：' + g.name)
  } catch (e) { /* 统一错误提示 */ }
}

async function loadNotices() {
  try {
    const res = await listNotice({ page: 1, size: 3 })
    notices.value = res.data.list || []
  } catch (e) {
    notices.value = []
  }
}

onMounted(() => {
  load(1)
  loadNotices()
})
</script>

<style scoped>
.page { padding: 20px; }
.notice-card { margin-bottom: 16px; background: #f4faf6; }
.notice-head { font-weight: 600; color: var(--rxt-primary); margin-bottom: 8px; }
.notice-item { font-size: 13px; color: #4a5a51; line-height: 1.9; }
.notice-item span { margin-left: 10px; color: #7c8a83; }
.toolbar { display: flex; gap: 10px; flex-wrap: wrap; margin-bottom: 18px; }
.goods-grid { min-height: 180px; }
.goods-card { margin-bottom: 16px; cursor: pointer; }
.cover { border-radius: 6px; overflow: hidden; margin-bottom: 10px; }
.cover-img { width: 100%; height: auto; display: block; background: #f7faf8; }
.cover-img :deep(img) { width: 100%; height: auto; object-fit: contain; display: block; }
.cover-ph { height: 150px; display: flex; align-items: center; justify-content: center; background: #e8f1ea; color: #5b8a70; font-size: 18px; }
.g-name { font-size: 15px; font-weight: 600; color: #26332d; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.g-meta { font-size: 12px; color: #8b978f; margin: 6px 0; }
.g-bottom { display: flex; align-items: center; justify-content: space-between; gap: 8px; }
.g-price { color: #c0392b; font-size: 18px; font-weight: 600; }
.g-price span { font-size: 12px; color: #8b978f; font-weight: 400; }
</style>
