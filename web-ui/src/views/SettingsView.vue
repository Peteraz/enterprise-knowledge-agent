<template>
  <section class="settings-page" v-loading="systemStore.loadingSettings">
    <div class="settings-toolbar">
      <div>
        <h2>Settings</h2>
        <p>View current model configuration, retrieval parameters, and infrastructure connection status.</p>
      </div>
      <el-button type="primary" :loading="systemStore.testingConnections" @click="handleTestConnections">
        Test Connections
      </el-button>
    </div>

    <el-card shadow="never">
      <template #header>Model Configuration</template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="Current model">{{ systemStore.settings?.chatModel || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Embedding model">
          {{ systemStore.settings?.embeddingModel || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="Temperature">{{ systemStore.settings?.temperature ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="TopP">{{ systemStore.settings?.topP ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="TopK">{{ systemStore.settings?.topK ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="Embedding dimensions">
          {{ systemStore.settings?.embeddingDimensions ?? '-' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card shadow="never">
      <template #header>Connection Status</template>
      <div class="status-grid">
        <div v-for="item in statusItems" :key="item.name" class="status-card">
          <div class="status-title">{{ item.name }}</div>
          <el-tag :type="item.status === 'UP' ? 'success' : 'danger'">{{ item.status }}</el-tag>
          <div class="status-message">{{ item.message }}</div>
        </div>
      </div>
    </el-card>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus/es/components/message/index'
import { useSystemStore } from '@/stores/system'

const systemStore = useSystemStore()

const statusItems = computed(() => {
  const settings = systemStore.settings
  const connections = systemStore.connections
  return [
    {
      name: 'MySQL',
      status: connections?.mysql.status || settings?.mysqlStatus || '-',
      message: connections?.mysql.message || 'Click Test Connections to fetch details'
    },
    {
      name: 'Redis',
      status: connections?.redis.status || settings?.redisStatus || '-',
      message: connections?.redis.message || 'Click Test Connections to fetch details'
    },
    {
      name: 'Elasticsearch',
      status: connections?.elasticsearch.status || settings?.elasticsearchStatus || '-',
      message: connections?.elasticsearch.message || 'Click Test Connections to fetch details'
    }
  ]
})

onMounted(() => {
  systemStore.loadSettings().catch(() => ElMessage.error('Failed to load settings'))
})

async function handleTestConnections() {
  try {
    await systemStore.testConnections()
    ElMessage.success('Connection test completed')
  } catch {
    ElMessage.error('Connection test failed')
  }
}
</script>

<style scoped>
.settings-page {
  display: grid;
  gap: 18px;
}

.settings-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #ffffff;
}

.settings-toolbar h2 {
  margin: 0;
  font-size: 18px;
}

.settings-toolbar p {
  margin: 6px 0 0;
  color: #6b7280;
  font-size: 13px;
}

.status-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
}

.status-card {
  min-height: 130px;
  padding: 14px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #f9fafb;
}

.status-title {
  margin-bottom: 10px;
  font-weight: 700;
}

.status-message {
  margin-top: 10px;
  color: #6b7280;
  font-size: 12px;
  line-height: 1.5;
  word-break: break-word;
}

@media (max-width: 900px) {
  .status-grid {
    grid-template-columns: 1fr;
  }

  .settings-toolbar {
    align-items: stretch;
    flex-direction: column;
  }
}
</style>
