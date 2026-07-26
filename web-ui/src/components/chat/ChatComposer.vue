<template>
  <div class="composer">
    <el-input
      v-model="input"
      type="textarea"
      :autosize="{ minRows: 2, maxRows: 6 }"
      resize="none"
      placeholder="Ask about enterprise knowledge, orders, or incidents. Enter to send, Shift+Enter for a new line."
      @keydown="handleKeydown"
    />
    <el-button type="primary" :loading="loading" :disabled="!input.trim()" @click="submit">Send</el-button>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

defineProps<{
  loading: boolean
}>()

const emit = defineEmits<{
  send: [content: string]
}>()

const input = ref('')

function submit() {
  const content = input.value.trim()
  if (!content) {
    return
  }
  emit('send', content)
  input.value = ''
}

function handleKeydown(event: KeyboardEvent) {
  if (event.key === 'Enter' && !event.shiftKey) {
    event.preventDefault()
    submit()
  }
}
</script>

<style scoped>
.composer {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 12px;
  align-items: end;
  padding: 14px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #ffffff;
}

@media (max-width: 640px) {
  .composer {
    grid-template-columns: 1fr;
  }
}
</style>
