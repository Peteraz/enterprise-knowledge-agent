import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { streamAgentChatApi, type AgentStep, type AgentStreamEvent } from '@/api/agent'
import {
  createConversationApi,
  deleteConversationApi,
  getConversationApi,
  listConversationsApi,
  type ConversationDetail,
  type ConversationMessage,
  type ConversationSummary
} from '@/api/conversation'
import { useSpaceStore } from '@/stores/space'

export interface KnowledgeReference {
  documentId: string
  title: string
  content: string
}

export interface ChatMessage {
  id: string
  role: 'user' | 'assistant'
  content: string
  displayContent: string
  createdAt: string
  status?: string
  intent?: string
  steps?: AgentStep[]
  references?: KnowledgeReference[]
  elapsedMs?: number
}

export interface ChatSession {
  id: string
  title: string
  messages: ChatMessage[]
  createdAt: string
  updatedAt: string
}

const STORAGE_KEY = 'aea_chat_sessions'

export const useChatStore = defineStore('chat', () => {
  const sessions = ref<ChatSession[]>(loadSessions())
  const activeSessionId = ref(sessions.value[0]?.id || '')
  const isResponding = ref(false)
  const isLoadingSessions = ref(false)
  const currentStage = ref('')
  const spaceStore = useSpaceStore()

  const activeSession = computed(() => sessions.value.find((item) => item.id === activeSessionId.value) || null)

  async function loadConversations(keyword?: string) {
    isLoadingSessions.value = true
    try {
      const result = await listConversationsApi(keyword)
      const details = await Promise.all(result.data.map((conversation) => getConversationApi(conversation.id)))
      sessions.value = details.map((detail) => toChatSession(detail.data))
      if (!activeSessionId.value || !sessions.value.some((session) => session.id === activeSessionId.value)) {
        activeSessionId.value = sessions.value[0]?.id || ''
      }
      persist()
    } finally {
      isLoadingSessions.value = false
    }
  }

  async function createSession() {
    const result = await createConversationApi('New chat')
    const session = toEmptySession(result.data)
    sessions.value.unshift(session)
    activeSessionId.value = session.id
    persist()
    return session.id
  }

  async function selectSession(id: string) {
    activeSessionId.value = id
    await loadConversationDetail(id)
  }

  async function deleteSession(id: string) {
    await deleteConversationApi(id)
    sessions.value = sessions.value.filter((item) => item.id !== id)
    if (activeSessionId.value === id) {
      activeSessionId.value = sessions.value[0]?.id || ''
    }
    persist()
  }

  async function sendMessage(content: string) {
    const text = content.trim()
    if (!text || isResponding.value) {
      return
    }
    if (!activeSession.value || !isBackendSessionId(activeSession.value.id)) {
      await createSession()
    }
    const session = activeSession.value
    if (!session) {
      return
    }

    appendMessage(session.id, createMessage('user', text))
    if (session.title === 'New chat') {
      patchSession(session.id, { title: text.slice(0, 24) })
    }

    const assistantMessage = createMessage('assistant', '')
    assistantMessage.status = 'RUNNING'
    appendMessage(session.id, assistantMessage)
    isResponding.value = true

    const startedAt = performance.now()
    let streamedAnswer = ''
    let hasDelta = false
    try {
      if (!spaceStore.spaces.length) {
        await spaceStore.loadSpaces()
      }
      // Chat 页面优先消费 SSE 接口，阶段事件更新运行状态，delta 事件逐步拼接回答内容。
      await streamAgentChatApi(text, spaceStore.currentSpaceId, {
        onEvent: (event) => {
          handleStreamEvent(event, session.id, assistantMessage.id, startedAt, {
            get hasDelta() {
              return hasDelta
            },
            set hasDelta(value: boolean) {
              hasDelta = value
            },
            get streamedAnswer() {
              return streamedAnswer
            },
            set streamedAnswer(value: string) {
              streamedAnswer = value
            }
          })
        }
      }, session.id)
    } catch (error) {
      patchMessage(session.id, assistantMessage.id, {
        status: 'ERROR',
        content: 'Request failed. Check service status and try again.',
        displayContent: 'Request failed. Check service status and try again.'
      })
      throw error
    } finally {
      isResponding.value = false
      touchSession(session.id)
      persist()
      window.setTimeout(() => {
        currentStage.value = ''
      }, 1200)
    }
  }

  void loadConversations().catch(() => undefined)

  async function loadConversationDetail(id: string) {
    const result = await getConversationApi(id)
    const session = toChatSession(result.data)
    const index = sessions.value.findIndex((item) => item.id === id)
    if (index >= 0) {
      sessions.value = sessions.value.map((item) => (item.id === id ? session : item))
    } else {
      sessions.value.unshift(session)
    }
    persist()
  }

  function appendMessage(sessionId: string, message: ChatMessage) {
    const session = sessions.value.find((item) => item.id === sessionId)
    if (!session) {
      return
    }
    replaceSession({
      ...session,
      messages: [...session.messages, message],
      updatedAt: new Date().toISOString()
    })
    persist()
  }

  function patchMessage(sessionId: string, messageId: string, patch: Partial<ChatMessage>) {
    const session = sessions.value.find((item) => item.id === sessionId)
    if (!session) {
      return
    }
    replaceSession({
      ...session,
      messages: session.messages.map((message) => (message.id === messageId ? { ...message, ...patch } : message)),
      updatedAt: new Date().toISOString()
    })
  }

  function touchSession(sessionId: string) {
    patchSession(sessionId, {})
  }

  function patchSession(sessionId: string, patch: Partial<Omit<ChatSession, 'id' | 'messages'>>) {
    const session = sessions.value.find((item) => item.id === sessionId)
    if (session) {
      replaceSession({ ...session, ...patch, updatedAt: new Date().toISOString() })
    }
  }

  function replaceSession(nextSession: ChatSession) {
    sessions.value = sessions.value.map((session) => (session.id === nextSession.id ? nextSession : session))
  }

  function persist() {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(sessions.value))
  }

  function handleStreamEvent(
    event: AgentStreamEvent,
    sessionId: string,
    messageId: string,
    startedAt: number,
    streamState: {
      hasDelta: boolean
      streamedAnswer: string
    }
  ) {
    if (event.type === 'stage') {
      currentStage.value = event.content || ''
      return
    }

    if (event.type === 'metadata' || event.type === 'done') {
      if (event.type === 'done') {
        currentStage.value = 'Done.'
      }
      patchMessage(sessionId, messageId, {
        status: event.status,
        intent: event.intent,
        steps: event.steps,
        references: extractReferences(event.steps),
        elapsedMs: Math.round(performance.now() - startedAt)
      })
      return
    }

    if (event.type === 'delta') {
      streamState.hasDelta = true
      streamState.streamedAnswer += event.content || ''
      patchMessage(sessionId, messageId, {
        content: streamState.streamedAnswer,
        displayContent: normalizeAnswer(streamState.streamedAnswer)
      })
      return
    }

    if (event.type === 'error') {
      throw new Error(event.content || 'Stream failed')
    }
  }

  return {
    sessions,
    activeSessionId,
    activeSession,
    isResponding,
    isLoadingSessions,
    currentStage,
    loadConversations,
    createSession,
    selectSession,
    deleteSession,
    sendMessage
  }
})

function createMessage(role: ChatMessage['role'], content: string): ChatMessage {
  return {
    id: crypto.randomUUID(),
    role,
    content,
    displayContent: content,
    createdAt: new Date().toISOString()
  }
}

function loadSessions(): ChatSession[] {
  const raw = localStorage.getItem(STORAGE_KEY)
  if (!raw) {
    return []
  }
  try {
    return JSON.parse(raw) as ChatSession[]
  } catch {
    localStorage.removeItem(STORAGE_KEY)
    return []
  }
}

function toEmptySession(conversation: ConversationSummary): ChatSession {
  return {
    id: conversation.id,
    title: conversation.title,
    messages: [],
    createdAt: conversation.createdTime,
    updatedAt: conversation.updatedTime
  }
}

function toChatSession(detail: ConversationDetail): ChatSession {
  return {
    ...toEmptySession(detail.conversation),
    messages: detail.messages.map(toChatMessage)
  }
}

function toChatMessage(message: ConversationMessage): ChatMessage {
  const role = message.role === 'ASSISTANT' ? 'assistant' : 'user'
  return {
    id: message.id,
    role,
    content: message.content,
    displayContent: message.content,
    createdAt: message.createdTime
  }
}

function isBackendSessionId(id: string) {
  return /^\d+$/.test(id)
}

function extractReferences(steps: AgentStep[] = []): KnowledgeReference[] {
  const knowledge = steps.find((step) => step.name === 'KnowledgeObservation')
  if (!knowledge?.content) {
    return []
  }
  // 后端步骤里包含多个 chunk 引用，前端展示时按文档标题去重，避免引用区被 chunk 列表刷屏。
  const references = new Map<string, KnowledgeReference>()
  const pattern = /\[chunk_id=([^,\]]+),\s*title=([^,\]]+),[^\]]*\]/g
  let match: RegExpExecArray | null
  while ((match = pattern.exec(knowledge.content)) !== null) {
    const title = match[2]?.trim() || 'Knowledge document'
    const key = title.toLowerCase()
    if (!references.has(key)) {
      references.set(key, {
        documentId: key,
        title,
        content: knowledge.content
      })
    }
  }
  return Array.from(references.values())
}

function normalizeAnswer(answer?: string) {
  const text = answer?.trim()
  if (text) {
    return text
  }
  return 'No answer generated. Try asking a more specific enterprise knowledge or order question.'
}
