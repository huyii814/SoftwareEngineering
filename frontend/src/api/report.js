import request from './request'

/** 查询检测报告信息（不存在则自动创建） */
export const getReportPreview = (experimentId) => request.get(`/reports/preview/${experimentId}`)

/** 报告 PDF 地址（inline=true 时浏览器内联预览） */
export const reportPdfUrl = (experimentId, inline = false) =>
  `/api/reports/${experimentId}/pdf${inline ? '?inline=true' : ''}`
