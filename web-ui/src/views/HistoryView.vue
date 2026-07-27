<template>
  <section class="history-page">
    <div class="history-toolbar">
      <div>
        <h2>History</h2>
        <p>View persisted conversations, search messages, delete sessions, or continue a conversation.</p>
      </div>
      <el-input v-model="keyword" class="search-input" clearable placeholder="Search sessions or messages" />
    </div>

    <el-table v-loading="chatStore.isLoadingSessions" :data="filteredSessions" class="history-table">
      <el-table-column prop="title" label="Session" min-width="220" />
      <el-table-column label="Messages" width="100">
        <template #default="{ row }">{{ row.messages.length }}</template>
      </el-table-column>
      <el-table-column label="Latest message" min-width="260">
        <template #default="{ row }">
          <el-tooltip :content="latestMessage(row)" placement="top" :show-after="350">
            <span class="message-summary">{{ summarizeMessage(row) }}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column prop="updatedAt" label="Updated at" min-width="180" />
      <el-table-column label="Actions" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="continueChat(row.id)">Continue</el-button>
          <el-button link type="danger" @click="deleteSession(row.id)">Delete</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="filteredSessions.length === 0" description="No matching chat sessions" />
  </section>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus/es/components/message-box/index'
import { useChatStore, type ChatSession } from '@/stores/chat'

const router = useRouter()
const chatStore = useChatStore()
const keyword = ref('')

const filteredSessions = computed(() => {
  const text = keyword.value.trim().toLowerCase()
  if (!text) {
    return chatStore.sessions
  }
  return chatStore.sessions.filter((session) => {
    const messages = session.messages.map((message) => message.content).join(' ').toLowerCase()
    return session.title.toLowerCase().includes(text) || messages.includes(text)
  })
})

function latestMessage(session: ChatSession) {
  const latest = session.messages.at(-1)
  return latest?.content || latest?.displayContent || '-'
}

function summarizeMessage(session: ChatSession) {
  const text = latestMessage(session).replace(/\s+/g, ' ').trim()
  if (text.length <= 120) {
    return text
  }
  return `${text.slice(0, 120)}...`
}

async function continueChat(id: string) {
  await chatStore.selectSession(id)
  router.push('/chat')
}

async function deleteSession(id: string) {
  await ElMessageBox.confirm('Delete this chat session?', 'Delete session', {
    type: 'warning',
    confirmButtonText: 'Delete',
    cancelButtonText: 'Cancel'
  })
  await chatStore.deleteSession(id)
}
</script>

<style scoped>
.history-page {
  min-height: calc(100vh - 112px);
  padding: 24px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #ffffff;
}

.history-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.history-toolbar h2 {
  margin: 0;
  font-size: 18px;
}

.history-toolbar p {
  margin: 6px 0 0;
  color: #6b7280;
  font-size: 13px;
}

.search-input {
  width: 280px;
}

.history-table {
  width: 100%;
}

.message-summary {
  display: inline-block;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  vertical-align: bottom;
  white-space: nowrap;
}

@media (max-width: 768px) {
  .history-page {
    padding: 16px;
  }

  .history-toolbar {
    align-items: stretch;
    flex-direction: column;
  }

  .search-input {
    width: 100%;
  }
}
</style>
