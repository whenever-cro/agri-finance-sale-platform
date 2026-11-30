<template>
  <div class="page">
    <el-card shadow="never">
      <template #header>
        <div class="head">
          <b>我的购物车</b>
          <el-button type="primary" size="small" @click="router.push('/mall')">继续逛商城</el-button>
        </div>
      </template>

      <el-table :data="list" v-loading="loading">
        <el-table-column prop="name" label="商品" min-width="160" />
        <el-table-column label="单价" width="120"><template #default="s">¥ {{ s.row.price }}</template></el-table-column>
        <el-table-column label="数量" width="180">
          <template #default="s">
            <el-input-number v-model="s.row.quantity" :min="1" :max="s.row.stock || 999" size="small" @change="updateQty(s.row)" />
          </template>
        </el-table-column>
        <el-table-column label="小计" width="130"><template #default="s">¥ {{ s.row.subtotal }}</template></el-table-column>
        <el-table-column prop="stock" label="库存" width="90" />
        <el-table-column prop="unit" label="单位" width="90" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="s">
            <el-button link type="danger" @click="remove(s.row)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && !list.length" description="购物车还是空的">
        <el-button type="primary" @click="router.push('/mall')">去商城挑选</el-button>
      </el-empty>

      <div class="checkout" v-if="list.length">
        <span class="muted">共 {{ list.length }} 件商品</span>
        <b class="total">合计：¥ {{ totalAmount }}</b>
        <el-button type="primary" :disabled="!list.length" @click="checkoutVisible = true">去结算</el-button>
      </div>
    </el-card>

    <el-dialog v-model="checkoutVisible" title="确认下单" width="480px">
      <el-form :model="checkoutForm" label-width="90px">
        <el-form-item label="收货地址">
          <el-input v-model="checkoutForm.address" type="textarea" :rows="2"
            placeholder="填写收货地址；留空则使用个人中心填写的区域" />
        </el-form-item>
      </el-form>
      <p class="muted">将按购物车中的全部商品生成一笔订单，并自动扣减对应库存。</p>
      <template #footer>
        <el-button @click="checkoutVisible = false">取消</el-button>
        <el-button type="primary" :loading="ordering" @click="doCheckout">提交订单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listCart, deleteCart, cart, orders } from '../api/modules/order.js'

const router = useRouter()
const list = ref([]), totalAmount = ref(0), loading = ref(false)
const checkoutVisible = ref(false), ordering = ref(false)
const checkoutForm = reactive({ address: '' })

async function load() {
  loading.value = true
  try {
    const res = await listCart()
    list.value = res.data.list || []
    totalAmount.value = res.data.totalAmount || 0
  } catch (e) { list.value = [] } finally { loading.value = false }
}

async function updateQty(row) {
  try {
    await deleteCart(row.cartId)
    await cart({ goodsId: row.goodsId, quantity: row.quantity })
    ElMessage.success('数量已更新')
  } catch (e) { /* 统一错误提示 */ }
  await load()
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定移除「${row.name}」吗？`, '提示', { type: 'warning' })
    await deleteCart(row.cartId)
    ElMessage.success('已移出购物车')
    await load()
  } catch (e) { /* 取消或统一错误提示 */ }
}

async function doCheckout() {
  ordering.value = true
  try {
    const res = await orders({ address: checkoutForm.address })
    ElMessage.success('下单成功，订单号 ' + res.data.orderNo)
    checkoutVisible.value = false
    router.push('/order/list')
  } catch (e) { /* 统一错误提示 */ } finally { ordering.value = false }
}

onMounted(load)
</script>

<style scoped>
.page { padding: 20px; }
.head { display: flex; justify-content: space-between; align-items: center; }
.muted { color: #7c8a83; font-size: 13px; line-height: 1.7; }
.checkout { display: flex; align-items: center; justify-content: flex-end; gap: 20px; margin-top: 20px; padding-top: 16px; border-top: 1px solid #e6ebe8; }
.total { font-size: 18px; color: #c0392b; }
</style>
