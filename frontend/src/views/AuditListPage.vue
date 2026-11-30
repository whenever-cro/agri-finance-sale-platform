<template>
  <div class="page">
    <el-card shadow="never">
      <template #header><b>融资审核 · 待审列表</b></template>
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="applyId" label="编号" width="90" />
        <el-table-column prop="farmerName" label="申请农户" width="130" />
        <el-table-column prop="region" label="区域" width="160" />
        <el-table-column prop="purpose" label="用途" min-width="180" show-overflow-tooltip />
        <el-table-column prop="amount" label="金额" width="120"><template #default="s">¥ {{ s.row.amount }}</template></el-table-column>
        <el-table-column prop="creditScore" label="信用分" width="100" />
        <el-table-column prop="creditLimit" label="授信额度" width="130" />
        <el-table-column prop="statusText" label="状态" width="110" />
        <el-table-column prop="submitTime" label="提交时间" width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="s"><el-button link type="primary" @click="router.push('/loan/audit/' + s.row.applyId)">审核</el-button></template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && !list.length" description="暂无待审申请" />
      <el-pagination v-if="total > 0" background layout="total, prev, pager, next" :total="total"
        :page-size="query.size" :current-page="query.page" style="margin-top:16px;justify-content:flex-end" @current-change="load" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { listAuditPending } from '../api/modules/audit.js'

const router = useRouter()
const query = reactive({ page: 1, size: 10 })
const list = ref([]), total = ref(0), loading = ref(false)

async function load(page) {
  query.page = page || 1
  loading.value = true
  try {
    const res = await listAuditPending({ page: query.page, size: query.size })
    list.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) { list.value = [] } finally { loading.value = false }
}
onMounted(() => load(1))
</script>

<style scoped>.page { padding: 20px; }</style>
