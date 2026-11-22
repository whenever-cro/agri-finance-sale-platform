<template>
  <div class="page">
    <el-button link type="primary" @click="router.push('/article')">← 返回知识中心</el-button>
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
      <el-empty v-else-if="!loading" description="文章不存在" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getKnowledge } from '../api/modules/knowledge.js'

const route = useRoute()
const router = useRouter()
const article = ref(null)
const loading = ref(false)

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

onMounted(load)
</script>

<style scoped>
.page { padding: 20px; }
.title { margin: 0 0 12px; color: #26332d; }
.meta { display: flex; align-items: center; gap: 18px; color: #8b978f; font-size: 13px; }
.content { color: #3b4a42; line-height: 2; white-space: pre-wrap; min-height: 120px; }
</style>
