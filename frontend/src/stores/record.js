import { defineStore } from 'pinia'
import { getRecords, addRecord as addRecordApi, deleteRecord as deleteRecordApi } from '@/api/record'

export const useRecordStore = defineStore('record', {
  state: () => ({
    records: [],
    loading: false,
    filters: {
      type: '',
      startDate: null,
      endDate: null
    }
  }),

  getters: {
    /**
     * 计算总收入
     */
    totalIncome: (state) => {
      return state.records
        .filter(r => r.type === 'income')
        .reduce((sum, r) => sum + parseFloat(r.amount), 0)
    },

    /**
     * 计算总支出
     */
    totalExpense: (state) => {
      return state.records
        .filter(r => r.type === 'expense')
        .reduce((sum, r) => sum + parseFloat(r.amount), 0)
    },

    /**
     * 计算结余
     */
    balance() {
      return this.totalIncome - this.totalExpense
    }
  },

  actions: {
    /**
     * 获取记录列表
     */
    async fetchRecords() {
      this.loading = true
      try {
        const params = {}
        if (this.filters.type) {
          params.type = this.filters.type
        }
        if (this.filters.startDate) {
          params.startDate = this.filters.startDate
        }
        if (this.filters.endDate) {
          params.endDate = this.filters.endDate
        }
        
        const res = await getRecords(params)
        this.records = res.data || []
      } finally {
        this.loading = false
      }
    },

    /**
     * 新增记录
     */
    async addRecord(record) {
      this.loading = true
      try {
        const res = await addRecordApi(record)
        await this.fetchRecords()
        return res
      } finally {
        this.loading = false
      }
    },

    /**
     * 删除记录
     */
    async deleteRecord(id) {
      this.loading = true
      try {
        await deleteRecordApi(id)
        await this.fetchRecords()
      } finally {
        this.loading = false
      }
    },

    /**
     * 设置筛选条件
     */
    setFilters(filters) {
      this.filters = { ...this.filters, ...filters }
    },

    /**
     * 重置筛选条件
     */
    resetFilters() {
      this.filters = {
        type: '',
        startDate: null,
        endDate: null
      }
    }
  }
})
