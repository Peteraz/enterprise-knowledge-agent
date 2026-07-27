<template>
  <section class="knowledge-page">
    <div class="knowledge-toolbar">
      <div>
        <h2>Knowledge</h2>
        <p>Upload enterprise SOPs, incident manuals, and product documents for RAG and Agent search.</p>
      </div>
      <el-button type="primary" :loading="knowledgeStore.uploading" @click="dialogVisible = true">
        Upload Document
      </el-button>
    </div>

    <el-alert
      v-if="knowledgeStore.uploadStep"
      :title="knowledgeStore.uploadStep"
      type="info"
      show-icon
      :closable="false"
      class="upload-stage"
    />

    <el-table v-loading="knowledgeStore.loading" :data="knowledgeStore.documents" class="document-table">
      <el-table-column prop="fileName" label="File name" min-width="220" />
      <el-table-column prop="tags" label="Tags" min-width="160" />
      <el-table-column prop="createdTime" label="Uploaded at" min-width="180" />
      <el-table-column prop="chunkCount" label="Chunks" width="110" />
      <el-table-column label="Embeddings" width="130">
        <template #default="{ row }">{{ row.chunkCount }}</template>
      </el-table-column>
      <el-table-column label="Status" width="110">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : row.status === 2 ? 'danger' : 'warning'">
            {{ statusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="Actions" width="160" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openChunks(row)">View</el-button>
          <el-button link type="danger" @click="confirmDelete(row)">Delete</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="Upload knowledge document" width="520px">
      <el-form label-position="top">
        <el-form-item label="Tags">
          <el-input v-model="tags" placeholder="refund,sop,payment" />
        </el-form-item>
        <el-upload
          drag
          :auto-upload="false"
          :limit="1"
          :on-change="handleFileChange"
          :on-remove="handleFileRemove"
          accept=".pdf,.docx,.md,.markdown,.txt"
        >
          <el-icon class="upload-icon"><UploadFilled /></el-icon>
          <div class="el-upload__text">Drop a file here or click to select</div>
          <template #tip>
            <div class="el-upload__tip">Supports PDF, DOCX, Markdown, and TXT</div>
          </template>
        </el-upload>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" :loading="knowledgeStore.uploading" :disabled="!selectedFile" @click="submitUpload">
          Upload
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="chunkDialogVisible" title="Document chunks" width="760px">
      <el-scrollbar height="520px">
        <div v-for="chunk in knowledgeStore.chunks" :key="chunk.id" class="chunk-card">
          <div class="chunk-meta">Chunk {{ chunk.chunkIndex }} / Token {{ chunk.tokenEstimate }}</div>
          <pre>{{ chunk.content }}</pre>
        </div>
      </el-scrollbar>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus/es/components/message/index'
import { ElMessageBox } from 'element-plus/es/components/message-box/index'
import type { UploadFile } from 'element-plus/es/components/upload/index'
import { UploadFilled } from '@element-plus/icons-vue'
import { useKnowledgeStore } from '@/stores/knowledge'
import { useSpaceStore } from '@/stores/space'
import type { KnowledgeDocument } from '@/api/knowledge'

const knowledgeStore = useKnowledgeStore()
const spaceStore = useSpaceStore()
const dialogVisible = ref(false)
const chunkDialogVisible = ref(false)
const selectedFile = ref<File | null>(null)
const tags = ref('refund,sop,payment')

onMounted(() => {
  knowledgeStore.loadDocuments().catch(() => ElMessage.error('Failed to load knowledge documents'))
})

watch(
  () => spaceStore.currentSpaceId,
  () => {
    knowledgeStore.loadDocuments().catch(() => ElMessage.error('Failed to load knowledge documents'))
  }
)

function handleFileChange(uploadFile: UploadFile) {
  selectedFile.value = uploadFile.raw || null
}

function handleFileRemove() {
  selectedFile.value = null
}

async function submitUpload() {
  if (!selectedFile.value) {
    return
  }
  await knowledgeStore.uploadDocument(selectedFile.value, tags.value)
  ElMessage.success('Upload completed')
  dialogVisible.value = false
  selectedFile.value = null
}

async function openChunks(document: KnowledgeDocument) {
  await knowledgeStore.loadChunks(document.id)
  chunkDialogVisible.value = true
}

async function confirmDelete(document: KnowledgeDocument) {
  await ElMessageBox.confirm(`Delete ${document.fileName}?`, 'Delete document', {
    type: 'warning',
    confirmButtonText: 'Delete',
    cancelButtonText: 'Cancel'
  })
  await knowledgeStore.deleteDocument(document.id)
  ElMessage.success('Deleted')
}

function statusText(status: number) {
  if (status === 1) {
    return 'Completed'
  }
  if (status === 2) {
    return 'Failed'
  }
  return 'Processing'
}
</script>

<style scoped>
.knowledge-page {
  min-height: calc(100vh - 112px);
  padding: 24px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #ffffff;
}

.knowledge-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.knowledge-toolbar h2 {
  margin: 0;
  font-size: 18px;
}

.knowledge-toolbar p {
  margin: 6px 0 0;
  color: #6b7280;
  font-size: 13px;
}

.upload-stage {
  margin-bottom: 14px;
}

.document-table {
  width: 100%;
}

.upload-icon {
  color: #6b7280;
  font-size: 36px;
}

.chunk-card {
  margin-bottom: 12px;
  padding: 12px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #f9fafb;
}

.chunk-meta {
  margin-bottom: 8px;
  color: #6b7280;
  font-size: 12px;
}

.chunk-card pre {
  margin: 0;
  white-space: pre-wrap;
  word-break: break-word;
  font-family: "JetBrains Mono", Consolas, monospace;
  font-size: 13px;
  line-height: 1.6;
}
</style>
