<template>
  <div class="watermark-manager">
    <el-card class="config-card">
      <div slot="header" class="card-header">
        <span>水印配置</span>
        <div class="header-actions">
          <el-button type="primary" size="small" @click="handleSave" :loading="saving">
            保存配置
          </el-button>
          <el-button size="small" @click="handleReset">
            重置默认
          </el-button>
        </div>
      </div>
      
      <el-form :model="config" label-width="120px" v-loading="loading">
        <el-divider content-position="left">基础设置</el-divider>
        
        <el-form-item label="启用水印">
          <el-switch v-model="config.enabled" />
          <span class="form-tip">关闭后所有页面将不显示水印</span>
        </el-form-item>
        
        <el-form-item label="作用范围">
          <el-radio-group v-model="config.scope">
            <el-radio label="global">全局生效</el-radio>
            <el-radio label="page">按页面设置</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-divider content-position="left">内容设置</el-divider>
        
        <el-form-item label="显示内容">
          <el-checkbox-group v-model="contentCheckList">
            <el-checkbox label="username">用户名</el-checkbox>
            <el-checkbox label="userId">用户ID</el-checkbox>
            <el-checkbox label="time">时间</el-checkbox>
            <el-checkbox label="ip">IP地址</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        
        <el-form-item label="自定义文本">
          <el-input 
            v-model="config.content.customText" 
            placeholder="可选，添加自定义水印文本"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
        
        <el-divider content-position="left">样式设置</el-divider>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="字体大小">
              <el-slider v-model="config.style.fontSize" :min="10" :max="30" show-input />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="旋转角度">
              <el-slider v-model="config.style.rotate" :min="-45" :max="45" show-input />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="字体颜色">
              <el-color-picker v-model="config.style.fontColor" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="透明度">
              <el-slider v-model="config.style.opacity" :min="0.05" :max="0.5" :step="0.05" show-input />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="水平间距">
              <el-input-number v-model="config.style.gapX" :min="100" :max="500" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="垂直间距">
              <el-input-number v-model="config.style.gapY" :min="100" :max="500" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-divider content-position="left">安全设置</el-divider>
        
        <el-form-item label="防删除保护">
          <el-switch v-model="config.security.antiDelete" />
          <span class="form-tip">开启后水印被删除会自动恢复</span>
        </el-form-item>
        
        <el-form-item label="时间更新间隔">
          <el-select v-model="config.security.updateTimeInterval" style="width: 200px">
            <el-option label="实时更新 (1秒)" :value="1000" />
            <el-option label="每5秒更新" :value="5000" />
            <el-option label="每10秒更新" :value="10000" />
            <el-option label="每30秒更新" :value="30000" />
            <el-option label="每分钟更新" :value="60000" />
          </el-select>
        </el-form-item>
        
        <el-divider content-position="left">效果预览</el-divider>
        
        <div class="preview-area" :style="previewStyle">
          <div class="preview-watermark">
            <div v-for="(line, index) in previewLines" :key="index" class="preview-line">
              {{ line }}
            </div>
          </div>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { getWatermarkConfig, updateWatermarkConfig, resetWatermarkConfig } from '@/request/watermark'

export default {
  name: 'WatermarkManager',
  
  data() {
    return {
      loading: false,
      saving: false,
      config: {
        enabled: true,
        scope: 'global',
        content: {
          showUsername: true,
          showUserId: true,
          showTime: true,
          showIp: true,
          customText: ''
        },
        style: {
          fontSize: 14,
          fontColor: '#000000',
          opacity: 0.1,
          rotate: -20,
          gapX: 200,
          gapY: 150,
          zIndex: 9999
        },
        security: {
          antiDelete: true,
          updateTimeInterval: 1000
        }
      }
    }
  },
  
  computed: {
    contentCheckList: {
      get() {
        const list = []
        if (this.config.content.showUsername) list.push('username')
        if (this.config.content.showUserId) list.push('userId')
        if (this.config.content.showTime) list.push('time')
        if (this.config.content.showIp) list.push('ip')
        return list
      },
      set(val) {
        this.config.content.showUsername = val.includes('username')
        this.config.content.showUserId = val.includes('userId')
        this.config.content.showTime = val.includes('time')
        this.config.content.showIp = val.includes('ip')
      }
    },
    
    previewStyle() {
      const style = this.config.style
      const r = parseInt(style.fontColor.slice(1, 3), 16)
      const g = parseInt(style.fontColor.slice(3, 5), 16)
      const b = parseInt(style.fontColor.slice(5, 7), 16)
      
      return {
        backgroundColor: '#f5f5f5',
        position: 'relative',
        overflow: 'hidden'
      }
    },
    
    previewLines() {
      const lines = []
      if (this.config.content.customText) {
        lines.push(this.config.content.customText)
      }
      if (this.config.content.showUsername) {
        lines.push('用户：张三' + (this.config.content.showUserId ? ' (ID: 10001)' : ''))
      } else if (this.config.content.showUserId) {
        lines.push('ID: 10001')
      }
      if (this.config.content.showTime) {
        lines.push('时间：2024-01-15 10:30:45')
      }
      if (this.config.content.showIp) {
        lines.push('IP：192.168.1.100')
      }
      return lines
    }
  },
  
  mounted() {
    this.loadConfig()
  },
  
  methods: {
    async loadConfig() {
      this.loading = true
      try {
        const res = await getWatermarkConfig()
        if (res.code === 200 || res.success) {
          this.config = { ...this.config, ...res.data }
          if (res.data.content) {
            this.config.content = { ...this.config.content, ...res.data.content }
          }
          if (res.data.style) {
            this.config.style = { ...this.config.style, ...res.data.style }
          }
          if (res.data.security) {
            this.config.security = { ...this.config.security, ...res.data.security }
          }
        }
      } catch (e) {
        this.$message.error('加载配置失败')
      } finally {
        this.loading = false
      }
    },
    
    async handleSave() {
      this.saving = true
      try {
        const res = await updateWatermarkConfig(this.config)
        if (res.code === 200 || res.success) {
          this.$message.success('保存成功')
          this.$store.dispatch('watermark/updateWatermarkConfig', this.config)
        } else {
          this.$message.error(res.message || '保存失败')
        }
      } catch (e) {
        this.$message.error('保存失败')
      } finally {
        this.saving = false
      }
    },
    
    async handleReset() {
      try {
        await this.$confirm('确定要重置为默认配置吗？', '提示', {
          type: 'warning'
        })
        
        const res = await resetWatermarkConfig()
        if (res.code === 200 || res.success) {
          this.config = {
            enabled: true,
            scope: 'global',
            content: {
              showUsername: true,
              showUserId: true,
              showTime: true,
              showIp: true,
              customText: ''
            },
            style: {
              fontSize: 14,
              fontColor: '#000000',
              opacity: 0.1,
              rotate: -20,
              gapX: 200,
              gapY: 150,
              zIndex: 9999
            },
            security: {
              antiDelete: true,
              updateTimeInterval: 1000
            }
          }
          if (res.data) {
            this.config = { ...this.config, ...res.data }
          }
          this.$message.success('已重置为默认配置')
          this.$store.dispatch('watermark/updateWatermarkConfig', this.config)
        }
      } catch (e) {
        if (e !== 'cancel') {
          this.$message.error('重置失败')
        }
      }
    }
  }
}
</script>

<style lang="stylus" scoped>
.watermark-manager {
  padding: 20px;
  
  .config-card {
    max-width: 800px;
    margin: 0 auto;
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }
  
  .form-tip {
    margin-left: 10px;
    color: #909399;
    font-size: 12px;
  }
  
  .preview-area {
    height: 200px;
    border: 1px solid #dcdfe6;
    border-radius: 4px;
    
    .preview-watermark {
      position: absolute;
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
      text-align: center;
      white-space: nowrap;
      
      .preview-line {
        font-size: 14px;
        color: rgba(0, 0, 0, 0.3);
        line-height: 1.8;
      }
    }
  }
}
</style>
