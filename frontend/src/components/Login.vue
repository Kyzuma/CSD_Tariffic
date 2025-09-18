<template>
  <div class="relative w-full min-h-screen overflow-hidden bg-background text-slate-900 flex items-center justify-center p-6">
    <div
      class="relative w-full max-w-7xl h-[100svh] md:h-[900px] lg:h-[1000px] overflow-hidden rounded-2xl shadow-2xl border border-header/40 bg-white">

      <!-- ===== SLIDING LAYOUT ===== -->
      <div
        class="flex absolute top-0 left-0 w-[200%] h-full transition-transform duration-700 ease-in-out"
        :class="isSignup ? '-translate-x-1/2' : 'translate-x-0'"
        aria-live="polite">

        <!-- ===== Login ===== -->
        <section class="w-1/2 h-full flex items-center justify-center p-8 md:p-16 bg-header/20">
          <div class="w-full max-w-xl space-y-10">
            <h1 class="text-5xl font-extrabold text-[#bb67ff]">Tarriffic</h1>

            <form @submit.prevent="onLogin" class="space-y-6">
              <div>
                <label class="block text-lg mb-1" for="login-email">Email</label>
                <input
                  id="login-email"
                  v-model="login.email"
                  type="email"
                  class="w-full rounded-xl bg-white border border-header p-4 text-lg focus:ring-2 focus:ring-[#bb67ff] focus:outline-none"
                  required />
              </div>

              <div>
                <label class="block text-lg mb-1" for="login-pass">Password</label>
                <input
                  id="login-pass"
                  v-model="login.password"
                  type="password"
                  class="w-full rounded-xl bg-white border border-header p-4 text-lg focus:ring-2 focus:ring-[#bb67ff] focus:outline-none"
                  required />
              </div>

              <div class="flex items-center justify-between text-base">
                <label class="inline-flex items-center gap-2">
                  <input type="checkbox" v-model="login.remember" class="accent-[#bb67ff]" />
                  Remember me
                </label>
                <a href="#" class="text-[#bb67ff] hover:underline">Forgot password?</a>
              </div>

              <button
                type="submit"
                class="w-full bg-[#5aa9e6] hover:opacity-90 text-white font-semibold py-3 rounded-xl text-lg focus:outline-none focus:ring-2 focus:ring-[#bb67ff]">
                Log in
              </button>
            </form>

            <p class="text-slate-600 text-lg">
              Don’t have an account?
              <button type="button" @click="toggle(true)" class="text-[#bb67ff] hover:underline">Sign up here</button>
            </p>
          </div>
        </section>

        <!-- ===== Signup (LONG + SCROLLABLE) ===== -->
        <section class="w-1/2 h-full flex justify-center p-8 md:p-16 bg-header/20">
          <div class="w-full max-w-2xl space-y-8 overflow-y-auto pr-2 md:pr-4">
            <h1 class="text-5xl font-extrabold text-[#bb67ff] sticky top-0 bg-header/20/80 backdrop-blur-sm py-2">Sign up</h1>

            <form @submit.prevent="onSignup" class="space-y-6 pb-10">
              <!-- Names -->
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div>
                  <label class="block text-lg mb-1" for="su-first">First name</label>
                  <input
                    id="su-first"
                    v-model="signup.first"
                    type="text"
                    class="w-full rounded-xl bg-white border border-header p-4 text-lg focus:ring-2 focus:ring-[#bb67ff] focus:outline-none"
                    required />
                </div>
                <div>
                  <label class="block text-lg mb-1" for="su-last">Last name</label>
                  <input
                    id="su-last"
                    v-model="signup.last"
                    type="text"
                    class="w-full rounded-xl bg-white border border-header p-4 text-lg focus:ring-2 focus:ring-[#bb67ff] focus:outline-none"
                    required />
                </div>
              </div>

              <!-- Account -->
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div>
                  <label class="block text-lg mb-1" for="su-email">Email</label>
                  <input
                    id="su-email"
                    v-model="signup.email"
                    type="email"
                    class="w-full rounded-xl bg-white border border-header p-4 text-lg focus:ring-2 focus:ring-[#bb67ff] focus:outline-none"
                    required />
                </div>
                <div>
                  <label class="block text-lg mb-1" for="su-username">Username <span class="text-slate-400">(optional)</span></label>
                  <input
                    id="su-username"
                    v-model="signup.username"
                    type="text"
                    class="w-full rounded-xl bg-white border border-header p-4 text-lg focus:ring-2 focus:ring-[#bb67ff] focus:outline-none"
                    placeholder="e.g. ocean" />
                </div>
              </div>

              <!-- Passwords -->
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div>
                  <label class="block text-lg mb-1" for="su-pass">Password</label>
                  <input
                    id="su-pass"
                    v-model="signup.password"
                    type="password"
                    class="w-full rounded-xl bg-white border border-header p-4 text-lg focus:ring-2 focus:ring-[#bb67ff] focus:outline-none"
                    required />
                  <!-- password strength -->
                  <div class="mt-2">
                    <div class="h-2 w-full rounded bg-slate-200 overflow-hidden">
                      <div
                        class="h-2"
                        :class="pwdBarClass"
                        :style="{ width: `${pwdScore * 25}%` }"></div>
                    </div>
                    <p class="text-sm mt-1 text-slate-600">Strength: {{ pwdLabel }}</p>
                  </div>
                </div>

                <div>
                  <label class="block text-lg mb-1" for="su-confirm">Confirm Password</label>
                  <input
                    id="su-confirm"
                    v-model="signup.confirm"
                    type="password"
                    class="w-full rounded-xl bg-white border border-header p-4 text-lg focus:ring-2 focus:ring-[#bb67ff] focus:outline-none"
                    required />
                  <p v-if="signup.confirm && signup.confirm !== signup.password" class="text-sm text-red-600 mt-2">
                    Passwords do not match
                  </p>
                </div>
              </div>

              <!-- Profile / Org -->
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div>
                  <label class="block text-lg mb-1" for="su-phone">Phone <span class="text-slate-400">(optional)</span></label>
                  <input
                    id="su-phone"
                    v-model="signup.phone"
                    type="tel"
                    class="w-full rounded-xl bg-white border border-header p-4 text-lg focus:ring-2 focus:ring-[#bb67ff] focus:outline-none"
                    placeholder="+65 9123 4567" />
                </div>

                <div>
                  <label class="block text-lg mb-1" for="su-country">Country/Region</label>
                  <select
                    id="su-country"
                    v-model="signup.country"
                    class="w-full rounded-xl bg-white border border-header p-4 text-lg focus:ring-2 focus:ring-[#bb67ff] focus:outline-none"
                    required>
                    <option value="" disabled>Select country</option>
                    <option>Singapore</option>
                    <option>Malaysia</option>
                    <option>Indonesia</option>
                    <option>Thailand</option>
                    <option>Philippines</option>
                    <option>Vietnam</option>
                    <option>Other</option>
                  </select>
                </div>
              </div>

              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div>
                  <label class="block text-lg mb-1" for="su-company">Company / School</label>
                  <input
                    id="su-company"
                    v-model="signup.company"
                    type="text"
                    class="w-full rounded-xl bg-white border border-header p-4 text-lg focus:ring-2 focus:ring-[#bb67ff] focus:outline-none"
                    required />
                </div>

                <div>
                  <label class="block text-lg mb-1" for="su-role">Role</label>
                  <input
                    id="su-role"
                    v-model="signup.role"
                    type="text"
                    class="w-full rounded-xl bg-white border border-header p-4 text-lg focus:ring-2 focus:ring-[#bb67ff] focus:outline-none"
                    placeholder="e.g. Student, Analyst, Ops" required />
                </div>
              </div>

              <div>
                <label class="block text-lg mb-1" for="su-org">Organization Type</label>
                <select
                  id="su-org"
                  v-model="signup.orgType"
                  class="w-full rounded-xl bg-white border border-header p-4 text-lg focus:ring-2 focus:ring-[#bb67ff] focus:outline-none"
                  required>
                  <option value="" disabled>Select type</option>
                  <option>Startup / SME</option>
                  <option>Enterprise</option>
                  <option>Government</option>
                  <option>Education</option>
                  <option>Non-profit</option>
                  <option>Individual</option>
                </select>
              </div>

              <!-- Terms / Marketing -->
              <div class="space-y-3">
                <label class="flex items-start gap-3 text-base">
                  <input type="checkbox" v-model="signup.terms" class="mt-1 accent-[#bb67ff]" />
                  <span>
                    I agree to the
                    <a href="#" class="text-[#bb67ff] hover:underline">Terms of Service</a>
                    and
                    <a href="#" class="text-[#bb67ff] hover:underline">Privacy Policy</a>.
                  </span>
                </label>

                <label class="flex items-start gap-3 text-base">
                  <input type="checkbox" v-model="signup.marketing" class="mt-1 accent-[#bb67ff]" />
                  <span>Send me product updates and tips (optional).</span>
                </label>
              </div>

              <button
                type="submit"
                :disabled="!canSubmit"
                class="w-full bg-[#5aa9e6] disabled:opacity-40 disabled:cursor-not-allowed hover:opacity-90 text-white font-semibold py-3 rounded-xl text-lg focus:outline-none focus:ring-2 focus:ring-[#bb67ff]">
                Create account
              </button>
            </form>

            <p class="text-slate-600 text-lg pb-4">
              Already have an account?
              <button type="button" @click="toggle(false)" class="text-[#bb67ff] hover:underline">Log in here</button>
            </p>
          </div>
        </section>

      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'

const isSignup = ref(false)

const login = reactive({
  email: '',
  password: '',
  remember: false,
})

const signup = reactive({
  first: '',
  last: '',
  email: '',
  username: '',
  password: '',
  confirm: '',
  phone: '',
  country: '',
  company: '',
  role: '',
  orgType: '',
  terms: false,
  marketing: true,
})

function toggle(toSignup) {
  isSignup.value = toSignup
}

// Simple password strength scoring: 0..4 => 0..100%
const pwdScore = computed(() => {
  const p = signup.password || ''
  let s = 0
  if (p.length >= 8) s++
  if (/[A-Z]/.test(p)) s++
  if (/[a-z]/.test(p) && /\d/.test(p)) s++
  if (/[^A-Za-z0-9]/.test(p)) s++
  return s
})

const pwdLabel = computed(() => ['Very weak', 'Weak', 'Okay', 'Strong', 'Very strong'][pwdScore.value] || 'Very weak')
const pwdBarClass = computed(() => {
  // Tailwind classes for bar color by score
  return [
    'bg-red-500',
    'bg-orange-500',
    'bg-yellow-500',
    'bg-lime-500',
    'bg-green-500',
  ][pwdScore.value] || 'bg-red-500'
})

const canSubmit = computed(() => {
  const requiredFilled =
    signup.first && signup.last && signup.email && signup.password && signup.confirm &&
    signup.country && signup.company && signup.role && signup.orgType && signup.terms
  const match = signup.password === signup.confirm
  return Boolean(requiredFilled && match)
})

function onLogin() {
  console.log('Login', { ...login })
}

function onSignup() {
  if (!canSubmit.value) return
  console.log('Signup', { ...signup })
  isSignup.value = false
}

onMounted(() => {
  if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
    document.documentElement.classList.add('motion-reduce')
  }
})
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
