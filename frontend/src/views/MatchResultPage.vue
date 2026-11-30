<template>
  <div class="page">
    <el-card shadow="never">
      <template #header>
        <div class="card-head">
          <b>联合贷款匹配</b>
          <el-button link type="primary" @click="router.push('/loan/my')">我的申请</el-button>
        </div>
      </template>

      <el-alert type="info" :closable="false" show-icon style="margin-bottom:16px"
        title="流程：选择一笔融资申请 → 发起授信评估 → 查询候选 → 确认组建联合组 → 刷新匹配结果"
        description="从左侧菜单直接进来时会自动选中你的一笔申请，不需要手填编号。" />

      <el-form inline :model="q" style="margin-bottom:16px">
        <el-form-item label="融资申请">
          <el-select v-model="q.applyId" placeholder="选择我的融资申请" style="width:360px"
                     :loading="loadingApplies" @change="onApplyChange">
            <el-option v-for="a in applies" :key="a.applyId" :value="a.applyId" :label="optionLabel(a)" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button @click="loadRecommend" :disabled="!q.applyId">查询候选</el-button>
          <el-button type="primary" @click="doEvaluate" :disabled="!q.applyId">发起授信评估</el-button>
          <el-button @click="loadApplies" :loading="loadingApplies">刷新申请列表</el-button>
        </el-form-item>
      </el-form>

      <el-alert v-if="!loadingApplies && !q.applyId" type="warning" :closable="false" show-icon
        title="还没有可用的融资申请"
        description="请先到「融资申请」提交一笔申请，再回到这里进行授信评估与匹配。" />
      <el-alert v-else-if="msg" :title="msg" type="info" :closable="false" show-icon style="margin-bottom:16px" />

      <template v-if="q.applyId && recommend">
        <el-descriptions :column="3" border style="margin-bottom:16px">
          <el-descriptions-item label="所属区域">{{ recommend.region || '未分区' }}</el-descriptions-item>
          <el-descriptions-item label="候选申请数">{{ recommend.candidateCount }}</el-descriptions-item>
          <el-descriptions-item label="组合目标额度">¥ {{ recommend.targetAmount }}</el-descriptions-item>
        </el-descriptions>
        <h4>同区域待匹配申请</h4>
        <el-table :data="recommend.candidates || []" size="small" empty-text="暂无其他待匹配申请，可直接组建联合组">
          <el-table-column prop="applyId" label="申请ID" width="90" />
          <el-table-column prop="farmerName" label="农户" />
          <el-table-column prop="region" label="区域" />
          <el-table-column prop="amount" label="金额" />
          <el-table-column prop="creditScore" label="信用分" />
          <el-table-column prop="purpose" label="用途" show-overflow-tooltip />
        </el-table>
        <div style="margin-top:16px">
          <el-button type="primary" @click="confirmGroup" :disabled="!q.applyId">确认组建联合组并送审</el-button>
        </div>
      </template>

      <el-divider />
      <h4>匹配结果</h4>
      <el-button @click="loadResult" :disabled="!q.applyId" style="margin-bottom:12px">刷新结果</el-button>
      <template v-if="result && result.matched">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="联合组">{{ result.group.groupName }}</el-descriptions-item>
          <el-descriptions-item label="成员数">{{ result.group.memberCount }}</el-descriptions-item>
          <el-descriptions-item label="组合授信">¥ {{ result.group.totalLimit }}</el-descriptions-item>
        </el-descriptions>
        <el-table :data="result.members || []" size="small" style="margin-top:12px">
          <el-table-column prop="farmerName" label="成员" />
          <el-table-column prop="applyId" label="申请ID" />
          <el-table-column prop="memberLimit" label="个人额度" />
          <el-table-column prop="joinTime" label="加入时间" />
        </el-table>
      </template>
      <el-empty v-else :description="result && result.message ? result.message : '尚未加入联合组'" :image-size="70" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { evaluate, getMatchRecommend, confirm, getMatchResult } from '../api/modules/match.js'
import { listFinanceList } from '../api/modules/finance.js'

const route = useRoute()
const router = useRouter()
const statusText = s => (['待评估', '待匹配', '待审核', '已通过', '已驳回', '已放款', '已撤回', '已结清'][s] || '未知状态')
const optionLabel = a => `#${a.applyId} · ${a.purpose || '未填用途'} · ¥${a.amount} · ${a.statusText || statusText(a.status)}`

const applies = ref([])
const loadingApplies = ref(false)
const q = reactive({ applyId: null })
const recommend = ref(null), result = ref(null), msg = ref('')

async function loadApplies() {
  loadingApplies.value = true
  try {
    const res = await listFinanceList({ page: 1, size: 50 })
    applies.value = res.data.list || []
    const ids = applies.value.map(a => Number(a.applyId))
    if (!q.applyId || !ids.includes(Number(q.applyId))) {
      // 优先挑还能评估的申请（待评估 / 待匹配），否则取列表里最新的一笔
      const pick = applies.value.find(a => Number(a.status) <= 1) || applies.value[0]
      q.applyId = pick ? Number(pick.applyId) : null
    }
  } catch (e) {
    applies.value = []
  } finally {
    loadingApplies.value = false
  }
  await refreshAll()
}

async function refreshAll() {
  recommend.value = null
  result.value = null
  msg.value = ''
  // 关键：没有有效申请 ID 时不要打匹配接口，否则后端 requireApply 会抛「融资申请不存在」
  if (!q.applyId) return
  await Promise.all([loadRecommend(), loadResult()])
}

function onApplyChange() { refreshAll() }

async function doEvaluate() {
  if (!q.applyId) return
  try {
    const res = await evaluate(q.applyId, {})
    ElMessage.success('评估完成，信用分 ' + (res.data.creditScore ?? '-'))
    await loadApplies() // 刷新状态文案，并重新拉候选与结果
  } catch (e) { /* 统一提示 */ }
}

async function loadRecommend() {
  if (!q.applyId) return
  try {
    const res = await getMatchRecommend(q.applyId)
    recommend.value = res.data
    msg.value = res.data.message
  } catch (e) { recommend.value = null }
}

async function confirmGroup() {
  if (!q.applyId) return
  const cur = applies.value.find(a => Number(a.applyId) === Number(q.applyId))
  if (cur && Number(cur.status) >= 2) {
    ElMessage.warning('该申请已送审，无需重复组建；点「刷新结果」查看匹配结果')
    return
  }
  try {
    const res = await confirm(0, { applyId: q.applyId })
    ElMessage.success('联合组已确认，申请已送审')
    result.value = res.data
    await loadApplies()
  } catch (e) { /* 统一提示 */ }
}

async function loadResult() {
  if (!q.applyId) return
  try {
    const res = await getMatchResult(q.applyId)
    result.value = res.data
  } catch (e) { result.value = null }
}

// 组件复用：已在本页时，从「我的申请」再点「匹配」带新 applyId 进来也要生效
watch(() => route.query.applyId, async v => {
  const n = Number(v)
  if (n) q.applyId = n
  await loadApplies()
})

onMounted(async () => {
  const n = Number(route.query.applyId)
  if (n) q.applyId = n
  await loadApplies()
})
</script>

<style scoped>
.page { padding: 20px; }
.card-head { display: flex; align-items: center; justify-content: space-between; font-size: 16px; }
h4 { margin: 16px 0 10px; color: #26332d; }
</style>
