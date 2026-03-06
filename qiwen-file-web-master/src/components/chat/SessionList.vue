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
        v-for="session in filteredSessions"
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
            <span class="kb-name" v-if="session.kbName">{{ session.kbName }}</span>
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
      
      <el-empty
        v-if="filteredSessions.length === 0"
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
      editingSession: null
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
      return sessions.sort((a, b) => {
        if (a.pinned && !b.pinned) return -1
        if (!a.pinned && b.pinned) return 1
        return new Date(b.updateTime) - new Date(a.updateTime)
      })
    }
  },
  methods: {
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
    
    .session-item {
      display: flex;
      align-items: center;
      padding: 12px 16px;
      cursor: pointer;
      transition: all 0.2s;
      border-bottom: 1px solid #f0f0f0;
      
      &:hover {
        background-color: #f5f7fa;
        
        .session-more {
          opacity: 1;
        }
      }
      
      &.active {
        background-color: #ecf5ff;
        border-left: 3px solid #409eff;
        
        .session-title {
          color: #409eff;
        }
      }
      
      .session-icon {
        width: 36px;
        height: 36px;
        border-radius: 8px;
        background-color: #f0f2f5;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 12px;
        color: #606266;
        font-size: 18px;
      }
      
      .session-info {
        flex: 1;
        min-width: 0;
        
        .session-title {
          font-size: 14px;
          color: #303133;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
          margin-bottom: 4px;
          
          .pinned-icon {
            color: #f7ba2a;
            margin-right: 4px;
          }
        }
        
        .session-meta {
          display: flex;
          align-items: center;
          font-size: 12px;
          color: #909399;
          
          .kb-name {
            max-width: 100px;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
            margin-right: 8px;
          }
          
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
        
        &:hover {
          color: #409eff;
        }
      }
    }
  }
}
</style>
