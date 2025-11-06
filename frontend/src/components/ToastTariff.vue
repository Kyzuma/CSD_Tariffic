<template>
  <teleport to="body">
    <div id="toast-container">
      <transition-group name="toast-slide">
        <div v-for="toast in toasts" :key="toast.id" class="toast-tariff">
          <div class="toast-content">
            <div class="toast-message">{{ toast.message }}</div>
          </div>

          <button
            class="toast-close"
            @click="removeToast(toast.id)"
            aria-label="Close notification"
          >
            <svg
              width="16"
              height="16"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              stroke-width="2"
            >
              <line x1="18" y1="6" x2="6" y2="18"></line>
              <line x1="6" y1="6" x2="18" y2="18"></line>
            </svg>
          </button>
        </div>
      </transition-group>
    </div>
  </teleport>
</template>

<script>
import { reactive } from "vue";

// Global state for toasts
const state = reactive({
  toasts: [],
  nextId: 1,
});

// Global methods
const addToast = (message, duration = 3000) => {
  const id = state.nextId++;
  const toast = {
    id,
    message: message || "",
    duration: duration,
  };

  state.toasts.push(toast);

  if (duration > 0) {
    setTimeout(() => {
      removeToast(id);
    }, duration);
  }

  return id;
};

const removeToast = (id) => {
  const index = state.toasts.findIndex((t) => t.id === id);
  if (index > -1) {
    state.toasts.splice(index, 1);
  }
};

const clearAll = () => {
  state.toasts = [];
};

// Export simple toast function
export const $toast = (message, duration) => addToast(message, duration);
export const clearToasts = clearAll;

export default {
  name: "ToastTariff",
  setup() {
    return {
      toasts: state.toasts,
      removeToast,
    };
  },
};
</script>

<style scoped>
#toast-container {
  position: fixed;
  top: 80px;
  right: 24px;
  z-index: 9999;
  pointer-events: none;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.toast-tariff {
  min-width: 300px;
  max-width: 450px;
  background: white;
  border-radius: 16px;
  border: 1px solid #e2e8f0;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px;
  pointer-events: auto;
}

.toast-content {
  flex: 1;
  min-width: 0;
}

.toast-message {
  font-size: 14px;
  color: #475569;
  line-height: 1.5;
  word-wrap: break-word;
}

.toast-close {
  flex-shrink: 0;
  background: transparent;
  border: none;
  color: #9ca3af;
  cursor: pointer;
  padding: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  transition: all 0.2s;
}

.toast-close:hover {
  background: #f3f4f6;
  color: #4b5563;
}

/* Transition animations */
.toast-slide-enter-active,
.toast-slide-leave-active {
  transition: all 0.3s ease;
}

.toast-slide-enter-from {
  opacity: 0;
  transform: translateX(100%);
}

.toast-slide-leave-to {
  opacity: 0;
  transform: translateX(100%);
}

.toast-slide-move {
  transition: transform 0.3s ease;
}

/* Responsive */
@media (max-width: 768px) {
  #toast-container {
    right: 16px;
    left: 16px;
  }

  .toast-tariff {
    min-width: auto;
    max-width: none;
  }
}
</style>
