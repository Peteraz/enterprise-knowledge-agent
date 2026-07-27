import { http, type ApiResult } from './http'

export interface TrendPoint {
  date: string
  requestCount: number
}

export interface DashboardMetrics {
  scope: 'SPACE' | 'GLOBAL'
  spaceId?: string
  knowledgeBaseCount: number
  documentCount: number
  chunkCount: number
  embeddingCount: number
  agentCallCount: number
  toolCallCount: number
  averageResponseTimeMs: number
  tokenUsage: number
  todayRequestCount: number
  recentSevenDayTrend: TrendPoint[]
}

export interface RuntimeSettings {
  chatModel: string
  embeddingModel: string
  temperature: number
  topP: number
  topK: number
  embeddingDimensions: number
  redisStatus: string
  elasticsearchStatus: string
  mysqlStatus: string
}

export interface ServiceStatus {
  name: string
  status: string
  message: string
}

export interface ConnectionStatus {
  mysql: ServiceStatus
  redis: ServiceStatus
  elasticsearch: ServiceStatus
}

export async function getDashboardMetricsApi(spaceId?: string) {
  const response = await http.get<ApiResult<DashboardMetrics>>('/system/dashboard', {
    params: { spaceId }
  })
  return response.data
}

export async function getRuntimeSettingsApi() {
  const response = await http.get<ApiResult<RuntimeSettings>>('/system/settings')
  return response.data
}

export async function testConnectionsApi() {
  const response = await http.get<ApiResult<ConnectionStatus>>('/system/connections')
  return response.data
}
