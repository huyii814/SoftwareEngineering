import request from './request'

/** 新增检测实验 */
export const createExperiment = (data) => request.post('/experiments', data)
