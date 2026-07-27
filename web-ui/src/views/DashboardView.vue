<template>
  <section class="dashboard-page" v-loading="systemStore.loadingMetrics">
    <div class="metric-grid">
      <div v-for="item in metricCards" :key="item.label" class="metric-card">
        <div class="metric-label">{{ item.label }}</div>
        <div class="metric-value">{{ item.value }}</div>
      </div>
    </div>

    <div class="chart-panel">
      <div class="panel-header">
        <div>
          <h2>Recent 7-day trend</h2>
          <p>{{ dashboardDescription }}</p>
        </div>
        <div class="dashboard-actions">
          <el-button :type="scopeMode === 'SPACE' ? 'primary' : 'default'" @click="setScope('SPACE')">
            Current space
          </el-button>
          <el-button :type="scopeMode === 'GLOBAL' ? 'primary' : 'default'" @click="setScope('GLOBAL')">
            Global
          </el-button>
          <el-button :loading="systemStore.loadingMetrics" @click="refresh">Refresh</el-button>
        </div>
      </div>
      <div ref="trendChartRef" class="trend-chart"></div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent } from 'echarts/components'
import { init, use, type EChartsType } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { ElMessage } from 'element-plus/es/components/message/index'
import { useSystemStore } from '@/stores/system'
import { useSpaceStore } from '@/stores/space'

use([LineChart, GridComponent, TooltipComponent, CanvasRenderer])

const systemStore = useSystemStore()
const spaceStore = useSpaceStore()
const trendChartRef = ref<HTMLElement>()
const scopeMode = ref<'SPACE' | 'GLOBAL'>('SPACE')
let chart: EChartsType | null = null

const dashboardDescription = computed(() => {
  if (scopeMode.value === 'GLOBAL') {
    return 'Global metrics include documents from all knowledge spaces.'
  }
  return `Current space: ${spaceStore.currentSpace.spaceName}. Documents, chunks, and embeddings are scoped; usage metrics are global records.`
})

const metricCards = computed(() => {
  const metrics = systemStore.metrics
  return [
    { label: 'Knowledge bases', value: metrics?.knowledgeBaseCount ?? 0 },
    { label: 'Documents', value: metrics?.documentCount ?? 0 },
    { label: 'Chunks', value: metrics?.chunkCount ?? 0 },
    { label: 'Embeddings', value: metrics?.embeddingCount ?? 0 },
    { label: 'Agent calls', value: metrics?.agentCallCount ?? 0 },
    { label: 'Tool calls', value: metrics?.toolCallCount ?? 0 },
    { label: 'Avg response time', value: `${metrics?.averageResponseTimeMs ?? 0} ms` },
    { label: 'Token usage', value: metrics?.tokenUsage ?? 0 },
    { label: 'Today requests', value: metrics?.todayRequestCount ?? 0 }
  ]
})

onMounted(async () => {
  await spaceStore.loadSpaces()
  await refresh()
  window.addEventListener('resize', resizeChart)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeChart)
  chart?.dispose()
})

watch(
  () => systemStore.metrics?.recentSevenDayTrend,
  () => renderChart(),
  { deep: true }
)

watch(
  () => spaceStore.currentSpaceId,
  () => {
    if (scopeMode.value === 'SPACE') {
      refresh()
    }
  }
)

async function refresh() {
  try {
    await systemStore.loadDashboard(scopeMode.value === 'SPACE' ? spaceStore.currentSpaceId : undefined)
    await nextTick()
    renderChart()
  } catch {
    ElMessage.error('Failed to load dashboard')
  }
}

async function setScope(scope: 'SPACE' | 'GLOBAL') {
  scopeMode.value = scope
  await refresh()
}

function renderChart() {
  if (!trendChartRef.value || !systemStore.metrics) {
    return
  }
  chart ||= init(trendChartRef.value)
  const trend = systemStore.metrics.recentSevenDayTrend || []
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 36, right: 20, top: 28, bottom: 30 },
    xAxis: { type: 'category', data: trend.map((item) => item.date) },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      {
        name: 'Requests',
        type: 'line',
        smooth: true,
        symbolSize: 8,
        areaStyle: { opacity: 0.08 },
        data: trend.map((item) => item.requestCount)
      }
    ]
  })
}

function resizeChart() {
  chart?.resize()
}
</script>

<style scoped>
.dashboard-page {
  display: grid;
  gap: 18px;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
}

.metric-card,
.chart-panel {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #ffffff;
}

.metric-card {
  padding: 18px;
}

.metric-label {
  color: #6b7280;
  font-size: 13px;
}

.metric-value {
  margin-top: 10px;
  color: #111827;
  font-size: 26px;
  font-weight: 700;
}

.chart-panel {
  padding: 18px;
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 12px;
}

.dashboard-actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
}

.panel-header h2 {
  margin: 0;
  font-size: 17px;
}

.panel-header p {
  margin: 6px 0 0;
  color: #6b7280;
  font-size: 13px;
}

.trend-chart {
  height: 360px;
}

@media (max-width: 900px) {
  .metric-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .metric-grid {
    grid-template-columns: 1fr;
  }

  .panel-header {
    align-items: stretch;
    flex-direction: column;
  }

  .dashboard-actions {
    justify-content: flex-start;
  }
}
</style>
