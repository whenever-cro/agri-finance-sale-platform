<template>
  <div class="page">
    <el-card shadow="never">
      <template #header><b>农技专家</b></template>
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="按姓名 / 领域搜索" clearable style="width:220px" @keyup.enter="load(1)" />
        <el-input v-model="query.field" placeholder="擅长领域（精确）" clearable style="width:180px" @keyup.enter="load(1)" />
        <el-button @click="load(1)">查询</el-button>
      </div>

      <el-row :gutter="16" v-loading="loading">
        <el-col :span="8" v-for="e in list" :key="e.expertId" class="col">
          <el-card shadow="hover" class="expert-card">
            <div class="expert-head">
              <el-avatar :size="48" style="background:#2e7d5b;color:#fff">{{ e.name ? e.name.charAt(0) : '专' }}</el-avatar>
              <div class="expert-name">
                <b>{{ e.name }}</b>
                <p class="muted">{{ e.title || '农技专家' }}</p>
              </div>
            </div>
            <p class="muted">擅长领域：{{ e.field || '综合农技' }}</p>
            <p class="intro">{{ e.intro || '暂无简介' }}</p>
            <div class="expert-foot">
              <el-rate :model-value="Number(e.rating || 0)" disabled allow-half />
              <span class="muted">已解答 {{ e.answeredCount || 0 }} 问</span>
            </div>
            <div class="expert-btns">
              <el-button size="small" @click="detail(e.expertId)">查看详情</el-button>
              <el-button size="small" type="primary" @click="router.push('/appointment/book?expertId=' + e.expertId)">预约咨询</el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
      <el-empty v-if="!loading && !list.length" description="暂无专家数据" />
      <el-pagination v-if="total > 0" background layout="total, prev, pager, next" :total="total"
        :page-size="query.size" :current-page="query.page" style="margin-top:16px;justify-content:flex-end" @current-change="load" />
    </el-card>

    <el-drawer v-model="drawer" title="专家详情" size="42%">
      <template v-if="current">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="姓名">{{ current.name }}</el-descriptions-item>
          <el-descriptions-item label="职称">{{ current.title || '农技专家' }}</el-descriptions-item>
          <el-descriptions-item label="擅长领域">{{ current.field }}</el-descriptions-item>
          <el-descriptions-item label="评分">{{ current.rating }}</el-descriptions-item>
          <el-descriptions-item label="已解答">{{ current.answeredCount || 0 }} 问</el-descriptions-item>
          <el-descriptions-item label="累计预约">{{ current.bookingCount || 0 }} 次</el-descriptions-item>
          <el-descriptions-item label="简介" :span="2">{{ current.intro || '暂无简介' }}</el-descriptions-item>
        </el-descriptions>
        <h4>近期解答</h4>
        <el-table :data="current.recentQuestions || []" size="small">
          <el-table-column prop="title" label="问题" min-width="160" show-overflow-tooltip />
          <el-table-column label="状态" width="90">
            <template #default="s"><el-tag size="small" :type="s.row.status === 2 ? 'success' : s.row.status === 1 ? 'primary' : 'warning'">{{ s.row.status === 2 ? '已解决' : s.row.status === 1 ? '已回答' : '待回答' }}</el-tag></template>
          </el-table-column>
          <el-table-column prop="createTime" label="时间" width="170" />
        </el-table>
        <el-empty v-if="!(current.recentQuestions || []).length" description="暂无解答记录" :image-size="60" />
        <el-button type="primary" style="margin-top:20px" @click="router.push('/appointment/book?expertId=' + current.expertId)">预约该专家</el-button>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { listExpert, getExpert } from '../api/modules/expert.js'

const router = useRouter()
const query = reactive({ keyword: '', field: '', page: 1, size: 9 })
const list = ref([]), total = ref(0), loading = ref(false)
const drawer = ref(false), current = ref(null)

async function load(page) {
  query.page = page || 1
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.keyword) params.keyword = query.keyword
    if (query.field) params.field = query.field
    const res = await listExpert(params)
    list.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) { list.value = [] } finally { loading.value = false }
}

async function detail(id) {
  try {
    const res = await getExpert(id)
    current.value = res.data
    drawer.value = true
  } catch (e) { /* 统一错误提示 */ }
}

onMounted(() => load(1))
</script>

<style scoped>
.page { padding: 20px; }
.toolbar { display: flex; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; }
.col { margin-bottom: 16px; }
.muted { color: #7c8a83; font-size: 13px; }
.expert-card { height: 100%; }
.expert-head { display: flex; align-items: center; gap: 12px; margin-bottom: 12px; }
.expert-name b { font-size: 16px; color: #26332d; }
.expert-name p { margin: 4px 0 0; }
.intro { color: #5d6b64; font-size: 13px; line-height: 1.7; min-height: 44px; }
.expert-foot { display: flex; align-items: center; justify-content: space-between; margin: 12px 0; }
.expert-btns { display: flex; gap: 8px; }
h4 { margin: 20px 0 12px; color: #26332d; }
</style>
