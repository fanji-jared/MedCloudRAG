import { get, put, post } from './http'

export const getWatermarkConfig = () => get('/api/admin/watermark/config')

export const updateWatermarkConfig = (data) => put('/api/admin/watermark/config', data)

export const resetWatermarkConfig = () => post('/api/admin/watermark/reset')

export const getPublicWatermarkConfig = () => get('/api/admin/watermark/config/public')
