<template>
  <div class="min-h-screen grid place-items-center bg-slate-50 p-4">
    <div class="w-full max-w-md">
      <!-- Teddy section on top -->
      <div
        class="w-full h-64 bg-gradient-to-br from-blue-50 to-purple-100 rounded-t-2xl flex items-center justify-center"
      >
        <div class="w-full h-full">
          <canvas ref="riveCanvas" class="w-full h-full block"></canvas>
        </div>
      </div>

      <!-- Forms section below -->
      <div class="bg-white rounded-b-2xl shadow-lg overflow-hidden">
        <div class="relative p-8">
          <!-- Login Form -->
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
                <input
                  v-model="loginPassword"
                  type="password"
                  class="w-full rounded-lg border border-slate-300 px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  placeholder="••••••••"
                  required
                  @focus="onPasswordFocus"
                  @blur="onPasswordBlur"
                />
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

          <!-- Signup Form -->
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
                <input
                  v-model="signupPassword"
                  type="password"
                  class="w-full rounded-lg border border-slate-300 px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  placeholder="••••••••"
                  required
                  @focus="onPasswordFocus"
                  @blur="onPasswordBlur"
                />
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

          <!-- Confirmation Form -->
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

          <!-- New Password Form -->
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
                <input
                  v-model="newPassword"
                  type="password"
                  class="w-full rounded-lg border border-slate-300 px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  placeholder="••••••••"
                  required
                  @focus="onPasswordFocus"
                  @blur="onPasswordBlur"
                />
              </div>

              <div>
                <label class="block text-sm font-medium text-slate-700 mb-2"
                  >Confirm Password</label
                >
                <input
                  v-model="confirmNewPassword"
                  type="password"
                  class="w-full rounded-lg border border-slate-300 px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  placeholder="••••••••"
                  required
                  @focus="onPasswordFocus"
                  @blur="onPasswordBlur"
                />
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

const router = useRouter();
const STATE_MACHINE = "Login Machine";

// Current form: 'login', 'signup', 'confirm', 'newPassword'
const currentForm = ref("login");
const isLoading = ref(false);

// Login form data
const loginEmail = ref("");
const loginPassword = ref("");
const loginButtonText = ref("Sign in");
const loginError = ref("");

// Signup form data
const signupFirstName = ref("");
const signupLastName = ref("");
const signupEmail = ref("");
const signupPhone = ref("");
const signupPassword = ref("");
const signupButtonText = ref("Create account");
const signupError = ref("");

// Confirmation form data
const confirmEmail = ref("");
const confirmCode = ref("");
const confirmButtonText = ref("Confirm");
const confirmError = ref("");

// New password form data
const newPassword = ref("");
const confirmNewPassword = ref("");
const newPasswordButtonText = ref("Set Password");
const newPasswordError = ref("");
const sessionToken = ref("");

// Refs for input elements
const loginEmailRef = ref(null);
const signupNameRef = ref(null);
const signupEmailRef = ref(null);
const signupPhoneRef = ref(null);
const confirmCodeRef = ref(null);

const riveCanvas = ref(null);
let rive;
let resizeObs;
let inputs = null;
let inputLookMultiplier = 0;

// State machine inputs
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

// Login email handlers
function onLoginEmailFocus() {
  loginError.value = "";
  if (isCheckingInput) isCheckingInput.value = true;
  if (numLookInput && inputLookMultiplier) {
    numLookInput.value = loginEmail.value.length * inputLookMultiplier;
  }
  if (!inputLookMultiplier && loginEmailRef.value) {
    calculateInputMultiplier(loginEmailRef.value);
  }
}

function onLoginEmailBlur() {
  if (isCheckingInput) isCheckingInput.value = false;
}

function onLoginEmailInput() {
  if (!isCheckingInput?.value && isCheckingInput) {
    isCheckingInput.value = true;
  }
  if (numLookInput) {
    numLookInput.value = loginEmail.value.length * inputLookMultiplier;
  }
}

// Signup name handlers
function onSignupNameFocus() {
  signupError.value = "";
  if (isCheckingInput) isCheckingInput.value = true;
  if (numLookInput && inputLookMultiplier) {
    numLookInput.value = signupFirstName.value.length * inputLookMultiplier;
  }
  if (!inputLookMultiplier && signupNameRef.value) {
    calculateInputMultiplier(signupNameRef.value);
  }
}

function onSignupNameBlur() {
  if (isCheckingInput) isCheckingInput.value = false;
}

function onSignupNameInput() {
  if (!isCheckingInput?.value && isCheckingInput) {
    isCheckingInput.value = true;
  }
  if (numLookInput) {
    numLookInput.value = signupFirstName.value.length * inputLookMultiplier;
  }
}

// Signup email handlers
function onSignupEmailFocus() {
  signupError.value = "";
  if (isCheckingInput) isCheckingInput.value = true;
  if (numLookInput && inputLookMultiplier) {
    numLookInput.value = signupEmail.value.length * inputLookMultiplier;
  }
  if (!inputLookMultiplier && signupEmailRef.value) {
    calculateInputMultiplier(signupEmailRef.value);
  }
}

function onSignupEmailBlur() {
  if (isCheckingInput) isCheckingInput.value = false;
}

function onSignupEmailInput() {
  if (!isCheckingInput?.value && isCheckingInput) {
    isCheckingInput.value = true;
  }
  if (numLookInput) {
    numLookInput.value = signupEmail.value.length * inputLookMultiplier;
  }
}

// Signup phone handlers
function onSignupPhoneFocus() {
  signupError.value = "";
  if (isCheckingInput) isCheckingInput.value = true;
  if (numLookInput && inputLookMultiplier) {
    numLookInput.value = signupPhone.value.length * inputLookMultiplier;
  }
  if (!inputLookMultiplier && signupPhoneRef.value) {
    calculateInputMultiplier(signupPhoneRef.value);
  }
}

function onSignupPhoneBlur() {
  if (isCheckingInput) isCheckingInput.value = false;
}

function onSignupPhoneInput() {
  if (!isCheckingInput?.value && isCheckingInput) {
    isCheckingInput.value = true;
  }
  if (numLookInput) {
    numLookInput.value = signupPhone.value.length * inputLookMultiplier;
  }
}

// Confirm code handlers
function onConfirmFocus() {
  confirmError.value = "";
  if (isCheckingInput) isCheckingInput.value = true;
  if (numLookInput && inputLookMultiplier) {
    numLookInput.value = confirmCode.value.length * inputLookMultiplier;
  }
  if (!inputLookMultiplier && confirmCodeRef.value) {
    calculateInputMultiplier(confirmCodeRef.value);
  }
}

function onConfirmBlur() {
  if (isCheckingInput) isCheckingInput.value = false;
}

function onConfirmInput() {
  if (!isCheckingInput?.value && isCheckingInput) {
    isCheckingInput.value = true;
  }
  if (numLookInput) {
    numLookInput.value = confirmCode.value.length * inputLookMultiplier;
  }
}

// Password handlers
function onPasswordFocus() {
  loginError.value = "";
  signupError.value = "";
  newPasswordError.value = "";
  if (isHandsUpInput) isHandsUpInput.value = true;
}

function onPasswordBlur() {
  if (isHandsUpInput) isHandsUpInput.value = false;
}

// Form switch handlers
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
  currentForm.value = "login";
}

onMounted(() => {
  if (riveCanvas.value) initRive(riveCanvas.value);
});

onBeforeUnmount(() => {
  if (riveCanvas.value && riveCanvas.value._cleanup)
    riveCanvas.value._cleanup();
  rive?.cleanup();
});

async function onLogin() {
  loginButtonText.value = "Checking...";
  loginError.value = "";
  isLoading.value = true;

  try {
    const response = await http.post("/auth/login", {
      username: loginEmail.value,
      password: loginPassword.value,
    });

    loginButtonText.value = "Sign in";
    isLoading.value = false;

    if (trigSuccessInput) {
      trigSuccessInput.fire();
    }

    // Store user data in sessionStorage
    if (response.data && response.data.user) {
      sessionStorage.setItem("me", JSON.stringify(response.data.user));
    }

    setTimeout(() => {
      window.location.href = "/";
    }, 1000);
  } catch (error) {
    loginButtonText.value = "Sign in";
    isLoading.value = false;

    const errorData = error.response?.data;

    // Check if it's a challenge response
    if (error.response?.status === 401 && errorData?.challengeName) {
      if (errorData.challengeName === "NEW_PASSWORD_REQUIRED") {
        sessionToken.value = errorData.session;
        confirmEmail.value = loginEmail.value;
        currentForm.value = "newPassword";
        return;
      }
    }

    loginError.value = parseHttpError(error);

    if (trigFailInput) {
      trigFailInput.fire();
    }
  }
}



async function onSignup() {
  signupButtonText.value = "Creating...";
  signupError.value = "";
  isLoading.value = true;

  try {
    const response = await http.post("/auth/register", {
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

    if (trigSuccessInput) {
      trigSuccessInput.fire();
    }

    // Switch to confirmation form
    confirmEmail.value = signupEmail.value;
    currentForm.value = "confirm";
  } catch (error) {
    signupButtonText.value = "Create account";
    isLoading.value = false;
    signupError.value = parseHttpError(error);

    if (trigFailInput) {
      trigFailInput.fire();
    }
  }
}

async function onConfirm() {
  confirmButtonText.value = "Verifying...";
  confirmError.value = "";
  isLoading.value = true;

  try {
    const response = await http.post("/auth/confirm", {
      username: confirmEmail.value,
      code: confirmCode.value,
    });

    confirmButtonText.value = "Confirm";
    isLoading.value = false;

    if (trigSuccessInput) {
      trigSuccessInput.fire();
    }

    setTimeout(() => {
      // After confirmation, go back to login
      switchToLogin();
    }, 1000);
  } catch (error) {
    confirmButtonText.value = "Confirm";
    isLoading.value = false;
    confirmError.value = parseHttpError(error);

    if (trigFailInput) {
      trigFailInput.fire();
    }
  }
}

async function onNewPassword() {
  if (newPassword.value !== confirmNewPassword.value) {
    newPasswordError.value = "Passwords do not match";
    if (trigFailInput) {
      trigFailInput.fire();
    }
    return;
  }

  newPasswordButtonText.value = "Setting...";
  newPasswordError.value = "";
  isLoading.value = true;

  try {
    const response = await http.post("/auth/challenge/new-password", {
      username: confirmEmail.value,
      newPassword: newPassword.value,
      session: sessionToken.value,
    });

    newPasswordButtonText.value = "Set Password";
    isLoading.value = false;

    if (trigSuccessInput) {
      trigSuccessInput.fire();
    }

    // Store user data in sessionStorage
    if (response.data && response.data.user) {
      sessionStorage.setItem("me", JSON.stringify(response.data.user));
    }

    setTimeout(() => {
      window.location.href = "/";
    }, 1000);
  } catch (error) {
    newPasswordButtonText.value = "Set Password";
    isLoading.value = false;
    newPasswordError.value = parseHttpError(error);

    if (trigFailInput) {
      trigFailInput.fire();
    }
  }
}

</script>

<style scoped>
input:-webkit-autofill {
  -webkit-box-shadow: 0 0 0 1000px white inset;
}
</style>
