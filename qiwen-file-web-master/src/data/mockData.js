/**
 * 模拟数据文件 - 用于演示截图
 */

// 当前登录用户信息
export const currentUser = {
    id: 4,
    username: 'admin_root',
    realName: '管理员',
    email: 'admin@hospital.com',
    phone: '13600136000',
    role: 'admin',
    department: '系统管理',
    hospital: '人民医院',
    storageQuota: 107374182400,
    usedStorage: 10737418240,
    status: 'active',
    createdTime: '2023-10-01 10:00',
    lastLoginTime: '2024-01-15 15:30'
  };

// 文件列表数据
export const fileList = [
  {
    id: 'file001',
    name: '王某病历_2024年1月',
    size: 2097152,
    sizeFormat: '2 MB',
    type: 'pdf',
    fileType: 'application/pdf',
    uploadTime: '2024-01-15 10:30',
    owner: '张医生',
    status: 'success',
    patientId: 'P001',
    patientName: '王某',
    fileCategory: '病历',
    metadata: {
      fileType: '病历',
      patientId: 'P001',
      patientName: '王某',
      doctorId: 'D001',
      doctorName: '张医生',
      diagnosis: '高血压',
      createdAt: '2024-01-15'
    }
  },
  {
    id: 'file002',
    name: '心电图检查报告_李某',
    size: 1048576,
    sizeFormat: '1 MB',
    type: 'jpg',
    fileType: 'image/jpeg',
    uploadTime: '2024-01-14 14:20',
    owner: '张医生',
    status: 'success',
    patientId: 'P002',
    patientName: '李某',
    fileCategory: '检查报告',
    metadata: {
      fileType: '检查报告',
      patientId: 'P002',
      patientName: '李某',
      doctorId: 'D001',
      doctorName: '张医生',
      diagnosis: '心律不齐',
      createdAt: '2024-01-14'
    }
  },
  {
    id: 'file003',
    name: 'CT影像资料_2024',
    size: 5242880,
    sizeFormat: '5 MB',
    type: 'dcm',
    fileType: 'application/dicom',
    uploadTime: '2024-01-13 09:15',
    owner: '张医生',
    status: 'success',
    patientId: 'P003',
    patientName: '陈某',
    fileCategory: '影像资料',
    metadata: {
      fileType: '影像资料',
      patientId: 'P003',
      patientName: '陈某',
      doctorId: 'D001',
      doctorName: '张医生',
      diagnosis: '肺炎',
      createdAt: '2024-01-13'
    }
  },
  {
    id: 'file004',
    name: '患者用药记录_2024年.',
    size: 524288,
    sizeFormat: '512 KB',
    type: 'docx',
    fileType: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
    uploadTime: '2024-01-12 16:45',
    owner: '张医生',
    status: 'success',
    patientId: 'P001',
    patientName: '王某',
    fileCategory: '用药记录',
    metadata: {
      fileType: '用药记录',
      patientId: 'P001',
      patientName: '王某',
      doctorId: 'D001',
      doctorName: '张医生',
      diagnosis: '高血压',
      createdAt: '2024-01-12'
    }
  },
  {
    id: 'file005',
    name: '实验室检查结果_葡萄糖.xlsx',
    size: 327680,
    sizeFormat: '320 KB',
    type: 'xlsx',
    fileType: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    uploadTime: '2024-01-11 11:20',
    owner: '张医生',
    status: 'success',
    patientId: 'P004',
    patientName: '赵某',
    fileCategory: '实验室检查',
    metadata: {
      fileType: '实验室检查',
      patientId: 'P004',
      patientName: '赵某',
      doctorId: 'D001',
      doctorName: '张医生',
      diagnosis: '糖尿病',
      createdAt: '2024-01-11'
    }
  },
  {
    id: 'file006',
    name: '医学文献_心脏疾病治疗新方法.pdf',
    size: 3145728,
    sizeFormat: '3 MB',
    type: 'pdf',
    fileType: 'application/pdf',
    uploadTime: '2024-01-10 13:50',
    owner: '张医生',
    status: 'success',
    patientId: null,
    patientName: '文献库',
    fileCategory: '医学文献',
    metadata: {
      fileType: '医学文献',
      title: '心脏疾病治疗新方法',
      author: '医学期刊',
      createdAt: '2024-01-10'
    }
  }
]

// 知识库列表
export const knowledgeBaseList = [
  {
    id: 'kb001',
    name: '临床心血管疾病知识库',
    description: '包含心血管疾病的诊断、治疗、用药等相关医学知识',
    fileCount: 45,
    status: 'ready', // ready | processing | failed
    createdTime: '2024-01-01 10:30',
    updatedTime: '2024-01-15 14:20',
    documentCount: 45,
    vectorized: true,
    owner: 'doctor_zhang',
    files: ['file001', 'file002', 'file003'],
    size: 104857600 // 100MB
  },
  {
    id: 'kb002',
    name: '常见疾病诊断标准库',
    description: '包含各类常见疾病的诊断标准和治疗指南',
    fileCount: 32,
    status: 'ready',
    createdTime: '2024-01-05 09:15',
    updatedTime: '2024-01-14 11:00',
    documentCount: 32,
    vectorized: true,
    owner: 'doctor_zhang',
    files: ['file004', 'file005'],
    size: 52428800 // 50MB
  },
  {
    id: 'kb003',
    name: '药物治疗指南',
    description: '各类药物的适应症、用法用量、禁忌等信息',
    fileCount: 58,
    status: 'processing',
    createdTime: '2024-01-10 14:30',
    updatedTime: '2024-01-15 15:00',
    documentCount: 58,
    vectorized: false,
    owner: 'doctor_zhang',
    files: [],
    size: 157286400 // 150MB
  },
  {
    id: 'kb004',
    name: '百科全书--医学知识库',
    description: '医学百科全书，包含各种疾病、症状、治疗方法等',
    fileCount: 120,
    status: 'ready',
    createdTime: '2023-12-01 08:00',
    updatedTime: '2024-01-15 10:00',
    documentCount: 120,
    vectorized: true,
    owner: 'admin',
    files: [],
    size: 524288000 // 500MB
  }
]

// 问答历史记录
export const chatHistory = [
  {
    id: 'chat001',
    question: '如何诊断和治疗高血压？',
    answer: '高血压的诊断主要通过血压测量来实现。成人血压≥140/90 mmHg定义为高血压。治疗包括：1. 非药物治疗：限制钠盐摄入、减肥、戒烟限酒、规律运动；2. 药物治疗：选择合适的降压药物，常见的有ACE抑制剂、β阻滞剂、钙通道阻滞剂、利尿剂等。',
    sources: [
      {
        fileId: 'file001',
        fileName: '王某病历_2024年1月',
        content: '患者诊断为高血压，已开始使用降压药物治疗...'
      },
      {
        fileId: 'file006',
        fileName: '医学文献_心脏疾病治疗新方法.pdf',
        content: '高血压是心血管疾病的主要危险因素...'
      }
    ],
    kbId: 'kb001',
    kbName: '临床心血管疾病知识库',
    timestamp: '2024-01-15 14:30',
    rating: 5,
    helpful: true
  },
  {
    id: 'chat002',
    question: '心律不齐的常见原因有哪些？',
    answer: '心律不齐可由多种原因引起，包括：1. 心脏器质性病变：冠心病、心肌炎、风湿性心脏病等；2. 电解质紊乱：低血钾、低血镁等；3. 甲状腺功能亢进；4. 神经因素：压力、焦虑等；5. 药物因素：某些药物副作用；6. 其他：睡眠不足、过度疲劳等。建议进行心电图检查以确诊。',
    sources: [
      {
        fileId: 'file002',
        fileName: '心电图检查报告_李某',
        content: '心电图提示患者存在心律不齐，建议进一步检查...'
      }
    ],
    kbId: 'kb001',
    kbName: '临床心血管疾病知识库',
    timestamp: '2024-01-14 16:15',
    rating: 4,
    helpful: true
  },
  {
    id: 'chat003',
    question: '糖尿病患者的用药是什么？',
    answer: '糖尿病的药物治疗取决于患者的类型和病情严重程度。1型糖尿病需要胰岛素治疗；2型糖尿病可选用：1. 二甲双胍：一线药物，改善胰岛素敏感性；2. DPP-4抑制剂：刺激胰岛素分泌；3. 磺脲类：刺激胰岛β细胞分泌胰岛素；4. 胰岛素：当口服药物效果不佳时使用。治疗目标是将血糖控制在合理范围内。',
    sources: [
      {
        fileId: 'file005',
        fileName: '实验室检查结果_葡萄糖.xlsx',
        content: '患者血浆葡萄糖浓度升高，诊断为2型糖尿病...'
      }
    ],
    kbId: 'kb002',
    kbName: '常见疾病诊断标准库',
    timestamp: '2024-01-13 10:45',
    rating: 4,
    helpful: true
  }
]

// 用户列表（管理员）
export const userList = [
  {
    id: 1,
    username: 'doctor_zhang',
    realName: '张医生',
    email: 'doctor@hospital.com',
    phone: '13800138000',
    role: 'doctor',
    department: '心内科',
    hospital: '人民医院',
    storageQuota: 10737418240,
    usedStorage: 3221225472,
    status: 'active',
    createdTime: '2023-12-01 10:00',
    lastLoginTime: '2024-01-15 14:30'
  },
  {
    id: 2,
    username: 'patient_wang',
    realName: '王某',
    email: 'patient@example.com',
    phone: '13900139000',
    role: 'patient',
    department: '门诊',
    hospital: '人民医院',
    storageQuota: 5368709120,
    usedStorage: 1073741824,
    status: 'active',
    createdTime: '2024-01-01 08:00',
    lastLoginTime: '2024-01-15 09:20'
  },
  {
    id: 3,
    username: 'doctor_li',
    realName: '李医生',
    email: 'doctor_li@hospital.com',
    phone: '13700137000',
    role: 'doctor',
    department: '外科',
    hospital: '人民医院',
    storageQuota: 10737418240,
    usedStorage: 5368709120,
    status: 'active',
    createdTime: '2023-11-15 09:30',
    lastLoginTime: '2024-01-15 11:15'
  },
  {
    id: 4,
    username: 'admin_root',
    realName: '管理员',
    email: 'admin@hospital.com',
    phone: '13600136000',
    role: 'admin',
    department: '系统管理',
    hospital: '人民医院',
    storageQuota: 107374182400,
    usedStorage: 10737418240,
    status: 'active',
    createdTime: '2023-10-01 10:00',
    lastLoginTime: '2024-01-15 15:30'
  },
  {
    id: 5,
    username: 'patient_li',
    realName: '李某',
    email: 'patient_li@example.com',
    phone: '13800138001',
    role: 'patient',
    department: '门诊',
    hospital: '人民医院',
    storageQuota: 5368709120,
    usedStorage: 536870912,
    status: 'inactive',
    createdTime: '2024-01-05 14:00',
    lastLoginTime: '2024-01-10 16:30'
  }
]

// 操作日志
export const operationLogs = [
  {
    id: 1,
    userId: 1,
    username: 'doctor_zhang',
    operation: '上传文件',
    operationType: 'upload',
    fileId: 'file001',
    fileName: '王某病历_2024年1月',
    details: '上传了文件：王某病历_2024年1月',
    status: 'success',
    ipAddress: '192.168.1.100',
    timestamp: '2024-01-15 14:30',
    module: '文件管理'
  },
  {
    id: 2,
    userId: 1,
    username: 'doctor_zhang',
    operation: '删除文件',
    operationType: 'delete',
    fileId: 'file002',
    fileName: '心电图检查报告_李某',
    details: '删除了文件：心电图检查报告_李某',
    status: 'success',
    ipAddress: '192.168.1.100',
    timestamp: '2024-01-15 14:15',
    module: '文件管理'
  },
  {
    id: 3,
    userId: 1,
    username: 'doctor_zhang',
    operation: '创建知识库',
    operationType: 'create_kb',
    kbId: 'kb001',
    kbName: '临床心血管疾病知识库',
    details: '创建了知识库：临床心血管疾病知识库',
    status: 'success',
    ipAddress: '192.168.1.100',
    timestamp: '2024-01-15 10:00',
    module: '知识库管理'
  },
  {
    id: 4,
    userId: 1,
    username: 'doctor_zhang',
    operation: '智能问答',
    operationType: 'chat',
    chatId: 'chat001',
    question: '如何诊断和治疗高血压？',
    details: '进行了智能问答：如何诊断和治疗高血压？',
    status: 'success',
    ipAddress: '192.168.1.100',
    timestamp: '2024-01-15 14:30',
    module: '智能问答'
  },
  {
    id: 5,
    userId: 4,
    username: 'admin_root',
    operation: '调整用户配额',
    operationType: 'modify_quota',
    targetUserId: 1,
    targetUsername: 'doctor_zhang',
    details: '将用户doctor_zhang的存储配额从10GB调整到15GB',
    status: 'success',
    ipAddress: '192.168.1.101',
    timestamp: '2024-01-15 09:30',
    module: '用户管理'
  }
]

// 系统监控数据
export const systemMonitor = {
  cpuUsage: 45,
  memoryUsage: 62,
  diskUsage: 38,
  networkIn: 125,
  networkOut: 87,
  activeSessions: 28,
  totalUsers: 5,
  totalFiles: 6,
  totalStorage: 524288000,
  databaseStatus: 'normal',
  redisStatus: 'normal',
  minioStatus: 'normal',
  ragflowStatus: 'normal',
  uptime: '45天12小时30分钟',
  lastBackupTime: '2024-01-15 02:00',
  cpuHistory: [
    { time: '00:00', value: 35 },
    { time: '04:00', value: 28 },
    { time: '08:00', value: 42 },
    { time: '12:00', value: 58 },
    { time: '16:00', value: 45 },
    { time: '20:00', value: 52 },
    { time: '23:59', value: 48 }
  ],
  memoryHistory: [
    { time: '00:00', value: 50 },
    { time: '04:00', value: 45 },
    { time: '08:00', value: 55 },
    { time: '12:00', value: 71 },
    { time: '16:00', value: 62 },
    { time: '20:00', value: 68 },
    { time: '23:59', value: 64 }
  ]
}

// 系统配置
export const sysConfig = {
  minioUrl: 'http://minio.example.com:9000',
  minioAccessKey: 'minioadmin',
  ragflowUrl: 'http://ragflow.example.com:9380',
  ragflowApiKey: 'aeafe8de-4d3a-459e-ae5b-xxxx',
  ollamaUrl: 'http://ollama.example.com:11434',
  ollamaModel: 'llama2',
  topK: 5,
  promptTemplate: '根据以下文档内容回答问题：{content}\n问题：{question}\n回答：',
  maxUploadSize: 104857600, // 100MB
  storageQuotaDefault: 10737418240, // 10GB
  tokenExpiration: 86400, // 24小时
  emailEnabled: true,
  wechatEnabled: false
}

// 分享记录
export const shareRecords = [
  {
    id: 'share001',
    fileId: 'file001',
    fileName: '王某病历_2024年1月',
    shareCode: 'ABCD1234',
    shareUrl: 'http://example.com/share/ABCD1234',
    password: '123456',
    expireTime: '2024-02-15 14:30',
    downloadCount: 5,
    shareTime: '2024-01-15 14:30',
    ownerName: '张医生'
  },
  {
    id: 'share002',
    fileId: 'file002',
    fileName: '心电图检查报告_李某',
    shareCode: 'EFGH5678',
    shareUrl: 'http://example.com/share/EFGH5678',
    password: null,
    expireTime: '2024-01-25 10:00',
    downloadCount: 2,
    shareTime: '2024-01-12 10:15',
    ownerName: '张医生'
  }
]

export default {
  currentUser,
  fileList,
  knowledgeBaseList,
  chatHistory,
  userList,
  operationLogs,
  systemMonitor,
  sysConfig,
  shareRecords
}
