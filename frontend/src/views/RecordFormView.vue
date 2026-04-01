<template>
  <div class="record-form">
    <div class="page-header">
      <h2>新增记录</h2>
      <p>添加一条新的收支记录</p>
    </div>
    
    <div class="card">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        style="max-width: 600px"
      >
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio-button value="income">
              <el-icon><Top /></el-icon>
              收入
            </el-radio-button>
            <el-radio-button value="expense">
              <el-icon><Bottom /></el-icon>
              支出
            </el-radio-button>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="金额" prop="amount">
          <el-input-number
            v-model="form.amount"
            :min="0.01"
            :precision="2"
            :step="10"
            placeholder="请输入金额"
            style="width: 200px"
          />
          <span style="margin-left: 8px; color: #909399">元</span>
        </el-form-item>
        
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类" style="width: 200px">
            <el-option
              v-for="cat in categories"
              :key="cat.value"
              :label="cat.label"
              :value="cat.value"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注（可选）"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="凭证图片">
          <FileUploader v-model="form.voucherFile" />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleSubmit">
            <el-icon><Check /></el-icon>
            保存记录
          </el-button>
          <el-button @click="handleReset">
            <el-icon><RefreshLeft /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Top, Bottom, Check, RefreshLeft } from '@element-plus/icons-vue'
import { useRecordStore } from '@/stores/record'
import FileUploader from '@/components/FileUploader.vue'

const router = useRouter()
const recordStore = useRecordStore()

const formRef = ref(null)
const loading = ref(false)

const categories = [
  { label: '餐饮', value: '餐饮' },
  { label: '交通', value: '交通' },
  { label: '工资', value: '工资' },
  { label: '购物', value: '购物' },
  { label: '娱乐', value: '娱乐' },
  { label: '医疗', value: '医疗' },
  { label: '教育', value: '教育' },
  { label: '其他', value: '其他' }
]

const form = reactive({
  type: 'expense',
  amount: null,
  category: '',
  remark: '',
  voucherFile: ''
})

const rules = {
  type: [
    { required: true, message: '请选择类型', trigger: 'change' }
  ],
  amount: [
    { required: true, message: '请输入金额', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '金额必须大于0', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ]
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      await recordStore.addRecord({
        type: form.type,
        amount: form.amount,
        category: form.category,
        remark: form.remark,
        voucherFile: form.voucherFile
      })
      
      ElMessage.success('记录添加成功')
      router.push('/records')
    } catch (error) {
      // 错误已在拦截器中处理
    } finally {
      loading.value = false
    }
  })
}

const handleReset = () => {
  formRef.value?.resetFields()
  form.voucherFile = ''
}
</script>

<style lang="scss" scoped>
.record-form {
  .card {
    max-width: 700px;
  }
}
</style>
