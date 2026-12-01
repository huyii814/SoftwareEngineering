import request from './request'

/**
 * 批量导入文件
 * @param {string} type detector / inspector / experiment
 * @param {File} file 上传的文件
 */
export const importFile = (type, file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post(`/import/${type}`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

/** 下载导入模板（浏览器直接下载） */
export const downloadTemplate = (type) => {
  window.open(`/api/import/templates/${type}`, '_blank')
}
