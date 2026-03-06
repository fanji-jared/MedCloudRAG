<template>
  <div class="medical-file-metadata">
    <el-dialog
      title="添加/编辑医疗文件元数据"
      :visible.sync="visible"
      width="600px"
      @close="handleClose"
    >
      <el-form
        ref="metadataForm"
        :model="metadata"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="文件名称" prop="fileName">
          <el-input
            v-model="metadata.fileName"
            :disabled="true"
          ></el-input>
        </el-form-item>

        <el-form-item label="文件分类" prop="fileType">
          <el-select v-model="metadata.fileType">
            <el-option label="病历" value="病历"></el-option>
            <el-option label="检查报告" value="检查报告"></el-option>
            <el-option label="影像资料" value="影像资料"></el-option>
            <el-option label="实验室检查" value="实验室检查"></el-option>
            <el-option label="医学文献" value="医学文献"></el-option>
            <el-option label="其他" value="其他"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="患者ID" prop="patientId">
          <el-input
            v-model="metadata.patientId"
            placeholder="请输入患者ID"
          ></el-input>
        </el-form-item>

        <el-form-item label="患者姓名" prop="patientName">
          <el-input
            v-model="metadata.patientName"
            placeholder="请输入患者姓名"
          ></el-input>
        </el-form-item>

        <el-form-item label="医生ID" prop="doctorId">
          <el-input
            v-model="metadata.doctorId"
            placeholder="请输入医生ID"
            :disabled="true"
          ></el-input>
        </el-form-item>

        <el-form-item label="医生名称" prop="doctorName">
          <el-input
            v-model="metadata.doctorName"
            placeholder="请输入医生名称"
            :disabled="true"
          ></el-input>
        </el-form-item>

        <el-form-item label="诊断信息" prop="diagnosis">
          <el-input
            v-model="metadata.diagnosis"
            type="textarea"
            rows="3"
            placeholder="请输入诊断信息"
          ></el-input>
        </el-form-item>

        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="metadata.remark"
            type="textarea"
            rows="2"
            placeholder="附加备注"
          ></el-input>
        </el-form-item>
      </el-form>

      <span slot="footer" class="dialog-footer">
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="saveMetadata">保存</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'MedicalFileMetadata',
  props: {
    file: {
      type: Object,
      default: null
    }
  },
  data() {
    return {
      visible: false,
      metadata: {
        fileName: '',
        fileType: '病历',
        patientId: '',
        patientName: '',
        doctorId: 'D001',
        doctorName: '张医生',
        diagnosis: '',
        remark: ''
      },
      rules: {
        fileType: [
          { required: true, message: '请选择文件分类', trigger: 'change' }
        ],
        patientId: [
          { required: true, message: '请输入患者ID', trigger: 'blur' }
        ],
        patientName: [
          { required: true, message: '请输入患者姓名', trigger: 'blur' }
        ]
      }
    }
  },
  methods: {
    open(file) {
      this.visible = true
      if (file) {
        this.metadata.fileName = file.name
      }
    },
    saveMetadata() {
      this.$refs.metadataForm.validate((valid) => {
        if (valid) {
          this.$emit('save', this.metadata)
          this.visible = false
          this.$message.success('医疗信息保存成功')
        }
      })
    },
    handleClose() {
      this.$refs.metadataForm.clearValidate()
    }
  }
}
</script>

<style scoped lang="stylus">
.medical-file-metadata
  // 空
</style>
