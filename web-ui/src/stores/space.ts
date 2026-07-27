import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { listKnowledgeSpacesApi, type KnowledgeSpace } from '@/api/knowledge'

const CURRENT_SPACE_KEY = 'aea_current_space_id'

const DEFAULT_SPACE: KnowledgeSpace = {
  id: '1',
  spaceName: '默认知识库',
  description: '系统默认知识空间',
  status: 1,
  createdTime: '',
  updatedTime: ''
}

export const useSpaceStore = defineStore('space', () => {
  const spaces = ref<KnowledgeSpace[]>([])
  const currentSpaceId = ref(localStorage.getItem(CURRENT_SPACE_KEY) || DEFAULT_SPACE.id)
  const loading = ref(false)

  const currentSpace = computed(() => {
    return spaces.value.find((space) => space.id === currentSpaceId.value) || DEFAULT_SPACE
  })

  async function loadSpaces() {
    loading.value = true
    try {
      const result = await listKnowledgeSpacesApi()
      spaces.value = result.data.length ? result.data : [DEFAULT_SPACE]
      if (!spaces.value.some((space) => space.id === currentSpaceId.value)) {
        currentSpaceId.value = spaces.value[0].id
      }
      persistCurrentSpace()
    } catch {
      spaces.value = [DEFAULT_SPACE]
      currentSpaceId.value = DEFAULT_SPACE.id
      persistCurrentSpace()
    } finally {
      loading.value = false
    }
  }

  function selectSpace(spaceId: string) {
    currentSpaceId.value = spaceId
    persistCurrentSpace()
  }

  function persistCurrentSpace() {
    localStorage.setItem(CURRENT_SPACE_KEY, currentSpaceId.value)
  }

  return {
    spaces,
    currentSpaceId,
    currentSpace,
    loading,
    loadSpaces,
    selectSpace
  }
})
