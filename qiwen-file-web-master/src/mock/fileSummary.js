const summaryDB = new Map()

summaryDB.set('file001', {
  fileId: 'file001',
  fileName: '王某病历_2024 年 1 月.pdf',
  summary: '患者王某，男，45 岁，主诉头晕、头痛 1 周。既往体健，无慢性病史。体格检查：血压 150/95mmHg，心率 78 次/分，律齐。辅助检查：心电图示左室高电压，血脂偏高。诊断：高血压 1 级。治疗方案：1. 低盐低脂饮食；2. 适量运动；3. 口服硝苯地平控释片 30mg qd；4. 定期监测血压，2 周后复诊。',
  generatedTime: '2024-01-15 16:00',
  status: 'completed'
})

summaryDB.set('file002', {
  fileId: 'file002',
  fileName: '李某糖尿病检查报告.docx',
  summary: '患者李某，女，58 岁，确诊 2 型糖尿病 3 年。本次复查空腹血糖 7.8mmol/L，餐后 2 小时血糖 11.2mmol/L，糖化血红蛋白 7.5%。目前使用二甲双胍 0.5g tid 治疗。建议：1. 调整饮食结构，控制碳水化合物摄入；2. 增加运动量；3. 加用阿卡波糖 50mg tid 控制餐后血糖；4. 1 个月后复查血糖和糖化血红蛋白。',
  generatedTime: '2024-01-10 14:30',
  status: 'completed'
})

summaryDB.set('file003', {
  fileId: 'file003',
  fileName: '张某胸部 CT 报告.pdf',
  summary: '患者张某，男，62 岁，因咳嗽、咳痰 2 周就诊。胸部 CT 平扫显示：双肺纹理增多、紊乱，右下肺可见斑片状高密度影，边界模糊。纵隔淋巴结未见明显肿大。印象：1. 右下肺肺炎；2. 双肺慢性支气管炎。建议抗感染治疗后复查。',
  generatedTime: '2024-01-12 09:15',
  status: 'completed'
})

export default {
  mockGenerateSummary(request) {
    const { fileIds } = request
    
    const summaries = []
    
    fileIds.forEach(fileId => {
      const existingSummary = summaryDB.get(fileId)
      
      if (existingSummary) {
        summaries.push(existingSummary)
      } else {
        const mockSummary = {
          fileId: fileId,
          fileName: `文件_${fileId}.pdf`,
          summary: '这是一个自动生成的文档摘要。该文档包含重要的医疗信息，建议仔细查阅。摘要内容涵盖了文档的主要诊断、治疗方案和随访建议。',
          generatedTime: new Date().toLocaleString(),
          status: 'completed'
        }
        summaryDB.set(fileId, mockSummary)
        summaries.push(mockSummary)
      }
    })
    
    return {
      code: 200,
      message: 'success',
      data: {
        summaries: summaries
      }
    }
  },

  mockGetSummary(request) {
    const { fileId } = request
    const summary = summaryDB.get(fileId)
    
    if (summary) {
      return {
        code: 200,
        message: 'success',
        data: summary
      }
    } else {
      return {
        code: 404,
        message: '摘要不存在',
        data: null
      }
    }
  }
}
