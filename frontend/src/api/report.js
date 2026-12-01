import request from './request'

/** 查询检测报告信息（不存在则自动创建） */
export const getReportPreview = (experimentId) => request.get(`/reports/preview/${experimentId}`)

/** 导出 PDF 报告（下载） */
export const downloadReportPdf = (experimentId) => {
  window.open(`/api/reports/${experimentId}/pdf`, '_blank')
}

/** 浏览器内联预览 PDF（可用于打印） */
export const previewReportPdf = (experimentId) => {
  window.open(`/api/reports/${experimentId}/pdf?inline=true`, '_blank')
}
