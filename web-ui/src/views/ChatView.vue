<template>
  <section class="chat-page">
    <ChatSidebar />
    <main class="chat-workspace">
      <div ref="messageListRef" class="message-list">
        <el-empty
          v-if="!chatStore.activeSession?.messages.length"
          description="Start an enterprise knowledge, order troubleshooting, or support conversation."
        >
          <el-button type="primary" :loading="chatStore.isLoadingSessions" @click="chatStore.createSession">
            New Chat
          </el-button>
        </el-empty>
        <ChatMessage v-for="message in chatStore.activeSession?.messages" :key="message.id" :message="message" />
        <div v-if="chatStore.currentStage" class="stage">
          <el-icon class="is-loading"><Loading /></el-icon>
          <span>{{ chatStore.currentStage }}</span>
        </div>
      </div>
      <ChatComposer :loading="chatStore.isResponding" @send="handleSend" />
    </main>
  </section>
</template>

<script setup lang="ts">
import { nextTick, ref, watch } from 'vue'
import { ElMessage } from 'element-plus/es/components/message/index'
import { Loading } from '@element-plus/icons-vue'
import ChatComposer from '@/components/chat/ChatComposer.vue'
import ChatMessage from '@/components/chat/ChatMessage.vue'
import ChatSidebar from '@/components/chat/ChatSidebar.vue'
import { useChatStore } from '@/stores/chat'

const chatStore = useChatStore()
const messageListRef = ref<HTMLElement>()

async function handleSend(content: string) {
  try {
    await chatStore.sendMessage(content)
  } catch {
    ElMessage.error('Failed to send message')
  }
}

watch(
  () => chatStore.activeSession?.messages.map((item) => item.displayContent).join('|'),
  async () => {
    await nextTick()
    const element = messageListRef.value
    if (element) {
      element.scrollTop = element.scrollHeight
    }
  }
)
</script>

<style scoped>
.chat-page {
  display: flex;
  height: calc(100vh - 112px);
  min-height: 620px;
  overflow: hidden;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #ffffff;
}

.chat-workspace {
  display: grid;
  flex: 1;
  grid-template-rows: 1fr auto;
  min-width: 0;
  background: #f8fafc;
}

.message-list {
  overflow: auto;
  padding: 24px;
}

.stage {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin: 4px 0 18px;
  padding: 8px 12px;
  border: 1px solid #e5e7eb;
  border-radius: 999px;
  color: #4b5563;
  background: #ffffff;
  font-size: 13px;
}

@media (max-width: 900px) {
  .chat-page {
    flex-direction: column;
    height: auto;
    min-height: calc(100vh - 112px);
  }

  .message-list {
    min-height: 420px;
    padding: 16px;
  }
}
</style>
