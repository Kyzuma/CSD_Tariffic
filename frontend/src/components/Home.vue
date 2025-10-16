<template>
  <div class="clock-wrapper">
    <div class="left-section">
      <div class="container">
        <div class="shadow"></div>

        <div class="clock-body">
          <div class="analog-clock-container">
            <div class="clock-glow"></div>

            <div class="clock-face">
              <div
                v-for="i in 12"
                :key="i"
                class="hour-marker"
                :class="i % 3 === 0 ? 'major' : 'minor'"
                :style="{ transform: `rotate(${(i - 1) * 30}deg)` }"
              ></div>

              <div class="center-dot"></div>

              <div
                class="hand hour-hand"
                :style="{ transform: `rotate(${angles.hour}deg)` }"
              ></div>

              <div
                class="hand minute-hand"
                :style="{ transform: `rotate(${angles.minute}deg)` }"
              ></div>

              <div
                class="hand second-hand"
                :style="{ transform: `rotate(${angles.second}deg)` }"
              ></div>
            </div>
          </div>

          <div class="digital-display">
            <div class="day">{{ day }}</div>
            <div class="date">{{ month }} {{ date }}, {{ year }}</div>
            <div class="time-container">
              <div class="time">
                <span class="time-digit">{{ hours }}</span>
                <span class="time-separator">:</span>
                <span class="time-digit">{{ minutes }}</span>
                <span class="time-separator">:</span>
                <span class="time-digit seconds">{{ seconds }}</span>
              </div>
              <div class="period">{{ period }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="right-section">
      <div class="updates-section">
        <h2 class="section-title">Recent Updates</h2>
        <div class="updates-list">
          <div v-if="recentUpdates.length === 0" class="empty-state">
            <div class="empty-row"></div>
            <div class="empty-row"></div>
          </div>
          <div v-else>
            <div
              v-for="(update, index) in recentUpdates"
              :key="index"
              class="update-item"
            >
              <div class="update-date">{{ update.date }}</div>
              <div class="update-text">{{ update.text }}</div>
            </div>
          </div>
        </div>
      </div>

      <div class="updates-section">
        <h2 class="section-title">Upcoming Changes</h2>
        <div class="updates-list">
          <div v-if="upcomingChanges.length === 0" class="empty-state">
            <div class="empty-row"></div>
            <div class="empty-row"></div>
          </div>
          <div v-else>
            <div
              v-for="(change, index) in upcomingChanges"
              :key="index"
              class="update-item"
            >
              <div class="update-date">{{ change.date }}</div>
              <div class="update-text">{{ change.text }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from "vue";

const currentTime = ref(new Date());
let timer = null;

// Data arrays for updates
const recentUpdates = ref([]);
const upcomingChanges = ref([]);

const hours = computed(() => {
  let h = currentTime.value.getHours();
  h = h % 12 || 12;
  return String(h).padStart(2, "0");
});

const minutes = computed(() => {
  return String(currentTime.value.getMinutes()).padStart(2, "0");
});

const seconds = computed(() => {
  return String(currentTime.value.getSeconds()).padStart(2, "0");
});

const period = computed(() => {
  return currentTime.value.getHours() >= 12 ? "PM" : "AM";
});

const day = computed(() => {
  const days = [
    "Sunday",
    "Monday",
    "Tuesday",
    "Wednesday",
    "Thursday",
    "Friday",
    "Saturday",
  ];
  return days[currentTime.value.getDay()];
});

const month = computed(() => {
  const months = [
    "January",
    "February",
    "March",
    "April",
    "May",
    "June",
    "July",
    "August",
    "September",
    "October",
    "November",
    "December",
  ];
  return months[currentTime.value.getMonth()];
});

const date = computed(() => {
  return currentTime.value.getDate();
});

const year = computed(() => {
  return currentTime.value.getFullYear();
});

const angles = computed(() => {
  const hrs = currentTime.value.getHours() % 12;
  const mins = currentTime.value.getMinutes();
  const secs = currentTime.value.getSeconds();

  return {
    hour: hrs * 30 + mins * 0.5,
    minute: mins * 6 + secs * 0.1,
    second: secs * 6,
  };
});

onMounted(() => {
  timer = setInterval(() => {
    currentTime.value = new Date();
  }, 1000);
});

onBeforeUnmount(() => {
  if (timer) {
    clearInterval(timer);
  }
});
</script>

<style scoped>
.clock-wrapper {
  min-height: 100vh;
  display: flex;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
  background: #ebe7d1;
  padding: 40px;
  gap: 40px;
}

.left-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  gap: 20px;
  margin-top: -140px;
}

.right-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 40px;
  padding-right: 20px;
}

.container {
  position: relative;
}

.shadow {
  position: absolute;
  top: 0;
  left: 0;
  width: 50%;
  height: 100%;
  border-radius: 9999px;
  background: rgba(139, 125, 107, 0.2);
  filter: blur(40px);
  transform: translateY(20px) scale(0.95);
}

.clock-body {
  position: relative;
  width: 600px;
  height: 280px;
  background: #f0ead6;
  border-radius: 9999px;
  overflow: hidden;
  box-shadow:
    inset 0 1px 0 0 rgba(255, 255, 255, 0.5),
    inset 0 -1px 0 0 rgba(139, 125, 107, 0.1),
    0 10px 30px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: space-around;
  padding: 0 48px;
}

.analog-clock-container {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.clock-glow {
  position: absolute;
  width: 208px;
  height: 208px;
  border-radius: 9999px;
  background: radial-gradient(
    circle,
    rgba(139, 125, 107, 0.08) 0%,
    transparent 70%
  );
  filter: blur(10px);
}

.clock-face {
  position: relative;
  width: 192px;
  height: 192px;
  border-radius: 9999px;
  background: linear-gradient(145deg, #e8e8e8 0%, #e8e5df 100%);
  box-shadow:
    inset 0 2px 8px rgba(139, 125, 107, 0.08),
    0 4px 16px rgba(139, 125, 107, 0.12),
    0 8px 32px rgba(139, 125, 107, 0.06);
  display: flex;
  align-items: center;
  justify-content: center;
}

.hour-marker {
  position: absolute;
  width: 2px;
  background: rgba(139, 125, 107, 0.4);
  top: 8px;
  left: 50%;
  margin-left: -1px;
  transform-origin: 1px 88px;
  border-radius: 2px;
}

.hour-marker.major {
  height: 12px;
}

.hour-marker.minor {
  height: 8px;
}

.center-dot {
  position: absolute;
  width: 16px;
  height: 16px;
  border-radius: 9999px;
  background: linear-gradient(135deg, #8b7d6b 0%, #6d6256 100%);
  box-shadow: 0 2px 8px rgba(139, 125, 107, 0.3);
  z-index: 30;
}

.hand {
  position: absolute;
  bottom: 50%;
  border-radius: 3px;
  transform-origin: bottom center;
  transition: transform 0.5s cubic-bezier(0.4, 0, 0.2, 1);
}

.hour-hand {
  width: 6px;
  height: 55px;
  background: linear-gradient(to bottom, #6d6256 0%, #5a5046 100%);
  box-shadow: 0 2px 4px rgba(139, 125, 107, 0.3);
  z-index: 20;
}

.minute-hand {
  width: 4px;
  height: 75px;
  background: linear-gradient(to bottom, #5a5046 0%, #4a4039 100%);
  box-shadow: 0 2px 4px rgba(139, 125, 107, 0.3);
  border-radius: 2px;
  z-index: 20;
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.second-hand {
  width: 2px;
  height: 85px;
  background: linear-gradient(to bottom, #c17b63 0%, #a65f47 100%);
  box-shadow: 0 2px 4px rgba(193, 123, 99, 0.4);
  border-radius: 1px;
  z-index: 20;
  transition: transform 0.05s cubic-bezier(0.4, 0, 0.2, 1);
}

.digital-display {
  min-width: 280px;
}

.day {
  font-size: 20px;
  font-weight: 300;
  color: rgba(109, 98, 86, 0.6);
  margin-bottom: 4px;
  letter-spacing: 1px;
  text-transform: uppercase;
}

.date {
  font-size: 28px;
  font-weight: 500;
  color: #5a5046;
  margin-bottom: 16px;
  letter-spacing: -0.5px;
}

.time-container {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.time {
  display: flex;
  gap: 2px;
}

.time-digit {
  font-size: 56px;
  font-weight: 300;
  color: #3d3530;
  letter-spacing: -2px;
  text-shadow: 0 2px 8px rgba(139, 125, 107, 0.1);
}

.time-separator {
  font-size: 56px;
  font-weight: 300;
  color: rgba(109, 98, 86, 0.3);
}

.time-digit.seconds {
  color: rgba(109, 98, 86, 0.5);
}

.period {
  font-size: 22px;
  font-weight: 400;
  color: rgba(109, 98, 86, 0.7);
  margin-bottom: 8px;
}

.updates-section {
  border-radius: 16px;
  padding: 28px;
  background: rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  height: calc(50% - 20px);
  display: flex;
  flex-direction: column;
  max-height: 260px;
}

.section-title {
  font-size: 22px;
  font-weight: 600;
  margin-bottom: 20px;
  letter-spacing: -0.5px;
  color: #3d3530;
}

.updates-list {
  flex: 1;
  overflow-y: auto;
}

.empty-state {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.empty-row {
  height: 52px;
  border-radius: 8px;
  background: rgba(139, 125, 107, 0.1);
  animation: pulse 2s ease-in-out infinite;
}

.empty-row:nth-child(2) {
  animation-delay: 0.2s;
}

@keyframes pulse {
  0%,
  100% {
    opacity: 0.4;
  }
  50% {
    opacity: 0.7;
  }
}

.update-item {
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 12px;
  background: rgba(255, 255, 255, 0.5);
  transition: all 0.2s ease;
}

.update-item:hover {
  transform: translateX(4px);
  background: rgba(255, 255, 255, 0.8);
}

.update-date {
  font-size: 12px;
  font-weight: 600;
  margin-bottom: 4px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  color: rgba(109, 98, 86, 0.6);
}

.update-text {
  font-size: 14px;
  line-height: 1.5;
  color: #5a5046;
}

/* Responsive */
@media (max-width: 1200px) {
  .clock-wrapper {
    flex-direction: column;
    padding: 20px;
  }

  .left-section,
  .right-section {
    flex: none;
    width: 100%;
    margin-top: 0;
  }

  .clock-body {
    width: 90vw;
    max-width: 600px;
  }

  .updates-section {
    height: auto;
    min-height: 300px;
  }
}

@media (max-width: 768px) {
  .clock-body {
    height: 200px;
    padding: 0 24px;
    flex-direction: column;
    gap: 20px;
  }

  .clock-face {
    width: 140px;
    height: 140px;
  }

  .digital-display {
    min-width: auto;
  }

  .time-digit {
    font-size: 36px;
  }

  .date {
    font-size: 20px;
  }
}
</style>
