<template>
  <div class="knowledge-base-container">
    <div class="header-section">
      <div class="header-left">
        <h1>知识库管理</h1>
        <div class="view-mode-switch">
          <i
            class="mode-icon iconfont icon-liebiao1"
            :class="{ active: viewMode === 'list' }"
            title="列表模式"
            @click="viewMode = 'list'"
          ></i>
          <i
            class="mode-icon el-icon-s-grid"
            :class="{ active: viewMode === 'grid' }"
            title="网格模式"
            @click="viewMode = 'grid'"
          ></i>
        </div>
      </div>
      <el-button v-if="canCreate" type="primary" icon="el-icon-plus" @click="showCreateDialog">创建知识库</el-button>
    </div>

    <div class="batch-operation-bar" v-if="selectedKbList.length > 0">
      <div class="batch-info">
        <i class="el-icon-check"></i>
        已选择 <strong>{{ selectedKbList.length }}</strong> 个知识库
        <el-button type="text" size="mini" @click="clearSelection">取消选择</el-button>
      </div>
      <div class="batch-actions">
        <el-button v-if="selectedKbList.some(kb => canEdit(kb))" size="mini" type="success" icon="el-icon-check" @click="handleBatchEnable">启用</el-button>
        <el-button v-if="selectedKbList.some(kb => canEdit(kb))" size="mini" type="warning" icon="el-icon-close" @click="handleBatchDisable">禁用</el-button>
        <el-divider v-if="selectedKbList.some(kb => canManageFiles(kb))" direction="vertical"></el-divider>
        <el-button v-if="selectedKbList.some(kb => canManageFiles(kb))" size="mini" type="primary" icon="el-icon-connection" @click="handleBatchAssociate">关联</el-button>
        <el-button size="mini" icon="el-icon-chat-dot-round" @click="handleBatchChat">问答</el-button>
        <el-button v-if="selectedKbList.some(kb => canAuthorize(kb))" size="mini" icon="el-icon-user" @click="handleBatchAuthorize">授权</el-button>
        <el-divider v-if="selectedKbList.some(kb => canEdit(kb))" direction="vertical"></el-divider>
        <el-button v-if="selectedKbList.some(kb => canEdit(kb))" size="mini" icon="el-icon-edit" @click="handleBatchEdit">编辑</el-button>
        <el-button v-if="selectedKbList.some(kb => isOwner(kb) || isAdmin)" size="mini" type="danger" icon="el-icon-delete" @click="handleBatchDelete">删除</el-button>
      </div>
    </div>

    <div class="kb-list-section">
      <div v-if="loading" class="loading-state">
        <i class="el-icon-loading"></i>
        <p>加载中...</p>
      </div>

      <template v-else-if="knowledgeBaseList && knowledgeBaseList.length > 0">
        <el-table
          v-if="viewMode === 'list'"
          ref="kbTable"
          :data="knowledgeBaseList"
          @selection-change="handleSelectionChange"
          @row-click="handleRowClick"
          @row-contextmenu="handleRowContextMenu"
          class="kb-table"
          :row-class-name="getRowClassName"
        >
          <el-table-column type="selection" width="55" align="center"></el-table-column>
          <el-table-column label="名称" prop="name" min-width="200">
            <template slot-scope="scope">
              <div class="kb-name-cell">
                <div class="kb-icon-small">
                  <i class="el-icon-reading"></i>
                </div>
                <div class="kb-name-info">
                  <span class="kb-name-text">{{ scope.row.name }}</span>
                  <el-tag v-if="isOwner(scope.row)" type="" size="mini" effect="plain" class="authorized-tag-mini">
                    <i class="el-icon-key"></i> 所有者
                  </el-tag>
                  <el-tag v-else-if="scope.row.isAuthorized" :type="getPermissionBadgeType(scope.row.permission)" size="mini" effect="plain" class="authorized-tag-mini">
                    <i class="el-icon-share"></i> {{ getPermissionBadgeName(scope.row.permission) }}
                  </el-tag>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="描述" prop="description" min-width="180" show-overflow-tooltip>
            <template slot-scope="scope">
              <span class="kb-desc-text">{{ scope.row.description || '暂无描述' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="文件数" prop="fileCount" width="90" align="center">
            <template slot-scope="scope">
              <span class="stat-num">{{ scope.row.fileCount || 0 }}</span>
            </template>
          </el-table-column>
          <el-table-column label="大小" prop="size" width="100" align="center">
            <template slot-scope="scope">
              {{ formatSize(scope.row.size) }}
            </template>
          </el-table-column>
          <el-table-column label="状态" prop="status" width="100" align="center">
            <template slot-scope="scope">
              <el-tag :type="scope.row.status === 'ready' ? 'success' : 'warning'" size="mini" effect="dark">
                <i :class="scope.row.status === 'ready' ? 'el-icon-success' : 'el-icon-loading'"></i>
                {{ scope.row.status === 'ready' ? '就绪' : '处理中' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="启用状态" prop="enabled" width="100" align="center">
            <template slot-scope="scope">
              <el-switch
                v-model="scope.row.enabled"
                :disabled="!canEdit(scope.row)"
                @change="handleEnableChange(scope.row)"
                @click.stop.native
                active-color="#67c23a"
                inactive-color="#dcdfe6"
              ></el-switch>
            </template>
          </el-table-column>
          <el-table-column label="可见性" prop="visibility" width="90" align="center">
            <template slot-scope="scope">
              <el-tag :type="getVisibilityType(scope.row.visibility)" size="mini" effect="plain">
                {{ getVisibilityName(scope.row.visibility) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="创建者" prop="owner" width="100" align="center" show-overflow-tooltip>
            <template slot-scope="scope">
              {{ scope.row.ownerName || scope.row.owner || '未知' }}
            </template>
          </el-table-column>
          <el-table-column label="创建时间" prop="createdTime" width="120" align="center">
            <template slot-scope="scope">
              {{ formatDate(scope.row.createdTime) }}
            </template>
          </el-table-column>
          <el-table-column label="权限" width="100" align="center">
            <template slot-scope="scope">
              <el-tag v-if="isOwner(scope.row)" type="" size="mini" effect="plain">所有者</el-tag>
              <el-tag v-else-if="scope.row.isAuthorized" :type="getPermissionBadgeType(scope.row.permission)" size="mini" effect="plain">
                {{ getPermissionBadgeName(scope.row.permission) }}
              </el-tag>
              <el-tag v-else-if="scope.row.visibility === 'public'" type="info" size="mini" effect="plain">公开</el-tag>
              <el-tag v-else type="info" size="mini" effect="plain">-</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160" align="center">
            <template slot-scope="scope">
              <el-button
                v-if="canQuery(scope.row)"
                type="text"
                size="mini"
                icon="el-icon-chat-dot-round"
                @click.stop="startChat(scope.row)"
              >问答</el-button>
              <el-button
                v-if="canAuthorize(scope.row) && scope.row.visibility !== 'public'"
                type="text"
                size="mini"
                icon="el-icon-user"
                @click.stop="openAuthorizationManager(scope.row)"
              >权限</el-button>
              <el-button
                v-if="isOwner(scope.row) || isAdmin"
                type="text"
                size="mini"
                icon="el-icon-delete"
                class="danger-btn"
                @click.stop="handleDelete(scope.row)"
              >删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div v-if="viewMode === 'grid'" class="kb-grid-list">
          <div
            v-for="kb in knowledgeBaseList"
            :key="kb.id"
            class="kb-card"
            :class="{ 'is-selected': isSelected(kb) }"
            @click="handleCardClick($event, kb)"
            @contextmenu.prevent="showContextMenu($event, kb)"
          >
            <div class="kb-card-content">
              <div class="kb-icon-wrapper">
                <div class="kb-icon">
                  <i class="el-icon-reading"></i>
                </div>
              </div>

              <div class="kb-main">
                <div class="kb-header">
                  <h3 class="kb-title">
                    {{ kb.name }}
                    <el-tag
                      v-if="isOwner(kb)"
                      size="mini"
                      effect="plain"
                      class="authorized-tag"
                    >
                      <i class="el-icon-key"></i>
                      所有者
                    </el-tag>
                    <el-tag
                      v-else-if="kb.isAuthorized"
                      :type="getPermissionBadgeType(kb.permission)"
                      size="mini"
                      effect="plain"
                      class="authorized-tag"
                    >
                      <i class="el-icon-share"></i>
                      {{ getPermissionBadgeName(kb.permission) }}
                    </el-tag>
                  </h3>
                  <div class="kb-badges">
                    <el-tag
                      v-if="kb.status !== 'ready'"
                      :type="kb.status === 'ready' ? 'success' : 'warning'"
                      size="mini"
                      effect="dark"
                      class="status-tag-inline"
                    >
                      <i :class="kb.status === 'ready' ? 'el-icon-success' : 'el-icon-loading'"></i>
                      {{ kb.status === 'ready' ? '就绪' : '处理中' }}
                    </el-tag>
                    <el-tag size="mini" :type="getVisibilityType(kb.visibility)" effect="plain" class="visibility-tag">
                      <i class="el-icon-view"></i>
                      {{ getVisibilityName(kb.visibility) }}
                    </el-tag>
                  </div>
                </div>

                <p class="kb-description">{{ kb.description }}</p>

                <div class="kb-stats">
                  <div class="stat-item">
                    <i class="el-icon-document"></i>
                    <span class="stat-value">{{ kb.fileCount }}</span>
                    <span class="stat-label">文件</span>
                  </div>
                  <div class="stat-item">
                    <i class="el-icon-folder"></i>
                    <span class="stat-value">{{ formatSize(kb.size) }}</span>
                    <span class="stat-label">大小</span>
                  </div>
                  <div class="stat-item">
                    <i class="el-icon-time"></i>
                    <span class="stat-value">{{ formatDate(kb.createdTime) }}</span>
                    <span class="stat-label">创建</span>
                  </div>
                </div>

                <div class="kb-footer">
                  <div class="kb-meta">
                    <span class="owner">
                      <i class="el-icon-user"></i>
                      {{ kb.ownerName || kb.owner }}
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </template>

      <div v-else class="empty-state">
        <i class="el-icon-folder-opened"></i>
        <p>暂无知识库</p>
        <p class="hint" v-if="canCreate">点击上方按钮创建新的知识库</p>
      </div>
    </div>

    <transition name="el-fade-in-linear">
      <ul
        v-show="contextMenuVisible"
        :style="`top: ${contextMenuTop}px; left: ${contextMenuLeft}px;`"
        class="right-menu-list"
        id="kbRightMenuList"
      >
        <li class="right-menu-item" @click="handleContextMenuCommand('view')">
          <i class="el-icon-view"></i> 查看详情
        </li>
        <li v-if="canQuery(contextMenuKB)" class="right-menu-item" @click="handleContextMenuCommand('chat')">
          <i class="el-icon-chat-dot-round"></i> 智能问答
        </li>
        <template v-if="canEdit(contextMenuKB)">
          <div class="el-divider el-divider--horizontal"></div>
          <li class="right-menu-item" @click="handleContextMenuCommand('enable')" v-if="contextMenuKB && !contextMenuKB.enabled">
            <i class="el-icon-check"></i> 启用
          </li>
          <li class="right-menu-item" @click="handleContextMenuCommand('disable')" v-if="contextMenuKB && contextMenuKB.enabled">
            <i class="el-icon-close"></i> 禁用
          </li>
          <li v-if="canManageFiles(contextMenuKB)" class="right-menu-item" @click="handleContextMenuCommand('associate')">
            <i class="el-icon-connection"></i> 关联文件
          </li>
          <li v-if="canAuthorize(contextMenuKB) && contextMenuKB && contextMenuKB.visibility !== 'public'" class="right-menu-item" @click="handleContextMenuCommand('authorize')">
            <i class="el-icon-user"></i> 授权管理
          </li>
          <li class="right-menu-item" @click="handleContextMenuCommand('edit')">
            <i class="el-icon-edit"></i> 编辑
          </li>
          <li v-if="isOwner(contextMenuKB) || isAdmin" class="right-menu-item" style="color: #f56c6c;" @click="handleContextMenuCommand('delete')">
            <i class="el-icon-delete"></i> 删除
          </li>
        </template>
      </ul>
    </transition>

    <EditKnowledgeDialog
      ref="editKnowledgeDialog"
      :knowledge-base="editingKB"
    />

    <EditBasicInfoDialog
      ref="editBasicInfoDialog"
      :knowledge-base="editingBasicKB"
      @saved="onBasicInfoSaved"
    />

    <el-dialog title="创建知识库" :visible.sync="createDialogVisible" width="600px" @close="resetCreateForm">
      <el-form ref="createForm" :model="newKB" :rules="rules" label-width="100px">
        <el-form-item label="库名称" prop="name">
          <el-input v-model="newKB.name" placeholder="请输入知识库名称"></el-input>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="newKB.description" type="textarea" rows="3" placeholder="请输入知识库描述"></el-input>
        </el-form-item>
        <el-form-item label="可见性" prop="visibility">
          <el-radio-group v-model="newKB.visibility">
            <el-radio label="private">私有</el-radio>
            <el-radio label="shared">共享</el-radio>
            <el-radio label="public">公开</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-divider content-position="left">知识库管理参数</el-divider>
        <el-form-item label="解析模式" prop="parseMode">
          <ParseModeSelect v-model="newKB.parseMode" />
        </el-form-item>
        <el-form-item label="嵌入模型">
          <el-select v-model="newKB.embeddingModel" placeholder="留空使用系统默认" style="width: 100%" clearable>
            <el-option
              v-for="model in embeddingModels"
              :key="model.value"
              :label="model.label"
              :value="model.value"
            >
              <span>{{ model.label }}</span>
              <span style="float: right; color: #8492a6; font-size: 12px">{{ model.dimension }} 维</span>
            </el-option>
          </el-select>
          <div class="form-hint">用于将文档向量化的模型</div>
        </el-form-item>
        <el-form-item label="分块大小">
          <el-input-number v-model="newKB.chunkSize" :min="128" :max="2048" :step="64" :placeholder="systemDefaults.chunkSize || 512"></el-input-number>
          <span class="form-hint" v-if="systemDefaults.chunkSize">系统默认: {{ systemDefaults.chunkSize }}</span>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="createKB" :loading="creating">创建</el-button>
      </span>
    </el-dialog>

    <el-dialog title="知识库详情" :visible.sync="detailDialogVisible" width="1000px" custom-class="kb-detail-dialog">
      <div v-if="selectedKB" class="kb-detail-beauty">
        <div class="kb-header">
          <div class="kb-header-left">
            <div class="kb-icon">
              <i class="el-icon-reading"></i>
            </div>
            <div class="kb-title-section">
              <div class="kb-title-row">
                <h2 class="kb-name">{{ selectedKB.name }}</h2>
                <el-button v-if="canEditKb(selectedKB)" type="text" icon="el-icon-edit" @click="editBasicInfo(selectedKB)" class="edit-basic-btn">编辑</el-button>
              </div>
              <p class="kb-description">{{ selectedKB.description }}</p>
              <div class="kb-tags">
                <el-tag :type="selectedKB.status === 'ready' ? 'success' : 'warning'" size="small" effect="dark">
                  <i :class="selectedKB.status === 'ready' ? 'el-icon-success' : 'el-icon-loading'"></i>
                  {{ selectedKB.status === 'ready' ? '就绪' : '处理中' }}
                </el-tag>
                <el-tag type="info" size="small" effect="plain">
                  <i class="el-icon-view"></i>
                  {{ getVisibilityName(selectedKB.visibility) }}
                </el-tag>
                <el-tag v-if="isOwner(selectedKB)" type="" size="small" effect="plain">
                  <i class="el-icon-key"></i>
                  所有者
                </el-tag>
                <el-tag v-else-if="selectedKB.isAuthorized" type="warning" size="small" effect="plain">
                  <i class="el-icon-share"></i>
                  {{ getPermissionBadgeName(selectedKB.permission) }} - 由 {{ selectedKB.authorizerName || '未知' }} 授权
                </el-tag>
              </div>
            </div>
          </div>

          <!-- 统计信息放在header右侧 -->
          <div class="kb-stats-inline">
            <div class="stat-item-inline">
              <i class="el-icon-document"></i>
              <span class="stat-value">{{ selectedKB.fileCount }}</span>
              <span class="stat-label">文件</span>
            </div>
            <div class="stat-item-inline">
              <i class="el-icon-folder"></i>
              <span class="stat-value">{{ formatSize(selectedKB.size) }}</span>
              <span class="stat-label">大小</span>
            </div>
            <div class="stat-item-inline">
              <i class="el-icon-time"></i>
              <span class="stat-value">{{ formatDate(selectedKB.createdTime) }}</span>
              <span class="stat-label">创建</span>
            </div>
            <div class="stat-item-inline">
              <i class="el-icon-user"></i>
              <span class="stat-value">{{ selectedKB.ownerName || selectedKB.owner }}</span>
              <span class="stat-label">创建者</span>
            </div>
          </div>
        </div>

        <div class="kb-config-section">
          <div class="section-header">
            <div class="section-title">
              <i class="el-icon-setting"></i>
              知识库管理参数
            </div>
            <el-button v-if="canEditKb(selectedKB)" type="primary" size="mini" icon="el-icon-edit" @click="editKnowledge(selectedKB)">编辑配置</el-button>
          </div>
          <div class="config-cards">
            <div class="config-item">
              <div class="config-label">解析模式</div>
              <div class="config-value">
                <i class="el-icon-document"></i>
                {{ getParseModeName(selectedKB.parseMode) }}
              </div>
            </div>
            <div class="config-item">
              <div class="config-label">嵌入模型</div>
              <div class="config-value">
                <i class="el-icon-cpu"></i>
                {{ selectedKB.embeddingModel || 'bge-large-zh' }}
              </div>
            </div>
            <div class="config-item">
              <div class="config-label">分块大小</div>
              <div class="config-value">
                <i class="el-icon-scissors"></i>
                {{ selectedKB.chunkSize || 512 }}
              </div>
            </div>
            <div class="config-item">
              <div class="config-label">分隔符</div>
              <div class="config-value">
                <i class="el-icon-sort"></i>
                {{ getDelimiterName(selectedKB.parserConfig?.delimiter) }}
              </div>
            </div>
            <div class="config-item">
              <div class="config-label">自动关键词</div>
              <div class="config-value">
                <i class="el-icon-price-tag"></i>
                {{ selectedKB.parserConfig?.auto_keywords ?? 0 }}
              </div>
            </div>
            <div class="config-item">
              <div class="config-label">自动问题</div>
              <div class="config-value">
                <i class="el-icon-question"></i>
                {{ selectedKB.parserConfig?.auto_questions ?? 0 }}
              </div>
            </div>
            <div class="config-item">
              <div class="config-label">知识图谱</div>
              <div class="config-value">
                <i class="el-icon-share"></i>
                {{ selectedKB.parserConfig?.graphrag?.use_graphrag ? '已启用' : '未启用' }}
              </div>
            </div>
          </div>
        </div>

        <div class="kb-config-section">
          <div class="section-header">
            <div class="section-title">
              <i class="el-icon-chat-dot-round"></i>
              对话默认配置
            </div>
            <el-button v-if="canEditKb(selectedKB)" type="primary" size="mini" icon="el-icon-edit" @click="showChatConfig(selectedKB)">配置参数</el-button>
          </div>
          <div class="config-cards">
            <div class="config-item">
              <div class="config-label">LLM 模型</div>
              <div class="config-value">
                <i class="el-icon-magic-stick"></i>
                {{ selectedKB.llmModel || 'qwen:7b' }}
              </div>
            </div>
            <div class="config-item">
              <div class="config-label">提示词模板</div>
              <div class="config-value">
                <i class="el-icon-tickets"></i>
                {{ selectedKB.promptTemplate ? '已配置' : '系统默认' }}
              </div>
            </div>
            <div class="config-item">
              <div class="config-label">检索 Top N</div>
              <div class="config-value">
                <i class="el-icon-data-line"></i>
                {{ selectedKB.chatConfig?.top_n ?? 6 }}
              </div>
            </div>
            <div class="config-item">
              <div class="config-label">检索 Top K</div>
              <div class="config-value">
                <i class="el-icon-data-line"></i>
                {{ selectedKB.chatConfig?.top_k ?? selectedKB.topK ?? 5 }}
              </div>
            </div>
            <div class="config-item">
              <div class="config-label">相似度阈值</div>
              <div class="config-value">
                <i class="el-icon-aim"></i>
                {{ selectedKB.chatConfig?.similarity_threshold ?? 0.1 }}
              </div>
            </div>
            <div class="config-item">
              <div class="config-label">向量相似度权重</div>
              <div class="config-value">
                <i class="el-icon-aim"></i>
                {{ selectedKB.chatConfig?.vector_similarity_weight ?? 0.3 }}
              </div>
            </div>
            <div class="config-item">
              <div class="config-label">Temperature</div>
              <div class="config-value">
                <i class="el-icon-odometer"></i>
                {{ selectedKB.chatConfig?.temperature ?? 0.7 }}
              </div>
            </div>
            <div class="config-item">
              <div class="config-label">Top P</div>
              <div class="config-value">
                <i class="el-icon-pie-chart"></i>
                {{ selectedKB.chatConfig?.top_p ?? 0.9 }}
              </div>
            </div>
            <div class="config-item">
              <div class="config-label">最大Token数</div>
              <div class="config-value">
                <i class="el-icon-tickets"></i>
                {{ selectedKB.chatConfig?.max_tokens ?? 2048 }}
              </div>
            </div>
          </div>
        </div>

        <div class="kb-files-section">
          <div class="section-header">
            <div class="section-title">
              <i class="el-icon-files"></i>
              关联文件
              <span class="file-count">{{ kbFiles.length }}</span>
            </div>
            <div class="section-actions" v-if="canManageFiles(selectedKB)">
              <el-button type="primary" size="mini" icon="el-icon-plus" @click="openAssociateDialog">添加文件</el-button>
            </div>
          </div>

          <div v-if="selectedKbFiles.length > 0" class="file-batch-operation-bar">
            <div class="batch-info">
              <i class="el-icon-check"></i>
              已选择 <strong>{{ selectedKbFiles.length }}</strong> 个文件
              <el-button type="text" size="mini" @click="selectedKbFiles = []">取消选择</el-button>
            </div>
            <div class="batch-actions">
              <el-button size="mini" type="success" icon="el-icon-check" @click="handleBatchEnableFiles">启用</el-button>
              <el-button size="mini" type="warning" icon="el-icon-close" @click="handleBatchDisableFiles">禁用</el-button>
              <el-divider direction="vertical"></el-divider>
              <el-button size="mini" type="primary" icon="el-icon-refresh" @click="handleBatchParseFiles">解析</el-button>
              <el-button size="mini" type="danger" icon="el-icon-delete" @click="handleBatchRemoveFiles">移除</el-button>
            </div>
          </div>

          <div v-if="kbFiles.length === 0" class="empty-files">
            <i class="el-icon-document-add"></i>
            <p>暂无关联文件</p>
            <el-button v-if="canManageFiles(selectedKB)" type="text" @click="openAssociateDialog">立即添加</el-button>
          </div>

          <div v-else class="file-table-container">
            <el-table
              ref="fileTable"
              :data="kbFiles"
              @selection-change="handleFileSelectionChange"
              class="file-table"
              :row-class-name="getFileRowClassName"
            >
              <el-table-column type="selection" width="45" align="center"></el-table-column>
              <el-table-column label="文件名" prop="fileName" min-width="200">
                <template slot-scope="scope">
                  <div class="file-name-cell">
                    <div class="file-icon-small">
                      <i :class="getFileIcon(scope.row.fileName)"></i>
                    </div>
                    <div class="file-name-info">
                      <span class="file-name-text" :title="scope.row.fileName">{{ scope.row.fileName }}</span>
                      <span class="file-ext" v-if="scope.row.extendName">.{{ scope.row.extendName }}</span>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="大小" prop="fileSize" width="100" align="center">
                <template slot-scope="scope">
                  <span class="file-size-text">{{ scope.row.sizeFormat || formatSize(scope.row.fileSize) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="状态" prop="status" width="100" align="center">
                <template slot-scope="scope">
                  <el-tag :type="getFileStatusType(scope.row.status)" size="mini" effect="plain">
                    <i :class="getFileStatusIcon(scope.row.status)"></i>
                    {{ getFileStatusName(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="启用" prop="enabled" width="70" align="center">
                <template slot-scope="scope">
                  <el-switch
                    v-model="scope.row.enabled"
                    :disabled="!canManageFiles(selectedKB) || scope.row.status !== 'indexed'"
                    @change="handleFileEnableChange(scope.row)"
                    active-color="#67c23a"
                    inactive-color="#dcdfe6"
                  ></el-switch>
                </template>
              </el-table-column>
              <el-table-column label="进度" prop="progress" width="100" align="center">
                <template slot-scope="scope">
                  <el-progress 
                    v-if="scope.row.status === 'parsing'" 
                    :percentage="scope.row.progress || 0" 
                    :stroke-width="6"
                    :show-text="false"
                  ></el-progress>
                  <span v-else class="progress-placeholder">-</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="160" align="center">
                <template slot-scope="scope">
                  <el-button type="text" size="mini" icon="el-icon-view" @click="viewFileDetail(scope.row)">详情</el-button>
                  <el-button 
                    v-if="canParseFile(scope.row) && canManageFiles(selectedKB)" 
                    type="text" 
                    size="mini" 
                    icon="el-icon-refresh" 
                    @click="parseSingleFile(scope.row)"
                  >解析</el-button>
                  <el-button 
                    v-if="canManageFiles(selectedKB)"
                    type="text" 
                    size="mini" 
                    icon="el-icon-delete" 
                    class="danger-btn"
                    @click="removeSingleFile(scope.row)"
                  >移除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </div>
    </el-dialog>

    <FileParseDetailDialog
      ref="fileParseDetailDialog"
      :kb-id="selectedKB ? selectedKB.id : ''"
      @parsed="loadKbFiles"
    />

    <el-dialog title="关联文件到知识库" :visible.sync="associateDialogVisible" width="800px" custom-class="associate-file-dialog">
      <div v-if="selectedKB">
        <p style="margin-bottom: 15px;">选择要关联到 "<strong>{{ selectedKB.name }}</strong>" 的文件：</p>

        <div class="file-filter-section">
          <el-button-group>
            <el-button size="mini" icon="el-icon-back" :disabled="currentFilePath === '/'" @click="goToParentDirectory">返回上级</el-button>
            <el-button size="mini" icon="el-icon-home" :disabled="currentFilePath === '/'" @click="goToRootDirectory">根目录</el-button>
          </el-button-group>
          <el-breadcrumb separator="/" style="margin-left: 12px;">
            <el-breadcrumb-item><a href="javascript:void(0)" @click="goToRootDirectory">全部文件</a></el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentFilePath !== '/'">{{ currentFilePath }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="file-filter-section">
          <el-input
            v-model="fileSearchKeyword"
            placeholder="搜索文件名..."
            prefix-icon="el-icon-search"
            clearable
            style="width: 250px; margin-right: 12px;"
            @input="filterFiles"
          />
          <el-select
            v-model="fileExtensionFilter"
            placeholder="文件类型"
            clearable
            style="width: 140px; margin-right: 12px;"
            @change="filterFiles"
          >
            <el-option label="全部类型" value="" />
            <el-option label="PDF" value="pdf" />
            <el-option label="Word" value="doc,docx" />
            <el-option label="Excel" value="xls,xlsx" />
            <el-option label="PPT" value="ppt,pptx" />
            <el-option label="文本" value="txt,md" />
            <el-option label="图片" value="jpg,jpeg,png,gif,bmp" />
          </el-select>
          <el-date-picker
            v-model="fileDateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="yyyy-MM-dd"
            style="width: 260px;"
            @change="filterFiles"
          />
        </div>

        <div class="file-list-container" v-loading="loadingFiles">
          <div v-if="filteredFiles.length === 0" class="empty-file-list">
            <i class="el-icon-folder-opened"></i>
            <p>{{ fileSearchKeyword || fileExtensionFilter || fileDateRange ? '没有找到匹配的文件' : '该目录下没有文件' }}</p>
          </div>
          <el-checkbox-group v-else v-model="selectedFileIds" class="file-checkbox-group">
            <div v-for="file in filteredFiles" :key="file.userFileId" class="file-checkbox-item" :class="{ 'is-dir': file.isDir === 1 }">
              <el-checkbox v-if="file.isDir === 0" :label="file.userFileId">
                <div class="file-item-content">
                  <i :class="getFileIcon(file.fileName)" class="file-icon"></i>
                  <div class="file-info">
                    <span class="file-name" :title="file.fileName">{{ file.fileName }}</span>
                    <div class="file-meta">
                      <span class="file-size">{{ formatSize(file.fileSize) }}</span>
                      <span class="file-ext" v-if="file.extendName">.{{ file.extendName }}</span>
                      <span class="file-time">{{ file.uploadTime }}</span>
                    </div>
                  </div>
                </div>
              </el-checkbox>
              <div v-else class="folder-item" @click="enterDirectory(file)">
                <i class="el-icon-folder folder-icon"></i>
                <div class="file-info">
                  <span class="file-name" :title="file.fileName">{{ file.fileName }}</span>
                  <div class="file-meta">
                    <span class="folder-hint">文件夹</span>
                    <span class="file-time">{{ file.uploadTime }}</span>
                  </div>
                </div>
                <i class="el-icon-arrow-right enter-hint"></i>
              </div>
            </div>
          </el-checkbox-group>
        </div>

        <div class="file-selection-info">
          <span>已选择 <strong>{{ selectedFileIds.length }}</strong> 个文件</span>
          <el-button type="text" size="mini" @click="selectAllVisibleFiles">全选所有文件</el-button>
          <el-button type="text" size="mini" @click="clearFileSelection">清空</el-button>
        </div>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="associateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAssociate" :loading="associating">确认关联</el-button>
      </span>
    </el-dialog>

    <AuthorizationManager
      ref="authorizationManager"
      :knowledge-base="authorizingKB"
    />

    <ChatConfigDialog
      ref="chatConfigDialog"
      :knowledge-base="selectedKB"
      @saved="onChatConfigSaved"
    />
  </div>
</template>

<script>
import knowledgeApi from '@/request/knowledge'
import { getFileListByPath } from '@/request/file'
import { mapGetters } from 'vuex'
import common from '@/libs/globalFunction/common.js'
import ParseModeSelect from '@/components/knowledge/ParseModeSelect.vue'
import EditKnowledgeDialog from '@/components/knowledge/EditKnowledgeDialog.vue'
import EditBasicInfoDialog from '@/components/knowledge/EditBasicInfoDialog.vue'
import AuthorizationManager from '@/components/knowledge/AuthorizationManager.vue'
import FileParseDetailDialog from '@/components/knowledge/FileParseDetailDialog.vue'
import ChatConfigDialog from '@/components/knowledge/ChatConfigDialog.vue'
import { fetchRagConfig, getDefaultEmbeddingModels, getDefaultChunkMethods, getDefaultRagConfig } from '@/hooks/useRagConfig'

export default {
  name: 'KnowledgeBase',
  components: {
    ParseModeSelect,
    EditKnowledgeDialog,
    EditBasicInfoDialog,
    AuthorizationManager,
    FileParseDetailDialog,
    ChatConfigDialog
  },
  data() {
    return {
      loading: false,
      knowledgeBaseList: [],
      availableFiles: [],
      filteredFiles: [],
      kbFiles: [],
      selectedKbFiles: [],
      createDialogVisible: false,
      detailDialogVisible: false,
      associateDialogVisible: false,
      selectedKB: null,
      selectedKbList: [],
      selectedFileIds: [],
      creating: false,
      associating: false,
      loadingFiles: false,
      fileSearchKeyword: '',
      fileExtensionFilter: '',
      fileDateRange: null,
      currentFilePath: '/',
      embeddingModels: getDefaultEmbeddingModels(),
      chunkMethods: getDefaultChunkMethods(),
      ragConfigDefaults: getDefaultRagConfig(),
      ragConfigLoading: false,
      systemDefaults: {
        llmModel: '',
        promptTemplate: '',
        topK: null,
        chunkSize: null
      },
      contextMenuVisible: false,
      contextMenuLeft: 0,
      contextMenuTop: 0,
      contextMenuKB: null,
      editingKB: null,
      editingBasicKB: null,
      authorizingKB: null,
      viewMode: 'list',
      parsingTimer: null,
      parseModeNameMap: {
        'naive': '通用',
        'manual': '手动',
        'qa': '问答对',
        'table': '表格',
        'paper': '论文',
        'book': '书籍',
        'laws': '法律',
        'presentation': '演示文稿',
        'picture': '图片OCR',
        'one': '简单分割',
        'knowledge_graph': '知识图谱',
        'email': '邮件',
        'tag': '标签'
      },
      newKB: {
        name: '',
        description: '',
        visibility: 'private',
        parseMode: 'naive',
        embeddingModel: '',
        chunkSize: 512
      },
      rules: {
        name: [{ required: true, message: '请输入知识库名称', trigger: 'blur' }],
        description: [{ required: true, message: '请输入知识库描述', trigger: 'blur' }],
        parseMode: [{ required: true, message: '请选择解析模式', trigger: 'change' }]
      }
    }
  },
  computed: {
    ...mapGetters(['userInfo', 'role', 'isAdmin', 'isDoctor', 'isPatient']),
    canCreate() {
      return this.isDoctor || this.isAdmin
    },
    embeddingModelGroups() {
      const groups = {}
      this.embeddingModels.forEach(model => {
        const provider = model.provider || 'Other'
        if (!groups[provider]) {
          groups[provider] = {
            label: provider,
            options: []
          }
        }
        groups[provider].options.push(model)
      })
      return Object.values(groups)
    }
  },
  methods: {
    isOwner(kb) {
      if (!kb) return false
      return String(kb.ownerId) === String(this.userInfo?.userId)
    },
    getPermissionLevel(kb) {
      if (!kb) return 'none'
      if (this.isOwner(kb)) return 'owner'
      if (this.isAdmin) return 'owner'
      if (kb.isAuthorized && kb.permission) return kb.permission
      if (kb.visibility === 'public') return 'query_only'
      return 'none'
    },
    canQuery(kb) {
      const level = this.getPermissionLevel(kb)
      return ['owner', 'query_only', 'read', 'full', 'collaborate'].includes(level)
    },
    canRead(kb) {
      const level = this.getPermissionLevel(kb)
      return ['owner', 'read', 'full', 'collaborate'].includes(level)
    },
    canDownload(kb) {
      const level = this.getPermissionLevel(kb)
      return ['owner', 'full', 'collaborate'].includes(level)
    },
    async loadRagConfig() {
      this.ragConfigLoading = true
      try {
        if (this.isPatient) {
          this.embeddingModels = getDefaultEmbeddingModels()
          this.chunkMethods = getDefaultChunkMethods()
          this.ragConfigDefaults = getDefaultRagConfig()
          return
        }
        const config = await fetchRagConfig()
        this.embeddingModels = config.embeddingModels || getDefaultEmbeddingModels()
        this.chunkMethods = config.chunkMethods || getDefaultChunkMethods()
        this.ragConfigDefaults = config.defaults || getDefaultRagConfig()
        
        if (this.embeddingModels && this.embeddingModels.length > 0) {
          const defaultModel = this.ragConfigDefaults.embeddingModel
          const modelExists = defaultModel && this.embeddingModels.some(m => m.value === defaultModel)
          this.newKB.embeddingModel = modelExists ? defaultModel : this.embeddingModels[0].value
        }
        if (this.chunkMethods && this.chunkMethods.length > 0) {
          const defaultMethod = this.ragConfigDefaults.parseMode
          const methodExists = defaultMethod && this.chunkMethods.some(m => m.value === defaultMethod)
          this.newKB.parseMode = methodExists ? defaultMethod : this.chunkMethods[0].value
        }
        this.newKB.chunkSize = this.ragConfigDefaults.chunkSize || 512
        this.newKB.chunkOverlap = this.ragConfigDefaults.chunkOverlap || 50

        if (config.defaults) {
          this.systemDefaults.llmModel = config.defaults.llmModel || ''
          this.systemDefaults.promptTemplate = config.defaults.promptTemplate || ''
          this.systemDefaults.topK = config.defaults.topK || null
        }
      } catch (e) {
        console.error('加载RAG配置失败:', e)
        this.embeddingModels = getDefaultEmbeddingModels()
        this.chunkMethods = getDefaultChunkMethods()
        this.ragConfigDefaults = getDefaultRagConfig()
      } finally {
        this.ragConfigLoading = false
      }
    },
    async loadData() {
      this.loading = true
      try {
        const kbRes = await knowledgeApi.getKbList({ currentPage: 1, pageCount: 100 })
        if (kbRes.success || kbRes.code === 0 || kbRes.code === 200) {
          const list = kbRes.data?.list || kbRes.data || []
          this.knowledgeBaseList = (Array.isArray(list) ? list : []).map(kb => ({
            ...kb,
            id: kb.kbId,
            fileCount: kb.fileCount || 0,
            size: kb.totalSize || 0,
            createdTime: kb.createTime || '',
            owner: kb.ownerName || '未知',
            enabled: kb.status !== 'disabled',
            isAuthorized: !!kb.isAuthorized,
            permission: kb.permission || null
          }))
        } else {
          this.$message.error(kbRes.message || '获取知识库列表失败')
        }
      } catch (e) {
        console.error('加载知识库数据失败:', e)
        this.$message.error('加载数据失败')
      } finally {
        this.loading = false
      }
    },
    canEdit(kb) {
      if (!kb) return false
      if (this.isAdmin) return true
      if (this.isOwner(kb)) return true
      if (kb.isAuthorized && (kb.permission === 'collaborate' || kb.permission === 'full')) return true
      return false
    },
    canAuthorize(kb) {
      if (!kb) return false
      if (this.isAdmin) return true
      if (this.isOwner(kb)) return true
      return false
    },
    canEditKb(kb) {
      if (!kb) return false
      if (this.isAdmin) return true
      if (this.isOwner(kb)) return true
      if (kb.isAuthorized && kb.permission === 'collaborate') return true
      return false
    },
    canManageFiles(kb) {
      if (!kb) return false
      if (this.isAdmin) return true
      if (this.isOwner(kb)) return true
      if (kb.isAuthorized && kb.permission === 'collaborate') return true
      return false
    },
    openAuthorizationManager(kb) {
      this.authorizingKB = kb
      this.$nextTick(() => {
        if (this.$refs.authorizationManager) {
          this.$refs.authorizationManager.show()
        }
      })
    },
    getVisibilityType(visibility) {
      const types = { private: 'info', shared: 'warning', public: 'success' }
      return types[visibility] || 'info'
    },
    getVisibilityName(visibility) {
      const names = { private: '私有', shared: '共享', public: '公开' }
      return names[visibility] || visibility
    },
    getPermissionBadgeType(permission) {
      const types = { query_only: 'info', read: '', full: 'warning', collaborate: 'success' }
      return types[permission] || 'info'
    },
    getPermissionBadgeName(permission) {
      const names = { query_only: '仅提问', read: '标准访问', full: '完整访问', collaborate: '协作管理' }
      return names[permission] || permission || '已授权'
    },
    formatSize(bytes) {
      return common.calculateFileSize(bytes || 0)
    },
    getFileIcon(fileName) {
      if (!fileName) return 'el-icon-document'
      const ext = fileName.split('.').pop().toLowerCase()
      const iconMap = {
        pdf: 'el-icon-document',
        doc: 'el-icon-document',
        docx: 'el-icon-document',
        xls: 'el-icon-s-grid',
        xlsx: 'el-icon-s-grid',
        ppt: 'el-icon-data-board',
        pptx: 'el-icon-data-board',
        jpg: 'el-icon-picture',
        jpeg: 'el-icon-picture',
        png: 'el-icon-picture',
        gif: 'el-icon-picture',
        txt: 'el-icon-document',
        md: 'el-icon-document'
      }
      return iconMap[ext] || 'el-icon-document'
    },
    openAssociateDialog() {
      if (this.selectedKB) {
        this.associateFiles(this.selectedKB)
      }
    },
    showContextMenu(event, kb) {
      this.contextMenuVisible = true
      this.contextMenuLeft = event.clientX
      this.contextMenuTop = event.clientY
      this.contextMenuKB = kb
      document.addEventListener('click', this.hideContextMenu)
    },
    hideContextMenu() {
      this.contextMenuVisible = false
      document.removeEventListener('click', this.hideContextMenu)
    },
    handleContextMenuCommand(command) {
      this.hideContextMenu()
      if (!this.contextMenuKB) return

      switch (command) {
        case 'view':
          this.viewKBDetails(this.contextMenuKB)
          break
        case 'chat':
          this.goToChat(this.contextMenuKB)
          break
        case 'enable':
          this.enableKb(this.contextMenuKB)
          break
        case 'disable':
          this.disableKb(this.contextMenuKB)
          break
        case 'associate':
          this.associateFiles(this.contextMenuKB)
          break
        case 'authorize':
          this.openAuthorizationManager(this.contextMenuKB)
          break
        case 'edit':
          this.editKnowledge(this.contextMenuKB)
          break
        case 'delete':
          this.deleteKB(this.contextMenuKB)
          break
      }
    },
    async editKnowledge(kb) {
      this.editingKB = kb
      this.$nextTick(() => {
        if (this.$refs.editKnowledgeDialog) {
          this.$refs.editKnowledgeDialog.visible = true
          this.$refs.editKnowledgeDialog.callback = async (action) => {
            if (action === 'confirm') {
              await this.loadData()
              if (this.selectedKB) {
                const updated = this.knowledgeBaseList.find(item => item.id === this.selectedKB.id)
                if (updated) {
                  this.selectedKB = { ...updated }
                }
              }
            }
          }
        }
      })
    },
    editBasicInfo(kb) {
      this.editingBasicKB = kb
      this.$nextTick(() => {
        if (this.$refs.editBasicInfoDialog) {
          this.$refs.editBasicInfoDialog.visible = true
        }
      })
    },
    onBasicInfoSaved(updatedKB) {
      if (updatedKB && this.selectedKB) {
        this.selectedKB = { ...updatedKB }
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      return dateStr.split(' ')[0]
    },
    showCreateDialog() {
      this.createDialogVisible = true
    },
    async createKB() {
      if (!this.newKB.embeddingModel) {
        this.$message.error('请先在管理员界面配置默认嵌入模型')
        return
      }
      this.$refs.createForm.validate(async (valid) => {
        if (valid) {
          this.creating = true
          try {
            const res = await knowledgeApi.createKb(this.newKB)
            if (res.success || res.code === 0 || res.code === 200) {
              this.$message.success('知识库创建成功')
              this.createDialogVisible = false
              this.resetCreateForm()
              this.loadData()
            } else {
              this.$message.error(res.message || '创建失败，请稍后重试')
            }
          } catch (e) {
            console.error('创建知识库失败:', e)
            this.$message.error(e?.message || '创建失败，请检查网络连接')
          } finally {
            this.creating = false
          }
        }
      })
    },
    resetCreateForm() {
      this.newKB = {
        name: '',
        description: '',
        visibility: 'private',
        parseMode: this.ragConfigDefaults.parseMode || 'naive',
        embeddingModel: this.ragConfigDefaults.embeddingModel || '',
        chunkSize: this.ragConfigDefaults.chunkSize || 512
      }
      if (this.$refs.createForm) {
        this.$refs.createForm.clearValidate()
      }
    },
    async viewKBDetails(kb) {
      this.selectedKB = kb
      this.selectedKbFiles = []
      await this.loadKbFiles()
      await this.loadKbChatConfig(kb)
      this.parseKbConfig(kb)
      this.detailDialogVisible = true
    },
    parseKbConfig(kb) {
      if (!kb) return
      if (kb.parserConfig && typeof kb.parserConfig === 'string') {
        try {
          this.$set(this.selectedKB, 'parserConfig', JSON.parse(kb.parserConfig))
        } catch (e) {
          console.error('解析parserConfig失败:', e)
        }
      }
      if (kb.chatConfig && typeof kb.chatConfig === 'string') {
        try {
          this.$set(this.selectedKB, 'chatConfig', JSON.parse(kb.chatConfig))
        } catch (e) {
          console.error('解析chatConfig失败:', e)
        }
      }
    },
    async loadKbChatConfig(kb) {
      if (!kb) return
      const kbId = kb.id || kb.kbId
      try {
        const res = await knowledgeApi.getChatConfig(kbId)
        if ((res.success || res.code === 0 || res.code === 200) && res.data) {
          this.$set(this.selectedKB, 'chatConfig', { ...res.data })
        }
      } catch (e) {
        console.error('加载知识库对话配置失败:', e)
      }
    },
    goToChat(kb) {
      this.$router.push({ path: '/chat', query: { kbId: kb.id } })
    },
    startChat(kb) {
      this.goToChat(kb)
    },
    handleDelete(kb) {
      this.deleteKB(kb)
    },
    async associateFiles(kb) {
      this.selectedKB = kb
      this.selectedFileIds = [...(kb.files || [])]
      this.loadingFiles = true
      this.fileSearchKeyword = ''
      this.fileExtensionFilter = ''
      this.fileDateRange = null
      this.currentFilePath = '/'
      await this.loadFileList('/')
      this.associateDialogVisible = true
    },
    async loadFileList(filePath) {
      this.loadingFiles = true
      try {
        const fileRes = await getFileListByPath({ fileType: '0', filePath: filePath, currentPage: 1, pageCount: 100 })
        if (fileRes.success) {
          this.availableFiles = fileRes.dataList || []
          this.filteredFiles = [...this.availableFiles]
          this.currentFilePath = filePath
        }
      } catch (e) {
        console.error('加载文件列表失败:', e)
        this.availableFiles = []
        this.filteredFiles = []
      } finally {
        this.loadingFiles = false
      }
    },
    enterDirectory(file) {
      if (file.isDir === 1) {
        const newPath = file.filePath === '/' ? `/${file.fileName}` : `${file.filePath}/${file.fileName}`
        this.fileSearchKeyword = ''
        this.fileExtensionFilter = ''
        this.fileDateRange = null
        this.loadFileList(newPath)
      }
    },
    goToParentDirectory() {
      if (this.currentFilePath === '/') return
      const parts = this.currentFilePath.split('/').filter(p => p)
      parts.pop()
      const parentPath = parts.length === 0 ? '/' : '/' + parts.join('/')
      this.fileSearchKeyword = ''
      this.fileExtensionFilter = ''
      this.fileDateRange = null
      this.loadFileList(parentPath)
    },
    goToRootDirectory() {
      this.fileSearchKeyword = ''
      this.fileExtensionFilter = ''
      this.fileDateRange = null
      this.loadFileList('/')
    },
    filterFiles() {
      let result = [...this.availableFiles]

      if (this.fileSearchKeyword) {
        const keyword = this.fileSearchKeyword.toLowerCase()
        result = result.filter(file =>
          file.fileName && file.fileName.toLowerCase().includes(keyword)
        )
      }

      if (this.fileExtensionFilter) {
        const extensions = this.fileExtensionFilter.split(',')
        result = result.filter(file => {
          if (file.isDir === 1) return true
          if (!file.extendName) return false
          return extensions.some(ext => file.extendName.toLowerCase() === ext.trim().toLowerCase())
        })
      }

      if (this.fileDateRange && this.fileDateRange.length === 2) {
        const startDate = new Date(this.fileDateRange[0])
        const endDate = new Date(this.fileDateRange[1])
        endDate.setHours(23, 59, 59, 999)
        result = result.filter(file => {
          if (!file.uploadTime) return false
          const uploadDate = new Date(file.uploadTime)
          return uploadDate >= startDate && uploadDate <= endDate
        })
      }

      this.filteredFiles = result
    },
    selectAllVisibleFiles() {
      this.selectedFileIds = this.filteredFiles
        .filter(file => file.isDir === 0)
        .map(file => file.userFileId)
    },
    clearFileSelection() {
      this.selectedFileIds = []
    },
    async confirmAssociate() {
      this.associating = true
      try {
        const res = await knowledgeApi.associateFiles(this.selectedKB.id || this.selectedKB.kbId, { userFileIds: this.selectedFileIds })
        if (res.success || res.code === 0 || res.code === 200) {
          this.$message.success('文件关联成功')
          this.associateDialogVisible = false
          await this.loadKbFiles()
          this.loadData()
        } else {
          this.$message.error(res.message || '关联失败')
        }
      } catch (e) {
        this.$message.error('关联失败')
      } finally {
        this.associating = false
      }
    },
    async deleteKB(kb) {
      this.$confirm('确定删除该知识库吗？此操作不可恢复。', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const res = await knowledgeApi.deleteKb(kb.id || kb.kbId)
          if (res.success || res.code === 0 || res.code === 200) {
            this.$message.success('知识库删除成功')
            this.loadData()
          }
        } catch (e) {
          this.$message.error('删除失败')
        }
      }).catch(() => {})
    },
    handleSelectionChange(selection) {
      this.selectedKbList = selection
    },
    handleRowClick(row) {
      this.viewKBDetails(row)
    },
    handleRowContextMenu(row, column, event) {
      event.preventDefault()
      this.showContextMenu(event, row)
    },
    getRowClassName({ row }) {
      return this.isSelected(row) ? 'selected-row' : ''
    },
    isSelected(kb) {
      return this.selectedKbList.some(item => item.id === kb.id)
    },
    toggleSelection(kb) {
      const index = this.selectedKbList.findIndex(item => item.id === kb.id)
      if (index > -1) {
        this.selectedKbList.splice(index, 1)
      } else {
        this.selectedKbList.push(kb)
      }
    },
    handleCardClick(event, kb) {
      this.viewKBDetails(kb)
    },
    clearSelection() {
      this.selectedKbList = []
      if (this.$refs.kbTable) {
        this.$refs.kbTable.clearSelection()
      }
    },
    async handleEnableChange(kb) {
      try {
        const res = kb.enabled
          ? await knowledgeApi.enableKb(kb.id)
          : await knowledgeApi.disableKb(kb.id)
        if (res.success || res.code === 0 || res.code === 200) {
          this.$message.success(kb.enabled ? '知识库已启用' : '知识库已禁用')
        } else {
          kb.enabled = !kb.enabled
          this.$message.error(res.message || '操作失败')
        }
      } catch (e) {
        kb.enabled = !kb.enabled
        this.$message.error('操作失败')
      }
    },
    async enableKb(kb) {
      try {
        const res = await knowledgeApi.enableKb(kb.id)
        if (res.success || res.code === 0 || res.code === 200) {
          kb.enabled = true
          this.$message.success('知识库已启用')
        } else {
          this.$message.error(res.message || '启用失败')
        }
      } catch (e) {
        this.$message.error('启用失败')
      }
    },
    async disableKb(kb) {
      try {
        const res = await knowledgeApi.disableKb(kb.id)
        if (res.success || res.code === 0 || res.code === 200) {
          kb.enabled = false
          this.$message.success('知识库已禁用')
        } else {
          this.$message.error(res.message || '禁用失败')
        }
      } catch (e) {
        this.$message.error('禁用失败')
      }
    },
    handleBatchEnable() {
      if (this.selectedKbList.length === 0) {
        this.$message.warning('请先选择知识库')
        return
      }
      const kbIds = this.selectedKbList.map(kb => kb.id)
      this.$confirm(`确定要启用选中的 ${kbIds.length} 个知识库吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }).then(async () => {
        try {
          const res = await knowledgeApi.batchEnableKb(kbIds)
          if (res.success || res.code === 0 || res.code === 200) {
            this.$message.success('批量启用成功')
            this.loadData()
            this.clearSelection()
          } else {
            this.$message.error(res.message || '批量启用失败')
          }
        } catch (e) {
          this.$message.error('批量启用失败')
        }
      }).catch(() => {})
    },
    handleBatchDisable() {
      if (this.selectedKbList.length === 0) {
        this.$message.warning('请先选择知识库')
        return
      }
      const kbIds = this.selectedKbList.map(kb => kb.id)
      this.$confirm(`确定要禁用选中的 ${kbIds.length} 个知识库吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const res = await knowledgeApi.batchDisableKb(kbIds)
          if (res.success || res.code === 0 || res.code === 200) {
            this.$message.success('批量禁用成功')
            this.loadData()
            this.clearSelection()
          } else {
            this.$message.error(res.message || '批量禁用失败')
          }
        } catch (e) {
          this.$message.error('批量禁用失败')
        }
      }).catch(() => {})
    },
    handleBatchAssociate() {
      if (this.selectedKbList.length === 0) {
        this.$message.warning('请先选择知识库')
        return
      }
      if (this.selectedKbList.length > 1) {
        this.$message.warning('批量关联仅支持单个知识库，请只选择一个知识库')
        return
      }
      this.associateFiles(this.selectedKbList[0])
    },
    handleBatchChat() {
      if (this.selectedKbList.length === 0) {
        this.$message.warning('请先选择知识库')
        return
      }
      if (this.selectedKbList.length > 1) {
        this.$message.warning('智能问答仅支持单个知识库，请只选择一个知识库')
        return
      }
      this.goToChat(this.selectedKbList[0])
    },
    handleBatchAuthorize() {
      if (this.selectedKbList.length === 0) {
        this.$message.warning('请先选择知识库')
        return
      }
      if (this.selectedKbList.length > 1) {
        this.$message.warning('授权管理仅支持单个知识库，请只选择一个知识库')
        return
      }
      this.openAuthorizationManager(this.selectedKbList[0])
    },
    handleBatchEdit() {
      if (this.selectedKbList.length === 0) {
        this.$message.warning('请先选择知识库')
        return
      }
      if (this.selectedKbList.length > 1) {
        this.$message.warning('编辑仅支持单个知识库，请只选择一个知识库')
        return
      }
      this.editKnowledge(this.selectedKbList[0])
    },
    handleBatchDelete() {
      if (this.selectedKbList.length === 0) {
        this.$message.warning('请先选择知识库')
        return
      }
      const kbIds = this.selectedKbList.map(kb => kb.id)
      this.$confirm(`确定要删除选中的 ${kbIds.length} 个知识库吗？此操作不可恢复。`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          let successCount = 0
          for (const kbId of kbIds) {
            const res = await knowledgeApi.deleteKb(kbId)
            if (res.success || res.code === 0 || res.code === 200) {
              successCount++
            }
          }
          this.$message.success(`成功删除 ${successCount} 个知识库`)
          this.loadData()
          this.clearSelection()
        } catch (e) {
          this.$message.error('批量删除失败')
        }
      }).catch(() => {})
    },
    async loadKbFiles() {
      if (!this.selectedKB) return
      try {
        const res = await knowledgeApi.getKbFiles(this.selectedKB.id || this.selectedKB.kbId, { currentPage: 1, pageCount: 100 })
        if (res.success || res.code === 0 || res.code === 200) {
          this.kbFiles = (res.data.list || []).map(file => ({
            ...file,
            enabled: file.enabled === true,
            progress: file.progress || 0
          }))
          const hasParsingFile = this.kbFiles.some(f => f.status === 'parsing')
          if (hasParsingFile) {
            this.startParsingPolling()
          } else {
            this.stopParsingPolling()
          }
        }
      } catch (e) {
        console.error('加载知识库文件失败:', e)
        this.kbFiles = []
      }
    },
    startParsingPolling() {
      if (this.parsingTimer) return
      this.parsingTimer = setInterval(() => {
        this.updateParsingFilesProgress()
      }, 3000)
    },
    stopParsingPolling() {
      if (this.parsingTimer) {
        clearInterval(this.parsingTimer)
        this.parsingTimer = null
      }
    },
    async updateParsingFilesProgress() {
      const parsingFiles = this.kbFiles.filter(f => f.status === 'parsing')
      if (parsingFiles.length === 0) {
        this.stopParsingPolling()
        return
      }
      const kbId = this.selectedKB.id || this.selectedKB.kbId
      for (const file of parsingFiles) {
        try {
          const res = await knowledgeApi.getFileParsingProgress(kbId, file.userFileId)
          if (res.success || res.code === 0 || res.code === 200) {
            const progressData = res.data
            const fileIndex = this.kbFiles.findIndex(f => f.userFileId === file.userFileId)
            if (fileIndex !== -1) {
              this.kbFiles[fileIndex].status = progressData.status
              this.kbFiles[fileIndex].progress = progressData.progress || 0
              this.kbFiles[fileIndex].chunkCount = progressData.chunkCount
              if (progressData.status !== 'parsing') {
                this.$message.info(`文件 "${file.fileName}" 解析${progressData.status === 'indexed' ? '完成' : '失败'}`)
              }
            }
          }
        } catch (e) {
          console.error('更新解析进度失败:', e)
        }
      }
    },
    handleFileSelectionChange(selection) {
      this.selectedKbFiles = selection
    },
    getFileRowClassName({ row }) {
      if (!row.enabled) return 'disabled-row'
      return ''
    },
    getFileStatusType(status) {
      const types = {
        pending: 'info',
        parsing: 'warning',
        indexed: 'success',
        failed: 'danger',
        disabled: 'info'
      }
      return types[status] || 'info'
    },
    getFileStatusName(status) {
      const names = {
        pending: '待解析',
        parsing: '解析中',
        indexed: '已索引',
        failed: '解析失败',
        disabled: '已禁用'
      }
      return names[status] || status
    },
    getFileStatusIcon(status) {
      const icons = {
        pending: 'el-icon-time',
        parsing: 'el-icon-loading',
        indexed: 'el-icon-success',
        failed: 'el-icon-error',
        disabled: 'el-icon-remove'
      }
      return icons[status] || 'el-icon-question'
    },
    canParseFile(file) {
      if (!file) return false
      return ['pending', 'failed'].includes(file.status)
    },
    async handleFileEnableChange(file) {
      try {
        const kbId = this.selectedKB.id || this.selectedKB.kbId
        const res = file.enabled
          ? await knowledgeApi.enableFile(kbId, file.userFileId)
          : await knowledgeApi.disableFile(kbId, file.userFileId)
        if (res.success || res.code === 0 || res.code === 200) {
          this.$message.success(file.enabled ? '文件已启用' : '文件已禁用')
        } else {
          file.enabled = !file.enabled
          this.$message.error(res.message || '操作失败')
        }
      } catch (e) {
        file.enabled = !file.enabled
        this.$message.error('操作失败')
      }
    },
    viewFileDetail(file) {
      if (this.$refs.fileParseDetailDialog) {
        this.$refs.fileParseDetailDialog.show(file.userFileId)
      }
    },
    async parseSingleFile(file) {
      try {
        const kbId = this.selectedKB.id || this.selectedKB.kbId
        const res = await knowledgeApi.parseFile(kbId, file.userFileId)
        if (res.success || res.code === 0 || res.code === 200) {
          this.$message.success('已触发解析')
          await this.loadKbFiles()
        } else {
          this.$message.error(res.message || '触发解析失败')
        }
      } catch (e) {
        this.$message.error('触发解析失败')
      }
    },
    removeSingleFile(file) {
      this.$confirm(`确定要移除文件 "${file.fileName}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const kbId = this.selectedKB.id || this.selectedKB.kbId
          const res = await knowledgeApi.removeFileAssociation(kbId, file.userFileId)
          if (res.success || res.code === 0 || res.code === 200) {
            this.$message.success('文件已移除')
            await this.loadKbFiles()
            this.loadData()
          } else {
            this.$message.error(res.message || '移除失败')
          }
        } catch (e) {
          this.$message.error('移除失败')
        }
      }).catch(() => {})
    },
    handleBatchEnableFiles() {
      if (this.selectedKbFiles.length === 0) {
        this.$message.warning('请先选择文件')
        return
      }
      const fileIds = this.selectedKbFiles.map(f => f.userFileId)
      const kbId = this.selectedKB.id || this.selectedKB.kbId
      this.$confirm(`确定要启用选中的 ${fileIds.length} 个文件吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }).then(async () => {
        try {
          const res = await knowledgeApi.batchEnableFiles(kbId, fileIds)
          if (res.success || res.code === 0 || res.code === 200) {
            this.$message.success(`成功启用 ${res.data.successCount} 个文件`)
            await this.loadKbFiles()
            this.selectedKbFiles = []
          } else {
            this.$message.error(res.message || '批量启用失败')
          }
        } catch (e) {
          this.$message.error('批量启用失败')
        }
      }).catch(() => {})
    },
    handleBatchDisableFiles() {
      if (this.selectedKbFiles.length === 0) {
        this.$message.warning('请先选择文件')
        return
      }
      const fileIds = this.selectedKbFiles.map(f => f.userFileId)
      const kbId = this.selectedKB.id || this.selectedKB.kbId
      this.$confirm(`确定要禁用选中的 ${fileIds.length} 个文件吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const res = await knowledgeApi.batchDisableFiles(kbId, fileIds)
          if (res.success || res.code === 0 || res.code === 200) {
            this.$message.success(`成功禁用 ${res.data.successCount} 个文件`)
            await this.loadKbFiles()
            this.selectedKbFiles = []
          } else {
            this.$message.error(res.message || '批量禁用失败')
          }
        } catch (e) {
          this.$message.error('批量禁用失败')
        }
      }).catch(() => {})
    },
    handleBatchParseFiles() {
      if (this.selectedKbFiles.length === 0) {
        this.$message.warning('请先选择文件')
        return
      }
      const fileIds = this.selectedKbFiles.map(f => f.userFileId)
      const kbId = this.selectedKB.id || this.selectedKB.kbId
      this.$confirm(`确定要解析选中的 ${fileIds.length} 个文件吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }).then(async () => {
        try {
          const res = await knowledgeApi.batchParseFiles(kbId, fileIds)
          if (res.success || res.code === 0 || res.code === 200) {
            this.$message.success(`成功触发 ${res.data.successCount} 个文件解析`)
            await this.loadKbFiles()
            this.selectedKbFiles = []
          } else {
            this.$message.error(res.message || '批量解析失败')
          }
        } catch (e) {
          this.$message.error('批量解析失败')
        }
      }).catch(() => {})
    },
    handleBatchRemoveFiles() {
      if (this.selectedKbFiles.length === 0) {
        this.$message.warning('请先选择文件')
        return
      }
      const fileIds = this.selectedKbFiles.map(f => f.userFileId)
      const kbId = this.selectedKB.id || this.selectedKB.kbId
      this.$confirm(`确定要移除选中的 ${fileIds.length} 个文件吗？此操作不可恢复。`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const res = await knowledgeApi.batchRemoveFiles(kbId, fileIds)
          if (res.success || res.code === 0 || res.code === 200) {
            this.$message.success(`成功移除 ${res.data.successCount} 个文件`)
            await this.loadKbFiles()
            this.loadData()
            this.selectedKbFiles = []
          } else {
            this.$message.error(res.message || '批量移除失败')
          }
        } catch (e) {
          this.$message.error('批量移除失败')
        }
      }).catch(() => {})
    },
    showChatConfig(kb) {
      if (!kb) return
      this.$refs.chatConfigDialog.open(kb)
    },
    onChatConfigSaved(configData) {
      if (this.selectedKB) {
        this.$set(this.selectedKB, 'chatConfig', { ...configData })
        if (configData.llm_model) {
          this.$set(this.selectedKB, 'llmModel', configData.llm_model)
        }
        if (configData.prompt_template !== undefined) {
          this.$set(this.selectedKB, 'promptTemplate', configData.prompt_template)
        }
      }
    },
    getParseModeName(parseMode) {
      if (!parseMode) return '通用'
      return this.parseModeNameMap[parseMode] || parseMode
    },
    getDelimiterName(delimiter) {
      if (!delimiter) return '换行符'
      const map = {
        '\\n': '换行符',
        '\\n\\n': '双换行符',
        '。': '句号',
        '\\n\\n\\n': '段落'
      }
      return map[delimiter] || delimiter
    }
  },
  mounted() {
    this.loadData()
    this.loadRagConfig()
  }
}
</script>

<style scoped lang="stylus">
.knowledge-base-container
  padding 0
  display flex
  flex-direction column
  align-items flex-start
  width 100%

.header-section
  display flex
  justify-content space-between
  align-items center
  margin-bottom 20px
  padding 20px
  min-height 60px
  width 100%

  .header-left
    display flex
    align-items center
    gap 20px

    h1
      margin 0
      font-size 24px
      color #333
      flex-shrink 0

    .view-mode-switch
      display flex
      align-items center
      gap 8px
      padding 4px
      background #f5f7fa
      border-radius 6px

      .mode-icon
        font-size 18px
        cursor pointer
        color #909399
        padding 6px 8px
        border-radius 4px
        transition all 0.2s

        &:hover
          color #409eff
          background #ecf5ff

        &.active
          color #409eff
          background #fff
          box-shadow 0 2px 4px rgba(0, 0, 0, 0.1)

.batch-operation-bar
  display flex
  justify-content space-between
  align-items center
  padding 12px 20px
  background linear-gradient(135deg, #ecf5ff 0%, #f0f9ff 100%)
  border 1px solid #b3d8ff
  border-radius 8px
  margin 0 20px 16px
  width calc(100% - 40px)
  box-shadow 0 2px 8px rgba(64, 158, 255, 0.1)

  .batch-info
    display flex
    align-items center
    gap 8px
    font-size 14px
    color #409eff

    i
      font-size 16px

    strong
      font-size 16px
      color #303133

  .batch-actions
    display flex
    align-items center
    gap 8px

    .el-divider
      margin 0 8px

.kb-list-section
  padding 0 20px 20px 20px
  width 100%

  .kb-table
    width 100%
    border-radius 8px
    overflow hidden
    box-shadow 0 2px 12px rgba(0, 0, 0, 0.05)

    >>> .el-table__header-wrapper
      th
        background #f5f7fa
        color #606266
        font-weight 500

    >>> .el-table__body-wrapper
      .el-table__row
        cursor pointer
        transition all 0.2s

        &:hover
          background #f5f7fa

        &.selected-row
          background #ecf5ff

    .kb-name-cell
      display flex
      align-items center
      gap 10px

      .kb-icon-small
        width 36px
        height 36px
        background linear-gradient(135deg, #667eea 0%, #764ba2 100%)
        border-radius 8px
        display flex
        align-items center
        justify-content center
        flex-shrink 0

        i
          font-size 18px
          color #fff

      .kb-name-info
        display flex
        align-items center
        gap 8px
        flex 1
        min-width 0

        .kb-name-text
          font-weight 500
          color #303133
          overflow hidden
          text-overflow ellipsis
          white-space nowrap

        .authorized-tag-mini
          flex-shrink 0
          font-size 10px
          padding 0 4px
          height 18px
          line-height 16px

    .kb-desc-text
      color #909399
      font-size 13px

    .stat-num
      font-weight 600
      color #409eff

  .kb-grid-list
    display grid
    grid-template-columns repeat(auto-fill, minmax(340px, 1fr))
    gap 16px
    width 100%

    .kb-card
      border 1px solid #e4e7ed
      border-radius 12px
      background linear-gradient(145deg, #ffffff 0%, #f8f9fa 100%)
      transition all 0.3s cubic-bezier(0.4, 0, 0.2, 1)
      overflow hidden
      cursor pointer
      position relative

      &.is-selected
        border-color #409eff
        box-shadow 0 0 0 2px rgba(64, 158, 255, 0.2)

      &::before
        content ''
        position absolute
        top 0
        left 0
        right 0
        height 3px
        background linear-gradient(90deg, #667eea 0%, #764ba2 50%, #f093fb 100%)
        opacity 0
        transition opacity 0.3s

      &:hover
        box-shadow 0 12px 30px rgba(102, 126, 234, 0.15)
        transform translateY(-4px)
        border-color transparent

        &::before
          opacity 1

        .kb-icon
          transform scale(1.05) rotate(-5deg)

      .kb-card-content
        display flex
        padding 16px
        position relative
        z-index 1

      .kb-icon-wrapper
        position relative
        margin-right 14px
        flex-shrink 0

        .kb-icon
          width 52px
          height 52px
          background linear-gradient(135deg, #667eea 0%, #764ba2 100%)
          border-radius 12px
          display flex
          align-items center
          justify-content center
          box-shadow 0 4px 12px rgba(102, 126, 234, 0.3)
          transition all 0.3s ease

          i
            font-size 26px
            color #fff

      .kb-main
        flex 1
        min-width 0

        .kb-header
          display flex
          justify-content space-between
          align-items flex-start
          margin-bottom 8px

          .kb-title
            margin 0
            font-size 16px
            font-weight 600
            color #1a202c
            white-space nowrap
            overflow hidden
            text-overflow ellipsis
            flex 1
            margin-right 12px
            display flex
            align-items center
            gap 8px

            .authorized-tag
              flex-shrink 0
              font-size 11px
              padding 2px 8px
              height 22px
              line-height 20px
              font-weight 500
              background linear-gradient(135deg, #fef3c7 0%, #fde68a 100%)
              border-color #f59e0b
              color #92400e

          .kb-badges
            display flex
            gap 6px
            flex-shrink 0

            .status-tag-inline, .visibility-tag
              font-size 11px
              padding 2px 8px
              height 22px
              line-height 20px
              font-weight 500

        .kb-description
          color #718096
          margin 0 0 12px
          font-size 12px
          line-height 1.5
          display -webkit-box
          -webkit-line-clamp 2
          -webkit-box-orient vertical
          overflow hidden
          min-height 36px

        .kb-stats
          display flex
          gap 12px
          margin-bottom 12px
          flex-wrap wrap

          .stat-item
            display flex
            align-items center
            font-size 12px
            color #718096
            background linear-gradient(135deg, rgba(247, 250, 252, 0.8) 0%, rgba(255, 255, 255, 0.8) 100%)
            padding 5px 8px
            border-radius 8px
            transition all 0.2s
            border 1px solid rgba(226, 232, 240, 0.6)

            &:hover
              background linear-gradient(135deg, rgba(237, 242, 248, 1) 0%, rgba(255, 255, 255, 1) 100%)
              transform translateY(-1px)
              border-color rgba(102, 126, 234, 0.3)

            i
              margin-right 4px
              font-size 13px
              color #667eea

            .stat-value
              font-weight 600
              color #2d3748
              margin-right 4px
              font-size 13px

            .stat-label
              color #a0aec0
              font-size 11px

        .kb-footer
          display flex
          justify-content space-between
          align-items center
          padding-top 12px
          border-top 1px solid #edf2f7
          background linear-gradient(180deg, rgba(255, 255, 255, 0) 0%, rgba(248, 250, 252, 0.4) 100%)
          margin 0 -16px -16px
          padding 12px 16px

          .kb-meta
            display flex
            align-items center
            gap 8px
            flex-wrap wrap

            .owner
              font-size 11px
              color #718096
              display flex
              align-items center
              background rgba(247, 250, 252, 0.5)
              padding 3px 8px
              border-radius 6px

              i
                margin-right 4px
                color #a0aec0

.empty-state
  text-align center
  padding 60px 20px
  color #ccc

  p
    font-size 16px

.loading-state
  text-align center
  padding 60px 20px
  color #909399

  i
    font-size 48px
    margin-bottom 16px

  p
    font-size 16px
    margin 0

.right-menu-list
  position fixed
  display flex
  flex-direction column
  background #fff
  border 1px solid #e4e7ed
  border-radius 6px
  box-shadow 0 2px 12px 0 rgba(0, 0, 0, 0.1)
  z-index 9999
  padding 8px 0
  color #606266
  list-style none
  margin 0
  min-width 140px

  .right-menu-item
    padding 0 16px
    height 36px
    line-height 36px
    cursor pointer
    display flex
    align-items center
    font-size 14px

    i
      margin-right 8px

    &:hover
      background #ecf5ff
      color #409eff

  .el-divider
    margin 4px 0

.empty-state
  text-align center
  padding 80px 20px
  color #a0aec0
  background linear-gradient(180deg, rgba(247, 250, 252, 0.5) 0%, rgba(255, 255, 255, 0) 100%)
  border-radius 16px
  border 2px dashed #e2e8f0

  i
    font-size 64px
    margin-bottom 20px
    color #cbd5e0
    animation float 3s ease-in-out infinite

  p
    font-size 16px
    margin 0 0 8px
    color #718096

    &.hint
      font-size 14px
      color #a0aec0

  @keyframes float
    0%, 100%
      transform translateY(0)
    50%
      transform translateY(-10px)

.loading-state
  text-align center
  padding 80px 20px
  color #a0aec0

  i
    font-size 56px
    margin-bottom 20px
    color #667eea
    animation spin 1.5s linear infinite

  p
    font-size 16px
    margin 0
    color #718096

  @keyframes spin
    from
      transform rotate(0deg)
    to
      transform rotate(360deg)

.kb-detail-beauty
  .kb-header
    display flex
    justify-content space-between
    align-items center
    margin-bottom 20px
    padding 20px
    background linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%)
    border-radius 12px
    border 1px solid #e4e7ed

    .kb-header-left
      display flex
      align-items flex-start
      gap 16px
      flex 1
      min-width 0

    .kb-icon
      width 56px
      height 56px
      background linear-gradient(135deg, #667eea 0%, #764ba2 100%)
      border-radius 14px
      display flex
      align-items center
      justify-content center
      flex-shrink 0

      i
        font-size 28px
        color #fff

    .kb-title-section
      flex 1
      min-width 0

      .kb-title-row
        display flex
        align-items center
        gap 10px

        .kb-name
          margin 0
          font-size 20px
          font-weight 600
          color #303133

        .edit-basic-btn
          padding 4px 8px
          font-size 13px

          &:hover
            color #409eff

      .kb-name
        margin 0 0 6px
        font-size 20px
        font-weight 600
        color #303133

      .kb-description
        margin 0 0 10px
        font-size 13px
        color #606266
        line-height 1.4
        overflow hidden
        text-overflow ellipsis
        white-space nowrap

      .kb-tags
        display flex
        gap 8px
        flex-wrap wrap

        .el-tag i
          margin-right 4px

    // 内联统计信息 - 紧凑横向布局
    .kb-stats-inline
      display flex
      gap 24px
      flex-shrink 0
      padding-left 20px
      border-left 1px solid #e4e7ed

      .stat-item-inline
        display flex
        flex-direction column
        align-items center
        text-align center
        min-width 70px

        i
          font-size 18px
          color #667eea
          margin-bottom 4px

        .stat-value
          font-size 15px
          font-weight 600
          color #303133
          line-height 1.3

        .stat-label
          font-size 11px
          color #909399
          margin-top 2px

  .kb-config-section
    margin-bottom 24px

    .section-header
      display flex
      justify-content space-between
      align-items center
      margin-bottom 16px

      .section-title
        font-size 15px
        font-weight 500
        color #303133
        display flex
        align-items center
        margin-bottom 0

        i
          margin-right 8px
          color #409eff

    .config-cards
      display grid
      grid-template-columns repeat(3, 1fr)
      gap 16px

      .config-item
        background #f5f7fa
        border-radius 8px
        padding 20px

        .config-label
          font-size 12px
          color #909399
          margin-bottom 8px

        .config-value
          font-size 14px
          font-weight 500
          color #303133
          display flex
          align-items center

          i
            margin-right 8px
            color #409eff

    .kb-config-section:last-of-type .config-cards
      grid-template-columns repeat(3, 1fr)

  .kb-files-section
    .section-header
      display flex
      justify-content space-between
      align-items center
      margin-bottom 16px

      .section-title
        font-size 15px
        font-weight 500
        color #303133
        display flex
        align-items center

        i
          margin-right 8px
          color #409eff

        .file-count
          background #409eff
          color #fff
          font-size 12px
          padding 2px 8px
          border-radius 10px
          margin-left 8px

    .file-batch-operation-bar
      display flex
      justify-content space-between
      align-items center
      padding 10px 16px
      background linear-gradient(135deg, #ecf5ff 0%, #f0f9ff 100%)
      border 1px solid #b3d8ff
      border-radius 8px
      margin-bottom 12px

      .batch-info
        display flex
        align-items center
        gap 6px
        font-size 13px
        color #409eff

        i
          font-size 14px

        strong
          color #303133

      .batch-actions
        display flex
        align-items center
        gap 6px

        .el-divider
          margin 0 6px

    .empty-files
      text-align center
      padding 40px 0
      color #909399

      i
        font-size 48px
        margin-bottom 16px
        color #c0c4cc

      p
        margin 0 0 12px
        font-size 14px

    .file-table-container
      max-height 400px
      overflow-y auto
      border 1px solid #e4e7ed
      border-radius 8px

      .file-table
        width 100%

        >>> .el-table__header-wrapper
          th
            background #f5f7fa
            color #606266
            font-weight 500
            font-size 13px

        >>> .el-table__body-wrapper
          .el-table__row
            transition all 0.2s

            &:hover
              background #f5f7fa

            &.disabled-row
              background #fafafa
              color #909399

        .file-name-cell
          display flex
          align-items center
          gap 10px

          .file-icon-small
            width 32px
            height 32px
            background linear-gradient(135deg, #667eea 0%, #764ba2 100%)
            border-radius 6px
            display flex
            align-items center
            justify-content center
            flex-shrink 0

            i
              font-size 16px
              color #fff

          .file-name-info
            flex 1
            min-width 0
            display flex
            align-items center

            .file-name-text
              font-size 13px
              color #303133
              overflow hidden
              text-overflow ellipsis
              white-space nowrap

            .file-ext
              font-size 12px
              color #909399
              flex-shrink 0

        .file-size-text
          font-size 13px
          color #606266

        .progress-placeholder
          color #c0c4cc

        .danger-btn
          color #f56c6c

          &:hover
            color #f78989

.file-filter-section
  display flex
  align-items center
  flex-wrap wrap
  gap 8px
  margin-bottom 16px
  padding 16px
  background #f5f7fa
  border-radius 8px

.file-list-container
  max-height 400px
  overflow-y auto
  border 1px solid #e4e7ed
  border-radius 8px
  padding 12px

  .empty-file-list
    text-align center
    padding 40px 20px
    color #909399

    i
      font-size 48px
      margin-bottom 16px
      color #c0c4cc

    p
      margin 0
      font-size 14px

.file-checkbox-group
  display flex
  flex-direction column
  gap 8px

.file-checkbox-item
  border 1px solid #e4e7ed
  border-radius 8px
  padding 12px
  transition all 0.2s

  &:hover
    background #f5f7fa
    border-color #409eff

  &.is-dir
    background #f8f9fa
    border-color #d9ecff

  .el-checkbox
    width 100%

    .el-checkbox__label
      flex 1
      display flex
      align-items center

  .file-item-content
    display flex
    align-items center
    flex 1

    .file-icon
      font-size 24px
      margin-right 12px
      color #409eff

    .file-info
      flex 1
      min-width 0

      .file-name
        font-size 14px
        color #303133
        display block
        white-space nowrap
        overflow hidden
        text-overflow ellipsis
        max-width 350px

      .file-meta
        font-size 12px
        color #909399
        margin-top 4px
        display flex
        gap 8px

        .file-size
          color #67c23a

        .file-ext
          color #409eff
          background #ecf5ff
          padding 1px 6px
          border-radius 4px
          font-size 11px

        .file-time
          color #909399

.folder-item
  display flex
  align-items center
  cursor pointer
  padding 8px
  border-radius 6px
  transition all 0.2s

  &:hover
    background #ecf5ff

  .folder-icon
    font-size 28px
    margin-right 12px
    color #e6a23c

  .file-info
    flex 1
    min-width 0

    .file-name
      font-size 14px
      font-weight 500
      color #303133
      display block
      white-space nowrap
      overflow hidden
      text-overflow ellipsis
      max-width 350px

    .file-meta
      font-size 12px
      color #909399
      margin-top 4px
      display flex
      gap 8px

      .folder-hint
        color #e6a23c
        background #fdf6ec
        padding 1px 6px
        border-radius 4px
        font-size 11px

      .file-time
        color #909399

  .enter-hint
    color #909399
    font-size 16px
    margin-left 8px

.file-selection-info
  display flex
  align-items center
  gap 12px
  margin-top 12px
  padding 12px
  background #f0f9ff
  border-radius 8px
  font-size 13px
  color #606266

  strong
    color #409eff
    font-size 16px

.form-hint
  font-size 12px
  color #909399
  margin-left 8px
</style>
