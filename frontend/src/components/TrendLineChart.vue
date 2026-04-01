<template>
  <div class="line-chart-wrapper">
    <div v-if="loading" class="chart-loading">
      <el-icon class="is-loading"><Loading /></el-icon>
      <span>加载中...</span>
    </div>
    <div v-else-if="!hasData" class="empty-state">
      <el-icon><TrendCharts /></el-icon>
      <p>暂无数据</p>
    </div>
    <div v-else ref="chartRef" class="chart"></div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { Loading, TrendCharts } from '@element-plus/icons-vue'

const props = defineProps({
  data: {
    type: Object,
    default: () => ({ months: [], income: [], expense: [] })
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const chartRef = ref(null)
let chartInstance = null

const hasData = computed(() => {
  return props.data.months && props.data.months.length > 0
})

const initChart = () => {
  if (!chartRef.value || !hasData.value) return
  
  if (chartInstance) {
    chartInstance.dispose()
  }
  
  chartInstance = echarts.init(chartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        label: {
          backgroundColor: '#6a7985'
        }
      },
      formatter: (params) => {
        let result = params[0].axisValue + '<br/>'
        params.forEach(param => {
          result += `${param.marker} ${param.seriesName}: ¥${Number(param.value).toFixed(2)}<br/>`
        })
        return result
      }
    },
    legend: {
      data: ['收入', '支出'],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: props.data.months,
      axisLabel: {
        fontSize: 11
      }
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: '¥{value}'
      }
    },
    series: [
      {
        name: '收入',
        type: 'line',
        smooth: true,
        lineStyle: {
          width: 3
        },
        areaStyle: {
          opacity: 0.2
        },
        emphasis: {
          focus: 'series'
        },
        data: props.data.income,
        itemStyle: {
          color: '#67c23a'
        }
      },
      {
        name: '支出',
        type: 'line',
        smooth: true,
        lineStyle: {
          width: 3
        },
        areaStyle: {
          opacity: 0.2
        },
        emphasis: {
          focus: 'series'
        },
        data: props.data.expense,
        itemStyle: {
          color: '#f56c6c'
        }
      }
    ]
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
.line-chart-wrapper {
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
