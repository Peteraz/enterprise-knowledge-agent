<template>
  <aside class="chat-sidebar">
    <el-button type="primary" class="new-button" @click="chatStore.createSession">New Chat</el-button>
    <div class="session-list">
      <div
        v-for="session in chatStore.sessions"
        :key="session.id"
        class="session-item"
        :class="{ active: session.id === chatStore.activeSessionId }"
        @click="chatStore.selectSession(session.id)"
      >
        <div class="session-title">{{ session.title }}</div>
        <el-button text size="small" @click.stop="chatStore.deleteSession(session.id)">Delete</el-button>
      </div>
    </div>
  </aside>
</template>

<script setup lang="ts">
import { useChatStore } from '@/stores/chat'

const chatStore = useChatStore()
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
