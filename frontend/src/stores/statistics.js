import { defineStore } from 'pinia'
import { getCategoryStats, getTrendStats } from '@/api/statistics'

export const useStatisticsStore = defineStore('statistics', {
  state: () => ({
    categoryData: {
      labels: [],
      values: []
    },
    trendData: {
      months: [],
      income: [],
      expense: []
    },
    loading: false
  }),

  actions: {
    /**
     * 获取分类统计数据
     */
    async fetchCategoryStats(type, year, month) {
      this.loading = true
      try {
        const params = { year, month }
        if (type) {
          params.type = type
        }
        
        const res = await getCategoryStats(params)
        this.categoryData = res.data || { labels: [], values: [] }
      } finally {
        this.loading = false
      }
    },

    /**
     * 获取趋势统计数据
     */
    async fetchTrendStats(startDate, endDate) {
      this.loading = true
      try {
        const params = {}
        if (startDate) {
          params.startDate = startDate
        }
        if (endDate) {
          params.endDate = endDate
        }
        
        const res = await getTrendStats(params)
        this.trendData = res.data || { months: [], income: [], expense: [] }
      } finally {
        this.loading = false
      }
    }
  }
})
