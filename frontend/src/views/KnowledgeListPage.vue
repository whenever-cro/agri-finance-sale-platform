<template>
  <div class="page">
    <el-card shadow="never">
      <template #header><b>农技知识中心</b></template>
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="搜索文章标题 / 内容" clearable style="width: 260px" @keyup.enter="load(1)" />
        <el-radio-group v-model="query.category" @change="load(1)">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button v-for="c in categories" :key="c" :label="c">{{ c }}</el-radio-button>
        </el-radio-group>
        <el-button type="primary" @click="load(1)">搜索</el-button>
      </div>
      <el-table :data="list" v-loading="loading" style="width: 100%" @row-click="goDetail">
        <el-table-column prop="title" label="文章标题" min-width="220" />
        <el-table-column prop="category" label="分类" width="140" />
        <el-table-column prop="viewCount" label="阅读量" width="100" />
        <el-table-column prop="publishTime" label="发布时间" width="200" />
      </el-table>
      <el-empty v-if="!loading && !list.length" description="暂无文章" />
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
import { listKnowledge, listKnowledgeCategories } from '../api/modules/knowledge.js'

const router = useRouter()
const query = reactive({ keyword: '', category: '', page: 1, size: 10 })
const categories = ref([])
const list = ref([])
const total = ref(0)
const loading = ref(false)

function goDetail(row) {
  router.push('/article/' + row.articleId)
}

async function load(page) {
  query.page = page || 1
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.keyword) params.keyword = query.keyword
    if (query.category) params.category = query.category
    const res = await listKnowledge(params)
    list.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    list.value = []
  } finally {
    loading.value = false
  }
}

async function loadCategories() {
  try {
    const res = await listKnowledgeCategories()
    categories.value = Array.isArray(res.data) ? res.data : []
  } catch (e) {
    categories.value = []
  }
}

onMounted(() => {
  load(1)
  loadCategories()
})
</script>

<style scoped>
.page { padding: 20px; }
.toolbar { display: flex; gap: 12px; flex-wrap: wrap; align-items: center; margin-bottom: 16px; }
</style>
