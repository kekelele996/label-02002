<template>
  <div class="record-list">
    <div class="page-header">
      <h2>收支记录</h2>
      <p>管理您的所有收支记录</p>
    </div>
    
    <!-- 筛选条件 -->
    <div class="filter-section">
      <el-form :inline="true" :model="filters">
        <el-form-item label="类型">
          <el-select v-model="filters.type" placeholder="全部" clearable style="width: 120px">
            <el-option label="收入" value="income" />
            <el-option label="支出" value="expense" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 260px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><RefreshLeft /></el-icon>
            重置
          </el-button>
          <el-dropdown split-button type="success" @click="handleExport(false)" @command="handleExportCommand">
            <el-icon><Download /></el-icon>
            导出
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="csv">仅导出 CSV</el-dropdown-item>
                <el-dropdown-item command="zip">导出 CSV + 凭证图片</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 记录表格 -->
    <div class="table-container">
      <el-table
        v-loading="recordStore.loading"
        :data="recordStore.records"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="createTime" label="时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :class="['type-tag', row.type]" size="small">
              {{ row.type === 'income' ? '收入' : '支出' }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="category" label="分类" width="120" />
        
        <el-table-column prop="amount" label="金额" width="150">
          <template #default="{ row }">
            <span :class="['amount', row.type]">
              {{ row.type === 'income' ? '+' : '-' }}¥{{ formatAmount(row.amount) }}
            </span>
          </template>
        </el-table-column>
        
        <el-table-column prop="remark" label="备注" min-width="200">
          <template #default="{ row }">
            {{ row.remark || '-' }}
          </template>
        </el-table-column>
        
        <el-table-column prop="voucherFile" label="凭证" width="100">
          <template #default="{ row }">
            <el-button
              v-if="row.voucherFile"
              type="primary"
              link
              size="small"
              @click="previewVoucher(row.voucherFile)"
            >
              <el-icon><Picture /></el-icon>
              查看
            </el-button>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-popconfirm
              title="确定要删除这条记录吗？"
              confirm-button-text="确定"
              cancel-button-text="取消"
              @confirm="handleDelete(row.id)"
            >
              <template #reference>
                <el-button type="danger" link size="small">
                  <el-icon><Delete /></el-icon>
                  删除
                </el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 空状态 -->
      <div v-if="!recordStore.loading && recordStore.records.length === 0" class="empty-state">
        <el-icon><Document /></el-icon>
        <p>暂无记录</p>
        <el-button type="primary" @click="$router.push('/records/add')">
          新增记录
        </el-button>
      </div>
    </div>
    
    <!-- 图片预览 -->
    <el-dialog v-model="previewVisible" title="凭证预览" width="600px">
      <div class="preview-container">
        <img :src="previewUrl" alt="凭证图片" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, RefreshLeft, Delete, Picture, Document, Plus, Download } from '@element-plus/icons-vue'
import { useRecordStore } from '@/stores/record'
import { getFileUrl } from '@/api/file'

const recordStore = useRecordStore()

const filters = reactive({
  type: ''
})

const dateRange = ref(null)

const previewVisible = ref(false)
const previewUrl = ref('')

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return dateTime.replace('T', ' ').substring(0, 16)
}

const formatAmount = (amount) => {
  return Number(amount || 0).toFixed(2)
}

const handleSearch = async () => {
  recordStore.setFilters({
    type: filters.type,
    startDate: dateRange.value?.[0] || null,
    endDate: dateRange.value?.[1] || null
  })
  await recordStore.fetchRecords()
}

const handleReset = async () => {
  filters.type = ''
  dateRange.value = null
  recordStore.resetFilters()
  await recordStore.fetchRecords()
}

const handleDelete = async (id) => {
  try {
    await recordStore.deleteRecord(id)
    ElMessage.success('删除成功')
  } catch (error) {
    // 错误已在拦截器中处理
  }
}

const previewVoucher = (filename) => {
  previewUrl.value = getFileUrl(filename)
  previewVisible.value = true
}

const handleExport = (includeVouchers = false) => {
  let url = '/api/export?'
  const params = []
  if (filters.type) {
    params.push(`type=${filters.type}`)
  }
  if (dateRange.value?.[0]) {
    params.push(`startDate=${dateRange.value[0]}`)
  }
  if (dateRange.value?.[1]) {
    params.push(`endDate=${dateRange.value[1]}`)
  }
  if (includeVouchers) {
    params.push('includeVouchers=true')
  }
  url += params.join('&')
  window.open(url, '_blank')
}

const handleExportCommand = (command) => {
  handleExport(command === 'zip')
}

onMounted(() => {
  recordStore.fetchRecords()
})
</script>

<style lang="scss" scoped>
.record-list {
  .text-muted {
    color: #c0c4cc;
  }
  
  .empty-state {
    padding: 60px 0;
    
    .el-button {
      margin-top: 16px;
    }
  }
}

.preview-container {
  text-align: center;
  
  img {
    max-width: 100%;
    max-height: 400px;
    border-radius: 4px;
  }
}
</style>
