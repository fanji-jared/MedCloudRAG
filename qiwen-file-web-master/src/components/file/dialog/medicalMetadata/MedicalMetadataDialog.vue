<template>
  <el-dialog title="医疗元数据管理" :visible.sync="visible" width="600px" :close-on-click-modal="false" @close="handleClose">
    <el-form :model="metadataForm" :rules="currentRules" ref="metadataForm" label-width="100px">
      <el-form-item label="文件名"><el-input :value="fileInfo.fileName" disabled /></el-form-item>
      <el-form-item label="文件分类" prop="fileCategory">
        <el-select v-model="metadataForm.fileCategory" placeholder="请选择文件分类" style="width: 100%" @change="handleCategoryChange">
          <el-option label="病历" value="病历" /><el-option label="检查报告" value="检查报告" /><el-option label="影像资料" value="影像资料" /><el-option label="处方" value="处方" /><el-option label="实验室检查" value="实验室检查" /><el-option label="医学文献" value="医学文献" /><el-option label="其他" value="其他" />
        </el-select>
      </el-form-item>

      <!-- 病历分类字段 -->
      <template v-if="metadataForm.fileCategory === '病历'">
        <el-divider content-position="left">患者信息</el-divider>
        <el-form-item label="患者姓名" prop="patientName"><el-input v-model="metadataForm.patientName" placeholder="请输入患者姓名" /></el-form-item>
        <el-form-item label="患者ID" prop="patientId"><el-input v-model="metadataForm.patientId" placeholder="请输入患者ID" /></el-form-item>
        <el-divider content-position="left">诊疗信息</el-divider>
        <el-form-item label="主治医生" prop="doctorName"><el-input v-model="metadataForm.doctorName" placeholder="请输入主治医生" /></el-form-item>
        <el-form-item label="科室" prop="department"><el-select v-model="metadataForm.department" placeholder="请选择科室" style="width: 100%"><el-option label="心内科" value="心内科" /><el-option label="外科" value="外科" /><el-option label="内科" value="内科" /><el-option label="呼吸科" value="呼吸科" /><el-option label="内分泌科" value="内分泌科" /><el-option label="神经科" value="神经科" /><el-option label="妇产科" value="妇产科" /><el-option label="儿科" value="儿科" /><el-option label="其他" value="其他" /></el-select></el-form-item>
        <el-form-item label="诊断" prop="diagnosis"><el-input v-model="metadataForm.diagnosis" type="textarea" :rows="2" placeholder="请输入诊断" /></el-form-item>
        <el-form-item label="就诊日期" prop="visitDate"><el-date-picker v-model="metadataForm.visitDate" type="date" placeholder="选择就诊日期" value-format="yyyy-MM-dd" style="width: 100%" /></el-form-item>
        <el-form-item label="就诊类型" prop="visitType"><el-select v-model="metadataForm.visitType" placeholder="请选择" style="width: 100%"><el-option label="门诊" value="门诊" /><el-option label="住院" value="住院" /><el-option label="急诊" value="急诊" /></el-select></el-form-item>
      </template>

      <!-- 检查报告分类字段 -->
      <template v-if="metadataForm.fileCategory === '检查报告'">
        <el-divider content-position="left">患者信息</el-divider>
        <el-form-item label="患者姓名" prop="patientName"><el-input v-model="metadataForm.patientName" placeholder="请输入患者姓名" /></el-form-item>
        <el-form-item label="患者ID" prop="patientId"><el-input v-model="metadataForm.patientId" placeholder="请输入患者ID" /></el-form-item>
        <el-divider content-position="left">检查信息</el-divider>
        <el-form-item label="检查类型" prop="examType"><el-input v-model="metadataForm.examType" placeholder="如：CT、MRI、X光等" /></el-form-item>
        <el-form-item label="检查部位" prop="examPart"><el-input v-model="metadataForm.examPart" placeholder="请输入检查部位" /></el-form-item>
        <el-form-item label="检查日期" prop="examDate"><el-date-picker v-model="metadataForm.examDate" type="date" placeholder="选择检查日期" value-format="yyyy-MM-dd" style="width: 100%" /></el-form-item>
        <el-form-item label="报告医生" prop="doctorName"><el-input v-model="metadataForm.doctorName" placeholder="请输入报告医生" /></el-form-item>
        <el-form-item label="科室" prop="department"><el-select v-model="metadataForm.department" placeholder="请选择科室" style="width: 100%"><el-option label="心内科" value="心内科" /><el-option label="外科" value="外科" /><el-option label="内科" value="内科" /><el-option label="呼吸科" value="呼吸科" /><el-option label="内分泌科" value="内分泌科" /><el-option label="神经科" value="神经科" /><el-option label="妇产科" value="妇产科" /><el-option label="儿科" value="儿科" /><el-option label="其他" value="其他" /></el-select></el-form-item>
      </template>

      <!-- 影像资料分类字段 -->
      <template v-if="metadataForm.fileCategory === '影像资料'">
        <el-divider content-position="left">患者信息</el-divider>
        <el-form-item label="患者姓名" prop="patientName"><el-input v-model="metadataForm.patientName" placeholder="请输入患者姓名" /></el-form-item>
        <el-form-item label="患者ID" prop="patientId"><el-input v-model="metadataForm.patientId" placeholder="请输入患者ID" /></el-form-item>
        <el-divider content-position="left">影像信息</el-divider>
        <el-form-item label="影像类型" prop="imagingType"><el-input v-model="metadataForm.imagingType" placeholder="如：CT、MRI、超声等" /></el-form-item>
        <el-form-item label="影像部位" prop="imagingPart"><el-input v-model="metadataForm.imagingPart" placeholder="请输入影像部位" /></el-form-item>
        <el-form-item label="影像日期" prop="imagingDate"><el-date-picker v-model="metadataForm.imagingDate" type="date" placeholder="选择影像日期" value-format="yyyy-MM-dd" style="width: 100%" /></el-form-item>
        <el-form-item label="诊断医生" prop="doctorName"><el-input v-model="metadataForm.doctorName" placeholder="请输入诊断医生" /></el-form-item>
      </template>

      <!-- 处方分类字段 -->
      <template v-if="metadataForm.fileCategory === '处方'">
        <el-divider content-position="left">患者信息</el-divider>
        <el-form-item label="患者姓名" prop="patientName"><el-input v-model="metadataForm.patientName" placeholder="请输入患者姓名" /></el-form-item>
        <el-form-item label="患者ID" prop="patientId"><el-input v-model="metadataForm.patientId" placeholder="请输入患者ID" /></el-form-item>
        <el-divider content-position="left">处方信息</el-divider>
        <el-form-item label="开方医生" prop="doctorName"><el-input v-model="metadataForm.doctorName" placeholder="请输入开方医生" /></el-form-item>
        <el-form-item label="科室" prop="department"><el-select v-model="metadataForm.department" placeholder="请选择科室" style="width: 100%"><el-option label="心内科" value="心内科" /><el-option label="外科" value="外科" /><el-option label="内科" value="内科" /><el-option label="呼吸科" value="呼吸科" /><el-option label="内分泌科" value="内分泌科" /><el-option label="神经科" value="神经科" /><el-option label="妇产科" value="妇产科" /><el-option label="儿科" value="儿科" /><el-option label="其他" value="其他" /></el-select></el-form-item>
        <el-form-item label="开方日期" prop="prescriptionDate"><el-date-picker v-model="metadataForm.prescriptionDate" type="date" placeholder="选择开方日期" value-format="yyyy-MM-dd" style="width: 100%" /></el-form-item>
        <el-form-item label="药品信息" prop="medicationInfo"><el-input v-model="metadataForm.medicationInfo" type="textarea" :rows="3" placeholder="请输入药品信息" /></el-form-item>
      </template>

      <!-- 实验室检查分类字段 -->
      <template v-if="metadataForm.fileCategory === '实验室检查'">
        <el-divider content-position="left">患者信息</el-divider>
        <el-form-item label="患者姓名" prop="patientName"><el-input v-model="metadataForm.patientName" placeholder="请输入患者姓名" /></el-form-item>
        <el-form-item label="患者ID" prop="patientId"><el-input v-model="metadataForm.patientId" placeholder="请输入患者ID" /></el-form-item>
        <el-divider content-position="left">检验信息</el-divider>
        <el-form-item label="检验类型" prop="testType"><el-input v-model="metadataForm.testType" placeholder="如：血常规、尿常规等" /></el-form-item>
        <el-form-item label="检验日期" prop="testDate"><el-date-picker v-model="metadataForm.testDate" type="date" placeholder="选择检验日期" value-format="yyyy-MM-dd" style="width: 100%" /></el-form-item>
        <el-form-item label="检验医生" prop="doctorName"><el-input v-model="metadataForm.doctorName" placeholder="请输入检验医生" /></el-form-item>
        <el-form-item label="科室" prop="department"><el-select v-model="metadataForm.department" placeholder="请选择科室" style="width: 100%"><el-option label="心内科" value="心内科" /><el-option label="外科" value="外科" /><el-option label="内科" value="内科" /><el-option label="呼吸科" value="呼吸科" /><el-option label="内分泌科" value="内分泌科" /><el-option label="神经科" value="神经科" /><el-option label="妇产科" value="妇产科" /><el-option label="儿科" value="儿科" /><el-option label="其他" value="其他" /></el-select></el-form-item>
      </template>

      <!-- 医学文献分类字段 -->
      <template v-if="metadataForm.fileCategory === '医学文献'">
        <el-divider content-position="left">文献信息</el-divider>
        <el-form-item label="文献标题" prop="title"><el-input v-model="metadataForm.title" placeholder="请输入文献标题" /></el-form-item>
        <el-form-item label="作者" prop="authors"><el-input v-model="metadataForm.authors" placeholder="多个作者用逗号分隔" /></el-form-item>
        <el-form-item label="发表日期" prop="publishDate"><el-date-picker v-model="metadataForm.publishDate" type="date" placeholder="选择发表日期" value-format="yyyy-MM-dd" style="width: 100%" /></el-form-item>
        <el-form-item label="期刊" prop="journal"><el-input v-model="metadataForm.journal" placeholder="请输入期刊名称" /></el-form-item>
        <el-form-item label="关键词" prop="keywords"><el-input v-model="metadataForm.keywords" placeholder="多个关键词用逗号分隔" /></el-form-item>
        <el-form-item label="摘要" prop="abstract"><el-input v-model="metadataForm.abstract" type="textarea" :rows="3" placeholder="请输入摘要" /></el-form-item>
      </template>

      <!-- 其他分类字段 -->
      <template v-if="metadataForm.fileCategory === '其他'">
        <el-divider content-position="left">基本信息</el-divider>
        <el-form-item label="患者姓名" prop="patientName"><el-input v-model="metadataForm.patientName" placeholder="请输入患者姓名" /></el-form-item>
        <el-form-item label="患者ID" prop="patientId"><el-input v-model="metadataForm.patientId" placeholder="请输入患者ID" /></el-form-item>
        <el-form-item label="备注" prop="note"><el-input v-model="metadataForm.note" type="textarea" :rows="3" placeholder="请输入备注" /></el-form-item>
      </template>
    </el-form>
    <div slot="footer">
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="loading">保存</el-button>
    </div>
  </el-dialog>
</template>

<script>
import { getFileMetadata, saveFileMetadata } from '_r/file.js'

const CATEGORY_FIELDS = {
  '病历': ['patientName', 'patientId', 'doctorName', 'department', 'diagnosis', 'visitDate', 'visitType'],
  '检查报告': ['patientName', 'patientId', 'examType', 'examPart', 'examDate', 'doctorName', 'department'],
  '影像资料': ['patientName', 'patientId', 'imagingType', 'imagingPart', 'imagingDate', 'doctorName'],
  '处方': ['patientName', 'patientId', 'doctorName', 'department', 'prescriptionDate', 'medicationInfo'],
  '实验室检查': ['patientName', 'patientId', 'testType', 'testDate', 'doctorName', 'department'],
  '医学文献': ['title', 'authors', 'publishDate', 'journal', 'keywords', 'abstract']
}
const BASE_FIELDS = ['patientId', 'patientName', 'doctorName', 'diagnosis', 'visitDate', 'department', 'visitType', 'note']
const EXTRA_FIELD_DEFAULTS = { examType:'', examPart:'', examDate:'', imagingType:'', imagingPart:'', imagingDate:'', prescriptionDate:'', medicationInfo:'', testType:'', testDate:'', title:'', authors:'', publishDate:'', journal:'', keywords:'', abstract:'' }

export default {
  name: 'MedicalMetadataDialog',
  data() {
    return {
      visible: false, loading: false, fileInfo: {},
      metadataForm: {
        userFileId: '', fileCategory: '',
        patientId: '', patientName: '', doctorName: '', diagnosis: '', visitDate: '', department: '', visitType: '',
        note: '',
        examType: '', examPart: '', examDate: '',
        imagingType: '', imagingPart: '', imagingDate: '',
        prescriptionDate: '', medicationInfo: '',
        testType: '', testDate: '',
        title: '', authors: '', publishDate: '', journal: '', keywords: '', abstract: ''
      },
      baseRules: { fileCategory: [{ required: true, message: '请选择文件分类', trigger: 'change' }] }
    }
  },
  computed: {
    currentRules() {
      const category = this.metadataForm.fileCategory
      if (!category || !CATEGORY_FIELDS[category]) return this.baseRules
      const dynamicRules = { ...this.baseRules }
      CATEGORY_FIELDS[category].forEach(field => {
        if (!dynamicRules[field]) dynamicRules[field] = [{ required: true, message: '此字段为必填项', trigger: 'blur' }]
      })
      return dynamicRules
    }
  },
  watch: {
    visible(val) { if (val && this.fileInfo && this.fileInfo.userFileId) this.loadMetadata() }
  },
  methods: {
    handleCategoryChange(val) {
      const keepFields = ['userFileId', 'fileCategory']
      const categoryFields = CATEGORY_FIELDS[val] || []
      Object.keys(this.metadataForm).forEach(key => {
        if (!keepFields.includes(key) && !categoryFields.includes(key)) this.metadataForm[key] = ''
      })
      this.$nextTick(() => { if (this.$refs.metadataForm) this.$refs.metadataForm.clearValidate() })
    },
    async loadMetadata() {
      this.loading = true
      try {
        const res = await getFileMetadata(this.fileInfo.userFileId)
        if (res.success && res.data) {
          let extraFields = {}
          if (res.data.extraFields) { try { extraFields = typeof res.data.extraFields === 'string' ? JSON.parse(res.data.extraFields) : res.data.extraFields } catch (e) { console.warn('解析extraFields失败:', e) } }
          this.metadataForm = {
            userFileId: res.data.userFileId || this.fileInfo.userFileId,
            fileCategory: res.data.fileCategory || '',
            patientId: res.data.patientId || '', patientName: res.data.patientName || '',
            doctorName: res.data.doctorName || '', diagnosis: res.data.diagnosis || '',
            visitDate: res.data.visitDate || '', department: res.data.department || '',
            visitType: res.data.visitType || '', note: res.data.note || '',
            ...EXTRA_FIELD_DEFAULTS, ...extraFields
          }
        } else { this.resetForm() }
      } catch (e) { console.error('加载元数据失败:', e); this.resetForm() } finally { this.loading = false }
    },
    resetForm() { this.metadataForm = { userFileId: this.fileInfo.userFileId, fileCategory: '', patientId: '', patientName: '', doctorName: '', diagnosis: '', visitDate: '', department: '', visitType: '', note: '', ...EXTRA_FIELD_DEFAULTS } },
    handleClose() { this.visible = false; if (this.$refs.metadataForm) this.$refs.metadataForm.resetFields(); this.callback('cancel') },
    async handleSubmit() {
      this.$refs.metadataForm.validate(async (valid) => {
        if (valid) {
          this.loading = true
          try {
            const category = this.metadataForm.fileCategory
            const categoryFields = CATEGORY_FIELDS[category] || []
            const extraFields = {}
            categoryFields.forEach(field => { if (!BASE_FIELDS.includes(field)) extraFields[field] = this.metadataForm[field] })
            const submitData = {
              userFileId: this.fileInfo.userFileId, fileCategory: this.metadataForm.fileCategory,
              patientId: this.metadataForm.patientId, patientName: this.metadataForm.patientName,
              doctorName: this.metadataForm.doctorName, diagnosis: this.metadataForm.diagnosis,
              visitDate: this.metadataForm.visitDate, department: this.metadataForm.department,
              visitType: this.metadataForm.visitType, note: this.metadataForm.note,
              extraFields: JSON.stringify(extraFields)
            }
            const res = await saveFileMetadata(submitData)
            if (res.success) { this.$message.success('元数据保存成功'); this.callback('confirm', this.metadataForm) }
            else { this.$message.error(res.message || '保存失败') }
          } catch (e) { console.error('保存元数据失败:', e); this.$message.error('保存失败') } finally { this.loading = false }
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
