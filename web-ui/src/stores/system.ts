import { defineStore } from 'pinia'
import { ref } from 'vue'
import {
  getDashboardMetricsApi,
  getRuntimeSettingsApi,
  testConnectionsApi,
  type ConnectionStatus,
  type DashboardMetrics,
  type RuntimeSettings
} from '@/api/system'

export const useSystemStore = defineStore('system', () => {
  const metrics = ref<DashboardMetrics | null>(null)
  const settings = ref<RuntimeSettings | null>(null)
  const connections = ref<ConnectionStatus | null>(null)
  const loadingMetrics = ref(false)
  const loadingSettings = ref(false)
  const testingConnections = ref(false)

  async function loadDashboard(spaceId?: string) {
    loadingMetrics.value = true
    try {
      const result = await getDashboardMetricsApi(spaceId)
      metrics.value = result.data
    } finally {
      loadingMetrics.value = false
    }
  }

  async function loadSettings() {
    loadingSettings.value = true
    try {
      const result = await getRuntimeSettingsApi()
      settings.value = result.data
    } finally {
      loadingSettings.value = false
    }
  }

  async function testConnections() {
    testingConnections.value = true
    try {
      const result = await testConnectionsApi()
      connections.value = result.data
      await loadSettings()
    } finally {
      testingConnections.value = false
    }
  }

  return {
    metrics,
    settings,
    connections,
    loadingMetrics,
    loadingSettings,
    testingConnections,
    loadDashboard,
    loadSettings,
    testConnections
  }
})
