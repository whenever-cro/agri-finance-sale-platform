<template>
  <div class="page">
    <el-card shadow="never">
      <template #header>
        <div class="head">
          <b>专家问答</b>
          <el-button type="primary" size="small" @click="askVisible = true">+ 我要提问</el-button>
        </div>
      </template>
      <div class="toolbar">
        <el-radio-group v-model="tab" @change="changeTab">
          <el-radio-button label="all">全部问答</el-radio-button>
          <el-radio-button label="my">我的提问</el-radio-button>
        </el-radio-group>
        <el-input v-model="query.keyword" placeholder="按标题 / 内容搜索" clearable style="width:220px" @keyup.enter="load(1)" />
        <el-button @click="load(1)">查询</el-button>
      </div>

      <el-table :data="list" v-loading="loading">
        <el-table-column prop="questionId" label="ID" width="70" />
        <el-table-column prop="title" label="问题标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="askerName" label="提问人" width="120" />
        <el-table-column label="指定专家" width="120"><template #default="s">{{ s.row.expertName || '未指定' }}</template></el-table-column>
        <el-table-column prop="answerCount" label="回复数" width="90" />
        <el-table-column label="状态" width="100">
          <template #default="s"><el-tag :type="s.row.status === 2 ? 'success' : s.row.status === 1 ? 'primary' : 'warning'">{{ s.row.statusText }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="createTime" label="提问时间" width="180" />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="s"><el-button link type="primary" @click="openDetail(s.row.questionId)">查看 / 回复</el-button></template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && !list.length" description="暂无问答" />
      <el-pagination v-if="total > 0" background layout="total, prev, pager, next" :total="total"
        :page-size="query.size" :current-page="query.page" style="margin-top:16px;justify-content:flex-end" @current-change="load" />
    </el-card>

    <el-dialog v-model="askVisible" title="发起提问" width="560px">
      <el-form :model="askForm" label-width="90px">
        <el-form-item label="问题标题"><el-input v-model="askForm.title" placeholder="一句话概括问题" /></el-form-item>
        <el-form-item label="问题描述"><el-input v-model="askForm.content" type="textarea" :rows="4" placeholder="描述作物症状、发生时间、已采取的措施等" /></el-form-item>
        <el-form-item label="附图地址"><el-input v-model="askForm.imageUrl" placeholder="可选，填写图片 URL" /></el-form-item>
        <el-form-item label="指定专家">
          <el-select v-model="askForm.expertId" clearable placeholder="可选，不指定则由专家自由回复" style="width:100%">
            <el-option v-for="e in experts" :key="e.expertId" :label="e.name + ' · ' + e.field" :value="e.expertId" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="askVisible = false">取消</el-button>
        <el-button type="primary" :loading="asking" @click="doAsk">提交问题</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="detailVisible" title="问题详情" size="52%">
      <template v-if="current">
        <h3>{{ current.title }}</h3>
        <p class="muted">{{ current.askerName }} · {{ current.createTime }} · {{ current.statusText }}</p>
        <el-card shadow="never" class="mb"><div class="content">{{ current.content }}</div></el-card>

        <h4>回复（{{ (current.answers || []).length }}）</h4>
        <el-timeline v-if="(current.answers || []).length">
          <el-timeline-item v-for="a in current.answers" :key="a.answerId"
            :timestamp="a.createTime" :type="a.isExpert ? 'success' : 'info'">
            <b>{{ a.responderName }}</b>
            <el-tag v-if="a.isExpert" size="small" type="success" style="margin-left:8px">专家</el-tag>
            <p class="answer">{{ a.content }}</p>
          </el-timeline-item>
        </el-timeline>
        <el-empty v-else description="暂无回复" :image-size="60" />

        <div class="reply">
          <el-input v-model="replyText" type="textarea" :rows="3" placeholder="专家回复 / 提问人追问内容" />
          <p class="muted" style="margin:8px 0">提示：回复仅专家或提问人可提交；追问仅提问人可提交。</p>
          <el-button type="primary" :loading="replying" @click="doReply(false)">发表回复</el-button>
          <el-button :loading="replying" @click="doReply(true)">追问</el-button>
          <el-button v-if="canResolve" type="success" plain @click="doResolve">标记已解决</el-button>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { question, listQuestion, listQuestionMy, getQuestion, answer, createFollowup, resolveQuestion } from '../api/modules/question.js'
import { listExpert } from '../api/modules/expert.js'
import { useUserStore } from '../store/user.js'

const userStore = useUserStore()

const tab = ref('all')
const query = reactive({ keyword: '', page: 1, size: 10 })
const list = ref([]), total = ref(0), loading = ref(false)

const askVisible = ref(false), asking = ref(false), experts = ref([])
const askForm = reactive({ title: '', content: '', imageUrl: '', expertId: null })

const detailVisible = ref(false), current = ref(null), replyText = ref(''), replying = ref(false)

async function load(page) {
  query.page = page || 1
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.keyword && tab.value === 'all') params.keyword = query.keyword
    const res = tab.value === 'my' ? await listQuestionMy(params) : await listQuestion(params)
    list.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) { list.value = [] } finally { loading.value = false }
}

function changeTab() { query.page = 1; load(1) }

async function loadExperts() {
  try {
    const res = await listExpert({ size: 100 })
    experts.value = res.data.list || []
  } catch (e) { experts.value = [] }
}

async function doAsk() {
  asking.value = true
  try {
    const data = { title: askForm.title, content: askForm.content }
    if (askForm.imageUrl) data.imageUrl = askForm.imageUrl
    if (askForm.expertId) data.expertId = askForm.expertId
    await question(data)
    ElMessage.success('提问已发布')
    askVisible.value = false
    askForm.title = ''; askForm.content = ''; askForm.imageUrl = ''; askForm.expertId = null
    load(1)
  } catch (e) { /* 统一错误提示 */ } finally { asking.value = false }
}

async function openDetail(id) {
  try {
    const res = await getQuestion(id)
    current.value = res.data
    replyText.value = ''
    detailVisible.value = true
  } catch (e) { /* 统一错误提示 */ }
}

async function doReply(followup) {
  if (!replyText.value.trim()) {
    ElMessage.warning('请先填写内容')
    return
  }
  replying.value = true
  try {
    if (followup) await createFollowup(current.value.questionId, { content: replyText.value })
    else await answer(current.value.questionId, { content: replyText.value })
    ElMessage.success(followup ? '追问已提交' : '回复已发表')
    replyText.value = ''
    await openDetail(current.value.questionId)
    load()
  } catch (e) { /* 统一错误提示 */ } finally { replying.value = false }
}

const canResolve = computed(() => {
  const q = current.value
  if (!q || q.status !== 1) return false
  return userStore.role === 9 || q.askerId === userStore.userId
})

async function doResolve() {
  try {
    await ElMessageBox.confirm('确认将该问题标记为已解决吗？', '提示', { type: 'warning' })
    const res = await resolveQuestion(current.value.questionId)
    ElMessage.success((res.data && res.data.message) || '问题已结贴')
    await openDetail(current.value.questionId)
    load()
  } catch (e) { /* 取消或统一错误提示 */ }
}

onMounted(() => { load(1); loadExperts() })</script>

<style scoped>
.page { padding: 20px; }
.head { display: flex; justify-content: space-between; align-items: center; }
.toolbar { display: flex; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; }
.mb { margin-bottom: 16px; }
h3 { margin: 0 0 8px; color: #26332d; }
h4 { margin: 20px 0 12px; color: #26332d; }
.muted { color: #7c8a83; font-size: 13px; line-height: 1.7; }
.content { white-space: pre-wrap; line-height: 1.8; color: #33443b; }
.answer { white-space: pre-wrap; line-height: 1.7; margin: 6px 0 0; color: #33443b; }
.reply { margin-top: 24px; padding-top: 16px; border-top: 1px solid #e6ebe8; }
</style>
