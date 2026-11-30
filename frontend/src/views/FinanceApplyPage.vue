<template>
  <div class="page">
    <el-card shadow="never">
      <template #header><b>融资申请</b></template>
      <el-alert type="info" :closable="false" show-icon style="margin-bottom:16px"
        title="流程：提交申请 → 上传资料 → 授信评估 → 联合匹配 → 投资方审核 → 放款" />
      <el-form :model="form" label-width="120px" style="max-width:640px">
        <el-form-item label="申请金额（元）" required>
          <el-input-number v-model="form.amount" :min="1" :precision="2" :max="10000000" style="width:100%" />
        </el-form-item>
        <el-form-item label="融资用途" required>
          <el-input v-model="form.purpose" placeholder="如：购买水稻种子与化肥" />
        </el-form-item>
        <el-form-item label="期限（月）" required>
          <el-input-number v-model="form.term" :min="1" :max="120" style="width:100%" />
        </el-form-item>
        <el-form-item label="还款来源">
          <el-input v-model="form.repaySource" type="textarea" :rows="3" placeholder="如：秋收后稻谷销售回款" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="submit">提交申请</el-button>
          <el-button @click="reset">重置</el-button>
          <el-button v-if="mat.applyId" link type="primary" @click="router.push('/loan/my')">查看我的申请</el-button>
        </el-form-item>
      </el-form>

      <el-divider />
      <div class="sec-head">
        <h3>上传申请资料</h3>
        <span class="muted">从本机电脑选择文件，自动上传并保存到当前申请</span>
      </div>

      <el-form :model="mat" label-width="120px" style="max-width:640px" inline>
        <el-form-item label="申请ID">
          <el-input-number v-model="mat.applyId" :min="0" :disabled="!canEditApplyId" style="width:130px" @change="loadMaterials" />
        </el-form-item>
        <el-form-item label="资料类型">
          <el-select v-model="mat.type" style="width:150px">
            <el-option v-for="t in types" :key="t.v" :label="t.l" :value="t.v" />
          </el-select>
        </el-form-item>
      </el-form>
      <div v-if="!mat.applyId" class="hint-warn">请先点上方「提交申请」，申请ID 会自动带出；也可以直接填写已有申请的 ID 补交资料。</div>

      <div class="drop-zone" :class="{ busy: uploading }" v-loading="uploading"
           @click="pickFiles" @dragover.prevent @drop.prevent="onFilesDropped">
        <div class="folder">📁</div>
        <div class="drop-title">{{ uploading ? uploadTip || '正在上传…' : '点击这里，从电脑选择文件' }}</div>
        <div class="drop-sub">也可以把文件直接拖进来 · 支持一次选多个 · 单个最大 10MB</div>
        <div class="drop-sub">图片 / PDF / Word / Excel / TXT / ZIP 均可</div>
      </div>
      <input ref="fileInput" type="file" multiple style="display:none" @change="onFilesPicked" />

      <div class="sec-head" style="margin-top:22px">
        <h4>已上传资料（{{ uploaded.length }}）</h4>
        <el-button size="small" @click="loadMaterials">刷新</el-button>
      </div>
      <el-table :data="uploaded" size="small" empty-text="暂无资料，点上方区域即可从电脑选择文件">
        <el-table-column prop="fileName" label="文件名" min-width="180" show-overflow-tooltip />
        <el-table-column label="资料类型" width="120"><template #default="s">{{ typeLabel(s.row.type) }}</template></el-table-column>
        <el-table-column prop="uploadTime" label="上传时间" width="180" />
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="s">
            <el-button link type="primary" @click="openFile(s.row.fileUrl)">查看 / 下载</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-collapse style="margin-top:18px;max-width:640px">
        <el-collapse-item title="高级：手动填写文件地址（一般不用）" name="manual">
          <el-form :model="mat" label-width="120px" inline>
            <el-form-item label="文件名"><el-input v-model="mat.fileName" placeholder="如：身份证.jpg" /></el-form-item>
            <el-form-item label="文件地址"><el-input v-model="mat.fileUrl" placeholder="http://... 或 /api/files/..." style="width:260px" /></el-form-item>
            <el-form-item><el-button @click="uploadManual">保存</el-button></el-form-item>
          </el-form>
        </el-collapse-item>
      </el-collapse>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { apply, createMaterials, getFinance } from '../api/modules/finance.js'
import { uploadFile, fileUrl as resolveFileUrl } from '../api/modules/upload.js'

const route = useRoute()
const router = useRouter()
const submitting = ref(false)
const uploading = ref(false)
const uploadTip = ref('')
const fileInput = ref(null)
const uploaded = ref([])
const canEditApplyId = ref(true)
const form = reactive({ amount: 50000, purpose: '', term: 12, repaySource: '' })
const mat = reactive({ applyId: Number(route.query.applyId) || 0, type: 1, fileName: '', fileUrl: '' })
const types = [
  { v: 1, l: '身份证' }, { v: 2, l: '经营证明' }, { v: 3, l: '土地合同' },
  { v: 4, l: '银行流水' }, { v: 5, l: '其他' }
]
const typeLabel = t => (types.find(x => x.v === t) || { l: '其他' }).l

function reset() {
  form.amount = 50000; form.purpose = ''; form.term = 12; form.repaySource = ''
}

async function submit() {
  if (!form.purpose.trim()) return ElMessage.warning('请填写融资用途')
  submitting.value = true
  try {
    const res = await apply({ ...form })
    mat.applyId = res.data.applyId
    canEditApplyId.value = false
    ElMessage.success('申请已提交，编号 ' + res.data.applyId + '，请继续上传资料')
    await loadMaterials()
  } catch (e) { /* 统一提示 */ } finally { submitting.value = false }
}

async function loadMaterials() {
  if (!mat.applyId) { uploaded.value = []; return }
  try {
    const res = await getFinance(mat.applyId)
    uploaded.value = res.data.materials || []
  } catch (e) { uploaded.value = [] }
}

function pickFiles() {
  if (uploading.value) return
  if (fileInput.value) fileInput.value.click()
}

function onFilesPicked(e) {
  const files = Array.from(e.target.files || [])
  e.target.value = '' // 允许重复选同一批文件
  if (files.length) handleFiles(files)
}

function onFilesDropped(e) {
  const files = Array.from((e.dataTransfer && e.dataTransfer.files) || [])
  if (files.length) handleFiles(files)
}

async function handleFiles(files) {
  if (!mat.applyId) {
    ElMessage.warning('请先提交融资申请，或填写已有申请的 ID')
    return
  }
  uploading.value = true
  let ok = 0
  for (let i = 0; i < files.length; i++) {
    const f = files[i]
    uploadTip.value = `正在上传 ${i + 1}/${files.length}：${f.name}`
    try {
      const up = await uploadFile(f)
      await createMaterials(mat.applyId, {
        type: mat.type,
        fileName: up.data.fileName,
        fileUrl: up.data.url
      })
      ok++
    } catch (err) { /* 单份失败不阻断其余文件 */ }
  }
  uploadTip.value = ''
  uploading.value = false
  if (ok) ElMessage.success(`已上传并保存 ${ok} 份资料`)
  await loadMaterials()
}

async function uploadManual() {
  if (!mat.applyId) return ElMessage.warning('请先填写申请ID或提交申请')
  if (!mat.fileUrl.trim()) return ElMessage.warning('请填写文件地址，或直接用上方的选择文件区域')
  try {
    await createMaterials(mat.applyId, {
      type: mat.type, fileName: mat.fileName || '申请资料', fileUrl: mat.fileUrl.trim()
    })
    ElMessage.success('资料已保存')
    mat.fileName = ''; mat.fileUrl = ''
    await loadMaterials()
  } catch (e) { /* 统一提示 */ }
}

function openFile(url) {
  if (!url) return
  window.open(resolveFileUrl(url), '_blank')
}

onMounted(() => { if (mat.applyId) loadMaterials() })
</script>

<style scoped>
.page { padding: 20px; }
h3 { color: #26332d; margin: 0; font-size: 16px; }
h4 { color: #26332d; margin: 0; font-size: 14px; }
.sec-head { display: flex; align-items: center; gap: 14px; margin-bottom: 12px; }
.muted { color: #7c8a83; font-size: 13px; }
.hint-warn { color: #b26a00; background: #fff8e8; border: 1px solid #f3dfae; border-radius: 6px; padding: 8px 12px; font-size: 13px; margin-bottom: 12px; max-width: 640px; }
.drop-zone {
  max-width: 640px; border: 1px dashed #b9cdc1; border-radius: 10px; background: #f7faf8;
  padding: 26px 16px; text-align: center; cursor: pointer; transition: border-color .2s;
}
.drop-zone:hover { border-color: #2e7d5b; }
.drop-zone.busy { cursor: progress; }
.folder { font-size: 38px; line-height: 1.2; }
.drop-title { color: #26332d; font-size: 15px; font-weight: 600; margin-top: 6px; }
.drop-sub { color: #7c8a83; font-size: 12px; line-height: 1.9; }
</style>
