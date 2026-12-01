import request from './request'

/** 新增检测仪表 */
export const createDetector = (data) => request.post('/detectors', data)

/** 查询全部检测仪表 */
export const listDetectors = () => request.get('/detectors')

/** 分页查询检测仪表 */
export const pageDetectors = (params) => request.get('/detectors/page', { params })

/** 修改检测仪表 */
export const updateDetector = (id, data) => request.put(`/detectors/${id}`, data)

/** 删除检测仪表 */
export const deleteDetector = (id) => request.delete(`/detectors/${id}`)
