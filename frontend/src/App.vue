<template>
  <!-- If auth layout: render the page alone -->
  <div v-if="isAuthLayout" class="min-h-screen">
    <RouterView />
  </div>

  <!-- Else: render your full shell -->
  <div v-else class="min-h-screen bg-background flex">
    <Sidebar ref="sidebarRef" />
    <div class="flex-1 flex min-w-0 flex-col">
      <TopBar
        profile-name="Jane Doe"
        profile-role="Administrator"
        @toggle-sidebar="onToggleSidebar"
        @open-profile="onOpenProfile"
      />
      <main class="flex-1 flex flex-col min-h-0">
        <RouterView />
        <ChatbotPopup />
        <!-- ✅ always visible inside shell -->
      </main>
    </div>
    <div id="snackbar"></div>
  </div>
</template>

<script setup>
import { ref, provide, computed } from "vue";
import { useRoute, RouterView } from "vue-router";
import Sidebar from "@/components/Sidebar.vue";
import TopBar from "@/components/TopBar.vue";
import ChatbotPopup from "./components/AskJamie.vue";
import { showMessage } from "@/lib/snackbar";

const route = useRoute();
const sidebarRef = ref(null);
provide("showMessage", showMessage);

const isAuthLayout = computed(() => route.meta.layout === "auth");

const onToggleSidebar = () => {
  sidebarRef.value?.toggleSidebar();
};
const onOpenProfile = () => {};
</script>
