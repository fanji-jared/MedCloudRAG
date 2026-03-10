import { get, post } from './http'

export const getModelConfig = () => get('/model/config')
export const saveLlmConfig = (p) => post('/model/llm', p)
export const saveEmbeddingConfig = (p) => post('/model/embedding', p)
export const testModelConnection = (p) => post('/model/test', p)
export const getAvailableModels = () => get('/model/available')

export default {
  getModelConfig,
  saveLlmConfig,
  saveEmbeddingConfig,
  testModelConnection,
  getAvailableModels
}
