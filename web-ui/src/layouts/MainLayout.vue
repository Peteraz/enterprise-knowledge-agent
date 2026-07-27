<template>
  <el-container class="shell">
    <el-aside class="sidebar" width="232px">
      <div class="brand">
        <div class="brand-mark">AI</div>
        <div>
          <div class="brand-name">AI Knowledge</div>
          <div class="brand-subtitle">Hub</div>
        </div>
      </div>

      <el-menu router :default-active="route.path" class="nav">
        <el-menu-item index="/chat">
          <el-icon><ChatRound /></el-icon>
          <span>Chat</span>
        </el-menu-item>
        <el-menu-item index="/knowledge">
          <el-icon><FolderOpened /></el-icon>
          <span>Knowledge</span>
        </el-menu-item>
        <el-menu-item index="/history">
          <el-icon><Clock /></el-icon>
          <span>History</span>
        </el-menu-item>
        <el-menu-item index="/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>Dashboard</span>
        </el-menu-item>
        <el-menu-item index="/settings">
          <el-icon><Setting /></el-icon>
          <span>Settings</span>
        </el-menu-item>
      </el-menu>

      <div class="user-panel">
        <div class="user-meta">
          <div class="avatar">{{ initials }}</div>
          <div class="user-text">
            <div class="user-name">{{ authStore.user?.displayName || authStore.user?.username || 'User' }}</div>
            <div class="user-role">{{ authStore.user?.roleCodes?.[0] || 'Enterprise User' }}</div>
          </div>
        </div>
        <el-button text size="small" @click="handleLogout">Logout</el-button>
      </div>
    </el-aside>

    <el-container>
      <el-header class="topbar">
        <div>
          <div class="page-title">{{ pageTitle }}</div>
          <div class="page-subtitle">Enterprise knowledge base, RAG search, tool calling, and AI Q&A workspace</div>
        </div>
        <div class="space-switcher">
          <span class="space-label">知识空间</span>
          <el-select
            v-model="selectedSpaceId"
            size="small"
            :loading="spaceStore.loading"
            class="space-select"
            @change="handleSpaceChange"
          >
            <el-option
              v-for="space in spaceStore.spaces"
              :key="space.id"
              :label="space.spaceName"
              :value="space.id"
            />
          </el-select>
        </div>
      </el-header>
      <el-main class="workspace">
        <RouterView />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ChatRound, Clock, DataAnalysis, FolderOpened, Setting } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import { useSpaceStore } from '@/stores/space'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const spaceStore = useSpaceStore()

const titles: Record<string, string> = {
  '/chat': 'Chat',
  '/knowledge': 'Knowledge',
  '/history': 'History',
  '/dashboard': 'Dashboard',
  '/settings': 'Settings'
}

const pageTitle = computed(() => titles[route.path] || 'Workspace')
const initials = computed(() => {
  const name = authStore.user?.displayName || authStore.user?.username || 'U'
  return name.slice(0, 2).toUpperCase()
})
const selectedSpaceId = computed({
  get: () => spaceStore.currentSpaceId,
  set: (value: string) => spaceStore.selectSpace(value)
})

onMounted(() => {
  authStore.loadProfile().catch(() => authStore.logout())
  spaceStore.loadSpaces()
})

function handleLogout() {
  authStore.logout()
  router.push({ name: 'login' })
}

function handleSpaceChange(value: string) {
  spaceStore.selectSpace(value)
}
</script>
