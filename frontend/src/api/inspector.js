import request from './request'

/** 新增检测员 */
export const createInspector = (data) => request.post('/inspectors', data)

/** 查询全部检测员 */
export const listInspectors = () => request.get('/inspectors')
