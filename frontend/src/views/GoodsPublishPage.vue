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

        <el-form-item label="封面图片">
          <div class="cover-box">
            <div class="cover-preview" v-loading="uploadingCover" @click="pickCover"
                 @dragover.prevent @drop.prevent="onCoverDrop" title="点击选择图片，或直接把图片拖进来">
              <img v-if="form.imageUrl && !coverFailed" :src="fileUrl(form.imageUrl)" @error="coverFailed = true" />
              <div v-else class="cover-empty">
                <div class="plus">＋</div>
                <div>{{ form.imageUrl ? '图片无法预览' : '点击选图 / 拖入' }}</div>
              </div>
            </div>
            <div class="cover-ops">
              <div class="tip">点左侧方框、或把图片直接拖进去，选好后自动上传到本机，无需填网址。</div>
              <div class="tip">支持 JPG / PNG / WEBP / GIF，最大 10MB。</div>
              <el-button v-if="form.imageUrl" link type="danger" size="small" @click="clearCover" style="margin-top:6px">移除图片</el-button>
            </div>
          </div>
          <input ref="coverInput" type="file" accept="image/*" style="display: none" @change="onCoverChange" />
          <el-collapse style="margin-top:10px;max-width:640px">
            <el-collapse-item title="高级：手动填写图片地址（一般不用）" name="manual">
              <el-input v-model="form.imageUrl" size="small" placeholder="http://... 或 /api/files/..." @input="coverFailed = false" />
            </el-collapse-item>
          </el-collapse>
        </el-form-item>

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
import { uploadFile, fileUrl } from '../api/modules/upload.js'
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

const coverInput = ref(null)
const uploadingCover = ref(false)
const coverFailed = ref(false)

function reset() {
  Object.assign(form, blank())
  coverFailed.value = false
}

function pickCover() {
  if (coverInput.value) coverInput.value.click()
}

function onCoverChange(e) {
  const f = e.target.files && e.target.files[0]
  if (f) uploadCover(f)
  e.target.value = '' // 允许重复选同一个文件
}

function onCoverDrop(e) {
  const f = e.dataTransfer && e.dataTransfer.files && e.dataTransfer.files[0]
  if (f) uploadCover(f)
}

async function uploadCover(file) {
  if (!file.type || !file.type.startsWith('image/')) {
    ElMessage.warning('请选择图片文件')
    return
  }
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.warning('图片不能超过 10MB')
    return
  }
  uploadingCover.value = true
  try {
    const res = await uploadFile(file)
    form.imageUrl = res.data.url
    coverFailed.value = false
    ElMessage.success('封面已上传：' + res.data.fileName)
  } catch (e) { /* 统一错误提示 */ } finally {
    uploadingCover.value = false
  }
}

function clearCover() {
  form.imageUrl = ''
  coverFailed.value = false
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
.cover-box { display: flex; gap: 16px; align-items: flex-start; width: 100%; }
.cover-preview {
  width: 160px; height: 160px; flex: none; border: 1px dashed #b9cdc1; border-radius: 8px;
  background: #f7faf8; cursor: pointer; overflow: hidden;
  display: flex; align-items: center; justify-content: center;
}
.cover-preview:hover { border-color: #2e7d5b; }
.cover-preview img { width: 100%; height: 100%; object-fit: cover; }
.cover-empty { text-align: center; color: #7c8a83; font-size: 13px; line-height: 1.8; }
.plus { font-size: 34px; color: #5b8a70; line-height: 1.2; }
.cover-ops { flex: 1; min-width: 0; }
.tip { color: #7c8a83; font-size: 12px; line-height: 1.7; margin-top: 4px; }
</style>
