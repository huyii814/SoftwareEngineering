import request from './request'

/** 新增检测仪表 */
export const createDetector = (data) => request.post('/detectors', data)

/** 查询全部检测仪表 */
export const listDetectors = () => request.get('/detectors')
