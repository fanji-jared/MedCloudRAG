<template>
  <el-dialog
    title="医疗元数据管理"
    :visible.sync="visible"
    width="600px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <el-form :model="metadataForm" :rules="rules" ref="metadataForm" label-width="100px">
      <el-form-item label="文件名">
        <el-input :value="fileInfo.fileName" disabled />
      </el-form-item>
      <el-form-item label="文件分类" prop="fileCategory">
        <el-select v-model="metadataForm.fileCategory" placeholder="请选择文件分类" style="width: 100%">
          <el-option label="病历" value="病历" />
          <el-option label="检查报告" value="检查报告" />
          <el-option label="影像资料" value="影像资料" />
          <el-option label="处方" value="处方" />
          <el-option label="实验室检查" value="实验室检查" />
          <el-option label="医学文献" value="医学文献" />
          <el-option label="其他" value="其他" />
        </el-select>
      </el-form-item>
      <el-divider content-position="left">患者信息</el-divider>
      <el-form-item label="患者ID" prop="patientId">
        <el-input v-model="metadataForm.patientId" placeholder="请输入患者ID" />
      </el-form-item>
      <el-form-item label="患者姓名" prop="patientName">
        <el-input v-model="metadataForm.patientName" placeholder="请输入患者姓名" />
      </el-form-item>
      <el-divider content-position="left">诊疗信息</el-divider>
      <el-form-item label="诊断结果" prop="diagnosis">
        <el-input v-model="metadataForm.diagnosis" placeholder="请输入诊断结果" />
      </el-form-item>
      <el-form-item label="就诊日期" prop="visitDate">
        <el-date-picker
          v-model="metadataForm.visitDate"
          type="date"
          placeholder="选择就诊日期"
          value-format="yyyy-MM-dd"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="科室" prop="department">
        <el-select v-model="metadataForm.department" placeholder="请选择科室" style="width: 100%">
          <el-option label="心内科" value="心内科" />
          <el-option label="外科" value="外科" />
          <el-option label="内科" value="内科" />
          <el-option label="呼吸科" value="呼吸科" />
          <el-option label="内分泌科" value="内分泌科" />
          <el-option label="神经科" value="神经科" />
          <el-option label="妇产科" value="妇产科" />
          <el-option label="儿科" value="儿科" />
          <el-option label="其他" value="其他" />
        </el-select>
      </el-form-item>
      <el-form-item label="医生备注" prop="note">
        <el-input
          type="textarea"
          v-model="metadataForm.note"
          :rows="3"
          placeholder="请输入医生备注"
        />
      </el-form-item>
    </el-form>
    <div slot="footer">
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="loading">保存</el-button>
    </div>
  </el-dialog>
</template>

<script>
import { getFileMetadata, saveFileMetadata } from '_r/file.js'

export default {
  name: 'MedicalMetadataDialog',
  data() {
    return {
      visible: false,
      loading: false,
      fileInfo: {},
      metadataForm: {
        userFileId: '',
        fileCategory: '',
        patientId: '',
        patientName: '',
        diagnosis: '',
        visitDate: '',
        department: '',
        note: ''
      },
      rules: {
        fileCategory: [{ required: true, message: '请选择文件分类', trigger: 'change' }]
      }
    }
  },
  watch: {
    visible(val) {
      if (val && this.fileInfo && this.fileInfo.userFileId) {
        this.loadMetadata()
      }
    }
  },
  methods: {
    async loadMetadata() {
      this.loading = true
      try {
        const res = await getFileMetadata(this.fileInfo.userFileId)
        if (res.success && res.data) {
          this.metadataForm = {
            userFileId: res.data.userFileId || this.fileInfo.userFileId,
            fileCategory: res.data.fileCategory || '',
            patientId: res.data.patientId || '',
            patientName: res.data.patientName || '',
            diagnosis: res.data.diagnosis || '',
            visitDate: res.data.visitDate || '',
            department: res.data.department || '',
            note: res.data.note || ''
          }
        } else {
          this.resetForm()
        }
      } catch (e) {
        console.error('加载元数据失败:', e)
        this.resetForm()
      } finally {
        this.loading = false
      }
    },
    resetForm() {
      this.metadataForm = {
        userFileId: this.fileInfo.userFileId,
        fileCategory: '',
        patientId: '',
        patientName: '',
        diagnosis: '',
        visitDate: '',
        department: '',
        note: ''
      }
    },
    handleClose() {
      this.visible = false
      if (this.$refs.metadataForm) {
        this.$refs.metadataForm.resetFields()
      }
      this.callback('cancel')
    },
    async handleSubmit() {
      this.$refs.metadataForm.validate(async (valid) => {
        if (valid) {
          this.loading = true
          try {
            const submitData = {
              ...this.metadataForm,
              userFileId: this.fileInfo.userFileId
            }
            const res = await saveFileMetadata(submitData)
            if (res.success) {
              this.$message.success('元数据保存成功')
              this.callback('confirm', this.metadataForm)
            } else {
              this.$message.error(res.message || '保存失败')
            }
          } catch (e) {
            console.error('保存元数据失败:', e)
            this.$message.error('保存失败')
          } finally {
            this.loading = false
          }
        }
      })
    }
  }
}
</script>

<style lang="stylus" scoped>
.el-divider
  margin 15px 0
</style>
