/**
 * 智能问答相关模拟数据
 */

export const DOCTOR_PROMPT_TEMPLATE = `你是一位专业的医疗助手，请基于提供的医学文档回答问题。

回答要求：
1. 使用专业医学术语
2. 提供详细的诊断依据和病理机制
3. 引用具体的文档来源
4. 如有不确定，明确说明
5. 提供循证医学依据

文档内容：
{context}

问题：{question}

请基于以上文档内容，用专业的医学术语回答问题：`

export const PATIENT_PROMPT_TEMPLATE = `你是一位友好的健康顾问，请用通俗易懂的语言回答问题。

回答要求：
1. 避免过多专业术语，如有请解释
2. 提供实用的健康建议
3. 必要时建议就医
4. 引用信息来源
5. 关心患者感受

文档内容：
{context}

问题：{question}

请用通俗易懂的语言回答问题：`

export const ADMIN_PROMPT_TEMPLATE = `你是一位医学知识助手，请基于提供的文档回答问题。

文档内容：
{context}

问题：{question}

请基于文档内容回答：`

export const chatHistory = [
  {
    id: 'chat001',
    sessionId: 'session001',
    question: '如何诊断和治疗高血压？',
    answer: '高血压的诊断主要通过血压测量来实现。成人血压≥140/90 mmHg定义为高血压。治疗包括：\n\n**诊断标准：**\n- 收缩压≥140 mmHg和/或舒张压≥90 mmHg\n- 需在不同日测量3次以上确认\n\n**非药物治疗：**\n1. 限制钠盐摄入（<6g/天）\n2. 减肥控制体重\n3. 戒烟限酒\n4. 规律有氧运动\n5. 心理平衡\n\n**药物治疗：**\n1. ACE抑制剂（如卡托普利）\n2. ARB类（如缬沙坦）\n3. β受体阻滞剂\n4. 钙通道阻滞剂（如氨氯地平）\n5. 利尿剂\n\n治疗目标是将血压控制在<140/90 mmHg，合并糖尿病或肾病者<130/80 mmHg。',
    sources: [
      {
        fileId: 'file001',
        fileName: '王某病历_2024年1月',
        content: '患者诊断为高血压，已开始使用降压药物治疗...',
        relevance: 0.95
      },
      {
        fileId: 'file006',
        fileName: '医学文献_心脏疾病治疗新方法.pdf',
        content: '高血压是心血管疾病的主要危险因素...',
        relevance: 0.88
      }
    ],
    kbId: 'kb001',
    kbName: '临床心血管疾病知识库',
    timestamp: '2024-01-15 14:30',
    rating: 5,
    helpful: true,
    userId: 1,
    modelUsed: 'qwen:7b',
    responseTime: 2.5
  },
  {
    id: 'chat002',
    sessionId: 'session001',
    question: '心律不齐的常见原因有哪些？',
    answer: '心律不齐可由多种原因引起，主要包括：\n\n**心脏器质性病变：**\n- 冠心病\n- 心肌炎\n- 风湿性心脏病\n- 心肌病\n\n**电解质紊乱：**\n- 低血钾\n- 低血镁\n- 高血钾\n\n**内分泌因素：**\n- 甲状腺功能亢进\n- 糖尿病\n\n**神经因素：**\n- 精神压力\n- 焦虑\n- 睡眠不足\n\n**药物因素：**\n- 某些抗生素\n- 抗抑郁药\n- 兴奋剂\n\n建议进行心电图检查以确诊，必要时做24小时动态心电图监测。',
    sources: [
      {
        fileId: 'file002',
        fileName: '心电图检查报告_李某',
        content: '心电图提示患者存在心律不齐，建议进一步检查...',
        relevance: 0.92
      }
    ],
    kbId: 'kb001',
    kbName: '临床心血管疾病知识库',
    timestamp: '2024-01-15 14:35',
    rating: 4,
    helpful: true,
    userId: 1,
    modelUsed: 'qwen:7b',
    responseTime: 2.1
  },
  {
    id: 'chat003',
    sessionId: 'session002',
    question: '糖尿病患者应该如何用药？',
    answer: '糖尿病的药物治疗需要根据患者的具体情况来制定方案：\n\n**1型糖尿病：**\n- 必须使用胰岛素治疗\n- 需终身注射胰岛素\n\n**2型糖尿病：**\n\n一线药物：\n- 二甲双胍：改善胰岛素敏感性，降低肝糖输出\n\n二线药物：\n- DPP-4抑制剂：促进胰岛素分泌\n- SGLT-2抑制剂：促进尿糖排出\n- GLP-1受体激动剂：延缓胃排空，促进胰岛素分泌\n\n其他药物：\n- 磺脲类：刺激胰岛β细胞分泌胰岛素\n- α-糖苷酶抑制剂：延缓碳水化合物吸收\n\n**胰岛素治疗：**\n当口服药物效果不佳时使用\n\n治疗目标：\n- 空腹血糖：4.4-7.0 mmol/L\n- 餐后2小时血糖：<10.0 mmol/L\n- 糖化血红蛋白：<7.0%',
    sources: [
      {
        fileId: 'file005',
        fileName: '实验室检查结果_葡萄糖.xlsx',
        content: '患者血浆葡萄糖浓度升高，诊断为2型糖尿病...',
        relevance: 0.96
      }
    ],
    kbId: 'kb002',
    kbName: '常见疾病诊断标准库',
    timestamp: '2024-01-13 10:45',
    rating: 4,
    helpful: true,
    userId: 1,
    modelUsed: 'qwen:7b',
    responseTime: 2.8
  },
  {
    id: 'chat004',
    sessionId: 'session003',
    question: '高血压患者日常需要注意什么？',
    answer: '高血压患者在日常生活中需要注意以下几点：\n\n**饮食方面：**\n- 控制盐的摄入，每天不超过6克\n- 多吃新鲜蔬菜水果\n- 限制高脂肪、高胆固醇食物\n- 适量饮水，避免暴饮暴食\n\n**运动方面：**\n- 坚持适度有氧运动，如散步、慢跑、游泳\n- 每周运动3-5次，每次30分钟左右\n- 避免剧烈运动和突然用力\n\n**生活习惯：**\n- 戒烟限酒\n- 保持规律作息\n- 避免情绪波动\n- 控制体重\n\n**用药方面：**\n- 按时服药，不可自行停药\n- 定期监测血压\n- 定期复查\n\n**注意事项：**\n- 如出现头晕、头痛加重，应及时就医\n- 定期检查心、脑、肾等器官功能',
    sources: [
      {
        fileId: 'file001',
        fileName: '王某病历_2024年1月',
        content: '高血压患者日常护理注意事项...',
        relevance: 0.89
      }
    ],
    kbId: 'kb001',
    kbName: '临床心血管疾病知识库',
    timestamp: '2024-01-15 09:20',
    rating: 5,
    helpful: true,
    userId: 2,
    modelUsed: 'qwen:7b',
    responseTime: 2.3
  }
]

export const chatSessions = [
  {
    id: 'session001',
    userId: 1,
    kbId: 'kb001',
    title: '高血压诊疗咨询',
    createdTime: '2024-01-15 14:00',
    updateTime: '2024-01-15 14:30',
    messageCount: 2,
    pinned: true
  },
  {
    id: 'session002',
    userId: 1,
    kbId: 'kb002',
    title: '糖尿病用药咨询',
    createdTime: '2024-01-13 10:30',
    updateTime: '2024-01-13 10:45',
    messageCount: 1,
    pinned: false
  },
  {
    id: 'session003',
    userId: 2,
    kbId: 'kb001',
    title: '健康咨询',
    createdTime: '2024-01-15 09:00',
    updateTime: '2024-01-15 09:20',
    messageCount: 1,
    pinned: false
  }
]

export function getChatHistoryByUser(userId) {
  return chatHistory.filter(c => c.userId === userId)
}

export function getChatHistoryByKb(kbId) {
  return chatHistory.filter(c => c.kbId === kbId)
}

export function getChatHistoryBySession(sessionId) {
  return chatHistory.filter(c => c.sessionId === sessionId)
}

export function getSessionsByUser(userId) {
  return chatSessions.filter(s => s.userId === userId)
}

export function getPromptTemplate(role) {
  switch (role) {
    case 'doctor':
      return DOCTOR_PROMPT_TEMPLATE
    case 'patient':
      return PATIENT_PROMPT_TEMPLATE
    case 'admin':
      return ADMIN_PROMPT_TEMPLATE
    default:
      return PATIENT_PROMPT_TEMPLATE
  }
}

export function generateMockAnswer(question, kbId) {
  const kbAnswers = {
    'kb001': {
      question: question,
      answer: `基于知识库中的医学文献，针对您的问题"${question}"，以下是相关回答：\n\n根据临床心血管疾病知识库的内容，该问题涉及心血管疾病的诊断和治疗。建议结合具体病历资料进行分析，必要时进行进一步检查。\n\n如需更详细的诊断建议，请咨询专业医生。`,
      sources: [
        { fileId: 'file001', fileName: '王某病历_2024年1月', content: '相关医学内容...', relevance: 0.9 }
      ]
    },
    'kb002': {
      question: question,
      answer: `基于常见疾病诊断标准库，针对您的问题"${question}"，以下是相关回答：\n\n根据诊断标准库的内容，建议参考相关疾病的诊断标准和治疗指南。具体治疗方案需结合患者实际情况制定。`,
      sources: [
        { fileId: 'file004', fileName: '患者用药记录_2024年.xlsx', content: '相关医学内容...', relevance: 0.88 }
      ]
    }
  }
  
  return kbAnswers[kbId] || {
    question: question,
    answer: `针对您的问题"${question}"，当前知识库中暂未找到相关信息。建议您尝试更换问题或向知识库中添加相关文档。`,
    sources: []
  }
}

export default {
  DOCTOR_PROMPT_TEMPLATE,
  PATIENT_PROMPT_TEMPLATE,
  ADMIN_PROMPT_TEMPLATE,
  chatHistory,
  chatSessions,
  getChatHistoryByUser,
  getChatHistoryByKb,
  getChatHistoryBySession,
  getSessionsByUser,
  getPromptTemplate,
  generateMockAnswer
}
