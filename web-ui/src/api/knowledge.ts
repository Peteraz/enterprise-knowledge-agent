import { http, type ApiResult } from './http'

export interface KnowledgeDocument {
  id: string
  spaceId: string
  title: string
  fileName: string
  fileType: string
  fileSize: string
  chunkCount: number
  tags: string
  status: number
  errorMessage?: string
  createdTime: string
  updatedTime: string
}

export interface KnowledgeChunk {
  id: string
  documentId: string
  spaceId: string
  chunkIndex: number
  content: string
  tokenEstimate: number
  status: number
  createdTime: string
}

export interface KnowledgeSpace {
  id: string
  spaceName: string
  description: string
  status: number
  createdTime: string
  updatedTime: string
}

export async function listKnowledgeSpacesApi() {
  const response = await http.get<ApiResult<KnowledgeSpace[]>>('/knowledge/spaces')
  return response.data
}

export async function uploadKnowledgeApi(file: File, spaceId: string, tags: string) {
  const formData = new FormData()
  formData.append('spaceId', spaceId)
  formData.append('tags', tags)
  formData.append('file', file)
  const response = await http.post<ApiResult<unknown>>('/knowledge/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 120000
  })
  return response.data
}

export async function listKnowledgeDocumentsApi(spaceId?: string) {
  const response = await http.get<ApiResult<KnowledgeDocument[]>>('/knowledge/documents', {
    params: { spaceId }
  })
  return response.data
}

export async function listKnowledgeChunksApi(documentId: string) {
  const response = await http.get<ApiResult<KnowledgeChunk[]>>(`/knowledge/documents/${documentId}/chunks`)
  return response.data
}

export async function deleteKnowledgeDocumentApi(documentId: string) {
  const response = await http.delete<ApiResult<void>>(`/knowledge/documents/${documentId}`)
  return response.data
}
