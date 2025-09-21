<template>
  <div class="min-h-screen bg-background flex">
    <!-- Sidebar -->
    <Sidebar ref="sidebarRef" />

    <!-- Main area -->
    <div class="flex-1 flex min-w-0 flex-col">
      <TopBar
        profile-name="Jane Doe" 
        profile-role="Administrator"
        @toggle-sidebar="onToggleSidebar"
        @open-profile="onOpenProfile"
      />

      <main class="p-4">
        <RouterView />
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import Sidebar from '@/components/Sidebar.vue'
import TopBar from '@/components/TopBar.vue'

const sidebarRef = ref(null)

const onToggleSidebar = () => {
  // calls the method you exposed in Sidebar.vue
  sidebarRef.value?.toggleSidebar()
}

const onOpenProfile = () => {
  // open a menu / modal — left as an exercise
  // e.g. show a dropdown with settings/logout
  // console.log('open profile menu')
}


</script>
