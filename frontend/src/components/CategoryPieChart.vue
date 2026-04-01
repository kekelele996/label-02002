<template>
  <div class="pie-chart-wrapper">
    <div v-if="loading" class="chart-loading">
      <el-icon class="is-loading"><Loading /></el-icon>
      <span>加载中...</span>
    </div>
    <div v-else-if="!hasData" class="empty-state">
      <el-icon><PieChart /></el-icon>
      <p>暂无数据</p>
    </div>
    <div v-else ref="chartRef" class="chart"></div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { Loading, PieChart } from '@element-plus/icons-vue'

const props = defineProps({
  data: {
    type: Object,
    default: () => ({ labels: [], values: [] })
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const chartRef = ref(null)
let chartInstance = null

const hasData = computed(() => {
  return props.data.labels && props.data.labels.length > 0
})

const initChart = () => {
  if (!chartRef.value || !hasData.value) return
  
  if (chartInstance) {
    chartInstance.dispose()
  }
  
  chartInstance = echarts.init(chartRef.value)
  
  const seriesData = props.data.labels.map((label, index) => ({
    name: label,
    value: props.data.values[index]
  }))
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: ¥{c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center',
      textStyle: {
        fontSize: 12
      }
    },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['40%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 4,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: seriesData
      }
    ],
    color: ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de', '#3ba272', '#fc8452', '#9a60b4']
  }
  
  chartInstance.setOption(option)
}

const handleResize = () => {
  chartInstance?.resize()
}

// 监听数据变化，使用 nextTick 确保 DOM 更新后再初始化
watch(() => props.data, async () => {
  await nextTick()
  setTimeout(() => initChart(), 50)
}, { deep: true })

// 监听 hasData 变化，当从无数据变为有数据时重新初始化
watch(hasData, async (newVal) => {
  if (newVal) {
    await nextTick()
    setTimeout(() => initChart(), 50)
  }
})

onMounted(() => {
  // 延迟初始化，确保 DOM 已渲染完成
  setTimeout(() => initChart(), 100)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
})
</script>

<style lang="scss" scoped>
.pie-chart-wrapper {
  height: 280px;
  position: relative;
}

.chart {
  width: 100%;
  height: 100%;
}

.chart-loading,
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
  
  .el-icon {
    font-size: 48px;
    margin-bottom: 16px;
  }
  
  .is-loading {
    animation: rotating 2s linear infinite;
  }
}

@keyframes rotating {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>
