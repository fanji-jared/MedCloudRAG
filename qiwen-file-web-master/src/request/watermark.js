import { get, put, post } from './http'

export const getWatermarkConfig = () => get('/admin/watermark/config')

export const updateWatermarkConfig = (data) => put('/admin/watermark/config', data)

export const resetWatermarkConfig = () => post('/admin/watermark/reset')

export const getPublicWatermarkConfig = () => get('/admin/watermark/config/public')
