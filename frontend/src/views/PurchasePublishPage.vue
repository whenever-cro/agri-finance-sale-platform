<template>
  <div class="page">
    <el-card shadow="never">
      <template #header>
        <div class="head">
          <b>发布采购需求</b>
          <el-button size="small" @click="router.push('/purchase')">返回列表</el-button>
        </div>
      </template>

      <el-alert v-if="!canPublish" type="warning" :closable="false" show-icon style="margin-bottom:16px"
        :title="'当前账号（' + roleLabel + '）无发布采购需求权限'"
        description="发布采购需求仅限合作方或管理员：请退出后用 partner01（合作方）或 admin01（管理员）登录后再试。" />

      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" style="max-width:640px">
        <el-form-item label="采购品类" prop="category">
          <el-input v-model="form.category" placeholder="如：水稻、柑橘、蔬菜" />
        </el-form-item>
        <el-form-item label="采购数量" prop="quantity">
          <el-input-number v-model="form.quantity" :min="0" :precision="2" style="width:100%" />
        </el-form-item>
        <el-form-item label="计量单位">
          <el-input v-model="form.unit" placeholder="斤 / 公斤 / 吨" />
        </el-form-item>
        <el-form-item label="目标单价">
          <el-input-number v-model="form.price" :min="0" :precision="2" style="width:100%" />
        </el-form-item>
        <el-form-item label="产地 / 区域">
          <el-input v-model="form.region" placeholder="如：广西桂林" />
        </el-form-item>
        <el-form-item label="截止日期">
          <el-date-picker v-model="form.deadline" type="date" value-format="YYYY-MM-DD"
            placeholder="选择日期" style="width:100%" />
        </el-form-item>
        <el-form-item label="需求描述">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="品质要求、交付方式、结算方式等" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="submit">发布需求</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../store/user.js'
import { purchase } from '../api/modules/purchase.js'

const router = useRouter()
const store = useUserStore()
const canPublish = computed(() => store.role === 3 || store.role === 9)
const roleMap = { 1: '农户', 2: '投资方', 3: '合作方', 9: '管理员' }
const roleLabel = computed(() => roleMap[store.role] || '未登录')

const formRef = ref()
const submitting = ref(false)
const empty = () => ({ category: '', quantity: 0, unit: '', price: 0, region: '', deadline: '', description: '' })
const form = reactive(empty())
const validateQuantity = (rule, value, callback) => {
  if (value === null || value === undefined || Number(value) <= 0) {
    callback(new Error('采购数量必须大于 0'))
  } else {
    callback()
  }
}
const rules = {
  category: [{ required: true, message: '请输入采购品类', trigger: 'blur' }],
  quantity: [
    { required: true, message: '请输入采购数量', trigger: 'blur' },
    { validator: validateQuantity, trigger: 'blur' }
  ]
}

async function submit() {
  if (!canPublish.value) {
    ElMessage.warning('当前账号（' + roleLabel.value + '）无发布采购需求权限，请改用合作方 partner01 或管理员 admin01 登录')
    return
  }
  try {
    await formRef.value.validate()
  } catch (e) {
    ElMessage.warning('请先填写采购品类，且采购数量需大于 0')
    return
  }
  submitting.value = true
  try {
    const data = {
      category: form.category,
      quantity: form.quantity,
      unit: form.unit,
      price: form.price,
      region: form.region,
      description: form.description
    }
    if (form.deadline) data.deadline = form.deadline
    const res = await purchase(data)
    ElMessage.success('需求发布成功，编号 #' + res.data.demandId)
    router.push('/purchase')
  } catch (e) { /* 统一错误提示 */ } finally { submitting.value = false }
}

function reset() {
  Object.assign(form, empty())
  formRef.value && formRef.value.clearValidate()
}
</script>

<style scoped>
.page { padding: 20px; }
.head { display: flex; justify-content: space-between; align-items: center; }
</style>
