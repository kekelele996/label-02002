import request from './request'

/**
 * 上传文件
 * @param {File} file - 文件对象
 */
export const uploadFile = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/api/files', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 获取文件下载 URL
 * @param {string} filename - 文件名
 */
export const getFileUrl = (filename) => {
  return `/api/files?name=${encodeURIComponent(filename)}`
}
