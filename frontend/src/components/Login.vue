<template>
  <div class="min-h-screen grid place-items-center bg-slate-50 p-4">
    <div class="w-full max-w-md">
      <!-- Teddy header -->
      <div
        class="w-full h-64 bg-gradient-to-br from-blue-50 to-purple-100 rounded-t-2xl flex items-center justify-center"
      >
        <div class="w-full h-full">
          <canvas ref="riveCanvas" class="w-full h-full block"></canvas>
        </div>
      </div>

      <!-- Forms -->
      <div class="bg-white rounded-b-2xl shadow-lg overflow-hidden">
        <!-- Header with back button -->
        <div class="flex items-center border-b border-gray-100 px-6 py-4">
          <button
            type="button"
            class="flex items-center gap-2 px-3 py-2 text-sm font-medium text-gray-600 hover:text-blue-600 hover:bg-blue-50 rounded-lg transition-all duration-200 group -ml-2"
            aria-label="Go back"
            @click="handleClose"
          >
            <svg
              xmlns="http://www.w3.org/2000/svg"
              class="h-4 w-4 group-hover:-translate-x-1 transition-transform duration-200"
              fill="none"
              viewBox="0 0 24 24"
              stroke="currentColor"
              stroke-width="2"
            >
              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                d="M10 19l-7-7m0 0l7-7m-7 7h18"
              />
            </svg>
            <span class="hidden sm:inline">Back</span>
          </button>
        </div>

        <div class="p-8">
          <!-- Login -->
          <div
            v-if="currentForm === 'login'"
            class="transition-all duration-500"
            :class="
              currentForm === 'login'
                ? 'opacity-100 translate-x-0'
                : 'opacity-0 translate-x-8 absolute inset-0 pointer-events-none'
            "
          >
            <h1 class="text-3xl font-bold mb-2 text-slate-800">Welcome back</h1>
            <p class="text-slate-600 mb-8">Sign in to your account</p>

            <form class="space-y-5" @submit.prevent="onLogin">
              <div>
                <label class="block text-sm font-medium text-slate-700 mb-2"
                  >Email</label
                >
                <input
                  ref="loginEmailRef"
                  v-model="loginEmail"
                  type="email"
                  class="w-full rounded-lg border border-slate-300 px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  placeholder="you@example.com"
                  required
                  @focus="onLoginEmailFocus"
                  @blur="onLoginEmailBlur"
                  @input="onLoginEmailInput"
                />
              </div>

              <div>
                <label class="block text-sm font-medium text-slate-700 mb-2"
                  >Password</label
                >
                <div class="relative">
                  <input
                    v-model="loginPassword"
                    :type="showLoginPwd ? 'text' : 'password'"
                    class="w-full rounded-lg border border-slate-300 px-4 py-3 pr-11 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    placeholder="••••••••"
                    required
                    @focus="onPasswordFocus"
                    @blur="onPasswordBlur"
                  />
                  <button
                    type="button"
                    class="absolute right-3 top-1/2 -translate-y-1/2 p-1 text-slate-500 hover:text-slate-700"
                    aria-label="Toggle password visibility"
                    @click="showLoginPwd = !showLoginPwd"
                  >
                    <!-- eye -->
                    <svg
                      v-if="!showLoginPwd"
                      xmlns="http://www.w3.org/2000/svg"
                      class="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      stroke-width="1.5"
                    >
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M2.036 12.322a1.012 1.012 0 010-.644C3.423 7.51 7.36 5 12 5c4.64 0 8.577 2.51 9.964 6.678.07.207.07.435 0 .644C20.577 16.49 16.64 19 12 19c-4.64 0-8.577-2.51-9.964-6.678z"
                      />
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"
                      />
                    </svg>
                    <!-- eye-off -->
                    <svg
                      v-else
                      xmlns="http://www.w3.org/2000/svg"
                      class="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      stroke-width="1.5"
                    >
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M3 3l18 18M10.584 10.587A3 3 0 0013.414 13.41M9.88 4.64A9.53 9.53 0 0112 4.5c4.64 0 8.577 2.51 9.964 6.678.07.207.07.435 0 .644a11.79 11.79 0 01-3.052 4.44M6.62 6.62C4.9 7.66 3.57 9.14 2.036 11.678a1.01 1.01 0 000 .644A11.79 11.79 0 005.55 16.76M9.88 19.36A9.53 9.53 0 0012 19.5c.996 0 1.958-.124 2.87-.358"
                      />
                    </svg>
                  </button>
                </div>
              </div>

              <div class="flex items-center justify-between text-sm">
                <button
                  type="button"
                  class="text-blue-600 hover:text-blue-700 hover:underline"
                  @click="switchToForgot"
                >
                  Forgot password?
                </button>

                <!-- quick jump to code-entry step -->
                <button
                  type="button"
                  class="text-slate-600 hover:text-slate-800 hover:underline"
                  @click="switchToForgotConfirm(true)"
                >
                  Already have a code? Enter it
                </button>
              </div>

              <div
                v-if="loginError"
                class="text-sm text-red-600 bg-red-50 border border-red-200 rounded-lg px-4 py-3"
              >
                {{ loginError }}
              </div>

              <button
                type="submit"
                class="w-full rounded-lg px-4 py-3 text-base font-semibold text-white bg-blue-600 hover:bg-blue-700 transition-colors duration-200"
                :disabled="isLoading"
              >
                {{ loginButtonText }}
              </button>
            </form>

            <div class="mt-8 text-center">
              <button
                class="text-sm text-blue-600 hover:text-blue-700 hover:underline"
                @click="switchToSignup"
              >
                Don't have an account?
                <span class="font-semibold">Sign up</span>
              </button>
            </div>
          </div>

          <!-- Signup -->
          <div
            v-if="currentForm === 'signup'"
            class="transition-all duration-500"
            :class="
              currentForm === 'signup'
                ? 'opacity-100 translate-x-0'
                : 'opacity-0 -translate-x-8 absolute inset-0 pointer-events-none'
            "
          >
            <h1 class="text-3xl font-bold mb-2 text-slate-800">
              Create account
            </h1>
            <p class="text-slate-600 mb-8">Join us today</p>

            <form class="space-y-5" @submit.prevent="onSignup">
              <div class="grid grid-cols-2 gap-4">
                <div>
                  <label class="block text-sm font-medium text-slate-700 mb-2"
                    >First Name</label
                  >
                  <input
                    ref="signupNameRef"
                    v-model="signupFirstName"
                    type="text"
                    class="w-full rounded-lg border border-slate-300 px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    placeholder="John"
                    required
                    @focus="onSignupNameFocus"
                    @blur="onSignupNameBlur"
                    @input="onSignupNameInput"
                  />
                </div>
                <div>
                  <label class="block text-sm font-medium text-slate-700 mb-2"
                    >Last Name</label
                  >
                  <input
                    v-model="signupLastName"
                    type="text"
                    class="w-full rounded-lg border border-slate-300 px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    placeholder="Doe"
                    required
                  />
                </div>
              </div>

              <div>
                <label class="block text-sm font-medium text-slate-700 mb-2"
                  >Email</label
                >
                <input
                  ref="signupEmailRef"
                  v-model="signupEmail"
                  type="email"
                  class="w-full rounded-lg border border-slate-300 px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  placeholder="you@example.com"
                  required
                  @focus="onSignupEmailFocus"
                  @blur="onSignupEmailBlur"
                  @input="onSignupEmailInput"
                />
              </div>

              <div>
                <label class="block text-sm font-medium text-slate-700 mb-2"
                  >Phone Number</label
                >
                <input
                  ref="signupPhoneRef"
                  v-model="signupPhone"
                  type="tel"
                  class="w-full rounded-lg border border-slate-300 px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  placeholder="Full phone number with country code e.g. +6587654321"
                  required
                  @input="onSignupPhoneInput"
                  @focus="onSignupPhoneFocus"
                  @blur="onSignupPhoneBlur"
                />
              </div>

              <div>
                <label class="block text-sm font-medium text-slate-700 mb-2"
                  >Password</label
                >
                <div class="relative">
                  <input
                    v-model="signupPassword"
                    :type="showSignupPwd ? 'text' : 'password'"
                    class="w-full rounded-lg border border-slate-300 px-4 py-3 pr-11 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    placeholder="••••••••"
                    required
                    @focus="onPasswordFocus"
                    @blur="onPasswordBlur"
                  />
                  <button
                    type="button"
                    class="absolute right-3 top-1/2 -translate-y-1/2 p-1 text-slate-500 hover:text-slate-700"
                    aria-label="Toggle password visibility"
                    @click="showSignupPwd = !showSignupPwd"
                  >
                    <svg
                      v-if="!showSignupPwd"
                      xmlns="http://www.w3.org/2000/svg"
                      class="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      stroke-width="1.5"
                    >
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M2.036 12.322a1.012 1.012 0 010-.644C3.423 7.51 7.36 5 12 5c4.64 0 8.577 2.51 9.964 6.678.07.207.07.435 0 .644C20.577 16.49 16.64 19 12 19c-4.64 0-8.577-2.51-9.964-6.678z"
                      />
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"
                      />
                    </svg>
                    <svg
                      v-else
                      xmlns="http://www.w3.org/2000/svg"
                      class="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      stroke-width="1.5"
                    >
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M3 3l18 18M10.584 10.587A3 3 0 0013.414 13.41M9.88 4.64A9.53 9.53 0 0112 4.5c4.64 0 8.577 2.51 9.964 6.678.07.207.07.435 0 .644a11.79 11.79 0 01-3.052 4.44M6.62 6.62C4.9 7.66 3.57 9.14 2.036 11.678a1.01 1.01 0 000 .644A11.79 11.79 0 005.55 16.76M9.88 19.36A9.53 9.53 0 0012 19.5c.996 0 1.958-.124 2.87-.358"
                      />
                    </svg>
                  </button>
                </div>
              </div>

              <div
                v-if="signupError"
                class="text-sm text-red-600 bg-red-50 border border-red-200 rounded-lg px-4 py-3"
              >
                {{ signupError }}
              </div>

              <button
                type="submit"
                class="w-full rounded-lg px-4 py-3 text-base font-semibold text-white bg-blue-600 hover:bg-blue-700 transition-colors duration-200"
                :disabled="isLoading"
              >
                {{ signupButtonText }}
              </button>
            </form>

            <div class="mt-8 text-center">
              <button
                class="text-sm text-blue-600 hover:text-blue-700 hover:underline"
                @click="switchToLogin"
              >
                Already have an account?
                <span class="font-semibold">Sign in</span>
              </button>
            </div>
          </div>

          <!-- Confirm (post-signup) -->
          <div
            v-if="currentForm === 'confirm'"
            class="transition-all duration-500"
            :class="
              currentForm === 'confirm'
                ? 'opacity-100 translate-x-0'
                : 'opacity-0 -translate-x-8 absolute inset-0 pointer-events-none'
            "
          >
            <h1 class="text-3xl font-bold mb-2 text-slate-800">
              Confirm your email
            </h1>
            <p class="text-slate-600 mb-8">
              Enter the code sent to {{ confirmEmail }}
            </p>

            <form class="space-y-5" @submit.prevent="onConfirm">
              <div>
                <label class="block text-sm font-medium text-slate-700 mb-2"
                  >Verification Code</label
                >
                <input
                  ref="confirmCodeRef"
                  v-model="confirmCode"
                  type="text"
                  class="w-full rounded-lg border border-slate-300 px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent text-center text-2xl tracking-widest"
                  placeholder="123456"
                  maxlength="6"
                  required
                  @focus="onConfirmFocus"
                  @blur="onConfirmBlur"
                  @input="onConfirmInput"
                />
              </div>

              <div
                v-if="confirmError"
                class="text-sm text-red-600 bg-red-50 border border-red-200 rounded-lg px-4 py-3"
              >
                {{ confirmError }}
              </div>

              <button
                type="submit"
                class="w-full rounded-lg px-4 py-3 text-base font-semibold text-white bg-blue-600 hover:bg-blue-700 transition-colors duration-200"
                :disabled="isLoading"
              >
                {{ confirmButtonText }}
              </button>
            </form>

            <div class="mt-8 text-center">
              <button
                class="text-sm text-blue-600 hover:text-blue-700 hover:underline"
                @click="switchToLogin"
              >
                Back to login
              </button>
            </div>
          </div>

          <!-- NEW_PASSWORD_REQUIRED after login -->
          <div
            v-if="currentForm === 'newPassword'"
            class="transition-all duration-500"
            :class="
              currentForm === 'newPassword'
                ? 'opacity-100 translate-x-0'
                : 'opacity-0 -translate-x-8 absolute inset-0 pointer-events-none'
            "
          >
            <h1 class="text-3xl font-bold mb-2 text-slate-800">
              Set new password
            </h1>
            <p class="text-slate-600 mb-8">
              Please create a new password for your account
            </p>

            <form class="space-y-5" @submit.prevent="onNewPassword">
              <div>
                <label class="block text-sm font-medium text-slate-700 mb-2"
                  >New Password</label
                >
                <div class="relative">
                  <input
                    v-model="newPassword"
                    :type="showNewPwd ? 'text' : 'password'"
                    class="w-full rounded-lg border border-slate-300 px-4 py-3 pr-11 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    placeholder="••••••••"
                    required
                    @focus="onPasswordFocus"
                    @blur="onPasswordBlur"
                  />
                  <button
                    type="button"
                    class="absolute right-3 top-1/2 -translate-y-1/2 p-1 text-slate-500 hover:text-slate-700"
                    aria-label="Toggle password visibility"
                    @click="showNewPwd = !showNewPwd"
                  >
                    <svg
                      v-if="!showNewPwd"
                      xmlns="http://www.w3.org/2000/svg"
                      class="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      stroke-width="1.5"
                    >
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M2.036 12.322a1.012 1.012 0 010-.644C3.423 7.51 7.36 5 12 5c4.64 0 8.577 2.51 9.964 6.678.07.207.07.435 0 .644C20.577 16.49 16.64 19 12 19c-4.64 0-8.577-2.51-9.964-6.678z"
                      />
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"
                      />
                    </svg>
                    <svg
                      v-else
                      xmlns="http://www.w3.org/2000/svg"
                      class="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      stroke-width="1.5"
                    >
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M3 3l18 18M10.584 10.587A3 3 0 0013.414 13.41M9.88 4.64A9.53 9.53 0 0112 4.5c4.64 0 8.577 2.51 9.964 6.678.07.207.07.435 0 .644a11.79 11.79 0 01-3.052 4.44M6.62 6.62C4.9 7.66 3.57 9.14 2.036 11.678a1.01 1.01 0 000 .644A11.79 11.79 0 005.55 16.76M9.88 19.36A9.53 9.53 0 0012 19.5c.996 0 1.958-.124 2.87-.358"
                      />
                    </svg>
                  </button>
                </div>
              </div>

              <div>
                <label class="block text-sm font-medium text-slate-700 mb-2"
                  >Confirm Password</label
                >
                <div class="relative">
                  <input
                    v-model="confirmNewPassword"
                    :type="showConfirmNewPwd ? 'text' : 'password'"
                    class="w-full rounded-lg border border-slate-300 px-4 py-3 pr-11 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    placeholder="••••••••"
                    required
                    @focus="onPasswordFocus"
                    @blur="onPasswordBlur"
                  />
                  <button
                    type="button"
                    class="absolute right-3 top-1/2 -translate-y-1/2 p-1 text-slate-500 hover:text-slate-700"
                    aria-label="Toggle password visibility"
                    @click="showConfirmNewPwd = !showConfirmNewPwd"
                  >
                    <svg
                      v-if="!showConfirmNewPwd"
                      xmlns="http://www.w3.org/2000/svg"
                      class="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      stroke-width="1.5"
                    >
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M2.036 12.322a1.012 1.012 0 010-.644C3.423 7.51 7.36 5 12 5c4.64 0 8.577 2.51 9.964 6.678.07.207.07.435 0 .644C20.577 16.49 16.64 19 12 19c-4.64 0-8.577-2.51-9.964-6.678z"
                      />
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"
                      />
                    </svg>
                    <svg
                      v-else
                      xmlns="http://www.w3.org/2000/svg"
                      class="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      stroke-width="1.5"
                    >
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M3 3l18 18M10.584 10.587A3 3 0 0013.414 13.41M9.88 4.64A9.53 9.53 0 0112 4.5c4.64 0 8.577 2.51 9.964 6.678.07.207.07.435 0 .644a11.79 11.79 0 01-3.052 4.44M6.62 6.62C4.9 7.66 3.57 9.14 2.036 11.678a1.01 1.01 0 000 .644A11.79 11.79 0 005.55 16.76M9.88 19.36A9.53 9.53 0 0012 19.5c.996 0 1.958-.124 2.87-.358"
                      />
                    </svg>
                  </button>
                </div>
              </div>

              <div
                v-if="newPasswordError"
                class="text-sm text-red-600 bg-red-50 border border-red-200 rounded-lg px-4 py-3"
              >
                {{ newPasswordError }}
              </div>

              <button
                type="submit"
                class="w-full rounded-lg px-4 py-3 text-base font-semibold text-white bg-blue-600 hover:bg-blue-700 transition-colors duration-200"
                :disabled="isLoading"
              >
                {{ newPasswordButtonText }}
              </button>
            </form>
          </div>

          <!-- Forgot (request) -->
          <div
            v-if="currentForm === 'forgot'"
            class="transition-all duration-500"
            :class="
              currentForm === 'forgot'
                ? 'opacity-100 translate-x-0'
                : 'opacity-0 -translate-x-8 absolute inset-0 pointer-events-none'
            "
          >
            <h1 class="text-3xl font-bold mb-2 text-slate-800 ml-12">
              Forgot password
            </h1>
            <p class="text-slate-600 mb-8 ml-12">
              Enter your email and we’ll send you a reset code
            </p>

            <form class="space-y-5" @submit.prevent="onForgot">
              <div>
                <label class="block text-sm font-medium text-slate-700 mb-2"
                  >Email</label
                >
                <input
                  ref="forgotEmailRef"
                  v-model="forgotEmail"
                  type="email"
                  class="w-full rounded-lg border border-slate-300 px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  placeholder="you@example.com"
                  required
                  @focus="onForgotEmailFocus"
                  @blur="onForgotEmailBlur"
                  @input="onForgotEmailInput"
                />
              </div>

              <div
                v-if="forgotError"
                class="text-sm text-red-600 bg-red-50 border border-red-200 rounded-lg px-4 py-3"
              >
                {{ forgotError }}
              </div>

              <button
                type="submit"
                class="w-full rounded-lg px-4 py-3 text-base font-semibold text-white bg-blue-600 hover:bg-blue-700 transition-colors duration-200"
                :disabled="isLoading"
              >
                {{ forgotButtonText }}
              </button>
            </form>

            <div class="mt-6 text-center">
              <button
                class="text-sm text-slate-600 hover:text-slate-800 hover:underline"
                @click="switchToForgotConfirm(true)"
              >
                Already have a code? Enter it
              </button>
            </div>

            <div class="mt-8 text-center">
              <button
                class="text-sm text-blue-600 hover:text-blue-700 hover:underline"
                @click="switchToLogin"
              >
                Back to login
              </button>
            </div>
          </div>

          <!-- Forgot (confirm) -->
          <div
            v-if="currentForm === 'forgotConfirm'"
            class="transition-all duration-500"
            :class="
              currentForm === 'forgotConfirm'
                ? 'opacity-100 translate-x-0'
                : 'opacity-0 -translate-x-8 absolute inset-0 pointer-events-none'
            "
          >
            <h1 class="text-3xl font-bold mb-2 text-slate-800">
              Reset your password
            </h1>
            <p class="text-slate-600 mb-8">
              Enter the verification code sent to
              {{ confirmEmail || "your email" }}
            </p>

            <form class="space-y-5" @submit.prevent="onForgotConfirm">
              <!-- NEW: Email (editable to ensure username is sent) -->
              <div>
                <label class="block text-sm font-medium text-slate-700 mb-2"
                  >Email</label
                >
                <input
                  v-model="confirmEmail"
                  type="email"
                  class="w-full rounded-lg border border-slate-300 px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  placeholder="you@example.com"
                  required
                />
              </div>

              <div>
                <label class="block text-sm font-medium text-slate-700 mb-2"
                  >Verification Code</label
                >
                <input
                  ref="forgotCodeRef"
                  v-model="forgotCode"
                  type="text"
                  class="w-full rounded-lg border border-slate-300 px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent text-center text-2xl tracking-widest"
                  placeholder="123456"
                  maxlength="6"
                  required
                  @focus="onConfirmFocus"
                  @blur="onConfirmBlur"
                  @input="onConfirmInput"
                />
              </div>

              <div>
                <label class="block text-sm font-medium text-slate-700 mb-2"
                  >New Password</label
                >
                <div class="relative">
                  <input
                    v-model="forgotNewPassword"
                    :type="showForgotNewPwd ? 'text' : 'password'"
                    class="w-full rounded-lg border border-slate-300 px-4 py-3 pr-11 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    placeholder="••••••••"
                    required
                    @focus="onPasswordFocus"
                    @blur="onPasswordBlur"
                  />
                  <button
                    type="button"
                    class="absolute right-3 top-1/2 -translate-y-1/2 p-1 text-slate-500 hover:text-slate-700"
                    aria-label="Toggle password visibility"
                    @click="showForgotNewPwd = !showForgotNewPwd"
                  >
                    <svg
                      v-if="!showForgotNewPwd"
                      xmlns="http://www.w3.org/2000/svg"
                      class="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      stroke-width="1.5"
                    >
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M2.036 12.322a1.012 1.012 0 010-.644C3.423 7.51 7.36 5 12 5c4.64 0 8.577 2.51 9.964 6.678.07.207.07.435 0 .644C20.577 16.49 16.64 19 12 19c-4.64 0-8.577-2.51-9.964-6.678z"
                      />
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"
                      />
                    </svg>
                    <svg
                      v-else
                      xmlns="http://www.w3.org/2000/svg"
                      class="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      stroke-width="1.5"
                    >
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M3 3l18 18M10.584 10.587A3 3 0 0013.414 13.41M9.88 4.64A9.53 9.53 0 0112 4.5c4.64 0 8.577 2.51 9.964 6.678.07.207.07.435 0 .644a11.79 11.79 0 01-3.052 4.44M6.62 6.62C4.9 7.66 3.57 9.14 2.036 11.678a1.01 1.01 0 000 .644A11.79 11.79 0 005.55 16.76M9.88 19.36A9.53 9.53 0 0012 19.5c.996 0 1.958-.124 2.87-.358"
                      />
                    </svg>
                  </button>
                </div>
              </div>

              <div>
                <label class="block text-sm font-medium text-slate-700 mb-2"
                  >Confirm Password</label
                >
                <div class="relative">
                  <input
                    v-model="forgotConfirmNewPassword"
                    :type="showForgotConfirmPwd ? 'text' : 'password'"
                    class="w-full rounded-lg border border-slate-300 px-4 py-3 pr-11 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    placeholder="••••••••"
                    required
                    @focus="onPasswordFocus"
                    @blur="onPasswordBlur"
                  />
                  <button
                    type="button"
                    class="absolute right-3 top-1/2 -translate-y-1/2 p-1 text-slate-500 hover:text-slate-700"
                    aria-label="Toggle password visibility"
                    @click="showForgotConfirmPwd = !showForgotConfirmPwd"
                  >
                    <svg
                      v-if="!showForgotConfirmPwd"
                      xmlns="http://www.w3.org/2000/svg"
                      class="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      stroke-width="1.5"
                    >
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M2.036 12.322a1.012 1.012 0 010-.644C3.423 7.51 7.36 5 12 5c4.64 0 8.577 2.51 9.964 6.678.07.207.07.435 0 .644C20.577 16.49 16.64 19 12 19c-4.64 0-8.577-2.51-9.964-6.678z"
                      />
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"
                      />
                    </svg>
                    <svg
                      v-else
                      xmlns="http://www.w3.org/2000/svg"
                      class="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      stroke-width="1.5"
                    >
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M3 3l18 18M10.584 10.587A3 3 0 0013.414 13.41M9.88 4.64A9.53 9.53 0 0112 4.5c.4.64 0 8.577 2.51 9.964 6.678.07.207.07.435 0 .644a11.79 11.79 0 01-3.052 4.44M6.62 6.62C4.9 7.66 3.57 9.14 2.036 11.678a1.01 1.01 0 000 .644A11.79 11.79 0 005.55 16.76M9.88 19.36A9.53 9.53 0 0012 19.5c.996 0 1.958-.124 2.87-.358"
                      />
                    </svg>
                  </button>
                </div>
              </div>

              <div
                v-if="forgotConfirmError"
                class="text-sm text-red-600 bg-red-50 border border-red-200 rounded-lg px-4 py-3"
              >
                {{ forgotConfirmError }}
              </div>

              <button
                type="submit"
                class="w-full rounded-lg px-4 py-3 text-base font-semibold text-white bg-blue-600 hover:bg-blue-700 transition-colors duration-200"
                :disabled="isLoading"
              >
                {{ forgotConfirmButtonText }}
              </button>
            </form>

            <div class="mt-8 text-center">
              <button
                class="text-sm text-blue-600 hover:text-blue-700 hover:underline"
                @click="switchToLogin"
              >
                Back to login
              </button>
            </div>
          </div>
          <!-- /Forgot confirm -->
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from "vue";
import { useRouter } from "vue-router";
import { Rive, Layout, Fit, Alignment } from "@rive-app/canvas";
import mascotUrl from "@/assets/login-teddy.riv?url";
import { http, parseHttpError } from "@/lib/http";
import { API_CONFIG } from "@/config/api";
import { useAuthStore } from "@/stores/auth";

const auth = useAuthStore();

const router = useRouter();
const STATE_MACHINE = "Login Machine";

// Current form: 'login', 'signup', 'confirm', 'newPassword', 'forgot', 'forgotConfirm'
const currentForm = ref("login");
const isLoading = ref(false);

/* ---------- Login ---------- */
const loginEmail = ref("");
const loginPassword = ref("");
const loginButtonText = ref("Sign in");
const loginError = ref("");
const showLoginPwd = ref(false);

/* ---------- Signup ---------- */
const signupFirstName = ref("");
const signupLastName = ref("");
const signupEmail = ref("");
const signupPhone = ref("");
const signupPassword = ref("");
const signupButtonText = ref("Create account");
const signupError = ref("");
const showSignupPwd = ref(false);

/* ---------- Confirmation (post-signup) ---------- */
const confirmEmail = ref("");
const confirmCode = ref("");
const confirmButtonText = ref("Confirm");
const confirmError = ref("");

/* ---------- New password (NEW_PASSWORD_REQUIRED after login) ---------- */
const newPassword = ref("");
const confirmNewPassword = ref("");
const newPasswordButtonText = ref("Set Password");
const newPasswordError = ref("");
const sessionToken = ref("");
const showNewPwd = ref(false);
const showConfirmNewPwd = ref(false);

/* ---------- Forgot password flow ---------- */
const forgotEmail = ref("");
const forgotButtonText = ref("Send reset code");
const forgotError = ref("");

const forgotCode = ref("");
const forgotNewPassword = ref("");
const forgotConfirmNewPassword = ref("");
const forgotConfirmButtonText = ref("Reset password");
const forgotConfirmError = ref("");
const showForgotNewPwd = ref(false);
const showForgotConfirmPwd = ref(false);

/* ---------- Refs for input elements ---------- */
const loginEmailRef = ref(null);
const signupNameRef = ref(null);
const signupEmailRef = ref(null);
const signupPhoneRef = ref(null);
const confirmCodeRef = ref(null);
const forgotEmailRef = ref(null);
const forgotCodeRef = ref(null);

/* ---------- Rive ---------- */
const riveCanvas = ref(null);
let rive;
let resizeObs;
let inputs = null;
let inputLookMultiplier = 0;
let isCheckingInput = null;
let numLookInput = null;
let trigSuccessInput = null;
let trigFailInput = null;
let isHandsUpInput = null;

function fitCanvas(canvas) {
  const dpr = window.devicePixelRatio || 1;
  const { clientWidth, clientHeight } = canvas;
  canvas.width = Math.max(1, Math.floor(clientWidth * dpr));
  canvas.height = Math.max(1, Math.floor(clientHeight * dpr));
  const ctx = canvas.getContext("2d");
  ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
  rive?.resizeDrawingSurfaceToCanvas();
}

function initRive(canvas) {
  rive = new Rive({
    canvas,
    src: mascotUrl,
    autoplay: true,
    layout: new Layout({ fit: Fit.Cover, alignment: Alignment.Center }),
    stateMachines: [STATE_MACHINE],
    onLoad: () => {
      fitCanvas(canvas);
      inputs = rive.stateMachineInputs(STATE_MACHINE);

      isCheckingInput = inputs.find((i) => i.name === "isChecking");
      numLookInput = inputs.find((i) => i.name === "numLook");
      trigSuccessInput = inputs.find((i) => i.name === "trigSuccess");
      trigFailInput = inputs.find((i) => i.name === "trigFail");
      isHandsUpInput = inputs.find((i) => i.name === "isHandsUp");
    },
  });

  resizeObs = new ResizeObserver(() => fitCanvas(canvas));
  resizeObs.observe(canvas);

  canvas._cleanup = () => {
    resizeObs?.disconnect();
  };
}

function calculateInputMultiplier(inputElement) {
  if (inputElement && inputElement.offsetWidth) {
    inputLookMultiplier = inputElement.offsetWidth / 100;
  }
}

const handleClose = () => {
  if (typeof window !== "undefined" && window.history.length > 1) {
    router.back();
    return;
  }
  router.push("/");
};

/* ---------- Email field handlers ---------- */
// Login email
function onLoginEmailFocus() {
  loginError.value = "";
  if (isCheckingInput) isCheckingInput.value = true;
  if (numLookInput && inputLookMultiplier)
    numLookInput.value = loginEmail.value.length * inputLookMultiplier;
  if (!inputLookMultiplier && loginEmailRef.value)
    calculateInputMultiplier(loginEmailRef.value);
}
function onLoginEmailBlur() {
  if (isCheckingInput) isCheckingInput.value = false;
}
function onLoginEmailInput() {
  if (!isCheckingInput?.value && isCheckingInput) isCheckingInput.value = true;
  if (numLookInput)
    numLookInput.value = loginEmail.value.length * inputLookMultiplier;
}

// Signup name
function onSignupNameFocus() {
  signupError.value = "";
  if (isCheckingInput) isCheckingInput.value = true;
  if (numLookInput && inputLookMultiplier)
    numLookInput.value = signupFirstName.value.length * inputLookMultiplier;
  if (!inputLookMultiplier && signupNameRef.value)
    calculateInputMultiplier(signupNameRef.value);
}
function onSignupNameBlur() {
  if (isCheckingInput) isCheckingInput.value = false;
}
function onSignupNameInput() {
  if (!isCheckingInput?.value && isCheckingInput) isCheckingInput.value = true;
  if (numLookInput)
    numLookInput.value = signupFirstName.value.length * inputLookMultiplier;
}

// Signup email
function onSignupEmailFocus() {
  signupError.value = "";
  if (isCheckingInput) isCheckingInput.value = true;
  if (numLookInput && inputLookMultiplier)
    numLookInput.value = signupEmail.value.length * inputLookMultiplier;
  if (!inputLookMultiplier && signupEmailRef.value)
    calculateInputMultiplier(signupEmailRef.value);
}
function onSignupEmailBlur() {
  if (isCheckingInput) isCheckingInput.value = false;
}
function onSignupEmailInput() {
  if (!isCheckingInput?.value && isCheckingInput) isCheckingInput.value = true;
  if (numLookInput)
    numLookInput.value = signupEmail.value.length * inputLookMultiplier;
}

// Signup phone
function onSignupPhoneFocus() {
  signupError.value = "";
  if (isCheckingInput) isCheckingInput.value = true;
  if (numLookInput && inputLookMultiplier)
    numLookInput.value = signupPhone.value.length * inputLookMultiplier;
  if (!inputLookMultiplier && signupPhoneRef.value)
    calculateInputMultiplier(signupPhoneRef.value);
}
function onSignupPhoneBlur() {
  if (isCheckingInput) isCheckingInput.value = false;
}
function onSignupPhoneInput() {
  if (!isCheckingInput?.value && isCheckingInput) isCheckingInput.value = true;
  if (numLookInput)
    numLookInput.value = signupPhone.value.length * inputLookMultiplier;
}

// Confirm code (used for signup confirm & forgot confirm)
function onConfirmFocus() {
  confirmError.value = "";
  forgotConfirmError.value = "";
  if (isCheckingInput) isCheckingInput.value = true;
  if (numLookInput && inputLookMultiplier) {
    const len =
      currentForm.value === "confirm"
        ? confirmCode.value.length
        : forgotCode.value.length;
    numLookInput.value = len * inputLookMultiplier;
  }
  if (!inputLookMultiplier) {
    const el =
      currentForm.value === "confirm"
        ? confirmCodeRef.value
        : forgotCodeRef.value;
    if (el) calculateInputMultiplier(el);
  }
}
function onConfirmBlur() {
  if (isCheckingInput) isCheckingInput.value = false;
}
function onConfirmInput() {
  if (!isCheckingInput?.value && isCheckingInput) isCheckingInput.value = true;
  const len =
    currentForm.value === "confirm"
      ? confirmCode.value.length
      : forgotCode.value.length;
  if (numLookInput) numLookInput.value = len * inputLookMultiplier;
}

// Password focus/blur (hands up)
function onPasswordFocus() {
  loginError.value = "";
  signupError.value = "";
  newPasswordError.value = "";
  forgotError.value = "";
  forgotConfirmError.value = "";
  if (isHandsUpInput) isHandsUpInput.value = true;
}
function onPasswordBlur() {
  if (isHandsUpInput) isHandsUpInput.value = false;
}

// Forgot email
function onForgotEmailFocus() {
  forgotError.value = "";
  if (isCheckingInput) isCheckingInput.value = true;
  if (numLookInput && inputLookMultiplier)
    numLookInput.value = forgotEmail.value.length * inputLookMultiplier;
  if (!inputLookMultiplier && forgotEmailRef.value)
    calculateInputMultiplier(forgotEmailRef.value);
}
function onForgotEmailBlur() {
  if (isCheckingInput) isCheckingInput.value = false;
}
function onForgotEmailInput() {
  if (!isCheckingInput?.value && isCheckingInput) isCheckingInput.value = true;
  if (numLookInput)
    numLookInput.value = forgotEmail.value.length * inputLookMultiplier;
}

/* ---------- Form switches ---------- */
function switchToSignup() {
  if (isCheckingInput) isCheckingInput.value = false;
  if (isHandsUpInput) isHandsUpInput.value = false;
  loginError.value = "";
  currentForm.value = "signup";
}
function switchToLogin() {
  if (isCheckingInput) isCheckingInput.value = false;
  if (isHandsUpInput) isHandsUpInput.value = false;
  signupError.value = "";
  confirmError.value = "";
  newPasswordError.value = "";
  forgotError.value = "";
  forgotConfirmError.value = "";
  currentForm.value = "login";
}
function switchToForgot() {
  if (isCheckingInput) isCheckingInput.value = false;
  if (isHandsUpInput) isHandsUpInput.value = false;
  forgotError.value = "";
  forgotButtonText.value = "Send reset code";
  forgotEmail.value = loginEmail.value || "";
  currentForm.value = "forgot";
}
// Jump to confirm step (prefill email if we have it)
function switchToForgotConfirm(prefill = false) {
  if (prefill) {
    confirmEmail.value = (
      confirmEmail.value ||
      forgotEmail.value ||
      loginEmail.value ||
      ""
    ).trim();
  }
  currentForm.value = "forgotConfirm";
}

/* ---------- Lifecycle ---------- */
onMounted(() => {
  if (riveCanvas.value) initRive(riveCanvas.value);
});
onBeforeUnmount(() => {
  if (riveCanvas.value && riveCanvas.value._cleanup)
    riveCanvas.value._cleanup();
  rive?.cleanup();
});

/* ---------- Actions ---------- */
async function onLogin() {
  loginButtonText.value = "Checking...";
  loginError.value = "";
  isLoading.value = true;

  try {
    const response = await http.post(`${API_CONFIG.ENDPOINTS.AUTH}/login`, {
      username: loginEmail.value,
      password: loginPassword.value,
    });

    loginButtonText.value = "Sign in";
    isLoading.value = false;
    if (trigSuccessInput) trigSuccessInput.fire();

    if (response.data && response.data.user) {
      // Fetch authoritative claims and set reactive auth.me
      try {
        await auth.fetchAndSetMe();
      } catch (err) {
        auth.setMe(response.data.user);
        console.warn(
          "Failed to fetch updated identity claims, falling back to response payload",
          err,
        );
      }
    }

    setTimeout(() => {
      router.push("/");
    }, 1000);
  } catch (error) {
    loginButtonText.value = "Sign in";
    isLoading.value = false;

    const errorData = error.response?.data;
    if (
      error.response?.status === 401 &&
      errorData?.challengeName === "NEW_PASSWORD_REQUIRED"
    ) {
      sessionToken.value = errorData.session;
      confirmEmail.value = loginEmail.value;
      currentForm.value = "newPassword";
      return;
    }

    loginError.value = parseHttpError(error).message;
    if (trigFailInput) trigFailInput.fire();
  }
}

async function onSignup() {
  signupButtonText.value = "Creating...";
  signupError.value = "";
  isLoading.value = true;

  try {
    await http.post(`${API_CONFIG.ENDPOINTS.AUTH}/register`, {
      username: signupEmail.value,
      password: signupPassword.value,
      email: signupEmail.value,
      phoneNumber: signupPhone.value,
      attributes: {
        given_name: signupFirstName.value,
        family_name: signupLastName.value,
      },
    });

    signupButtonText.value = "Create account";
    isLoading.value = false;
    if (trigSuccessInput) trigSuccessInput.fire();

    confirmEmail.value = signupEmail.value;
    currentForm.value = "confirm";
  } catch (error) {
    signupButtonText.value = "Create account";
    isLoading.value = false;
    signupError.value = parseHttpError(error).message;
    if (trigFailInput) trigFailInput.fire();
  }
}

async function onConfirm() {
  confirmButtonText.value = "Verifying...";
  confirmError.value = "";
  isLoading.value = true;

  try {
    await http.post(`${API_CONFIG.ENDPOINTS.AUTH}/confirm`, {
      username: confirmEmail.value,
      code: confirmCode.value,
    });

    confirmButtonText.value = "Confirm";
    isLoading.value = false;
    if (trigSuccessInput) trigSuccessInput.fire();

    setTimeout(() => {
      switchToLogin();
    }, 1000);
  } catch (error) {
    confirmButtonText.value = "Confirm";
    isLoading.value = false;
    confirmError.value = parseHttpError(error).message;
    if (trigFailInput) trigFailInput.fire();
  }
}

async function onNewPassword() {
  if (newPassword.value !== confirmNewPassword.value) {
    newPasswordError.value = "Passwords do not match";
    if (trigFailInput) trigFailInput.fire();
    return;
  }

  newPasswordButtonText.value = "Setting...";
  newPasswordError.value = "";
  isLoading.value = true;

  try {
    const response = await http.post(
      `${API_CONFIG.ENDPOINTS.AUTH}/challenge/new-password`,
      {
        username: confirmEmail.value,
        newPassword: newPassword.value,
        session: sessionToken.value,
      },
    );

    newPasswordButtonText.value = "Set Password";
    isLoading.value = false;
    if (trigSuccessInput) trigSuccessInput.fire();

    if (response.data && response.data.user) {
      try {
        await auth.fetchAndSetMe();
      } catch (err) {
        auth.setMe(response.data.user);
        console.warn(
          "Failed to fetch updated identity claims during password reset",
          err,
        );
      }
    }

    setTimeout(() => {
      router.push("/");
    }, 1000);
  } catch (error) {
    newPasswordButtonText.value = "Set Password";
    isLoading.value = false;
    newPasswordError.value = parseHttpError(error).message;
    if (trigFailInput) trigFailInput.fire();
  }
}

/* ---------- Forgot password ---------- */
async function onForgot() {
  forgotButtonText.value = "Sending...";
  forgotError.value = "";
  isLoading.value = true;

  try {
    const email = (forgotEmail.value || "").trim();
    await http.post(`${API_CONFIG.ENDPOINTS.AUTH}/forgot`, { username: email });

    forgotButtonText.value = "Send reset code";
    isLoading.value = false;
    if (trigSuccessInput) trigSuccessInput.fire();

    confirmEmail.value = email;
    currentForm.value = "forgotConfirm";
  } catch (error) {
    forgotButtonText.value = "Send reset code";
    isLoading.value = false;
    forgotError.value = parseHttpError(error).message;
    if (trigFailInput) trigFailInput.fire();
  }
}

async function onForgotConfirm() {
  // derive/trim values & validate
  const username = (
    confirmEmail.value ||
    forgotEmail.value ||
    loginEmail.value ||
    ""
  ).trim();
  const code = (forgotCode.value || "").trim();
  const pwd = (forgotNewPassword.value || "").trim();
  const pwd2 = (forgotConfirmNewPassword.value || "").trim();

  if (!username) {
    forgotConfirmError.value = "Please enter your email.";
    return;
  }
  if (!code) {
    forgotConfirmError.value = "Please enter the verification code.";
    return;
  }
  if (!pwd || !pwd2) {
    forgotConfirmError.value = "Please enter your new password twice.";
    return;
  }
  if (pwd !== pwd2) {
    forgotConfirmError.value = "Passwords do not match";
    if (trigFailInput) trigFailInput.fire();
    return;
  }

  forgotConfirmButtonText.value = "Resetting...";
  forgotConfirmError.value = "";
  isLoading.value = true;

  try {
    await http.post(`${API_CONFIG.ENDPOINTS.AUTH}/forgot/confirm`, {
      username,
      code,
      newPassword: pwd,
    });

    forgotConfirmButtonText.value = "Reset password";
    isLoading.value = false;
    if (trigSuccessInput) trigSuccessInput.fire();

    loginEmail.value = username;
    switchToLogin();
  } catch (error) {
    forgotConfirmButtonText.value = "Reset password";
    isLoading.value = false;
    forgotConfirmError.value = parseHttpError(error).message;
    if (trigFailInput) trigFailInput.fire();
  }
}
</script>

<style scoped>
input:-webkit-autofill {
  -webkit-box-shadow: 0 0 0 1000px white inset;
}
</style>
