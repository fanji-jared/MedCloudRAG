<template>
  <el-dialog
    title="编辑基本信息"
    :visible.sync="visible"
    width="550px"
    @close="handleClose"
    class="edit-basic-info-dialog"
  >
    <div class="edit-basic-content">
      <el-form
        ref="basicForm"
        :model="editForm"
        :rules="rules"
        label-width="100px"
        label-position="right"
      >
        <el-form-item label="知识库名称" prop="name">
          <el-input v-model="editForm.name" placeholder="请输入知识库名称" maxlength="50" show-word-limit></el-input>
        </el-form-item>

        <el-form-item label="描述" prop="description">
          <el-input
            v-model="editForm.description"
            type="textarea"
            rows="3"
            placeholder="请输入知识库描述"
            maxlength="200"
            show-word-limit
          ></el-input>
        </el-form-item>

        <el-form-item label="可见性" prop="visibility">
          <el-radio-group v-model="editForm.visibility">
            <el-radio label="private">
              <i class="el-icon-lock"></i> 私有
            </el-radio>
            <el-radio label="shared">
              <i class="el-icon-share"></i> 共享
            </el-radio>
            <el-radio label="public">
              <i class="el-icon-view"></i> 公开
            </el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
    </div>

    <span slot="footer" class="dialog-footer">
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
    </span>
  </el-dialog>
</template>

<script>
import knowledgeApi from '@/request/knowledge'

export default {
  name: 'EditBasicInfoDialog',
  props: {
    knowledgeBase: {
      type: Object,
      default: () => null
    }
  },
  data() {
    return {
      visible: false,
      saving: false,
      editForm: {
        name: '',
        description: '',
        visibility: 'private'
      },
      rules: {
        name: [
          { required: true, message: '请输入知识库名称', trigger: 'blur' },
          { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
        ],
        description: [
          { required: true, message: '请输入知识库描述', trigger: 'blur' }
        ],
        visibility: [
          { required: true, message: '请选择可见性', trigger: 'change' }
        ]
      }
    }
  },
  watch: {
    visible(val) {
      if (val && this.knowledgeBase) {
        this.loadFormData()
      }
    }
  },
  methods: {
    loadFormData() {
      if (this.knowledgeBase) {
        this.editForm = {
          name: this.knowledgeBase.name || '',
          description: this.knowledgeBase.description || '',
          visibility: this.knowledgeBase.visibility || 'private'
        }
      }
    },

    handleClose() {
      this.visible = false
      this.$refs.basicForm && this.$refs.basicForm.resetFields()
    },

    async handleSave() {
      try {
        await this.$refs.basicForm.validate()
      } catch (e) {
        return
      }

      this.saving = true
      try {
        const res = await knowledgeApi.updateKb(this.knowledgeBase.id || this.knowledgeBase.kbId, this.editForm)

        if (res.success || res.code === 0 || res.code === 200) {
          this.$message.success('保存成功')
          this.visible = false

          const updatedKB = {
            ...this.knowledgeBase,
            ...this.editForm
          }

          this.$emit('saved', updatedKB)
        } else {
          this.$message.error(res.message || '保存失败')
        }
      } catch (e) {
        console.error('保存基本信息失败:', e)
        this.$message.error('保存失败')
      } finally {
        this.saving = false
      }
    }
  }
}
</script>

<style lang="stylus" scoped>
.edit-basic-info-dialog
  ::v-deep .el-dialog__body
    padding 20px

  .edit-basic-content
    .el-form-item
      margin-bottom 18px

    ::v-deep .el-textarea__inner
      resize vertical
      min-height 80px

    ::v-deep .el-radio-group
      display flex
      gap 24px

      .el-radio
        margin-right 0
</style>
