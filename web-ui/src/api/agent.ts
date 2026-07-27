import { getAuthToken, http, type ApiResult } from './http'

export interface AgentStep {
  sequence: number
  type: 'THOUGHT' | 'ACTION' | 'OBSERVATION'
  name: string
  content: string
  createdAt: string
}

export interface AgentChatResponse {
  runId: string
  status: string
  intent: string
  answer: string
  steps: AgentStep[]
}

export type AgentStreamEventType = 'stage' | 'delta' | 'metadata' | 'done' | 'error'

export interface AgentStreamEvent {
  type: AgentStreamEventType
  content?: string
  runId?: string
  status?: string
  intent?: string
  steps?: AgentStep[]
}

export interface AgentChatStreamCallbacks {
  onEvent: (event: AgentStreamEvent) => void
}

export async function agentChatApi(message: string, spaceId = '1', conversationId?: string) {
  const response = await http.post<ApiResult<AgentChatResponse>>('/agent/chat', { message, spaceId, conversationId })
  return response.data
}

export async function streamAgentChatApi(
  message: string,
  spaceId = '1',
  callbacks: AgentChatStreamCallbacks,
  conversationId?: string
) {
  const response = await fetch('/api/agent/chat/stream', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${getAuthToken()}`
    },
    body: JSON.stringify({ message, spaceId, conversationId })
  })

  if (!response.ok || !response.body) {
    throw new Error(`Stream request failed: ${response.status}`)
  }

  const contentType = response.headers.get('content-type') || ''
  if (!contentType.includes('text/event-stream')) {
    const text = await response.text()
    throw new Error(parseStreamError(text) || 'Stream request failed')
  }

  const reader = response.body.getReader()
  const decoder = new TextDecoder()
  let buffer = ''

  while (true) {
    const { done, value } = await reader.read()
    if (done) {
      break
    }
    buffer += decoder.decode(value, { stream: true })
    // SSE 事件以空行分隔，网络分包可能切断 JSON，所以保留最后一个未完整片段到下轮解析。
    const chunks = buffer.split(/\r?\n\r?\n/)
    buffer = chunks.pop() || ''
    for (const chunk of chunks) {
      const event = parseSseChunk(chunk)
      if (event) {
        callbacks.onEvent(event)
        if (event.type === 'done') {
          await reader.cancel()
          return
        }
      }
    }
  }

  if (buffer.trim()) {
    const event = parseSseChunk(buffer)
    if (event) {
      callbacks.onEvent(event)
    }
  }
}

function parseSseChunk(chunk: string): AgentStreamEvent | null {
  // Spring SseEmitter 输出的业务数据在 data 行里，event 名称只用于浏览器协议层识别。
  const dataLines = chunk
    .split(/\r?\n/)
    .filter((line) => line.startsWith('data:'))
    .map((line) => line.slice(5).trimStart())

  if (!dataLines.length) {
    return null
  }

  try {
    return JSON.parse(dataLines.join('\n')) as AgentStreamEvent
  } catch {
    return null
  }
}

function parseStreamError(text: string) {
  try {
    const result = JSON.parse(text) as ApiResult<unknown>
    return result.message
  } catch {
    return text
  }
}
