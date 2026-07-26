import { defineStore } from 'pinia'
import { ref } from 'vue'
import {
  deleteKnowledgeDocumentApi,
  listKnowledgeChunksApi,
  listKnowledgeDocumentsApi,
  uploadKnowledgeApi,
  type KnowledgeChunk,
  type KnowledgeDocument
} from '@/api/knowledge'

export const useKnowledgeStore = defineStore('knowledge', () => {
  const documents = ref<KnowledgeDocument[]>([])
  const chunks = ref<KnowledgeChunk[]>([])
  const loading = ref(false)
  const uploading = ref(false)
  const uploadStep = ref('')

  async function loadDocuments() {
    loading.value = true
    try {
      const result = await listKnowledgeDocumentsApi(1)
      documents.value = result.data
    } finally {
      loading.value = false
    }
  }

  async function uploadDocument(file: File, tags: string) {
    uploading.value = true
    try {
      await runUploadStep('Parsing...')
      await runUploadStep('Chunking...')
      await runUploadStep('Embedding...')
      await runUploadStep('Writing to ES...')
      await uploadKnowledgeApi(file, 1, tags)
      uploadStep.value = 'Completed'
      await loadDocuments()
    } finally {
      uploading.value = false
      window.setTimeout(() => {
        uploadStep.value = ''
      }, 1200)
    }
  }

  async function loadChunks(documentId: string) {
    const result = await listKnowledgeChunksApi(documentId)
    chunks.value = result.data
  }

  async function deleteDocument(documentId: string) {
    await deleteKnowledgeDocumentApi(documentId)
    await loadDocuments()
  }

  async function runUploadStep(label: string) {
    uploadStep.value = label
    await new Promise((resolve) => window.setTimeout(resolve, 260))
  }

  return {
    documents,
    chunks,
    loading,
    uploading,
    uploadStep,
    loadDocuments,
    uploadDocument,
    loadChunks,
    deleteDocument
  }
})
