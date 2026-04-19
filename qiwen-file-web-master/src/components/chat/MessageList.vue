<template>
  <div class="message-list" ref="messageContainer">
    <div v-if="messages.length === 0" class="empty-state">
      <i class="el-icon-chat-dot-round"></i>
      <p>开始新的对话</p>
      <p class="hint">输入您的问题，AI 将基于知识库为您解答</p>
    </div>
    
    <div v-else class="messages">
      <div
        v-for="message in messages"
        :key="message.id"
        class="message-item"
        :class="message.role"
      >
        <div class="message-avatar">
          <el-avatar
            v-if="message.role === 'user'"
            :size="36"
            icon="el-icon-user"
          ></el-avatar>
          <el-avatar
            v-else
            :size="36"
            class="ai-avatar"
          >
            <i class="el-icon-cpu"></i>
          </el-avatar>
        </div>
        
        <div class="message-content">
          <div class="message-header">
            <span class="role-name">
              {{ message.role === 'user' ? '我' : 'AI 助手' }}
            </span>
            <span class="message-time">{{ formatTime(message.timestamp) }}</span>
          </div>
          
          <div class="message-body">
            <div v-if="message.role === 'user'" class="user-message">
              {{ message.content }}
            </div>
            <div v-else class="ai-message">
              <div class="markdown-content" v-html="renderMarkdown(message.content)"></div>
              
              <div v-if="message.isStreaming" class="streaming-indicator">
                <i class="el-icon-loading"></i> 正在生成...
              </div>
              
              <div v-if="message.sources && message.sources.length > 0" class="sources">
                <div class="sources-header" @click="toggleSources(message)">
                  <div class="sources-header-left">
                    <i class="el-icon-connection"></i>
                    <span>引用来源 ({{ message.sources.length }})</span>
                  </div>
                  <i :class="message.sourcesExpanded !== false ? 'el-icon-arrow-up' : 'el-icon-arrow-down'" class="sources-toggle-icon"></i>
                </div>
                <div v-show="message.sourcesExpanded !== false" class="source-cards">
                  <div
                    v-for="(source, index) in message.sources"
                    :key="index"
                    class="source-card"
                  >
                    <div class="source-card-header">
                      <img :src="getFileIcon(source)" class="source-file-icon" />
                      <span class="source-file-name" :title="getFullFileName(source)">{{ getFullFileName(source) }}</span>
                      <div class="source-relevance-wrapper">
                        <el-progress
                          :percentage="getRelevancePercent(source)"
                          :stroke-width="6"
                          :show-text="true"
                          :color="getRelevanceColor(source)"
                          class="source-relevance-bar"
                          :format="() => getRelevancePercent(source) + '%'"
                        ></el-progress>
                      </div>
                    </div>
                    <div
                      class="source-content-preview"
                      :class="{ 'is-expanded': source._expanded }"
                      @click="toggleSourceExpand(source)"
                    >
                      <span class="source-content-text">{{ source.content || '暂无内容预览' }}</span>
                      <span v-if="isSourceLong(source) && !source._expanded" class="expand-hint">...展开全文</span>
                    </div>
                    <div class="source-actions">
                      <el-button
                        v-if="source.previewable && source.userFileId"
                        type="primary"
                        size="mini"
                        icon="el-icon-view"
                        @click.stop="handlePreviewSource(source)"
                      >预览</el-button>
                      <el-button
                        v-if="source.filePath"
                        size="mini"
                        icon="el-icon-folder-opened"
                        @click.stop="handleLocateSource(source)"
                      >定位文件</el-button>
                    </div>
                  </div>
                </div>
              </div>
              
              <div class="message-actions">
                <el-button
                  type="text"
                  size="mini"
                  icon="el-icon-document-copy"
                  @click="handleCopy(message.content)"
                >复制</el-button>
                <el-button
                  type="text"
                  size="mini"
                  icon="el-icon-refresh"
                  @click="handleRegenerate(message)"
                >重新生成</el-button>
                <el-button
                  v-if="message.feedback === 'like'"
                  type="text"
                  size="mini"
                  icon="el-icon-thumb"
                  class="active"
                >已点赞</el-button>
                <el-button
                  v-else
                  type="text"
                  size="mini"
                  icon="el-icon-thumb"
                  @click="handleFeedback(message, 'like')"
                >点赞</el-button>
                <el-button
                  v-if="message.feedback === 'dislike'"
                  type="text"
                  size="mini"
                  icon="el-icon-thumb"
                  class="active dislike"
                >已点踩</el-button>
                <el-button
                  v-else
                  type="text"
                  size="mini"
                  icon="el-icon-thumb"
                  class="dislike"
                  @click="handleFeedback(message, 'dislike')"
                >点踩</el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
      
    </div>
  </div>
</template>

<script>
import { fileImgMap, unknownImg } from '@/libs/map.js'

export default {
  name: 'MessageList',
  props: {
    messages: {
      type: Array,
      default: () => []
    }
  },
  data() {
    return {}
  },
  watch: {
    messages: {
      handler() {
        this.$nextTick(() => {
          this.scrollToBottom()
        })
      },
      deep: true
    }
  },
  methods: {
    formatTime(timestamp) {
      const date = new Date(timestamp)
      return date.toLocaleTimeString('zh-CN', {
        hour: '2-digit',
        minute: '2-digit'
      })
    },
    
    renderMarkdown(content) {
      if (!content) return ''
      return content
        .replace(/```(\w+)?\n([\s\S]*?)```/g, '<pre><code class="language-$1">$2</code></pre>')
        .replace(/`([^`]+)`/g, '<code>$1</code>')
        .replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
        .replace(/\*([^*]+)\*/g, '<em>$1</em>')
        .replace(/\n/g, '<br>')
    },
    
    scrollToBottom() {
      const container = this.$refs.messageContainer
      if (container) {
        container.scrollTop = container.scrollHeight
      }
    },
    
    toggleSources(message) {
      this.$set(message, 'sourcesExpanded', message.sourcesExpanded === false ? true : false)
    },
    
    toggleSourceExpand(source) {
      this.$set(source, '_expanded', !source._expanded)
    },
    
    getFileIcon(source) {
      if (source.extendName && fileImgMap.has(source.extendName.toLowerCase())) {
        return fileImgMap.get(source.extendName.toLowerCase())
      }
      return unknownImg
    },
    
    getFullFileName(source) {
      if (!source.fileName) return '未知文件'
      if (source.extendName) {
        return source.fileName + '.' + source.extendName
      }
      return source.fileName
    },
    
    getRelevancePercent(source) {
      if (source.relevance != null && !isNaN(source.relevance)) {
        return Math.round(source.relevance * 100)
      }
      return 0
    },
    
    getRelevanceColor(source) {
      const pct = this.getRelevancePercent(source)
      if (pct >= 80) return '#67c23a'
      if (pct >= 60) return '#409eff'
      if (pct >= 40) return '#e6a23c'
      return '#f56c6c'
    },
    
    isSourceLong(source) {
      return source.content && source.content.length > 150
    },
    
    handlePreviewSource(source) {
      this.$emit('source-click', source)
    },
    
    handleLocateSource(source) {
      this.$emit('source-locate', source)
    },
    
    handleCopy(content) {
      navigator.clipboard.writeText(content).then(() => {
        this.$message.success('已复制到剪贴板')
      })
    },
    
    handleRegenerate(message) {
      this.$emit('regenerate', message)
    },
    
    handleFeedback(message, type) {
      this.$emit('feedback', { message, type })
    }
  }
}
</script>

<style lang="stylus" scoped>
.message-list {
  height: 100%;
  overflow-y: auto;
  padding: 20px;
  
  .empty-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 100%;
    color: #909399;
    
    i {
      font-size: 64px;
      margin-bottom: 16px;
    }
    
    p {
      margin: 0;
      font-size: 16px;
      
      &.hint {
        font-size: 14px;
        margin-top: 8px;
      }
    }
  }
  
  .messages {
    .message-item {
      display: flex;
      margin-bottom: 24px;
      
      &.user {
        flex-direction: row-reverse;
        
        .message-content {
          align-items: flex-end;
          margin-right: 12px;
        }
        
        .user-message {
          background-color: #409eff;
          color: #fff;
          border-radius: 12px 12px 0 12px;
        }
      }
      
      &.assistant {
        .message-content {
          align-items: flex-start;
        }
        
        .ai-message {
          background-color: #f5f7fa;
          border-radius: 12px 12px 12px 0;
        }
      }
      
      .message-avatar {
        flex-shrink: 0;
        margin-right: 12px;
        
        .ai-avatar {
          background-color: #67c23a;
        }
      }
      
      .message-content {
        flex: 1;
        display: flex;
        flex-direction: column;
        min-width: 0;
        
        .message-header {
          display: flex;
          align-items: center;
          margin-bottom: 8px;
          
          .role-name {
            font-size: 13px;
            font-weight: 500;
            color: #606266;
            margin-right: 8px;
          }
          
          .message-time {
            font-size: 12px;
            color: #909399;
          }
        }
        
        .message-body {
          max-width: 80%;
          
          .user-message, .ai-message {
            padding: 12px 16px;
            font-size: 14px;
            line-height: 1.6;
          }
          
          .ai-message {
            .markdown-content {
              word-break: break-word;
              
              ::v-deep {
                pre {
                  background-color: #282c34;
                  border-radius: 4px;
                  padding: 12px;
                  overflow-x: auto;
                  
                  code {
                    color: #abb2bf;
                    font-family: 'Consolas', monospace;
                    font-size: 13px;
                  }
                }
                
                code {
                  background-color: #f0f2f5;
                  padding: 2px 6px;
                  border-radius: 4px;
                  font-family: 'Consolas', monospace;
                  font-size: 13px;
                }
              }
            }
            
            .streaming-indicator {
              font-size: 12px;
              color: #409eff;
              margin-top: 8px;
              
              i {
                margin-right: 4px;
              }
            }
            
            .sources {
              margin-top: 12px;
              padding-top: 12px;
              border-top: 1px solid #e4e7ed;
              
              .sources-header {
                display: flex;
                justify-content: space-between;
                align-items: center;
                padding: 6px 0;
                cursor: pointer;
                user-select: none;
                
                .sources-header-left {
                  display: flex;
                  align-items: center;
                  gap: 6px;
                  font-size: 13px;
                  font-weight: 500;
                  color: #606266;
                  
                  i {
                    color: #409eff;
                    font-size: 14px;
                  }
                }
                
                .sources-toggle-icon {
                  font-size: 12px;
                  color: #909399;
                  transition: transform 0.2s;
                }
                
                &:hover {
                  .sources-header-left {
                    color: #409eff;
                  }
                  .sources-toggle-icon {
                    color: #409eff;
                  }
                }
              }
              
              .source-cards {
                display: flex;
                flex-direction: column;
                gap: 10px;
                margin-top: 8px;
                
                .source-card {
                  background-color: #fff;
                  border: 1px solid #ebeef5;
                  border-radius: 6px;
                  padding: 12px;
                  transition: all 0.2s;
                  
                  &:hover {
                    border-color: #d0e3ff;
                    box-shadow: 0 2px 8px rgba(64, 158, 255, 0.08);
                  }
                  
                  .source-card-header {
                    display: flex;
                    align-items: center;
                    gap: 8px;
                    margin-bottom: 8px;
                    
                    .source-file-icon {
                      width: 24px;
                      height: 24px;
                      flex-shrink: 0;
                      object-fit: contain;
                    }
                    
                    .source-file-name {
                      font-size: 13px;
                      font-weight: 500;
                      color: #303133;
                      overflow: hidden;
                      text-overflow: ellipsis;
                      white-space: nowrap;
                      flex: 1;
                      min-width: 0;
                    }
                    
                    .source-relevance-wrapper {
                      flex-shrink: 0;
                      width: 100px;
                      
                      .source-relevance-bar {
                        ::v-deep .el-progress__text {
                          font-size: 11px !important;
                          min-width: 32px;
                        }
                      }
                    }
                  }
                  
                  .source-content-preview {
                    font-size: 12px;
                    line-height: 1.6;
                    color: #606266;
                    padding: 8px 10px;
                    background-color: #fafafa;
                    border-radius: 4px;
                    border: 1px solid #f0f2f5;
                    max-height: 60px;
                    overflow: hidden;
                    cursor: pointer;
                    transition: max-height 0.3s ease;
                    position: relative;
                    
                    &.is-expanded {
                      max-height: 400px;
                      overflow-y: auto;
                    }
                    
                    &:not(.is-expanded) {
                      &::after {
                        content: '';
                        position: absolute;
                        bottom: 0;
                        left: 0;
                        right: 0;
                        height: 20px;
                        background: linear-gradient(transparent, #fafafa);
                        pointer-events: none;
                      }
                    }
                    
                    .source-content-text {
                      white-space: pre-wrap;
                      word-break: break-word;
                    }
                    
                    .expand-hint {
                      color: #409eff;
                      font-size: 12px;
                      cursor: pointer;
                    }
                  }
                  
                  .source-actions {
                    display: flex;
                    gap: 8px;
                    margin-top: 8px;
                    justify-content: flex-end;
                    
                    .el-button--mini {
                      padding: 5px 10px;
                      font-size: 12px;
                      border-radius: 4px;
                    }
                  }
                }
              }
            }
            
            .message-actions {
              display: flex;
              gap: 8px;
              margin-top: 12px;
              
              .el-button {
                color: #909399;
                
                &:hover, &.active {
                  color: #409eff;
                }
                
                &.dislike {
                  transform: scaleY(-1);
                  
                  &.active {
                    color: #f56c6c;
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
</style>
