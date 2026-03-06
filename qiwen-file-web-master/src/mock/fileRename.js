const renameSuggestionsDB = new Map()

renameSuggestionsDB.set('file001', {
  fileId: 'file001',
  originalName: '王某病历_2024 年 1 月.pdf',
  suggestions: [
    '王某_门诊病历_高血压_2024-01-15.pdf',
    '心内科_王某_高血压_初诊_2024-01-15.pdf',
    '病历_王某_男 45 岁_高血压 1 级_2024-01-15.pdf'
  ],
  generatedTime: '2024-01-15 16:00'
})

renameSuggestionsDB.set('file002', {
  fileId: 'file002',
  originalName: '李某糖尿病检查报告.docx',
  suggestions: [
    '李某_复查报告_2 型糖尿病_2024-01-10.docx',
    '内分泌科_李某_糖尿病_复查_2024-01-10.docx',
    '检查报告_李某_女 58 岁_2 型糖尿病_2024-01-10.docx'
  ],
  generatedTime: '2024-01-10 14:30'
})

renameSuggestionsDB.set('file003', {
  fileId: 'file003',
  originalName: '张某胸部 CT 报告.pdf',
  suggestions: [
    '张某_CT 报告_肺炎_2024-01-12.pdf',
    '放射科_张某_胸部 CT_肺炎_2024-01-12.pdf',
    '检查报告_张某_男 62 岁_右下肺肺炎_2024-01-12.pdf'
  ],
  generatedTime: '2024-01-12 09:15'
})

export default {
  mockGetRenameSuggestions(request) {
    const { fileId, originalName } = request
    
    let suggestions = renameSuggestionsDB.get(fileId)
    
    if (!suggestions) {
      const departments = ['心内科', '内分泌科', '呼吸科', '消化科', '神经科', '骨科']
      const diagnoses = ['高血压', '糖尿病', '肺炎', '胃炎', '冠心病', '骨折']
      const visitTypes = ['门诊', '住院', '急诊', '复查']
      const randomDate = new Date().toISOString().split('T')[0]
      
      const randomDept = departments[Math.floor(Math.random() * departments.length)]
      const randomDiagnosis = diagnoses[Math.floor(Math.random() * diagnoses.length)]
      const randomVisitType = visitTypes[Math.floor(Math.random() * visitTypes.length)]
      
      suggestions = {
        fileId: fileId,
        originalName: originalName || `文件_${fileId}.pdf`,
        suggestions: [
          `${randomDept}_${originalName || '患者'}_${randomDiagnosis}_${randomDate}.pdf`,
          `${randomVisitType}_${originalName || '患者'}_${randomDate}.pdf`,
          `病历_${originalName || '患者'}_${randomDiagnosis}_${randomDate}.pdf`
        ],
        generatedTime: new Date().toLocaleString()
      }
      
      renameSuggestionsDB.set(fileId, suggestions)
    }
    
    return {
      code: 200,
      message: 'success',
      data: suggestions
    }
  }
}
