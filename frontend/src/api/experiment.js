import request from './request'

/** 新增检测实验 */
export const createExperiment = (data) => request.post('/experiments', data)

/** 分页查询检测实验 */
export const pageExperiments = (params) => request.get('/experiments/page', { params })

/** 查询检测实验详情 */
export const getExperiment = (id) => request.get(`/experiments/${id}`)

/** 修改检测实验 */
export const updateExperiment = (id, data) => request.put(`/experiments/${id}`, data)

/** 删除检测实验 */
export const deleteExperiment = (id) => request.delete(`/experiments/${id}`)
