<template>
  <div class="page">
    <div class="topbar">
      <el-button link type="primary" @click="router.push('/article')">← 返回知识中心</el-button>
      <div v-if="article && canManage" class="actions">
        <el-button size="small" @click="openEdit">编辑</el-button>
        <el-button size="small" type="warning" @click="toggleStatus">下架</el-button>
        <el-button size="small" type="danger" @click="remove">删除</el-button>
      </div>
    </div>
    <el-card v-loading="loading" shadow="never" style="margin-top: 12px">
      <template v-if="article">
        <h2 class="title">{{ article.title }}</h2>
        <div class="meta">
          <el-tag size="small">{{ article.category }}</el-tag>
          <span>发布时间：{{ article.publishTime || '-' }}</span>
          <span>阅读量：{{ article.viewCount || 0 }}</span>
        </div>
        <el-divider />
        <div class="content">{{ article.content }}</div>
      </template>
      <el-empty v-else-if="!loading" description="文章不存在或已下架" />
    </el-card>

    <el-dialog v-model="editVisible" title="编辑文章" width="560px">
      <el-form :model="editForm" label-width="70px">
        <el-form-item label="标题"><el-input v-model="editForm.title" maxlength="100" show-word-limit /></el-form-item>
        <el-form-item label="分类"><el-input v-model="editForm.category" maxlength="32" /></el-form-item>
        <el-form-item label="正文"><el-input v-model="editForm.content" type="textarea" :rows="8" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getKnowledge, updateKnowledge, updateKnowledgeStatus, deleteKnowledge } from '../api/modules/knowledge.js'
import { useUserStore } from '../store/user.js'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const article = ref(null)
const loading = ref(false)
const editVisible = ref(false)
const saving = ref(false)
const editForm = reactive({ title: '', category: '', content: '' })

const canManage = computed(() => {
  const a = article.value
  if (!a) return false
  return userStore.role === 9 || a.authorId === userStore.userId
})

async function load() {
  loading.value = true
  try {
    const res = await getKnowledge(route.params.id)
    article.value = res.data
  } catch (e) {
    article.value = null
  } finally {
    loading.value = false
  }
}

function openEdit() {
  const a = article.value || {}
  editForm.title = a.title || ''
  editForm.category = a.category || ''
  editForm.content = a.content || ''
  editVisible.value = true
}

async function saveEdit() {
  if (!editForm.title.trim() || !editForm.category.trim() || !editForm.content.trim()) {
    ElMessage.warning('标题、分类与正文均不能为空')
    return
  }
  saving.value = true
  try {
    await updateKnowledge(route.params.id, {
      title: editForm.title.trim(),
      category: editForm.category.trim(),
      content: editForm.content
    })
    ElMessage.success('文章已更新')
    editVisible.value = false
    load()
  } catch (e) { /* 统一错误提示 */ } finally { saving.value = false }
}

async function toggleStatus() {
  try {
    await ElMessageBox.confirm('下架后该文章将不再对外展示，确认下架吗？', '提示', { type: 'warning' })
    await updateKnowledgeStatus(route.params.id, { status: 2 })
    ElMessage.success('文章已下架')
    router.push('/article')
  } catch (e) { /* 取消或统一错误提示 */ }
}

async function remove() {
  try {
    await ElMessageBox.confirm('删除后不可恢复，确认删除该文章吗？', '提示', { type: 'warning' })
    await deleteKnowledge(route.params.id)
    ElMessage.success('文章已删除')
    router.push('/article')
  } catch (e) { /* 取消或统一错误提示 */ }
}

onMounted(load)
</script>

<style scoped>
.page { padding: 20px; }
.topbar { display: flex; justify-content: space-between; align-items: center; }
.actions { display: flex; gap: 8px; }
.title { margin: 0 0 12px; color: #26332d; }
.meta { display: flex; align-items: center; gap: 18px; color: #8b978f; font-size: 13px; }
.content { color: #3b4a42; line-height: 2; white-space: pre-wrap; min-height: 120px; }
</style>
