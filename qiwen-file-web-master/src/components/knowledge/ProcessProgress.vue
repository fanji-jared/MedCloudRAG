<template>
  <div class="process-progress">
    <div class="progress-header">
      <span class="title">文档处理进度</span>
      <el-button
        v-if="status === 'processing'"
        type="text"
        size="mini"
        @click="handleCancel"
      >取消</el-button>
    </div>
    
    <div class="progress-steps">
      <div
        v-for="(step, index) in steps"
        :key="index"
        class="step-item"
        :class="{
          active: currentStep === index,
          completed: currentStep > index,
          error: errorStep === index
        }"
      >
        <div class="step-icon">
          <i v-if="currentStep > index || (currentStep === index && status === 'completed')" class="el-icon-check"></i>
          <i v-else-if="errorStep === index" class="el-icon-close"></i>
          <span v-else>{{ index + 1 }}</span>
        </div>
        <div class="step-content">
          <div class="step-name">{{ step.name }}</div>
          <div class="step-desc">{{ step.description }}</div>
        </div>
        <div v-if="currentStep === index && status === 'processing'" class="step-loading">
          <i class="el-icon-loading"></i>
        </div>
      </div>
    </div>
    
    <div v-if="status === 'processing'" class="progress-bar-wrapper">
      <el-progress
        :percentage="percentage"
        :stroke-width="8"
        :show-text="false"
      ></el-progress>
      <div class="progress-text">
        <span>{{ currentStepName }}</span>
        <span>{{ percentage }}%</span>
      </div>
    </div>
    
    <div v-if="logs.length > 0" class="progress-logs">
      <div class="logs-header" @click="showLogs = !showLogs">
        <span>处理日志</span>
        <i :class="showLogs ? 'el-icon-arrow-up' : 'el-icon-arrow-down'"></i>
      </div>
      <div v-show="showLogs" class="logs-content">
        <div
          v-for="(log, index) in logs"
          :key="index"
          class="log-item"
          :class="log.level"
        >
          <span class="log-time">{{ log.time }}</span>
          <span class="log-message">{{ log.message }}</span>
        </div>
      </div>
    </div>
    
    <div v-if="status === 'completed'" class="progress-result success">
      <i class="el-icon-success"></i>
      <span>文档处理完成</span>
    </div>
    
    <div v-if="status === 'error'" class="progress-result error">
      <i class="el-icon-error"></i>
      <span>{{ errorMessage }}</span>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ProcessProgress',
  props: {
    status: {
      type: String,
      default: 'idle',
      validator: (v) => ['idle', 'processing', 'completed', 'error'].includes(v)
    },
    currentStep: {
      type: Number,
      default: 0
    },
    percentage: {
      type: Number,
      default: 0
    },
    logs: {
      type: Array,
      default: () => []
    },
    errorMessage: {
      type: String,
      default: ''
    },
    errorStep: {
      type: Number,
      default: -1
    }
  },
  data() {
    return {
      showLogs: false,
      steps: [
        { name: '文件上传', description: '上传文件到服务器' },
        { name: '文本提取', description: '提取文档中的文本内容' },
        { name: '结构分析', description: '分析文档结构和段落' },
        { name: '文档分块', description: '将文档分割为小块' },
        { name: '向量化', description: '生成文本向量嵌入' },
        { name: '建立索引', description: '存储到向量数据库' }
      ]
    }
  },
  computed: {
    currentStepName() {
      if (this.currentStep >= 0 && this.currentStep < this.steps.length) {
        return this.steps[this.currentStep].name
      }
      return ''
    }
  },
  methods: {
    handleCancel() {
      this.$emit('cancel')
    }
  }
}
</script>

<style lang="stylus" scoped>
.process-progress {
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  
  .progress-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    .title {
      font-size: 16px;
      font-weight: 500;
      color: #303133;
    }
  }
  
  .progress-steps {
    margin-bottom: 20px;
    
    .step-item {
      display: flex;
      align-items: flex-start;
      padding: 12px 0;
      border-bottom: 1px solid #f0f0f0;
      
      &:last-child {
        border-bottom: none;
      }
      
      .step-icon {
        width: 28px;
        height: 28px;
        border-radius: 50%;
        background-color: #f5f7fa;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 12px;
        color: #909399;
        margin-right: 12px;
        flex-shrink: 0;
        transition: all 0.3s;
      }
      
      &.active .step-icon {
        background-color: #409eff;
        color: #fff;
      }
      
      &.completed .step-icon {
        background-color: #67c23a;
        color: #fff;
      }
      
      &.error .step-icon {
        background-color: #f56c6c;
        color: #fff;
      }
      
      .step-content {
        flex: 1;
        
        .step-name {
          font-size: 14px;
          color: #303133;
          margin-bottom: 2px;
        }
        
        .step-desc {
          font-size: 12px;
          color: #909399;
        }
      }
      
      .step-loading {
        color: #409eff;
        font-size: 16px;
      }
    }
  }
  
  .progress-bar-wrapper {
    margin-bottom: 20px;
    
    .progress-text {
      display: flex;
      justify-content: space-between;
      margin-top: 8px;
      font-size: 12px;
      color: #606266;
    }
  }
  
  .progress-logs {
    background-color: #f5f7fa;
    border-radius: 4px;
    margin-bottom: 20px;
    
    .logs-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 10px 12px;
      cursor: pointer;
      font-size: 13px;
      color: #606266;
      
      &:hover {
        background-color: #ebeef5;
      }
    }
    
    .logs-content {
      max-height: 200px;
      overflow-y: auto;
      padding: 0 12px 12px;
      
      .log-item {
        font-size: 12px;
        padding: 4px 0;
        font-family: monospace;
        
        .log-time {
          color: #909399;
          margin-right: 8px;
        }
        
        .log-message {
          color: #606266;
        }
        
        &.error .log-message {
          color: #f56c6c;
        }
        
        &.warn .log-message {
          color: #e6a23c;
        }
      }
    }
  }
  
  .progress-result {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 16px;
    border-radius: 4px;
    
    i {
      font-size: 20px;
      margin-right: 8px;
    }
    
    &.success {
      background-color: #f0f9eb;
      color: #67c23a;
    }
    
    &.error {
      background-color: #fef0f0;
      color: #f56c6c;
    }
  }
}
</style>
