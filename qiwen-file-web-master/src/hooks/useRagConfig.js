import ragConfigApi from '@/request/ragConfig'

const defaultEmbeddingModels = [
  { value: 'BAAI/bge-m3@Builtin', label: 'BGE M3', provider: 'Builtin', available: true },
  { value: 'BAAI/bge-small-en-v1.5@Builtin', label: 'BGE Small 英文', provider: 'Builtin', available: true },
  { value: 'Qwen/Qwen3-Embedding-0.6B@Builtin', label: 'Qwen3 Embedding', provider: 'Builtin', available: true },
  { value: 'text-embedding-ada-002@OpenAI', label: 'OpenAI Ada-002', provider: 'OpenAI', available: true },
  { value: 'text-embedding-3-small@OpenAI', label: 'OpenAI Embedding-3 Small', provider: 'OpenAI', available: true },
  { value: 'text-embedding-3-large@OpenAI', label: 'OpenAI Embedding-3 Large', provider: 'OpenAI', available: true },
  { value: 'embedding-2@ZHIPU-AI', label: '智谱 Embedding-2', provider: 'ZHIPU-AI', available: true }
]

const defaultChunkMethods = [
  { value: 'naive', label: '通用解析', name: 'General', description: '适用于大多数文档类型，自动识别文档结构' },
  { value: 'qa', label: '问答对解析', name: 'QA', description: '适用于 FAQ 文档，自动提取问答对' },
  { value: 'table', label: '表格解析', name: 'Table', description: '适用于表格数据，保持表格结构' },
  { value: 'paper', label: '论文解析', name: 'Paper', description: '支持学术论文结构，识别摘要、参考文献等' },
  { value: 'book', label: '书籍解析', name: 'Book', description: '支持目录识别，适合长篇文档' },
  { value: 'laws', label: '法律文档解析', name: 'Laws', description: '法律文书解析，识别条款结构' },
  { value: 'presentation', label: '演示文稿解析', name: 'Presentation', description: 'PPT/PPTX 文档解析' },
  { value: 'picture', label: '图片 OCR', name: 'Picture', description: '图片文字识别，支持扫描件' },
  { value: 'resume', label: '简历解析', name: 'Resume', description: '简历文档解析，提取关键信息' },
  { value: 'manual', label: '手动解析', name: 'Manual', description: '手动选择分块方式' },
  { value: 'one', label: '整体解析', name: 'One', description: '整个文档作为一个块' },
  { value: 'knowledge-graph', label: '知识图谱', name: 'Knowledge Graph', description: '构建知识图谱' },
  { value: 'email', label: '邮件解析', name: 'Email', description: '邮件文档解析' },
  { value: 'tag', label: '标签解析', name: 'Tag', description: '标签集解析' },
  { value: 'audio', label: '音频转写', name: 'Audio', description: '音频文件转文字' }
]

const defaultRagConfig = {
  parseMode: 'naive',
  embeddingModel: 'BAAI/bge-m3@Builtin',
  chunkSize: 512,
  chunkOverlap: 50
}

let cachedConfig = null

export function fetchRagConfig() {
  return new Promise((resolve, reject) => {
    if (cachedConfig) {
      resolve(cachedConfig)
      return
    }

    ragConfigApi.getAllRagConfig()
      .then(res => {
        if (res.success || res.code === 0 || res.code === 200) {
          const data = res.data || {}
          
          const config = {
            embeddingModels: (data.embeddingModels && data.embeddingModels.length > 0) 
              ? data.embeddingModels 
              : defaultEmbeddingModels,
            chunkMethods: (data.chunkMethods && data.chunkMethods.length > 0) 
              ? data.chunkMethods 
              : defaultChunkMethods,
            defaults: data.defaults || defaultRagConfig,
            llmModels: data.llmModels || []
          }

          cachedConfig = config
          resolve(config)
        } else {
          reject(new Error(res.message || '获取配置失败'))
        }
      })
      .catch(err => {
        console.error('获取RAG配置失败:', err)
        const defaultConfig = {
          embeddingModels: defaultEmbeddingModels,
          chunkMethods: defaultChunkMethods,
          defaults: defaultRagConfig,
          llmModels: []
        }
        resolve(defaultConfig)
      })
  })
}

export function clearRagConfigCache() {
  cachedConfig = null
}

export function getDefaultEmbeddingModels() {
  return defaultEmbeddingModels
}

export function getDefaultChunkMethods() {
  return defaultChunkMethods
}

export function getDefaultRagConfig() {
  return defaultRagConfig
}

export default {
  fetchRagConfig,
  clearRagConfigCache,
  getDefaultEmbeddingModels,
  getDefaultChunkMethods,
  getDefaultRagConfig
}
