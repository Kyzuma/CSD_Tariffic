<template>
  <div class="min-h-screen bg-background text-slate-900 flex items-center justify-center p-6">
    <div class="w-full max-w-md space-y-8">
      <div class="text-center">
        <h1 class="text-5xl font-extrabold text-[#bb67ff] mb-2">Tarriffic</h1>
        <p class="text-slate-600 text-lg">Welcome to the TARIFF system</p>
        <p class="text-slate-500 text-sm mt-2">Secure authentication powered by AWS Cognito</p>
      </div>

      <div class="space-y-4">
        <button
          @click="login"
          class="w-full bg-[#5aa9e6] hover:opacity-90 text-white font-semibold py-3 rounded-xl text-lg focus:outline-none focus:ring-2 focus:ring-[#bb67ff] transition-all duration-200">
          <svg class="w-5 h-5 inline mr-2" fill="currentColor" viewBox="0 0 20 20">
            <path fill-rule="evenodd" d="M3 3a1 1 0 011 1v12a1 1 0 11-2 0V4a1 1 0 011-1zm7.707 3.293a1 1 0 010 1.414L9.414 9H17a1 1 0 110 2H9.414l1.293 1.293a1 1 0 01-1.414 1.414l-3-3a1 1 0 010-1.414l3-3a1 1 0 011.414 0z" clip-rule="evenodd"></path>
          </svg>
          Log in with Cognito
        </button>

        <button
          @click="signup"
          class="w-full bg-[#bb67ff] hover:opacity-90 text-white font-semibold py-3 rounded-xl text-lg focus:outline-none focus:ring-2 focus:ring-[#5aa9e6] transition-all duration-200">
          <svg class="w-5 h-5 inline mr-2" fill="currentColor" viewBox="0 0 20 20">
            <path fill-rule="evenodd" d="M10 3a1 1 0 011 1v5h5a1 1 0 110 2h-5v5a1 1 0 11-2 0v-5H4a1 1 0 110-2h5V4a1 1 0 011-1z" clip-rule="evenodd"></path>
          </svg>
          Sign up with Cognito
        </button>
      </div>

      <div class="text-center text-sm text-slate-500 space-y-2">
        <p>🔒 Enterprise-grade security</p>
        <p>🚀 Seamless user experience</p>
        <p>⚡ Fast and reliable authentication</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import AuthService from '@/services/AuthService'

function login() {
  AuthService.redirectToLogin()
}

function signup() {
  AuthService.redirectToSignup()
}
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease-out;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
