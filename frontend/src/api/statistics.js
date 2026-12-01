import request from './request'

/** 概览统计 */
export const getSummary = () => request.get('/statistics/summary')

/** 按天统计检测数量 */
export const getDaily = (params) => request.get('/statistics/daily', { params })

/** 按月统计检测工作量 */
export const getMonthly = (params) => request.get('/statistics/monthly', { params })

/** 按厂商统计合格率 */
export const getManufacturerRate = (params) => request.get('/statistics/manufacturer', { params })
