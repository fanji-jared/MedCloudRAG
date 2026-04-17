<template>
  <div class="session-list">
    <div class="session-header">
      <span class="title">对话列表</span>
      <el-button
        type="primary"
        size="mini"
        icon="el-icon-plus"
        @click="handleCreate"
      >新建对话</el-button>
    </div>
    
    <div class="session-search">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索对话"
        prefix-icon="el-icon-search"
        size="small"
        clearable
      ></el-input>
    </div>
    
    <div class="session-items">
      <div
        v-for="group in groupedSessions"
        :key="group.kbId"
        class="kb-group"
      >
        <div
          class="group-header"
          @click="toggleGroup(group.kbId)"
        >
          <div class="group-left">
            <i :class="isGroupExpanded(group.kbId) ? 'el-icon-arrow-down' : 'el-icon-arrow-right'" class="expand-icon"></i>
            <i class="el-icon-folder-opened group-icon"></i>
            <span class="group-name">{{ group.kbName }}</span>
            <el-badge :value="group.sessions.length" :max="99" class="group-badge"></el-badge>
          </div>
          <el-dropdown
            trigger="click"
            @command="handleGroupCommand($event, group)"
            @click.native.stop
          >
            <span class="group-more">
              <i class="el-icon-more"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="delete-all" divided>
                <i class="el-icon-delete"></i>
                删除该知识库的所有对话
              </el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
        
        <transition name="slide-fade">
          <div v-show="isGroupExpanded(group.kbId)" class="group-content">
            <div
              v-for="session in getSortedGroupSessions(group.sessions)"
              :key="session.id"
              class="session-item"
              :class="{ active: currentSessionId === session.id }"
              @click="handleSelect(session)"
            >
              <div class="session-icon">
                <i class="el-icon-chat-dot-round"></i>
              </div>
              <div class="session-info">
                <div class="session-title">
                  <i v-if="session.pinned" class="el-icon-star-on pinned-icon"></i>
                  {{ session.title }}
                </div>
                <div class="session-meta">
                  <span class="session-time">{{ formatTime(session.updateTime) }}</span>
                </div>
              </div>
              <el-dropdown
                trigger="click"
                @command="handleCommand($event, session)"
                @click.native.stop
              >
                <span class="session-more">
                  <i class="el-icon-more"></i>
                </span>
                <el-dropdown-menu slot="dropdown">
                  <el-dropdown-item command="pin">
                    <i :class="session.pinned ? 'el-icon-star-off' : 'el-icon-star-on'"></i>
                    {{ session.pinned ? '取消置顶' : '置顶' }}
                  </el-dropdown-item>
                  <el-dropdown-item command="rename">重命名</el-dropdown-item>
                  <el-dropdown-item command="export">导出</el-dropdown-item>
                  <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                </el-dropdown-menu>
              </el-dropdown>
            </div>
          </div>
        </transition>
      </div>
      
      <el-empty
        v-if="groupedSessions.length === 0"
        description="暂无对话"
        :image-size="80"
      ></el-empty>
    </div>
    
    <el-dialog
      title="重命名对话"
      :visible.sync="renameDialogVisible"
      width="400px"
      append-to-body
    >
      <el-input
        v-model="newTitle"
        placeholder="请输入新的对话名称"
      ></el-input>
      <span slot="footer">
        <el-button @click="renameDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmRename">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'SessionList',
  props: {
    sessions: {
      type: Array,
      default: () => []
    },
    currentSessionId: {
      type: String,
      default: ''
    }
  },
  data() {
    return {
      searchKeyword: '',
      renameDialogVisible: false,
      newTitle: '',
      editingSession: null,
      expandedGroups: {}
    }
  },
  computed: {
    filteredSessions() {
      let sessions = this.sessions
      if (this.searchKeyword) {
        sessions = sessions.filter(s =>
          s.title.toLowerCase().includes(this.searchKeyword.toLowerCase())
        )
      }
      return sessions
    },
    groupedSessions() {
      const groups = {}
      this.filteredSessions.forEach(session => {
        const kbId = session.kbId || 'unknown'
        const kbName = session.kbName || '未知知识库'
        if (!groups[kbId]) {
          groups[kbId] = {
            kbId,
            kbName,
            sessions: []
          }
        }
        groups[kbId].sessions.push(session)
      })
      return Object.values(groups)
    }
  },
  watch: {
    groupedSessions: {
      handler(newGroups) {
        const savedExpanded = this.loadExpandedState()
        const newExpanded = { ...this.expandedGroups }
        
        newGroups.forEach(group => {
          if (!(group.kbId in newExpanded)) {
            newExpanded[group.kbId] = savedExpanded[group.kbId] || false
          }
        })
        
        Object.keys(newExpanded).forEach(kbId => {
          if (!newGroups.find(g => g.kbId === kbId)) {
            delete newExpanded[kbId]
          }
        })
        
        this.expandedGroups = newExpanded
      },
      immediate: true
    }
  },
  methods: {
    loadExpandedState() {
      try {
        const saved = localStorage.getItem('sessionList_expandedGroups')
        return saved ? JSON.parse(saved) : {}
      } catch (e) {
        return {}
      }
    },
    
    saveExpandedState() {
      try {
        localStorage.setItem('sessionList_expandedGroups', JSON.stringify(this.expandedGroups))
      } catch (e) {
        console.warn('保存展开状态失败:', e)
      }
    },
    
    isGroupExpanded(kbId) {
      return !!this.expandedGroups[kbId]
    },
    
    toggleGroup(kbId) {
      this.$set(this.expandedGroups, kbId, !this.expandedGroups[kbId])
      this.saveExpandedState()
      this.$emit('toggle-group', { kbId, expanded: this.expandedGroups[kbId] })
    },
    
    expandGroup(kbId) {
      if (!this.expandedGroups[kbId]) {
        this.$set(this.expandedGroups, kbId, true)
        this.saveExpandedState()
      }
    },
    
    getSortedGroupSessions(sessions) {
      return [...sessions].sort((a, b) => {
        if (a.pinned && !b.pinned) return -1
        if (!a.pinned && b.pinned) return 1
        return new Date(b.updateTime) - new Date(a.updateTime)
      })
    },
    
    formatTime(time) {
      const date = new Date(time)
      const now = new Date()
      const diff = now - date
      
      if (diff < 60000) {
        return '刚刚'
      } else if (diff < 3600000) {
        return Math.floor(diff / 60000) + '分钟前'
      } else if (diff < 86400000) {
        return Math.floor(diff / 3600000) + '小时前'
      } else if (diff < 604800000) {
        return Math.floor(diff / 86400000) + '天前'
      } else {
        return date.toLocaleDateString()
      }
    },
    
    handleCreate() {
      this.$emit('create')
    },
    
    handleSelect(session) {
      this.$emit('select', session)
    },
    
    handleCommand(command, session) {
      switch (command) {
        case 'pin':
          this.$emit('pin', session)
          break
        case 'rename':
          this.editingSession = session
          this.newTitle = session.title
          this.renameDialogVisible = true
          break
        case 'export':
          this.$emit('export', session)
          break
        case 'delete':
          this.$confirm('确定要删除这个对话吗？', '提示', {
            type: 'warning'
          }).then(() => {
            this.$emit('delete', session)
          }).catch(() => {})
          break
      }
    },
    
    handleGroupCommand(command, group) {
      switch (command) {
        case 'delete-all':
          this.$confirm(
            `确定要删除"${group.kbName}"下的所有 ${group.sessions.length} 个对话吗？此操作不可恢复。`,
            '批量删除确认',
            {
              confirmButtonText: '确定删除',
              cancelButtonText: '取消',
              type: 'warning'
            }
          ).then(() => {
            this.$emit('delete-kb-sessions', {
              kbId: group.kbId,
              kbName: group.kbName,
              sessions: group.sessions
            })
          }).catch(() => {})
          break
      }
    },
    
    confirmRename() {
      if (this.newTitle.trim()) {
        this.$emit('rename', {
          session: this.editingSession,
          newTitle: this.newTitle.trim()
        })
        this.renameDialogVisible = false
      }
    }
  }
}
</script>

<style lang="stylus" scoped>
.session-list {
  height: 100%;
  display: flex;
  flex-direction: column;
  background-color: #fff;
  border-right: 1px solid #e4e7ed;
  
  .session-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px;
    border-bottom: 1px solid #e4e7ed;
    
    .title {
      font-size: 16px;
      font-weight: 500;
      color: #303133;
    }
  }
  
  .session-search {
    padding: 12px 16px;
    border-bottom: 1px solid #e4e7ed;
  }
  
  .session-items {
    flex: 1;
    overflow-y: auto;
    
    .kb-group {
      border-bottom: 1px solid #f0f0f0;
      
      .group-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 12px 16px;
        cursor: pointer;
        transition: all 0.2s;
        background-color: #fafafa;
        border-left: 3px solid transparent;
        
        &:hover {
          background-color: #f0f2f5;
          
          .group-more {
            opacity: 1;
          }
        }
        
        .group-left {
          display: flex;
          align-items: center;
          flex: 1;
          min-width: 0;
          
          .expand-icon {
            font-size: 12px;
            color: #909399;
            margin-right: 6px;
            transition: transform 0.2s;
          }
          
          .group-icon {
            font-size: 16px;
            color: #409eff;
            margin-right: 8px;
          }
          
          .group-name {
            font-size: 14px;
            font-weight: 500;
            color: #303133;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
            margin-right: 8px;
          }
          
          .group-badge {
            ::v-deep .el-badge__content {
              font-size: 11px;
            }
          }
        }
        
        .group-more {
          opacity: 0;
          padding: 4px 8px;
          cursor: pointer;
          color: #909399;
          transition: opacity 0.2s;
          
          &:hover {
            color: #409eff;
          }
        }
      }
      
      .group-content {
        background-color: #fff;
        
        .session-item {
          display: flex;
          align-items: center;
          padding: 12px 16px 12px 40px;
          cursor: pointer;
          transition: all 0.2s;
          border-bottom: 1px solid #f5f5f5;
          
          &:hover {
            background-color: #f5f7fa;
            
            .session-more {
              opacity: 1;
            }
          }
          
          &.active {
            background-color: #ecf5ff;
            
            .session-title {
              color: #409eff;
            }
          }
          
          .session-icon {
            width: 32px;
            height: 32px;
            border-radius: 6px;
            background-color: #f0f2f5;
            display: flex;
            align-items: center;
            justify-content: center;
            margin-right: 10px;
            color: #606266;
            font-size: 16px;
            flex-shrink: 0;
          }
          
          .session-info {
            flex: 1;
            min-width: 0;
            
            .session-title {
              font-size: 13px;
              color: #303133;
              white-space: nowrap;
              overflow: hidden;
              text-overflow: ellipsis;
              margin-bottom: 3px;
              
              .pinned-icon {
                color: #f7ba2a;
                margin-right: 4px;
              }
            }
            
            .session-meta {
              display: flex;
              align-items: center;
              font-size: 11px;
              color: #909399;
              
              .session-time {
                white-space: nowrap;
              }
            }
          }
          
          .session-more {
            opacity: 0;
            padding: 4px 8px;
            cursor: pointer;
            color: #909399;
            transition: opacity 0.2s;
            flex-shrink: 0;
            
            &:hover {
              color: #409eff;
            }
          }
        }
      }
    }
  }
}

.slide-fade-enter-active {
  transition: all 0.25s ease-out;
}

.slide-fade-leave-active {
  transition: all 0.15s ease-in;
}

.slide-fade-enter,
.slide-fade-leave-to {
  transform: translateY(-8px);
  opacity: 0;
}
</style>
