<template>
  <div class="page">
    <el-button link type="primary" @click="router.push('/mall')">← 返回商城</el-button>
    <el-card v-loading="loading" shadow="never" style="margin-top: 12px">
      <template v-if="goods">
        <el-row :gutter="24">
          <el-col :span="10">
            <el-image v-if="goods.coverUrl" :src="goods.coverUrl" fit="cover" style="width: 100%; height: 300px; border-radius: 8px" />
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
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getGoods, updateGoodsStatus } from '../api/modules/goods.js'
import { useUserStore } from '../store/user.js'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const id = route.params.id
const goods = ref(null)
const loading = ref(false)

const canManage = computed(() => {
  if (!goods.value) return false
  return store.role === 9 || (store.role === 1 && Number(goods.value.sellerId) === Number(store.userId))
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
.actions { margin-top: 16px; }
.desc { color: #4a5a51; line-height: 1.8; white-space: pre-wrap; }
</style>
