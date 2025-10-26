<template>
  <!-- If auth layout: render the page alone -->
  <div v-if="isAuthLayout" class="min-h-screen">
    <RouterView />
  </div>

  <!-- Else: render your full shell -->
  <div v-else class="min-h-screen bg-background flex">
    <!-- Sidebar -->
    <Sidebar ref="sidebarRef" @close-mobile="closeMobileMenu" />

    <!-- Main content wrapper -->
    <div class="flex-1 flex flex-col min-w-0">
      <TopBar
        profile-name="Jane Doe"
        profile-role="Administrator"
        @toggle-sidebar="onToggleSidebar"
        @open-profile="onOpenProfile"
      />
      <main class="flex-1 p-4 lg:p-6 overflow-y-auto">
        <RouterView />
        <ChatbotPopup />
        <ToastTariff />
      </main>
    </div>
    <div id="snackbar"></div>
  </div>
</template>

<script setup>
import { ref, provide, computed, onMounted } from "vue";
import { useRoute, RouterView } from "vue-router";
import Sidebar from "@/components/Sidebar.vue";
import TopBar from "@/components/TopBar.vue";
import ChatbotPopup from "./components/AskJamie.vue";
import ToastTariff from "./components/ToastTariff.vue";
import { showMessage } from "@/lib/snackbar";
import { setNotificationCallback } from "@/lib/websocketService";
import { $toast } from "./components/ToastTariff.vue";

const route = useRoute();
const sidebarRef = ref(null);

provide("showMessage", showMessage);

const isAuthLayout = computed(() => route.meta.layout === "auth");

const handleTariffNotification = (notificationMessage) => {
  console.log('[App] Global notification received:', notificationMessage);
  // Show notification using ToastTariff
  $toast(notificationMessage, 5000);
};

onMounted(() => {
  setNotificationCallback(handleTariffNotification);
});

const onToggleSidebar = () => {
  sidebarRef.value?.toggleSidebar();
};

const closeMobileMenu = () => {
  // Called when mobile sidebar needs to close
};

const onOpenProfile = () => {};
</script>
