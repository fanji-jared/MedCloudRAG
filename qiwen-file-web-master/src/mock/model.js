const modelConfigDB = {
  llm: {
    provider: 'openai',
    model: 'gpt-3.5-turbo',
    temperature: 0.7,
    topK: 10,
    topP: 0.9,
    maxTokens: 2048
  },
  embedding: {
    model: 'text-embedding-ada-002',
    chunkSize: 512,
    chunkOverlap: 50
  }
}

export default {
  mockGetModelConfig() {
    return {
      code: 200,
      message: 'success',
      data: modelConfigDB
    }
  },

  mockSaveLLMConfig(request) {
    const config = request
    
    modelConfigDB.llm = {
      ...modelConfigDB.llm,
      ...config
    }
    
    return {
      code: 200,
      message: '保存成功',
      data: modelConfigDB.llm
    }
  },

  mockSaveEmbeddingConfig(request) {
    const config = request
    
    modelConfigDB.embedding = {
      ...modelConfigDB.embedding,
      ...config
    }
    
    return {
      code: 200,
      message: '保存成功',
      data: modelConfigDB.embedding
    }
  },

  mockTestModelConnection(request) {
    const { provider, apiKey } = request
    
    if (!apiKey) {
      return {
        code: 400,
        message: 'API Key 不能为空',
        data: null
      }
    }
    
    return {
      code: 200,
      message: '连接测试成功',
      data: {
        success: true,
        provider: provider,
        latency: Math.floor(Math.random() * 200) + 50
      }
    }
  },

  mockGetAvailableModels() {
    return {
      code: 200,
      message: 'success',
      data: {
        llm: [
          { provider: 'openai', models: ['gpt-4', 'gpt-4-turbo', 'gpt-3.5-turbo'] },
          { provider: 'anthropic', models: ['claude-3-opus', 'claude-3-sonnet', 'claude-3-haiku'] },
          { provider: 'zhipu', models: ['glm-4', 'glm-3-turbo'] },
          { provider: 'baidu', models: ['ernie-4.0', 'ernie-3.5-turbo'] }
        ],
        embedding: [
          { value: 'text-embedding-ada-002', label: 'OpenAI Ada-002', dimension: 1536 },
          { value: 'text-embedding-3-small', label: 'OpenAI Embedding-3 Small', dimension: 1536 },
          { value: 'bge-large-zh', label: 'BGE Large 中文', dimension: 1024 },
          { value: 'm3e-base', label: 'M3E Base', dimension: 768 }
        ]
      }
    }
  }
}
