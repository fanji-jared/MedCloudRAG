<template>
  <div class="parse-mode-select">
    <div class="mode-grid">
      <div
        v-for="mode in modes"
        :key="mode.value"
        class="mode-card"
        :class="{ active: value === mode.value }"
        @click="handleSelect(mode.value)"
      >
        <div class="mode-icon">
          <i :class="mode.icon"></i>
        </div>
        <div class="mode-info">
          <div class="mode-label">{{ mode.label }}</div>
          <div class="mode-desc">{{ mode.description }}</div>
          <div class="mode-formats">
            <el-tag
              v-for="format in mode.supportedFormats.slice(0, 3)"
              :key="format"
              size="mini"
              type="info"
            >{{ format }}</el-tag>
            <el-tag
              v-if="mode.supportedFormats.length > 3"
              size="mini"
              type="info"
            >+{{ mode.supportedFormats.length - 3 }}</el-tag>
          </div>
        </div>
        <div v-if="value === mode.value" class="mode-check">
          <i class="el-icon-check"></i>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { parseModes } from '@/data/ragConfig'

export default {
  name: 'ParseModeSelect',
  props: {
    value: {
      type: String,
      default: 'general'
    }
  },
  data() {
    return {
      modes: parseModes
    }
  },
  methods: {
    handleSelect(mode) {
      this.$emit('input', mode)
      this.$emit('change', mode)
    }
  }
}
</script>

<style lang="stylus" scoped>
.parse-mode-select {
  .mode-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;
    
    @media (max-width: 1200px) {
      grid-template-columns: repeat(2, 1fr);
    }
    
    @media (max-width: 768px) {
      grid-template-columns: 1fr;
    }
  }
  
  .mode-card {
    position: relative;
    display: flex;
    align-items: flex-start;
    padding: 16px;
    border: 1px solid #dcdfe6;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      border-color: #409eff;
      box-shadow: 0 2px 12px rgba(64, 158, 255, 0.1);
    }
    
    &.active {
      border-color: #409eff;
      background-color: #ecf5ff;
      
      .mode-icon {
        background-color: #409eff;
        color: #fff;
      }
    }
    
    .mode-icon {
      flex-shrink: 0;
      width: 40px;
      height: 40px;
      display: flex;
      align-items: center;
      justify-content: center;
      background-color: #f5f7fa;
      border-radius: 8px;
      font-size: 20px;
      color: #606266;
      margin-right: 12px;
      transition: all 0.3s;
    }
    
    .mode-info {
      flex: 1;
      min-width: 0;
      
      .mode-label {
        font-size: 14px;
        font-weight: 500;
        color: #303133;
        margin-bottom: 4px;
      }
      
      .mode-desc {
        font-size: 12px;
        color: #909399;
        margin-bottom: 8px;
        line-height: 1.4;
      }
      
      .mode-formats {
        display: flex;
        flex-wrap: wrap;
        gap: 4px;
        
        .el-tag {
          font-size: 10px;
          padding: 0 4px;
          height: 18px;
          line-height: 16px;
        }
      }
    }
    
    .mode-check {
      position: absolute;
      top: 8px;
      right: 8px;
      width: 20px;
      height: 20px;
      background-color: #409eff;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      font-size: 12px;
    }
  }
}
</style>
