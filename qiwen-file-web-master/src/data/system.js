/**
 * 系统配置相关模拟数据
 */

export const sysConfig = {
  systemName: '智能医疗网盘系统',
  systemVersion: '1.0.0',
  logo: '/assets/logo.png',
  copyright: '© 2024 智能医疗网盘系统',
  icp: '京ICP备XXXXXXXX号',
  
  minio: {
    url: 'http://minio.example.com:9000',
    accessKey: 'minioadmin',
    secretKey: 'minioadmin',
    bucketName: 'medical-files',
    region: 'us-east-1',
    useSSL: false
  },
  
  ragflow: {
    url: 'http://ragflow.example.com:9380',
    apiKey: 'aeafe8de-4d3a-459e-ae5b-xxxxxxxx',
    embeddingModel: 'bge-large-zh',
    llmModel: 'qwen:7b',
    topK: 5,
    chunkSize: 512,
    chunkOverlap: 50,
    scoreThreshold: 0.5
  },
  
  ollama: {
    url: 'http://ollama.example.com:11434',
    model: 'qwen:7b',
    temperature: 0.7,
    maxTokens: 2048
  },
  
  upload: {
    maxFileSize: 104857600,
    allowedTypes: ['pdf', 'doc', 'docx', 'xls', 'xlsx', 'jpg', 'jpeg', 'png', 'dcm', 'txt'],
    maxConcurrentUploads: 3
  },
  
  storage: {
    defaultQuota: 10737418240,
    maxQuota: 107374182400
  },
  
  security: {
    tokenExpiration: 86400,
    maxLoginAttempts: 5,
    lockoutDuration: 900,
    passwordMinLength: 6,
    passwordRequireUppercase: false,
    passwordRequireLowercase: false,
    passwordRequireNumber: false,
    passwordRequireSpecial: false
  },
  
  notification: {
    emailEnabled: true,
    smsEnabled: false,
    wechatEnabled: false,
    smtpServer: 'smtp.example.com',
    smtpPort: 587,
    smtpUser: 'noreply@example.com',
    smtpPassword: '********'
  },
  
  features: {
    filePreview: true,
    fileShare: true,
    knowledgeBase: true,
    smartQA: true,
    watermark: true,
    operationLog: true,
    dataBackup: true
  }
}

export const ragflowModels = [
  { id: 'bge-large-zh', name: 'BGE Large Chinese', type: 'embedding', description: '中文文本嵌入模型' },
  { id: 'text-embedding-ada-002', name: 'OpenAI Ada-002', type: 'embedding', description: 'OpenAI文本嵌入模型' },
  { id: 'qwen:7b', name: '通义千问 7B', type: 'llm', description: '阿里通义千问大语言模型' },
  { id: 'llama2:7b', name: 'Llama 2 7B', type: 'llm', description: 'Meta Llama 2大语言模型' },
  { id: 'chatglm3:6b', name: 'ChatGLM3 6B', type: 'llm', description: '智谱ChatGLM3大语言模型' }
]

export const promptTemplates = {
  doctor: `你是一位专业的医疗助手，请基于提供的医学文档回答问题。

回答要求：
1. 使用专业医学术语
2. 提供详细的诊断依据和病理机制
3. 引用具体的文档来源
4. 如有不确定，明确说明
5. 提供循证医学依据

文档内容：
{context}

问题：{question}

请基于以上文档内容，用专业的医学术语回答问题：`,
  
  patient: `你是一位友好的健康顾问，请用通俗易懂的语言回答问题。

回答要求：
1. 避免过多专业术语，如有请解释
2. 提供实用的健康建议
3. 必要时建议就医
4. 引用信息来源
5. 关心患者感受

文档内容：
{context}

问题：{question}

请用通俗易懂的语言回答问题：`,
  
  admin: `你是一位医学知识助手，请基于提供的文档回答问题。

文档内容：
{context}

问题：{question}

请基于文档内容回答：`
}

export function getSysConfig() {
  return { ...sysConfig }
}

export function updateSysConfig(newConfig) {
  Object.assign(sysConfig, newConfig)
  return { ...sysConfig }
}

export function getRagflowModels() {
  return ragflowModels
}

export function getPromptTemplates() {
  return promptTemplates
}

export function getPromptTemplateByRole(role) {
  return promptTemplates[role] || promptTemplates.patient
}

export default {
  sysConfig,
  ragflowModels,
  promptTemplates,
  getSysConfig,
  updateSysConfig,
  getRagflowModels,
  getPromptTemplates,
  getPromptTemplateByRole
}
