<template>
  <el-collapse v-if="steps.length" class="tool-panel">
    <el-collapse-item title="Tool calls" name="calls">
      <div class="tool-grid">
        <div v-for="item in toolRows" :key="item.name" class="tool-row">
          <span class="tool-name">{{ item.name }}</span>
          <span class="tool-status">{{ item.status }}</span>
          <span class="tool-time">{{ item.elapsed }} ms</span>
        </div>
      </div>
      <div class="metrics">
        <span>Prompt Token: -</span>
        <span>Completion Token: -</span>
        <span>Total elapsed: {{ elapsedMs || '-' }} ms</span>
      </div>
    </el-collapse-item>
  </el-collapse>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { AgentStep } from '@/api/agent'

const props = defineProps<{
  steps?: AgentStep[]
  elapsedMs?: number
}>()

const steps = computed(() => props.steps || [])
const toolRows = computed(() =>
  ['queryOrder', 'queryErrorCode', 'searchKnowledge'].map((name) => ({
    name,
    status: steps.value.some((step) => step.name === name) ? 'Done' : 'Skipped',
    elapsed: estimateElapsed(name)
  }))
)

function estimateElapsed(name: string) {
  const index = steps.value.findIndex((step) => step.name === name)
  if (index < 0) {
    return '-'
  }
  const current = new Date(steps.value[index].createdAt).getTime()
  const next = steps.value[index + 1] ? new Date(steps.value[index + 1].createdAt).getTime() : current
  return Math.max(0, next - current)
}
</script>

<style scoped>
.tool-panel {
  margin-top: 12px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #ffffff;
}

.tool-grid {
  display: grid;
  gap: 8px;
}

.tool-row {
  display: grid;
  grid-template-columns: 1fr auto auto;
  gap: 12px;
  align-items: center;
  padding: 8px 10px;
  border-radius: 6px;
  background: #f9fafb;
  font-size: 13px;
}

.tool-name {
  font-family: "JetBrains Mono", Consolas, monospace;
}

.tool-status {
  color: #059669;
}

.tool-time,
.metrics {
  color: #6b7280;
}

.metrics {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  margin-top: 12px;
  font-size: 12px;
}
</style>
