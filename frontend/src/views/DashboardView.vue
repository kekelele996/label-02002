<template>
  <div class="dashboard">
    <div class="page-header">
      <h2>数据概览</h2>
      <p>查看您的收支统计和趋势分析</p>
    </div>
    
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-cards">
      <el-col :xs="24" :sm="8">
        <div class="stat-card income">
          <div class="stat-value">¥{{ formatAmount(recordStore.totalIncome) }}</div>
          <div class="stat-label">总收入</div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="8">
        <div class="stat-card expense">
          <div class="stat-value">¥{{ formatAmount(recordStore.totalExpense) }}</div>
          <div class="stat-label">总支出</div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="8">
        <div class="stat-card balance">
          <div class="stat-value">¥{{ formatAmount(recordStore.balance) }}</div>
          <div class="stat-label">结余</div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 筛选条件 -->
    <div class="filter-section">
      <el-form :inline="true" :model="filters">
        <el-form-item label="统计类型">
          <el-select v-model="filters.type" placeholder="全部" clearable style="width: 120px">
            <el-option label="收入" value="income" />
            <el-option label="支出" value="expense" />
          </el-select>
        </el-form-item>
        <el-form-item label="统计月份">
          <el-date-picker
            v-model="filters.month"
            type="month"
            placeholder="选择月份"
            format="YYYY年MM月"
            value-format="YYYY-MM"
            style="width: 150px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="refreshStats">
            <el-icon><Refresh /></el-icon>
            刷新统计
          </el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 图表区域 -->
    <el-row :gutter="16">
      <el-col :xs="24" :lg="12">
        <div class="chart-container">
          <div class="chart-title">分类占比</div>
          <CategoryPieChart :data="statisticsStore.categoryData" :loading="statisticsStore.loading" />
        </div>
      </el-col>
      <el-col :xs="24" :lg="12">
        <div class="chart-container">
          <div class="chart-title">收支趋势</div>
          <TrendLineChart :data="statisticsStore.trendData" :loading="statisticsStore.loading" />
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { useRecordStore } from '@/stores/record'
import { useStatisticsStore } from '@/stores/statistics'
import CategoryPieChart from '@/components/CategoryPieChart.vue'
import TrendLineChart from '@/components/TrendLineChart.vue'

const recordStore = useRecordStore()
const statisticsStore = useStatisticsStore()

// 默认设置为当前月份
const now = new Date()
const currentMonth = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`

const filters = reactive({
  type: '',
  month: currentMonth
})

const formatAmount = (amount) => {
  return Number(amount || 0).toFixed(2)
}

const refreshStats = async () => {
  let year = now.getFullYear()
  let month = now.getMonth() + 1
  
  if (filters.month) {
    const [y, m] = filters.month.split('-')
    year = parseInt(y)
    month = parseInt(m)
  }
  
  await Promise.all([
    statisticsStore.fetchCategoryStats(filters.type, year, month),
    statisticsStore.fetchTrendStats()
  ])
}

onMounted(async () => {
  await recordStore.fetchRecords()
  await refreshStats()
})
</script>

<style lang="scss" scoped>
.dashboard {
  .stat-cards {
    margin-bottom: 24px;
    
    .el-col {
      margin-bottom: 16px;
    }
  }
  
  .chart-container {
    min-height: 350px;
    margin-bottom: 16px;
  }
}
</style>
