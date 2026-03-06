const metadataDB = new Map()

metadataDB.set('file001', {
  fileId: 'file001',
  patientId: 'P20240001',
  patientName: '王某',
  doctorId: 'D001',
  doctorName: '张医生',
  diagnosis: '高血压',
  visitDate: '2024-01-15',
  department: '心内科',
  visitType: 'outpatient',
  note: '患者血压偏高，建议定期复查'
})

metadataDB.set('file002', {
  fileId: 'file002',
  patientId: 'P20240002',
  patientName: '李某',
  doctorId: 'D002',
  doctorName: '李医生',
  diagnosis: '2 型糖尿病',
  visitDate: '2024-01-10',
  department: '内分泌科',
  visitType: 'inpatient',
  note: '血糖控制良好，继续当前治疗方案'
})

export default {
  mockGetMetadata(request) {
    const { fileId } = JSON.parse(request.body)
    const metadata = metadataDB.get(fileId)
    
    if (metadata) {
      return {
        code: 200,
        message: 'success',
        data: metadata
      }
    } else {
      return {
        code: 404,
        message: '元数据不存在',
        data: null
      }
    }
  },

  mockUpdateMetadata(request) {
    const { fileId, metadata } = request
    
    const updatedMetadata = {
      fileId,
      ...metadata,
      updateTime: new Date().toLocaleString()
    }
    
    metadataDB.set(fileId, updatedMetadata)
    
    return {
      code: 200,
      message: '更新成功',
      data: updatedMetadata
    }
  },

  mockCreateMetadata(request) {
    const { fileId, metadata } = request
    
    const newMetadata = {
      fileId,
      ...metadata,
      createTime: new Date().toLocaleString(),
      updateTime: new Date().toLocaleString()
    }
    
    metadataDB.set(fileId, newMetadata)
    
    return {
      code: 200,
      message: '创建成功',
      data: newMetadata
    }
  }
}
