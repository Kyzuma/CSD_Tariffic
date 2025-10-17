<template>
  <!-- If auth layout: render the page alone -->
  <div v-if="isAuthLayout" class="min-h-screen">
    <RouterView v-slot="{ Component }">
      <transition name="slide-vertical" mode="out-in">
        <component :is="Component" :key="route.path" />
      </transition>
    </RouterView>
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
      <main>
        <RouterView v-slot="{ Component }">
          <transition name="slide-vertical" mode="out-in">
            <component :is="Component" :key="route.path" />
          </transition>
        </RouterView>
        <ChatbotPopup />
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

<style>
/* Leaving animation - page drops down */
.slide-vertical-leave-active {
  transition:
    transform 0.5s ease-in,
    opacity 0.3s ease-in;
}

.slide-vertical-leave-to {
  transform: translateY(100vh);
  opacity: 0;
}

/* Entering animation - page rises up */
.slide-vertical-enter-active {
  transition:
    transform 0.5s ease-out 0.1s,
    opacity 0.3s ease-out 0.1s;
}

.slide-vertical-enter-from {
  transform: translateY(100vh);
  opacity: 0;
}

.slide-vertical-enter-to {
  transform: translateY(0);
  opacity: 1;
}
</style>
