import { http, type ApiResult } from './http'

export interface ConversationSummary {
  id: string
  userId: string
  title: string
  status: number
  createdTime: string
  updatedTime: string
}

export interface ConversationMessage {
  id: string
  conversationId: string
  role: 'USER' | 'ASSISTANT'
  content: string
  tokenCount: number
  createdTime: string
}

export interface ConversationDetail {
  conversation: ConversationSummary
  messages: ConversationMessage[]
}

export async function createConversationApi(title?: string) {
  const response = await http.post<ApiResult<ConversationSummary>>('/memory/conversations', { title })
  return response.data
}

export async function listConversationsApi(keyword?: string) {
  const response = await http.get<ApiResult<ConversationSummary[]>>('/memory/conversations', {
    params: { keyword }
  })
  return response.data
}

export async function getConversationApi(conversationId: string) {
  const response = await http.get<ApiResult<ConversationDetail>>(`/memory/conversations/${conversationId}`)
  return response.data
}

export async function deleteConversationApi(conversationId: string) {
  const response = await http.delete<ApiResult<void>>(`/memory/conversations/${conversationId}`)
  return response.data
}
