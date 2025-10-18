<template>
  <div class="wrapper">
    <div class="left-section">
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

      <div class="updates-section">
        <h2 class="section-title">Recent Updates</h2>
        <div class="updates-list">
          <div v-if="recentUpdates.length === 0" class="empty-state">
            <div class="empty-row"></div>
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
            <div class="empty-row"></div>
          </div>
          <div v-else>
            <div
              v-for="(change, index) in upcomingChanges"
              :key="index"
              class="update-item"
            >
              <div class="update-date">{{ change.date }}</div>
              <div class="update-content">
                <div class="update-text">{{ change.text }}</div>
                <button
                  @click="toggleNotification(change)"
                  class="notify-button"
                  :class="{ active: isNotified(change.id) }"
                  :aria-label="
                    isNotified(change.id)
                      ? 'Remove notification'
                      : 'Set notification'
                  "
                >
                  <svg
                    xmlns="http://www.w3.org/2000/svg"
                    viewBox="0 0 24 24"
                    fill="currentColor"
                    class="bell-icon"
                  >
                    <path
                      d="M5.85 3.5a.75.75 0 00-1.117-1 9.719 9.719 0 00-2.348 4.876.75.75 0 001.479.248A8.219 8.219 0 015.85 3.5zM19.267 2.5a.75.75 0 10-1.118 1 8.22 8.22 0 011.987 4.124.75.75 0 001.48-.248A9.72 9.72 0 0019.266 2.5z"
                    />
                    <path
                      fill-rule="evenodd"
                      d="M12 2.25A6.75 6.75 0 005.25 9v.75a8.217 8.217 0 01-2.119 5.52.75.75 0 00.298 1.206c1.544.57 3.16.99 4.831 1.243a3.75 3.75 0 107.48 0 24.583 24.583 0 004.83-1.244.75.75 0 00.298-1.205 8.217 8.217 0 01-2.118-5.52V9A6.75 6.75 0 0012 2.25zM9.75 18c0-.034 0-.067.002-.1a25.05 25.05 0 004.496 0l.002.1a2.25 2.25 0 11-4.5 0z"
                      clip-rule="evenodd"
                    />
                  </svg>
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="right-section">
      <div class="calendar-section">
        <div class="calendar-header">
          <button @click="previousMonth" class="nav-button">‹</button>
          <h2 class="calendar-title">{{ calendarMonth }} {{ calendarYear }}</h2>
          <button @click="nextMonth" class="nav-button">›</button>
        </div>

        <div class="calendar-grid">
          <div v-for="day in weekDays" :key="day" class="week-day">
            {{ day }}
          </div>

          <div
            v-for="(day, index) in calendarDays"
            :key="index"
            class="calendar-day"
            :class="{
              'other-month': !day.isCurrentMonth,
              today: day.isToday,
              'has-notification': hasNotificationOnDate(day.fullDate),
            }"
          >
            {{ day.date }}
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
const tariffs = ref([]);

// Calendar state - initialize to current date
const today = new Date();
const calendarDate = ref(new Date(today.getFullYear(), today.getMonth(), 1));
const selectedDate = ref(null);

const weekDays = ["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"];

// Notification storage (using ref for reactivity)
const notifications = ref({});

// Load notifications from memory (would persist across page reloads in real app)
const loadNotifications = () => {
  // In a real app, load from localStorage or API
  return {};
};

// Save notification
const saveNotification = (changeId, date, text, fullDate) => {
  notifications.value[changeId] = { date, text, fullDate, notified: true };
};

// Remove notification
const removeNotification = (changeId) => {
  delete notifications.value[changeId];
};

// Check if a change is notified
const isNotified = (changeId) => {
  return !!notifications.value[changeId];
};

// Load tariffs and compute updates
const loadTariffs = async () => {
  try {
    const { http } = await import("@/lib/http");
    const { data } = await http.get("/tariffs/public");
    tariffs.value = data || [];

    computeUpdates();
  } catch (err) {
    console.error("Failed to load tariffs:", err);
  }
};

// Compute recent and upcoming changes
const computeUpdates = () => {
  const now = new Date();
  now.setHours(0, 0, 0, 0);

  const sevenDaysAgo = new Date(now);
  sevenDaysAgo.setDate(sevenDaysAgo.getDate() - 7);

  const sevenDaysAhead = new Date(now);
  sevenDaysAhead.setDate(sevenDaysAhead.getDate() + 7);

  const recent = [];
  const upcoming = [];

  tariffs.value.forEach((tariff) => {
    const startDate = new Date(tariff.startDate);
    startDate.setHours(0, 0, 0, 0);

    const hsCode = tariff.hsCode?.hscode || "N/A";
    const origin = tariff.originCountry?.isocode || "N/A";
    const dest = tariff.destinationCountry?.isocode || "N/A";
    const rate =
      tariff.rate != null
        ? `${(Number(tariff.rate) <= 1 ? Number(tariff.rate) * 100 : Number(tariff.rate)).toFixed(2)}%`
        : "N/A";

    // Recent changes (started within last 7 days)
    if (startDate >= sevenDaysAgo && startDate <= now) {
      recent.push({
        id: `recent-${tariff._id || Math.random()}`,
        date: formatDateShort(tariff.startDate),
        text: `Tariff ${hsCode} (${origin} → ${dest}) became active at ${rate}`,
      });
    }

    // Upcoming changes (starting within next 7 days)
    if (startDate > now && startDate <= sevenDaysAhead) {
      upcoming.push({
        id: `upcoming-${tariff._id || Math.random()}`,
        date: formatDateShort(tariff.startDate),
        text: `Tariff ${hsCode} (${origin} → ${dest}) will activate at ${rate}`,
        fullDate: startDate,
      });
    }
  });

  // Sort by date (most recent first for recent, soonest first for upcoming)
  recentUpdates.value = recent
    .sort((a, b) => new Date(b.date) - new Date(a.date))
    .slice(0, 10);

  upcomingChanges.value = upcoming
    .sort((a, b) => new Date(a.date) - new Date(b.date))
    .slice(0, 10);
};

// Format date helper
const formatDateShort = (iso) => {
  if (!iso) return "";
  const date = new Date(iso);
  return date.toLocaleDateString(undefined, {
    month: "short",
    day: "numeric",
    year: "numeric",
  });
};

// Toggle notification for upcoming change
const toggleNotification = (change) => {
  if (isNotified(change.id)) {
    removeNotification(change.id);
  } else {
    saveNotification(change.id, change.date, change.text, change.fullDate);
  }
};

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

// Calendar computeds
const calendarMonth = computed(() => {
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
  return months[calendarDate.value.getMonth()];
});

const calendarYear = computed(() => {
  return calendarDate.value.getFullYear();
});

const calendarDays = computed(() => {
  const year = calendarDate.value.getFullYear();
  const month = calendarDate.value.getMonth();

  const firstDay = new Date(year, month, 1);
  const lastDay = new Date(year, month + 1, 0);
  const daysInMonth = lastDay.getDate();
  const startingDayOfWeek = firstDay.getDay();

  const days = [];

  // Previous month days
  const prevMonthLastDay = new Date(year, month, 0).getDate();
  for (let i = startingDayOfWeek - 1; i >= 0; i--) {
    const prevDate = prevMonthLastDay - i;
    days.push({
      date: prevDate,
      isCurrentMonth: false,
      isToday: false,
      isSelected: false,
      fullDate: new Date(year, month - 1, prevDate),
    });
  }

  // Current month days
  const today = new Date();
  today.setHours(0, 0, 0, 0);

  for (let i = 1; i <= daysInMonth; i++) {
    const isToday =
      i === today.getDate() &&
      month === today.getMonth() &&
      year === today.getFullYear();

    days.push({
      date: i,
      isCurrentMonth: true,
      isToday,
      fullDate: new Date(year, month, i),
    });
  }

  // Next month days - fill to complete 6 weeks (42 days total)
  const remainingDays = 42 - days.length;
  for (let i = 1; i <= remainingDays; i++) {
    days.push({
      date: i,
      isCurrentMonth: false,
      isToday: false,
      isSelected: false,
      fullDate: new Date(year, month + 1, i),
    });
  }

  return days;
});

// Calendar methods
const previousMonth = () => {
  calendarDate.value = new Date(
    calendarDate.value.getFullYear(),
    calendarDate.value.getMonth() - 1,
    1,
  );
};

const nextMonth = () => {
  calendarDate.value = new Date(
    calendarDate.value.getFullYear(),
    calendarDate.value.getMonth() + 1,
    1,
  );
};

const selectDay = (day) => {
  if (day.isCurrentMonth && day.fullDate) {
    selectedDate.value = day.fullDate;
  }
};

// Check if a date has notifications
const hasNotificationOnDate = (date) => {
  if (!date) return false;

  return Object.values(notifications.value).some((notif) => {
    if (!notif.fullDate) return false;
    const notifDate = new Date(notif.fullDate);
    return (
      notifDate.getDate() === date.getDate() &&
      notifDate.getMonth() === date.getMonth() &&
      notifDate.getFullYear() === date.getFullYear()
    );
  });
};

onMounted(() => {
  timer = setInterval(() => {
    currentTime.value = new Date();
  }, 1000);

  // Load notifications and tariffs
  notifications.value = loadNotifications();
  loadTariffs();
});

onBeforeUnmount(() => {
  if (timer) {
    clearInterval(timer);
  }
});
</script>

<style scoped>
* {
  box-sizing: border-box;
}

.wrapper {
  height: 100%;
  display: flex;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
  background: #ebe7d1;
  padding: 20px;
  gap: 20px;
  overflow: hidden;
}

.left-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
  max-height: 65vh;
}

.right-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  max-height: 65vh;
}

/* Clock Section */
.clock-body {
  background: rgba(255, 255, 255, 0.6);
  border-radius: 16px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  gap: 24px;
}

.analog-clock-container {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.clock-glow {
  position: absolute;
  width: 110px;
  height: 110px;
  border-radius: 50%;
  background: radial-gradient(
    circle,
    rgba(139, 125, 107, 0.08) 0%,
    transparent 70%
  );
  filter: blur(10px);
}

.clock-face {
  position: relative;
  width: 100px;
  height: 100px;
  border-radius: 50%;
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
  top: 5px;
  left: 50%;
  margin-left: -1px;
  transform-origin: 1px 45px;
  border-radius: 2px;
}

.hour-marker.major {
  height: 8px;
}

.hour-marker.minor {
  height: 5px;
}

.center-dot {
  position: absolute;
  width: 10px;
  height: 10px;
  border-radius: 50%;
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
  width: 4px;
  height: 30px;
  background: linear-gradient(to bottom, #6d6256 0%, #5a5046 100%);
  box-shadow: 0 2px 4px rgba(139, 125, 107, 0.3);
  z-index: 20;
}

.minute-hand {
  width: 3px;
  height: 40px;
  background: linear-gradient(to bottom, #5a5046 0%, #4a4039 100%);
  box-shadow: 0 2px 4px rgba(139, 125, 107, 0.3);
  border-radius: 2px;
  z-index: 20;
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.second-hand {
  width: 1.5px;
  height: 45px;
  background: linear-gradient(to bottom, #c17b63 0%, #a65f47 100%);
  box-shadow: 0 2px 4px rgba(193, 123, 99, 0.4);
  border-radius: 1px;
  z-index: 20;
  transition: transform 0.05s cubic-bezier(0.4, 0, 0.2, 1);
}

.digital-display {
  flex: 1;
}

.day {
  font-size: 12px;
  font-weight: 500;
  color: rgba(109, 98, 86, 0.6);
  margin-bottom: 3px;
  letter-spacing: 1.5px;
  text-transform: uppercase;
}

.date {
  font-size: 20px;
  font-weight: 600;
  color: #5a5046;
  margin-bottom: 12px;
  letter-spacing: -0.5px;
}

.time-container {
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.time {
  display: flex;
  gap: 2px;
  align-items: baseline;
}

.time-digit {
  font-size: 38px;
  font-weight: 300;
  color: #3d3530;
  letter-spacing: -2px;
  line-height: 1;
}

.time-separator {
  font-size: 38px;
  font-weight: 300;
  color: rgba(109, 98, 86, 0.3);
  line-height: 1;
}

.time-digit.seconds {
  color: rgba(109, 98, 86, 0.5);
}

.period {
  font-size: 16px;
  font-weight: 500;
  color: rgba(109, 98, 86, 0.7);
}

/* Updates Section */
.updates-section {
  border-radius: 16px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 12px;
  letter-spacing: -0.5px;
  color: #3d3530;
}

.updates-list {
  flex: 1;
  overflow-y: auto;
  padding-right: 4px;
}

.updates-list::-webkit-scrollbar {
  width: 6px;
}

.updates-list::-webkit-scrollbar-track {
  background: rgba(139, 125, 107, 0.1);
  border-radius: 3px;
}

.updates-list::-webkit-scrollbar-thumb {
  background: rgba(139, 125, 107, 0.3);
  border-radius: 3px;
}

.updates-list::-webkit-scrollbar-thumb:hover {
  background: rgba(139, 125, 107, 0.4);
}

.empty-state {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.empty-row {
  height: 40px;
  border-radius: 8px;
  background: rgba(139, 125, 107, 0.1);
  animation: pulse 2s ease-in-out infinite;
}

.empty-row:nth-child(2) {
  animation-delay: 0.2s;
}

.empty-row:nth-child(3) {
  animation-delay: 0.4s;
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
  padding: 12px;
  border-radius: 8px;
  margin-bottom: 8px;
  background: rgba(255, 255, 255, 0.5);
  transition: all 0.2s ease;
}

.update-item:hover {
  transform: translateX(4px);
  background: rgba(255, 255, 255, 0.8);
}

.update-date {
  font-size: 10px;
  font-weight: 600;
  margin-bottom: 3px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  color: rgba(109, 98, 86, 0.6);
}

.update-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.update-text {
  font-size: 13px;
  line-height: 1.5;
  color: #5a5046;
  flex: 1;
}

.notify-button {
  flex-shrink: 0;
  width: 28px;
  height: 28px;
  border-radius: 6px;
  border: none;
  background: rgba(139, 125, 107, 0.1);
  color: rgba(139, 125, 107, 0.5);
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
}

.notify-button:hover {
  background: rgba(139, 125, 107, 0.15);
  color: rgba(139, 125, 107, 0.7);
  transform: scale(1.05);
}

.notify-button.active {
  background: linear-gradient(135deg, #c17b63 0%, #a65f47 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(193, 123, 99, 0.3);
}

.notify-button.active:hover {
  background: linear-gradient(135deg, #d08b73 0%, #b66f57 100%);
}

.bell-icon {
  width: 16px;
  height: 16px;
}

/* Calendar Section */
.calendar-section {
  border-radius: 16px;
  padding: 24px;
  background: rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  height: 100%;
  min-height: 400px;
  max-height: 600px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.calendar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.calendar-title {
  font-size: clamp(18px, 3vw, 22px);
  font-weight: 600;
  letter-spacing: -0.5px;
  color: #3d3530;
  text-align: center;
  flex: 1;
}

.nav-button {
  width: clamp(32px, 5vw, 36px);
  height: clamp(32px, 5vw, 36px);
  border-radius: 8px;
  border: none;
  background: rgba(255, 255, 255, 0.8);
  color: #5a5046;
  font-size: clamp(16px, 3vw, 20px);
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.nav-button:hover {
  background: rgba(255, 255, 255, 1);
  transform: scale(1.05);
}

.calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, minmax(0, 1fr));
  grid-template-rows: auto repeat(6, minmax(0, 1fr));
  gap: 6px;
  flex: 1;
  overflow: visible;
  padding: 0 4px;
  min-height: 0;
  min-width: 0;
  width: 100%;
}

.week-day {
  text-align: center;
  font-size: clamp(11px, 2vw, 14px);
  font-weight: 600;
  color: rgba(109, 98, 86, 0.6);
  padding: 12px 0;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  min-width: 0;
  box-sizing: border-box;
}

.calendar-day {
  aspect-ratio: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  font-size: clamp(12px, 2.5vw, 15px);
  font-weight: 500;
  color: #3d3530;
  cursor: pointer;
  transition: all 0.2s ease;
  background: rgba(255, 255, 255, 0.3);
  width: 100%;
  height: 100%;
  min-width: 0;
  min-height: 0;
  max-width: 100%;
  max-height: 100%;
  position: relative;
  box-sizing: border-box;
}

.calendar-day:hover {
  background: rgba(255, 255, 255, 0.8);
  transform: scale(1.05);
}

.calendar-day.other-month {
  color: rgba(109, 98, 86, 0.25);
  background: transparent;
  cursor: default;
}

.calendar-day.other-month:hover {
  transform: none;
}

.calendar-day.today {
  background: linear-gradient(135deg, #c17b63 0%, #a65f47 100%);
  color: white;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(193, 123, 99, 0.3);
}

.calendar-day.selected {
  background: linear-gradient(135deg, #8b7d6b 0%, #6d6256 100%);
  color: white;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(139, 125, 107, 0.3);
}

.calendar-day.today.selected {
  background: linear-gradient(135deg, #c17b63 0%, #a65f47 100%);
  box-shadow: 0 2px 12px rgba(193, 123, 99, 0.5);
}

.calendar-day.has-notification {
  position: relative;
}

.calendar-day.has-notification::after {
  content: "";
  position: absolute;
  bottom: 6px;
  left: 50%;
  transform: translateX(-50%);
  width: 25px;
  height: 5px;
  border-radius: 5px;
  background: linear-gradient(135deg, #c17b63 0%, #a65f47 100%);
  box-shadow: 0 1px 3px rgba(193, 123, 99, 0.4);
}

/* Responsive */
@media (max-width: 1200px) {
  .wrapper {
    flex-direction: column;
    max-height: none;
    overflow: auto;
  }

  .left-section,
  .right-section {
    flex: none;
    width: 100%;
    max-height: none;
  }

  .updates-section {
    min-height: 300px;
  }

  .calendar-section {
    min-height: 350px;
    max-height: 500px;
  }
}

@media (max-width: 768px) {
  .wrapper {
    padding: 16px;
    gap: 16px;
  }

  .clock-body {
    flex-direction: column;
    padding: 24px;
    gap: 20px;
  }

  .digital-display {
    text-align: center;
  }

  .time-container {
    justify-content: center;
  }

  .time-digit {
    font-size: 40px;
  }

  .date {
    font-size: 20px;
  }

  .calendar-section {
    padding: 16px;
    min-height: 320px;
    max-height: 450px;
  }

  .calendar-grid {
    gap: 4px;
  }

  .calendar-day {
    font-size: clamp(10px, 3vw, 14px);
  }

  .week-day {
    font-size: clamp(9px, 2.5vw, 12px);
    padding: 8px 0;
  }
}
</style>
