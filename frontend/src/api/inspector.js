import request from './request'

/** 新增检测员 */
export const createInspector = (data) => request.post('/inspectors', data)

/** 查询全部检测员 */
export const listInspectors = () => request.get('/inspectors')

/** 分页查询检测员 */
export const pageInspectors = (params) => request.get('/inspectors/page', { params })

/** 修改检测员 */
export const updateInspector = (id, data) => request.put(`/inspectors/${id}`, data)

/** 删除检测员 */
export const deleteInspector = (id) => request.delete(`/inspectors/${id}`)
