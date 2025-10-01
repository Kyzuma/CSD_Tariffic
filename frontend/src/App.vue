<template>
  <div class="min-h-screen bg-background flex">
    <Sidebar ref="sidebarRef" />
    <div class="flex-1 flex min-w-0 flex-col">
      <TopBar profile-name="Jane Doe" profile-role="Administrator" @toggle-sidebar="onToggleSidebar"
        @open-profile="onOpenProfile" />
      <main class="p-4">
        <RouterView />
        <ChatbotPopup />  <!-- ✅ always visible -->
      </main>
    </div>
  </div>
  <!-- Snackbar container -->
  <div id="snackbar"></div>
</template>

<script setup>
import { ref, provide } from 'vue'
import Sidebar from '@/components/Sidebar.vue'
import TopBar from '@/components/TopBar.vue'
import { showMessage } from '@/lib/snackbar'
import ChatbotPopup from './components/AskJamie.vue';

const sidebarRef = ref(null)

// provide globally
provide('showMessage', showMessage)

const onToggleSidebar = () => {
  sidebarRef.value?.toggleSidebar()
}
const onOpenProfile = () => { }
</script>
