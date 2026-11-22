<template>
  <div class="page">
    <el-card shadow="never">
      <template #header>
        <div class="card-head">
          <b>{{ isEdit ? '编辑商品' : '发布商品' }}</b>
          <el-button link type="primary" @click="router.push('/mall')">返回商城</el-button>
        </div>
      </template>
      <el-alert v-if="store.role !== 1 && store.role !== 9" type="warning" :closable="false" show-icon
        title="仅农户角色可发布商品" description="请到个人中心查看当前角色，或使用农户账号登录。" style="margin-bottom: 16px" />
      <el-form :model="form" label-width="100px" style="max-width: 680px" v-loading="loading">
        <el-form-item label="商品名称" required><el-input v-model="form.name" placeholder="如：灵川新鲜马蹄" /></el-form-item>
        <el-form-item label="品类" required>
          <el-select v-model="form.category" placeholder="选择品类" style="width: 100%">
            <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
          </el-select>
        </el-form-item>
        <el-form-item label="单价（元）" required><el-input-number v-model="form.price" :min="0.01" :precision="2" style="width: 200px" /></el-form-item>
        <el-form-item label="库存" required><el-input-number v-model="form.stock" :min="0" style="width: 200px" /></el-form-item>
        <el-form-item label="计量单位"><el-input v-model="form.unit" placeholder="如：斤 / 公斤 / 箱" style="width: 200px" /></el-form-item>
        <el-form-item label="产地"><el-input v-model="form.region" placeholder="如：桂林灵川县大圩镇" /></el-form-item>
        <el-form-item label="封面图片 URL"><el-input v-model="form.imageUrl" placeholder="可选，填写图片地址" /></el-form-item>
        <el-form-item label="商品描述"><el-input v-model="form.description" type="textarea" :rows="4" placeholder="介绍产地、品质、发货方式等" /></el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="submit">{{ isEdit ? '保存修改' : '立即发布' }}</el-button>
          <el-button @click="reset" v-if="!isEdit">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { goods as publishGoods, updateGoods, getGoods } from '../api/modules/goods.js'
import { useUserStore } from '../store/user.js'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const editId = route.query.id
const isEdit = computed(() => !!editId)
const categories = ['粮食', '蔬菜', '水果', '畜禽', '水产', '其他']
const loading = ref(false)
const saving = ref(false)
const blank = () => ({ name: '', category: '', price: 1, stock: 10, unit: '斤', region: '', imageUrl: '', description: '' })
const form = reactive(blank())

function reset() {
  Object.assign(form, blank())
}

async function loadForEdit() {
  if (!editId) return
  loading.value = true
  try {
    const res = await getGoods(editId)
    const g = res.data
    Object.assign(form, {
      name: g.name || '', category: g.category || '', price: Number(g.price) || 1,
      stock: g.stock || 0, unit: g.unit || '斤', region: g.region || '',
      imageUrl: g.coverUrl || '', description: g.description || ''
    })
  } catch (e) {
    // 统一错误提示
  } finally {
    loading.value = false
  }
}

async function submit() {
  if (!form.name || !form.category) {
    ElMessage.warning('请填写商品名称和品类')
    return
  }
  saving.value = true
  try {
    const res = isEdit.value
      ? await updateGoods(editId, { ...form })
      : await publishGoods({ ...form })
    const gid = res.data.goodsId || editId
    ElMessage.success(isEdit.value ? '商品已更新' : '商品发布成功')
    router.push('/product/' + gid)
  } catch (e) {
    // 统一错误提示
  } finally {
    saving.value = false
  }
}

onMounted(loadForEdit)
</script>

<style scoped>
.page { padding: 20px; }
.card-head { display: flex; align-items: center; justify-content: space-between; font-size: 16px; }
</style>
