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
              
              <div v-if="message.sources && message.sources.length > 0" class="sources">
                <div class="sources-title">
                  <i class="el-icon-document"></i>
                  引用来源
                </div>
                <div class="source-items">
                  <div
                    v-for="(source, index) in message.sources"
                    :key="index"
                    class="source-item"
                    @click="handleSourceClick(source)"
                  >
                    <span class="source-name">{{ source.fileName }}</span>
                    <span class="source-relevance">相关度: {{ (source.relevance * 100).toFixed(0) }}%</span>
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
      
      <div v-if="isStreaming" class="message-item assistant streaming">
        <div class="message-avatar">
          <el-avatar :size="36" class="ai-avatar">
            <i class="el-icon-cpu"></i>
          </el-avatar>
        </div>
        <div class="message-content">
          <div class="message-header">
            <span class="role-name">AI 助手</span>
            <span class="streaming-indicator">
              <i class="el-icon-loading"></i> 正在生成...
            </span>
          </div>
          <div class="message-body">
            <div class="ai-message">
              <div class="markdown-content" v-html="renderMarkdown(streamingContent)"></div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'MessageList',
  props: {
    messages: {
      type: Array,
      default: () => []
    },
    isStreaming: {
      type: Boolean,
      default: false
    },
    streamingContent: {
      type: String,
      default: ''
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
    },
    streamingContent() {
      this.$nextTick(() => {
        this.scrollToBottom()
      })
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
    
    handleSourceClick(source) {
      this.$emit('source-click', source)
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
          
          .streaming-indicator {
            font-size: 12px;
            color: #409eff;
            
            i {
              margin-right: 4px;
            }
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
            
            .sources {
              margin-top: 12px;
              padding-top: 12px;
              border-top: 1px solid #e4e7ed;
              
              .sources-title {
                font-size: 13px;
                color: #606266;
                margin-bottom: 8px;
                
                i {
                  margin-right: 4px;
                }
              }
              
              .source-items {
                display: flex;
                flex-wrap: wrap;
                gap: 8px;
                
                .source-item {
                  display: flex;
                  align-items: center;
                  padding: 6px 12px;
                  background-color: #fff;
                  border: 1px solid #e4e7ed;
                  border-radius: 4px;
                  font-size: 12px;
                  cursor: pointer;
                  transition: all 0.2s;
                  
                  &:hover {
                    border-color: #409eff;
                    color: #409eff;
                  }
                  
                  .source-name {
                    color: #303133;
                    margin-right: 8px;
                  }
                  
                  .source-relevance {
                    color: #909399;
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
