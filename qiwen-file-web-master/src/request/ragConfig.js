import { get } from './http'

export const getEmbeddingModels = () => get('/rag-config/embedding-models')
export const getLlmModels = () => get('/rag-config/llm-models')
export const getChunkMethods = () => get('/rag-config/chunk-methods')
export const getAllRagConfig = () => get('/rag-config/all')

export default {
  getEmbeddingModels,
  getLlmModels,
  getChunkMethods,
  getAllRagConfig
}
