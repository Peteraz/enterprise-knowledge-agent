<template>
  <div class="message-row" :class="message.role">
    <div class="bubble">
      <MarkdownRenderer :content="visibleContent" />
      <ToolCallPanel v-if="message.role === 'assistant'" :steps="message.steps" :elapsed-ms="message.elapsedMs" />
      <div v-if="message.references?.length" class="references">
        <div class="reference-title">Referenced knowledge</div>
        <el-button
          v-for="item in message.references"
          :key="item.documentId"
          size="small"
          @click="openReference(item)"
        >
          {{ item.title }}
        </el-button>
      </div>
    </div>
  </div>

  <el-dialog v-model="dialogVisible" title="Knowledge Reference" width="680px">
    <pre class="reference-content">{{ activeReference?.content }}</pre>
  </el-dialog>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import MarkdownRenderer from './MarkdownRenderer.vue'
import ToolCallPanel from './ToolCallPanel.vue'
import type { ChatMessage, KnowledgeReference } from '@/stores/chat'

const props = defineProps<{
  message: ChatMessage
}>()

const dialogVisible = ref(false)
const activeReference = ref<KnowledgeReference | null>(null)
const visibleContent = computed(() => props.message.displayContent || props.message.content || ' ')

function openReference(reference: KnowledgeReference) {
  activeReference.value = reference
  dialogVisible.value = true
}
</script>

<style scoped>
.message-row {
  display: flex;
  margin-bottom: 18px;
}

.message-row.user {
  justify-content: flex-end;
}

.message-row.assistant {
  justify-content: flex-start;
}

.bubble {
  max-width: min(760px, 78%);
  padding: 14px 16px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #ffffff;
}

.user .bubble {
  border-color: #dbeafe;
  background: #eff6ff;
}

.references {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #e5e7eb;
}

.reference-title {
  width: 100%;
  color: #6b7280;
  font-size: 12px;
}

.references .el-button {
  max-width: 280px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.reference-content {
  white-space: pre-wrap;
  word-break: break-word;
  color: #1f2937;
  font-family: "JetBrains Mono", Consolas, monospace;
  font-size: 13px;
}
</style>
