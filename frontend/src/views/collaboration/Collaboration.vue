<template>
  <div class="collaboration-container">
    <!-- 左侧: 联系人列表 -->
    <div class="contact-panel">
      <div class="panel-header">
        <h3>团队沟通</h3>
      </div>
      <div class="panel-search">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索成员..."
          clearable
          prefix-icon="Search"
        />
      </div>
      <div class="contact-list" v-loading="loading">
        <div
          v-for="contact in filteredContacts"
          :key="contact.id"
          class="contact-item"
          :class="{ active: activePeerId === contact.id }"
          @click="selectContact(contact)"
        >
          <div class="contact-avatar">
            <el-avatar :size="40" icon="UserFilled" :src="contact.avatar" />
            <span v-if="contact.unreadCount > 0" class="unread-badge">
              {{ contact.unreadCount > 99 ? '99+' : contact.unreadCount }}
            </span>
          </div>
          <div class="contact-info">
            <div class="contact-top">
              <span class="contact-name">{{ contact.realName || contact.username }}</span>
              <span class="contact-time">{{ formatTime(contact.lastTime) }}</span>
            </div>
            <div class="contact-preview">
              <span class="contact-role-tag">{{ contact.roleName }}</span>
              {{ contact.lastContent || contact.username }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 中间: 聊天区域 -->
    <div class="chat-panel">
      <div v-if="!activePeer" class="chat-empty">
        <el-icon :size="64" color="#c0c4cc"><ChatDotRound /></el-icon>
        <p>选择左侧成员开始沟通</p>
      </div>

      <template v-else>
        <div class="chat-header">
          <el-avatar :size="36" icon="UserFilled" :src="activePeer.avatar" />
          <div class="chat-header-info">
            <span class="chat-peer-name">{{ activePeer.realName || activePeer.username }}</span>
            <span class="chat-peer-role">{{ activePeer.roleName }}</span>
          </div>
        </div>

        <div class="chat-messages" ref="msgContainerRef" @scroll="onScroll">
          <div v-if="hasMore" class="load-more">
            <el-button link :loading="loadingMore" @click="loadMoreMessages">加载更多</el-button>
          </div>
          <div
            v-for="(msg, msgIndex) in messages"
            :key="msg.id"
            class="msg-item"
            :class="{ 'msg-mine': msg.senderId === currentUserId }"
          >
            <el-avatar v-if="msg.senderId !== currentUserId" :size="32" icon="UserFilled" class="msg-avatar" />
            <div class="msg-body">
              <div class="msg-content">{{ msg.content }}</div>
              <div class="msg-time">{{ formatMsgTime(msg.createTime) }}</div>
            </div>
            <el-avatar v-if="msg.senderId === currentUserId" :size="32" icon="UserFilled" class="msg-avatar" />
            <el-popconfirm
              v-if="msg.senderId === currentUserId"
              title="删除该消息？"
              @confirm="handleDeleteMessage(msg.id, msgIndex)"
            >
              <template #reference>
                <el-icon class="msg-delete-btn" :size="14"><Close /></el-icon>
              </template>
            </el-popconfirm>
          </div>
          <div v-if="messages.length === 0" class="chat-empty-hint">发送第一条消息开始对话</div>
        </div>

        <div class="chat-input">
          <el-input
            v-model="inputText"
            type="textarea"
            :rows="2"
            placeholder="输入消息，按 Enter 发送"
            resize="none"
            maxlength="2000"
            show-word-limit
            @keydown.enter.exact.prevent="handleSend"
          />
          <el-button type="primary" :disabled="!inputText.trim()" @click="handleSend">发送</el-button>
        </div>
      </template>
    </div>

    <!-- 右侧: 共享文件 -->
    <div class="files-panel">
      <div class="panel-header">
        <h3>共享文件</h3>
      </div>

      <div class="upload-area">
        <el-upload
          ref="uploadRef"
          :auto-upload="false"
          :limit="1"
          :on-change="handleFileChange"
          :on-exceed="handleExceed"
          accept="*"
          drag
        >
          <el-icon :size="28"><UploadFilled /></el-icon>
          <div class="upload-text">拖拽或点击上传文件</div>
        </el-upload>

        <el-input
          v-model="uploadDesc"
          placeholder="添加文件说明..."
          size="small"
          class="upload-desc-input"
          v-if="pendingFile"
        />

        <el-button
          v-if="pendingFile"
          type="primary"
          size="small"
          :loading="uploading"
          @click="doUpload"
          style="width: 100%; margin-top: 8px"
        >
          <el-icon><Upload /></el-icon>
          确认上传
        </el-button>
      </div>

      <div class="file-list" v-loading="filesLoading">
        <div v-if="sharedFiles.length === 0 && !filesLoading" class="files-empty">
          <el-icon :size="32" color="#c0c4cc"><FolderOpened /></el-icon>
          <span>暂无共享文件</span>
        </div>
        <div
          v-for="f in sharedFiles"
          :key="f.id"
          class="file-item"
        >
          <div class="file-icon">
            <el-icon :size="24" color="#409eff"><Document /></el-icon>
          </div>
          <div class="file-info">
            <div class="file-name" :title="f.originalName">{{ f.originalName }}</div>
            <div class="file-meta">
              <span>{{ f.uploadByName || '未知' }}</span>
              <span>{{ formatFileSize(f.fileSize) }}</span>
              <span>{{ formatDate(f.createTime) }}</span>
            </div>
            <div class="file-desc" v-if="f.description">{{ f.description }}</div>
          </div>
          <div class="file-actions">
            <el-button link type="primary" size="small" @click="downloadFile(f)">
              <el-icon><Download /></el-icon>
            </el-button>
            <el-popconfirm title="确认删除该文件？" @confirm="handleDeleteFile(f.id)">
              <template #reference>
                <el-button link type="danger" size="small">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </template>
            </el-popconfirm>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import {
  ChatDotRound, UploadFilled, Upload, Document, Download, Delete, FolderOpened, Close
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getConversations, getConversationMessages, sendChatMessage, deleteChatMessage } from '@/api/message'
import { getAllUsersSimple } from '@/api/user'
import { getSharedFiles, uploadSharedFile, deleteFile, getDownloadUrl } from '@/api/file'

const userStore = useUserStore()
const currentUserId = computed(() => userStore.userInfo?.id)

// ===== 联系人列表 =====
const loading = ref(false)
const contacts = ref([])
const searchKeyword = ref('')
const activePeerId = ref(null)
const activePeer = ref(null)

const filteredContacts = computed(() => {
  if (!searchKeyword.value) return contacts.value
  const kw = searchKeyword.value.toLowerCase()
  return contacts.value.filter(c =>
    (c.realName || '').toLowerCase().includes(kw) ||
    (c.username || '').toLowerCase().includes(kw) ||
    (c.roleName || '').toLowerCase().includes(kw)
  )
})

// ===== 聊天 =====
const messages = ref([])
const msgContainerRef = ref(null)
const inputText = ref('')
const page = ref(1)
const total = ref(0)
const hasMore = ref(false)
const loadingMore = ref(false)
const autoScroll = ref(true)

// ===== 共享文件 =====
const sharedFiles = ref([])
const filesLoading = ref(false)
const uploadRef = ref(null)
const pendingFile = ref(null)
const uploadDesc = ref('')
const uploading = ref(false)

// ===== 轮询 =====
let pollTimer = null

// ===== 构建联系人 =====
const buildContacts = async () => {
  loading.value = true
  try {
    const [usersRes, convRes] = await Promise.all([
      getAllUsersSimple(),
      getConversations()
    ])
    const allUsers = usersRes.data || []
    const conversations = convRes.data || []
    const convMap = {}
    for (const c of conversations) {
      convMap[c.peerId] = c
    }
    const list = allUsers
      .filter(u => u.id !== currentUserId.value)
      .map(u => {
        const conv = convMap[u.id]
        return {
          id: u.id,
          username: u.username,
          realName: u.realName,
          avatar: u.avatar || '',
          roleName: u.roleName || '',
          lastContent: conv ? conv.lastContent : '',
          lastTime: conv ? conv.lastTime : null,
          unreadCount: conv ? (conv.unreadCount || 0) : 0
        }
      })
    list.sort((a, b) => {
      if (a.lastTime && b.lastTime) return new Date(b.lastTime) - new Date(a.lastTime)
      if (a.lastTime) return -1
      if (b.lastTime) return 1
      return (a.realName || a.username).localeCompare(b.realName || b.username)
    })
    contacts.value = list
  } catch (e) { /* 忽略 */ }
  finally { loading.value = false }
}

// ===== 聊天逻辑 =====
const selectContact = async (contact) => {
  activePeerId.value = contact.id
  activePeer.value = contact
  page.value = 1
  messages.value = []
  hasMore.value = false
  await loadMessages()
  await nextTick()
  scrollToBottom()
  contact.unreadCount = 0
}

const loadMessages = async () => {
  if (!activePeerId.value) return
  try {
    const res = await getConversationMessages(activePeerId.value, { page: page.value, pageSize: 20 })
    const newMsgs = res.data?.records || res.data?.rows || []
    if (page.value > 1) {
      messages.value = [...newMsgs, ...messages.value]
    } else {
      messages.value = newMsgs
    }
    total.value = res.data?.total || 0
    hasMore.value = messages.value.length < total.value
  } catch (e) {
    ElMessage.error('加载消息失败')
  }
}

const loadMoreMessages = async () => {
  loadingMore.value = true
  page.value++
  try { await loadMessages() } finally { loadingMore.value = false }
}

const handleSend = async () => {
  const content = inputText.value.trim()
  if (!content || !activePeerId.value) return
  try {
    const res = await sendChatMessage({ receiverId: activePeerId.value, content })
    const newMsg = res.data
    messages.value.push({
      id: newMsg.id || Date.now(),
      senderId: currentUserId.value,
      receiverId: activePeerId.value,
      content,
      createTime: new Date().toISOString()
    })
    inputText.value = ''
    await nextTick()
    scrollToBottom()
    buildContacts()
  } catch (e) { ElMessage.error('发送失败') }
}

const handleDeleteMessage = async (msgId, index) => {
  try {
    await deleteChatMessage(msgId)
    messages.value.splice(index, 1)
    ElMessage.success('已删除')
  } catch (e) {
    ElMessage.error('删除失败')
  }
}

const scrollToBottom = () => {
  if (!msgContainerRef.value) return
  msgContainerRef.value.scrollTop = msgContainerRef.value.scrollHeight
}

const onScroll = () => {
  if (!msgContainerRef.value) return
  const { scrollTop, scrollHeight, clientHeight } = msgContainerRef.value
  autoScroll.value = (scrollHeight - scrollTop - clientHeight) < 60
}

// ===== 共享文件 =====
const fetchSharedFiles = async () => {
  filesLoading.value = true
  try {
    const res = await getSharedFiles()
    sharedFiles.value = res.data || []
  } catch (e) { /* 忽略 */ }
  finally { filesLoading.value = false }
}

const handleFileChange = (file) => {
  pendingFile.value = file.raw
}

const handleExceed = () => {
  ElMessage.warning('请先上传当前文件')
}

const doUpload = async () => {
  if (!pendingFile.value) return
  uploading.value = true
  try {
    const fd = new FormData()
    fd.append('file', pendingFile.value)
    fd.append('description', uploadDesc.value)
    await uploadSharedFile(fd)
    ElMessage.success('上传成功')
    pendingFile.value = null
    uploadDesc.value = ''
    uploadRef.value.clearFiles()
    fetchSharedFiles()
  } catch (e) {
    ElMessage.error('上传失败')
  } finally {
    uploading.value = false
  }
}

const downloadFile = (file) => {
  const token = localStorage.getItem('token')
  const url = getDownloadUrl(file.id)
  const link = document.createElement('a')
  link.href = url
  link.download = file.originalName || file.fileName || 'download'
  // 通过fetch添加认证头
  fetch(url, { headers: { Authorization: `Bearer ${token}` } })
    .then(res => res.blob())
    .then(blob => {
      const blobUrl = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = blobUrl
      a.download = file.originalName || file.fileName || 'download'
      a.click()
      URL.revokeObjectURL(blobUrl)
    })
    .catch(() => ElMessage.error('下载失败'))
}

const handleDeleteFile = async (id) => {
  try {
    await deleteFile(id)
    ElMessage.success('删除成功')
    fetchSharedFiles()
  } catch (e) {
    ElMessage.error('删除失败')
  }
}

// ===== 轮询 =====
const startPolling = () => {
  stopPolling()
  pollTimer = setInterval(async () => {
    await buildContacts()
    if (activePeerId.value && autoScroll.value) {
      const prevLen = messages.value.length
      try {
        const res = await getConversationMessages(activePeerId.value, { page: 1, pageSize: 20 })
        const newMsgs = res.data?.records || res.data?.rows || []
        if (newMsgs.length > prevLen) {
          messages.value = newMsgs
          await nextTick()
          scrollToBottom()
        }
      } catch (e) { /* 忽略 */ }
    }
  }, 5000)
}

const stopPolling = () => {
  if (pollTimer) { clearInterval(pollTimer); pollTimer = null }
}

// ===== 格式化方法 =====
const formatTime = (time) => {
  if (!time) return ''
  const d = new Date(time)
  const now = new Date()
  if (d.toDateString() === now.toDateString()) {
    return d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  const yesterday = new Date(now)
  yesterday.setDate(yesterday.getDate() - 1)
  if (d.toDateString() === yesterday.toDateString()) return '昨天'
  return `${d.getMonth() + 1}/${d.getDate()}`
}

const formatMsgTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

const formatDate = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleDateString('zh-CN')
}

const formatFileSize = (bytes) => {
  if (!bytes) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB']
  let i = 0
  let size = bytes
  while (size >= 1024 && i < units.length - 1) { size /= 1024; i++ }
  return size.toFixed(i === 0 ? 0 : 1) + ' ' + units[i]
}

onMounted(async () => {
  await Promise.all([buildContacts(), fetchSharedFiles()])
  startPolling()
})

onUnmounted(() => stopPolling())
</script>

<style scoped>
.collaboration-container {
  display: flex;
  height: calc(100vh - 140px);
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
  gap: 0;
}

/* ===== 共享面板样式 ===== */
.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 16px 10px;
  flex-shrink: 0;
}

.panel-header h3 {
  font-size: 15px;
  font-weight: 600;
  margin: 0;
  color: #303133;
}

.panel-search {
  padding: 0 16px 10px;
  flex-shrink: 0;
}

/* ===== 左侧: 联系人面板 ===== */
.contact-panel {
  width: 260px;
  min-width: 260px;
  border-right: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  background: #fafafa;
}

.contact-list {
  flex: 1;
  overflow-y: auto;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 16px;
  cursor: pointer;
  transition: background 0.2s;
}

.contact-item:hover { background: #f0f2f5; }
.contact-item.active { background: #ecf5ff; }

.contact-avatar {
  position: relative;
  flex-shrink: 0;
}

.unread-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  min-width: 18px;
  height: 18px;
  padding: 0 4px;
  background: #f56c6c;
  color: #fff;
  font-size: 11px;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
}

.contact-info {
  flex: 1;
  min-width: 0;
}

.contact-top {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 2px;
}

.contact-name {
  font-size: 13px;
  font-weight: 500;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.contact-time {
  font-size: 11px;
  color: #c0c4cc;
  flex-shrink: 0;
  margin-left: 6px;
}

.contact-preview {
  font-size: 12px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  display: flex;
  align-items: center;
  gap: 4px;
}

.contact-role-tag {
  font-size: 10px;
  color: #909399;
  background: #ebeef5;
  padding: 0 4px;
  border-radius: 2px;
  flex-shrink: 0;
}

/* ===== 中间: 聊天面板 ===== */
.chat-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  border-right: 1px solid var(--border-color);
}

.chat-empty,
.chat-empty-hint {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
  gap: 12px;
}

.chat-empty p { font-size: 14px; margin: 0; }

.chat-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 16px;
  border-bottom: 1px solid var(--border-color);
  flex-shrink: 0;
}

.chat-header-info { display: flex; flex-direction: column; }
.chat-peer-name { font-size: 15px; font-weight: 500; }
.chat-peer-role { font-size: 12px; color: #909399; }

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 12px 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  background: #fafbfc;
}

.load-more { text-align: center; }

.msg-item {
  display: flex;
  gap: 8px;
  align-items: flex-start;
  max-width: 75%;
}

.msg-item.msg-mine {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.msg-avatar { flex-shrink: 0; }

.msg-body { display: flex; flex-direction: column; }
.msg-mine .msg-body { align-items: flex-end; }

.msg-content {
  padding: 8px 12px;
  border-radius: 8px;
  font-size: 13px;
  line-height: 1.6;
  word-break: break-word;
  white-space: pre-wrap;
}

.msg-item:not(.msg-mine) .msg-content {
  background: #fff;
  color: #303133;
  border-top-left-radius: 2px;
  box-shadow: 0 1px 2px rgba(0,0,0,0.05);
}

.msg-mine .msg-content {
  background: #409eff;
  color: #fff;
  border-top-right-radius: 2px;
}

.msg-time {
  font-size: 11px;
  color: #c0c4cc;
  margin-top: 2px;
  padding: 0 4px;
}

.msg-delete-btn {
  color: #c0c4cc;
  cursor: pointer;
  align-self: center;
  opacity: 0;
  transition: opacity 0.2s, color 0.2s;
}

.msg-item:hover .msg-delete-btn {
  opacity: 1;
}

.msg-delete-btn:hover {
  color: #f56c6c;
}

.chat-input {
  display: flex;
  gap: 10px;
  padding: 10px 16px 14px;
  border-top: 1px solid var(--border-color);
  align-items: flex-end;
  flex-shrink: 0;
}

.chat-input .el-textarea { flex: 1; }
.chat-input .el-button { height: 40px; }

/* ===== 右侧: 文件面板 ===== */
.files-panel {
  width: 300px;
  min-width: 300px;
  display: flex;
  flex-direction: column;
  background: #fafafa;
}

.upload-area {
  padding: 0 12px 12px;
  flex-shrink: 0;
}

.upload-area :deep(.el-upload) { width: 100%; }
.upload-area :deep(.el-upload-dragger) { width: 100%; padding: 16px; }

.upload-text {
  font-size: 12px;
  color: #909399;
  margin-top: 6px;
}

.upload-desc-input {
  margin-top: 8px;
}

.file-list {
  flex: 1;
  overflow-y: auto;
  padding: 0 12px 12px;
}

.files-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #c0c4cc;
  font-size: 13px;
  padding: 40px 0;
}

.file-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 6px;
  transition: background 0.2s;
}

.file-item:hover { background: #f0f2f5; }

.file-icon {
  flex-shrink: 0;
  margin-top: 2px;
}

.file-info {
  flex: 1;
  min-width: 0;
}

.file-name {
  font-size: 13px;
  font-weight: 500;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 2px;
}

.file-meta {
  display: flex;
  gap: 8px;
  font-size: 11px;
  color: #c0c4cc;
}

.file-desc {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  word-break: break-all;
}

.file-actions {
  display: flex;
  gap: 0;
  flex-shrink: 0;
}
</style>
