<template>
  <div
    class="min-h-screen bg-background text-slate-900 flex items-center justify-center p-6"
  >
    <div class="text-center">
      <div
        class="animate-spin rounded-full h-12 w-12 border-b-2 border-[#bb67ff] mx-auto mb-4"
      ></div>
      <h2 class="text-xl font-semibold text-slate-800 mb-2">
        Completing authentication...
      </h2>
      <p class="text-slate-600">Please wait while we verify your credentials</p>
    </div>
  </div>
</template>

<script setup>
import { onMounted } from "vue";
import AuthService from "@/services/AuthService";

onMounted(() => {
  AuthService.handleCallback();
});
</script>
