import request from './request'

/**
 * 获取收支记录列表
 * @param {Object} params - 查询参数
 * @param {string} params.type - 类型筛选 (income/expense)
 * @param {string} params.startDate - 开始日期 (yyyy-MM-dd)
 * @param {string} params.endDate - 结束日期 (yyyy-MM-dd)
 */
export const getRecords = (params) => {
  return request.get('/api/records', { params })
}

/**
 * 新增收支记录
 * @param {Object} data - 记录数据
 * @param {number} data.amount - 金额
 * @param {string} data.type - 类型 (income/expense)
 * @param {string} data.category - 分类
 * @param {string} data.remark - 备注
 * @param {string} data.voucherFile - 凭证文件名
 */
export const addRecord = (data) => {
  return request.post('/api/records', data)
}

/**
 * 删除收支记录
 * @param {string} id - 记录ID
 */
export const deleteRecord = (id) => {
  return request.delete('/api/records', { params: { id } })
}
