<template>
  <aside class="chat-sidebar">
    <el-button type="primary" class="new-button" :loading="chatStore.isLoadingSessions" @click="handleCreateSession">
      New Chat
    </el-button>
    <div v-loading="chatStore.isLoadingSessions" class="session-list">
      <div
        v-for="session in chatStore.sessions"
        :key="session.id"
        class="session-item"
        :class="{ active: session.id === chatStore.activeSessionId }"
        @click="handleSelectSession(session.id)"
      >
        <div class="session-title">{{ session.title }}</div>
        <el-button text size="small" @click.stop="handleDeleteSession(session.id)">Delete</el-button>
      </div>
    </div>
  </aside>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus/es/components/message/index'
import { useChatStore } from '@/stores/chat'

const chatStore = useChatStore()

async function handleCreateSession() {
  try {
    await chatStore.createSession()
  } catch {
    ElMessage.error('Failed to create chat session')
  }
}

async function handleSelectSession(id: string) {
  try {
    await chatStore.selectSession(id)
  } catch {
    ElMessage.error('Failed to load chat session')
  }
}

async function handleDeleteSession(id: string) {
  try {
    await chatStore.deleteSession(id)
  } catch {
    ElMessage.error('Failed to delete chat session')
  }
}
</script>

<style scoped>
.chat-sidebar {
  display: flex;
  flex-direction: column;
  width: 260px;
  min-width: 260px;
  padding: 14px;
  border-right: 1px solid #e5e7eb;
  background: #f9fafb;
}

.new-button {
  width: 100%;
}

.session-list {
  display: grid;
  gap: 8px;
  margin-top: 14px;
  overflow: auto;
}

.session-item {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 8px;
  align-items: center;
  padding: 10px;
  border: 1px solid transparent;
  border-radius: 8px;
  cursor: pointer;
}

.session-item:hover,
.session-item.active {
  border-color: #d1d5db;
  background: #ffffff;
}

.session-title {
  overflow: hidden;
  font-size: 13px;
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

@media (max-width: 900px) {
  .chat-sidebar {
    width: 100%;
    min-width: 0;
    max-height: 180px;
    border-right: 0;
    border-bottom: 1px solid #e5e7eb;
  }
}
</style>
