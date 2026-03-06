export const parseModes = [
  { 
    value: 'general', 
    label: '通用解析', 
    description: '适用于大多数文档类型，自动识别文档结构',
    icon: 'el-icon-document',
    supportedFormats: ['pdf', 'docx', 'doc', 'txt', 'md']
  },
  { 
    value: 'book', 
    label: '书籍解析', 
    description: '支持目录识别，适合长篇文档',
    icon: 'el-icon-reading',
    supportedFormats: ['pdf', 'epub', 'mobi']
  },
  { 
    value: 'paper', 
    label: '论文解析', 
    description: '支持学术论文结构，识别摘要、参考文献等',
    icon: 'el-icon-notebook-2',
    supportedFormats: ['pdf']
  },
  { 
    value: 'qa', 
    label: '问答对解析', 
    description: '适用于 FAQ 文档，自动提取问答对',
    icon: 'el-icon-chat-dot-round',
    supportedFormats: ['txt', 'md', 'docx']
  },
  { 
    value: 'table', 
    label: '表格解析', 
    description: '适用于表格数据，保持表格结构',
    icon: 'el-icon-s-grid',
    supportedFormats: ['xlsx', 'xls', 'csv']
  },
  { 
    value: 'picture', 
    label: '图片 OCR', 
    description: '图片文字识别，支持扫描件',
    icon: 'el-icon-picture',
    supportedFormats: ['jpg', 'png', 'gif', 'bmp', 'tiff']
  },
  { 
    value: 'presentation', 
    label: '演示文稿解析', 
    description: 'PPT/PPTX 文档解析',
    icon: 'el-icon-data-board',
    supportedFormats: ['ppt', 'pptx']
  },
  { 
    value: 'resume', 
    label: '简历解析', 
    description: '简历文档解析，提取关键信息',
    icon: 'el-icon-user',
    supportedFormats: ['pdf', 'docx', 'doc']
  },
  { 
    value: 'laws', 
    label: '法律文档解析', 
    description: '法律文书解析，识别条款结构',
    icon: 'el-icon-s-claim',
    supportedFormats: ['pdf', 'docx', 'doc']
  },
  { 
    value: 'manual', 
    label: '手动解析', 
    description: '手动选择分块方式',
    icon: 'el-icon-edit',
    supportedFormats: ['pdf', 'docx', 'doc', 'txt', 'md']
  },
  { 
    value: 'naive', 
    label: '简单分割', 
    description: '按固定大小分割文档',
    icon: 'el-icon-scissors',
    supportedFormats: ['pdf', 'docx', 'doc', 'txt', 'md']
  },
  { 
    value: 'audio', 
    label: '音频转写', 
    description: '音频文件转文字',
    icon: 'el-icon-microphone',
    supportedFormats: ['mp3', 'wav', 'm4a', 'flac']
  }
]

export const embeddingModels = [
  { value: 'text-embedding-ada-002', label: 'OpenAI Ada-002', provider: 'openai', dimension: 1536 },
  { value: 'text-embedding-3-small', label: 'OpenAI Embedding-3 Small', provider: 'openai', dimension: 1536 },
  { value: 'text-embedding-3-large', label: 'OpenAI Embedding-3 Large', provider: 'openai', dimension: 3072 },
  { value: 'bge-large-zh', label: 'BGE Large 中文', provider: 'baidu', dimension: 1024 },
  { value: 'bge-small-zh', label: 'BGE Small 中文', provider: 'baidu', dimension: 512 },
  { value: 'm3e-base', label: 'M3E Base', provider: 'm3e', dimension: 768 },
  { value: 'embedding-2', label: '智谱 Embedding-2', provider: 'zhipu', dimension: 1024 },
  { value: 'dashscope-text-embedding', label: '阿里通义 Embedding', provider: 'aliyun', dimension: 1536 }
]

export const llmProviders = [
  { 
    value: 'openai', 
    label: 'OpenAI', 
    models: ['gpt-4', 'gpt-4-turbo', 'gpt-3.5-turbo'],
    icon: 'openai'
  },
  { 
    value: 'azure', 
    label: 'Azure OpenAI', 
    models: ['gpt-4', 'gpt-35-turbo'],
    icon: 'azure'
  },
  { 
    value: 'anthropic', 
    label: 'Anthropic Claude', 
    models: ['claude-3-opus', 'claude-3-sonnet', 'claude-3-haiku'],
    icon: 'anthropic'
  },
  { 
    value: 'zhipu', 
    label: '智谱 AI', 
    models: ['glm-4', 'glm-3-turbo'],
    icon: 'zhipu'
  },
  { 
    value: 'baidu', 
    label: '百度文心', 
    models: ['ernie-4.0', 'ernie-3.5-turbo'],
    icon: 'baidu'
  },
  { 
    value: 'aliyun', 
    label: '阿里通义', 
    models: ['qwen-max', 'qwen-plus', 'qwen-turbo'],
    icon: 'aliyun'
  },
  { 
    value: 'tencent', 
    label: '腾讯混元', 
    models: ['hunyuan-lite', 'hunyuan-standard', 'hunyuan-pro'],
    icon: 'tencent'
  },
  { 
    value: 'ollama', 
    label: 'Ollama (本地)', 
    models: ['llama2', 'llama3', 'mistral', 'qwen'],
    icon: 'ollama'
  }
]

export const defaultRagConfig = {
  parseMode: 'general',
  embeddingModel: 'text-embedding-ada-002',
  chunkSize: 512,
  chunkOverlap: 50,
  separator: '\n\n',
  similarityThreshold: 0.7,
  topK: 5
}
