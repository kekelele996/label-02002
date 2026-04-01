import request from './request'

/**
 * 获取分类统计数据
 * @param {Object} params - 查询参数
 * @param {string} params.type - 类型筛选 (income/expense)
 * @param {number} params.year - 年份
 * @param {number} params.month - 月份
 */
export const getCategoryStats = (params) => {
  return request.get('/api/statistics/category', { params })
}

/**
 * 获取趋势统计数据
 * @param {Object} params - 查询参数
 * @param {string} params.startDate - 开始日期 (yyyy-MM-dd)
 * @param {string} params.endDate - 结束日期 (yyyy-MM-dd)
 */
export const getTrendStats = (params) => {
  return request.get('/api/statistics/trend', { params })
}
