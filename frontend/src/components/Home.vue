<template>
  <div class="wrapper">
    <!-- Hero Clock Section -->
    <div class="hero-section">
      <div class="hero-content">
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

        <div class="hero-text">
          <div class="date-display">
            <div class="day">{{ day }}</div>
            <div class="date">{{ month }} {{ date }}, {{ year }}</div>
          </div>
          <div class="time-display">
            <span class="time-digit">{{ hours }}</span>
            <span class="time-separator">:</span>
            <span class="time-digit">{{ minutes }}</span>
            <span class="time-separator">:</span>
            <span class="time-digit seconds">{{ seconds }}</span>
            <span class="period">{{ period }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Dashboard Grid -->
    <div class="dashboard-grid">
      <!-- Calendar Card -->
      <div class="dashboard-card calendar-card">
        <div class="card-header">
          <h2 class="card-title">Calendar</h2>
          <div class="calendar-controls">
            <button @click="previousMonth" class="nav-button">‹</button>
            <span class="calendar-month"
              >{{ calendarMonth }} {{ calendarYear }}</span
            >
            <button @click="nextMonth" class="nav-button">›</button>
          </div>
        </div>

        <div class="card-content">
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

      <!-- Recent Updates Card -->
      <div class="dashboard-card updates-card">
        <div class="card-header">
          <h2 class="card-title">Recent Updates</h2>
        </div>

        <div class="card-content">
          <div class="updates-list">
            <div v-if="recentUpdates.length === 0" class="empty-state">
              <svg
                xmlns="http://www.w3.org/2000/svg"
                viewBox="0 0 24 24"
                fill="currentColor"
                class="empty-icon"
              >
                <path
                  d="M11.25 4.533A9.707 9.707 0 006 3a9.735 9.735 0 00-3.25.555.75.75 0 00-.5.707v14.25a.75.75 0 001 .707A8.237 8.237 0 016 18.75c1.995 0 3.823.707 5.25 1.886V4.533zM12.75 20.636A8.214 8.214 0 0118 18.75c.966 0 1.89.166 2.75.47a.75.75 0 001-.708V4.262a.75.75 0 00-.5-.707A9.735 9.735 0 0018 3a9.707 9.707 0 00-5.25 1.533v16.103z"
                />
              </svg>
              <p class="empty-text">No recent updates</p>
            </div>
            <div v-else>
              <div
                v-for="(update, index) in recentUpdates"
                :key="index"
                class="update-item"
              >
                <div class="update-indicator"></div>
                <div class="update-details">
                  <div class="update-date">{{ update.date }}</div>
                  <div class="update-text">{{ update.text }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Upcoming Changes Card -->
      <div class="dashboard-card changes-card">
        <div class="card-header">
          <h2 class="card-title">Upcoming Changes</h2>
        </div>

        <div class="card-content">
          <div class="updates-list">
            <div v-if="upcomingChanges.length === 0" class="empty-state">
              <svg
                xmlns="http://www.w3.org/2000/svg"
                viewBox="0 0 24 24"
                fill="currentColor"
                class="empty-icon"
              >
                <path
                  fill-rule="evenodd"
                  d="M12 2.25c-5.385 0-9.75 4.365-9.75 9.75s4.365 9.75 9.75 9.75 9.75-4.365 9.75-9.75S17.385 2.25 12 2.25zM12.75 6a.75.75 0 00-1.5 0v6c0 .414.336.75.75.75h4.5a.75.75 0 000-1.5h-3.75V6z"
                  clip-rule="evenodd"
                />
              </svg>
              <p class="empty-text">No upcoming changes</p>
            </div>
            <div v-else>
              <div
                v-for="(change, index) in upcomingChanges"
                :key="index"
                class="update-item"
              >
                <div class="update-indicator upcoming"></div>
                <div class="update-details">
                  <div class="update-date">{{ change.date }}</div>
                  <div class="update-text">{{ change.text }}</div>
                </div>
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
  flex-direction: column;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
  background: #ebe7d1;
  padding: 24px;
  gap: 24px;
}

/* Hero Section */
.hero-section {
  background: linear-gradient(
    135deg,
    rgba(193, 123, 99, 0.15) 0%,
    rgba(139, 125, 107, 0.15) 100%
  );
  border-radius: 24px;
  box-shadow:
    0 8px 32px rgba(139, 125, 107, 0.12),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(20px);
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.5);
}

.hero-content {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32px 48px;
  gap: 48px;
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
  width: 150px;
  height: 150px;
  border-radius: 50%;
  background: radial-gradient(
    circle,
    rgba(193, 123, 99, 0.15) 0%,
    transparent 70%
  );
  filter: blur(20px);
}

.clock-face {
  position: relative;
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: linear-gradient(145deg, #ffffff 0%, #f5f5f0 100%);
  box-shadow:
    inset 0 2px 12px rgba(139, 125, 107, 0.1),
    0 8px 32px rgba(139, 125, 107, 0.15),
    0 16px 64px rgba(139, 125, 107, 0.08);
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid rgba(255, 255, 255, 0.8);
}

.hour-marker {
  position: absolute;
  width: 2px;
  background: rgba(139, 125, 107, 0.4);
  top: 6px;
  left: 50%;
  margin-left: -1px;
  transform-origin: 1px 54px;
  border-radius: 2px;
}

.hour-marker.major {
  height: 9px;
  background: rgba(139, 125, 107, 0.6);
  width: 2px;
}

.hour-marker.minor {
  height: 6px;
}

.center-dot {
  position: absolute;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: linear-gradient(135deg, #c17b63 0%, #a65f47 100%);
  box-shadow: 0 2px 8px rgba(193, 123, 99, 0.4);
  z-index: 30;
  border: 2px solid rgba(255, 255, 255, 0.8);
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
  height: 36px;
  background: linear-gradient(to bottom, #6d6256 0%, #5a5046 100%);
  box-shadow: 0 2px 6px rgba(139, 125, 107, 0.4);
  z-index: 20;
  border-radius: 3px;
}

.minute-hand {
  width: 3px;
  height: 48px;
  background: linear-gradient(to bottom, #5a5046 0%, #4a4039 100%);
  box-shadow: 0 2px 6px rgba(139, 125, 107, 0.4);
  border-radius: 2px;
  z-index: 20;
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.second-hand {
  width: 2px;
  height: 54px;
  background: linear-gradient(to bottom, #c17b63 0%, #a65f47 100%);
  box-shadow: 0 2px 6px rgba(193, 123, 99, 0.5);
  border-radius: 1px;
  z-index: 25;
  transition: transform 0.05s cubic-bezier(0.4, 0, 0.2, 1);
}

/* Hero Text */
.hero-text {
  display: flex;
  flex-direction: column;
  gap: 12px;
  align-items: flex-start;
}

.date-display {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.day {
  font-size: 12px;
  font-weight: 600;
  color: rgba(109, 98, 86, 0.6);
  letter-spacing: 1.5px;
  text-transform: uppercase;
}

.date {
  font-size: 20px;
  font-weight: 600;
  color: #5a5046;
  letter-spacing: -0.5px;
}

.time-display {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-top: 4px;
}

.time-digit {
  font-size: 42px;
  font-weight: 300;
  color: #3d3530;
  letter-spacing: -2px;
  line-height: 1;
}

.time-separator {
  font-size: 42px;
  font-weight: 300;
  color: rgba(109, 98, 86, 0.3);
  line-height: 1;
  margin: 0 -4px;
}

.time-digit.seconds {
  color: rgba(109, 98, 86, 0.5);
  font-size: 36px;
}

.period {
  font-size: 18px;
  font-weight: 600;
  color: rgba(109, 98, 86, 0.7);
  margin-left: 2px;
}

/* Dashboard Grid */
.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(350px, 1fr));
  gap: 24px;
  flex: 1;
}

.dashboard-card {
  background: rgba(255, 255, 255, 0.7);
  border-radius: 20px;
  box-shadow:
    0 8px 24px rgba(139, 125, 107, 0.12),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.6);
  transition: all 0.3s ease;
  max-height: 450px;
  min-height: 300px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24px 24px 16px;
  border-bottom: 1px solid rgba(139, 125, 107, 0.1);
}

.card-title {
  font-size: 20px;
  font-weight: 700;
  color: #3d3530;
  letter-spacing: -0.5px;
}

.badge {
  background: linear-gradient(135deg, #c17b63 0%, #a65f47 100%);
  color: white;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(193, 123, 99, 0.3);
}

.card-content {
  flex: 1;
  padding: 20px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

/* Updates List */
.updates-list {
  flex: 1;
  overflow-y: auto;
  padding-right: 8px;
}

.updates-list::-webkit-scrollbar {
  width: 8px;
}

.updates-list::-webkit-scrollbar-track {
  background: rgba(139, 125, 107, 0.08);
  border-radius: 4px;
}

.updates-list::-webkit-scrollbar-thumb {
  background: rgba(139, 125, 107, 0.25);
  border-radius: 4px;
  transition: background 0.2s ease;
}

.updates-list::-webkit-scrollbar-thumb:hover {
  background: rgba(139, 125, 107, 0.4);
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  text-align: center;
  gap: 12px;
}

.empty-icon {
  width: 48px;
  height: 48px;
  color: rgba(139, 125, 107, 0.3);
  opacity: 0.6;
}

.empty-text {
  font-size: 14px;
  color: rgba(109, 98, 86, 0.5);
  font-weight: 500;
}

.update-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px 12px;
  border-radius: 10px;
  margin-bottom: 8px;
  background: rgba(255, 255, 255, 0.5);
  border: 1px solid rgba(139, 125, 107, 0.08);
  transition: all 0.2s ease;
}

.update-item:hover {
  background: rgba(255, 255, 255, 0.9);
  border-color: rgba(139, 125, 107, 0.15);
  transform: translateX(4px);
  box-shadow: 0 4px 12px rgba(139, 125, 107, 0.1);
}

.update-indicator {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: linear-gradient(135deg, #8b7d6b 0%, #6d6256 100%);
  margin-top: 6px;
  flex-shrink: 0;
  box-shadow: 0 2px 6px rgba(139, 125, 107, 0.3);
}

.update-indicator.upcoming {
  background: linear-gradient(135deg, #c17b63 0%, #a65f47 100%);
  box-shadow: 0 2px 6px rgba(193, 123, 99, 0.3);
}

.update-details {
  flex: 1;
  min-width: 0;
}

.update-date {
  font-size: 11px;
  font-weight: 700;
  margin-bottom: 4px;
  text-transform: uppercase;
  letter-spacing: 0.8px;
  color: rgba(109, 98, 86, 0.6);
}

.update-text {
  font-size: 14px;
  line-height: 1.5;
  color: #5a5046;
  word-wrap: break-word;
}

.notify-button {
  flex-shrink: 0;
  width: 32px;
  height: 32px;
  border-radius: 8px;
  border: none;
  background: rgba(139, 125, 107, 0.1);
  color: rgba(139, 125, 107, 0.5);
  cursor: pointer;
  transition: all 0.25s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
}

.notify-button:hover {
  background: rgba(139, 125, 107, 0.2);
  color: rgba(139, 125, 107, 0.8);
  transform: scale(1.08);
}

.notify-button.active {
  background: linear-gradient(135deg, #c17b63 0%, #a65f47 100%);
  color: white;
  box-shadow: 0 3px 12px rgba(193, 123, 99, 0.4);
}

.notify-button.active:hover {
  background: linear-gradient(135deg, #d08b73 0%, #b66f57 100%);
  box-shadow: 0 4px 16px rgba(193, 123, 99, 0.5);
}

.bell-icon {
  width: 18px;
  height: 18px;
}

/* Calendar Controls */
.calendar-controls {
  display: flex;
  align-items: center;
  gap: 4px;
}

.calendar-month {
  font-size: 15px;
  font-weight: 600;
  color: #5a5046;
  letter-spacing: -0.3px;
  width: 120px;
  text-align: center;
  flex-shrink: 0;
}

.nav-button {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  border: none;
  background: rgba(139, 125, 107, 0.1);
  color: #5a5046;
  font-size: 20px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.25s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.nav-button:hover {
  background: rgba(139, 125, 107, 0.2);
  transform: scale(1.08);
  color: #3d3530;
}

.calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 6px;
  margin-top: 8px;
  min-height: 200px;
}

.week-day {
  text-align: center;
  font-size: 11px;
  font-weight: 700;
  color: rgba(109, 98, 86, 0.6);
  padding: 8px 0;
  text-transform: uppercase;
  letter-spacing: 0.6px;
  min-height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.calendar-day {
  min-height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  color: #3d3530;
  cursor: pointer;
  transition: all 0.25s ease;
  background: rgba(255, 255, 255, 0.4);
  position: relative;
  border: 1px solid rgba(139, 125, 107, 0.08);
  padding: 4px;
}

.calendar-day:hover {
  background: rgba(255, 255, 255, 0.9);
  border-color: rgba(139, 125, 107, 0.2);
  transform: scale(1.08);
  box-shadow: 0 4px 12px rgba(139, 125, 107, 0.1);
}

.calendar-day.other-month {
  color: rgba(109, 98, 86, 0.25);
  background: transparent;
  border-color: transparent;
  cursor: default;
}

.calendar-day.other-month:hover {
  transform: none;
  box-shadow: none;
}

.calendar-day.today {
  background: linear-gradient(135deg, #c17b63 0%, #a65f47 100%);
  color: white;
  font-weight: 700;
  border-color: transparent;
  box-shadow: 0 4px 16px rgba(193, 123, 99, 0.4);
}

.calendar-day.today:hover {
  box-shadow: 0 6px 20px rgba(193, 123, 99, 0.5);
}

.calendar-day.selected {
  background: linear-gradient(135deg, #8b7d6b 0%, #6d6256 100%);
  color: white;
  font-weight: 700;
  border-color: transparent;
  box-shadow: 0 4px 16px rgba(139, 125, 107, 0.4);
}

.calendar-day.has-notification::after {
  content: "";
  position: absolute;
  bottom: 4px;
  left: 50%;
  transform: translateX(-50%);
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: linear-gradient(135deg, #c17b63 0%, #a65f47 100%);
  box-shadow: 0 1px 4px rgba(193, 123, 99, 0.6);
}

.calendar-day.today.has-notification::after {
  background: white;
  box-shadow: 0 1px 4px rgba(255, 255, 255, 0.6);
}

/* Responsive */
@media (max-width: 1400px) {
  .dashboard-grid {
    grid-template-columns: 1fr;
  }

  .calendar-card {
    order: -1;
  }
}

@media (max-width: 900px) {
  .wrapper {
    padding: 16px;
    gap: 16px;
  }

  .hero-content {
    flex-direction: column;
    padding: 32px 24px;
    gap: 32px;
  }

  .hero-text {
    align-items: center;
    text-align: center;
  }

  .greeting {
    font-size: 24px;
  }

  .time-display {
    justify-content: center;
  }

  .time-digit {
    font-size: 48px;
  }

  .time-digit.seconds {
    font-size: 40px;
  }

  .period {
    font-size: 20px;
  }

  .date {
    font-size: 20px;
  }

  .dashboard-card {
    border-radius: 16px;
    max-height: 400px;
    min-height: 280px;
  }

  .card-header {
    padding: 20px 20px 14px;
  }

  .card-content {
    padding: 16px;
  }
}

@media (max-width: 600px) {
  .wrapper {
    padding: 12px;
    gap: 12px;
  }

  .hero-section {
    border-radius: 16px;
  }

  .hero-content {
    padding: 24px 16px;
    gap: 24px;
  }

  .clock-face {
    width: 120px;
    height: 120px;
  }

  .clock-glow {
    width: 150px;
    height: 150px;
  }

  .greeting {
    font-size: 20px;
  }

  .time-digit {
    font-size: 40px;
  }

  .time-digit.seconds {
    font-size: 32px;
  }

  .period {
    font-size: 18px;
  }

  .dashboard-grid {
    gap: 12px;
  }

  .dashboard-card {
    border-radius: 12px;
    max-height: 350px;
    min-height: 250px;
  }

  .calendar-grid {
    gap: 3px;
    min-height: 180px;
  }

  .calendar-day {
    font-size: 11px;
    border-radius: 6px;
    min-height: 24px;
    padding: 2px;
  }

  .week-day {
    font-size: 9px;
    padding: 6px 0;
    min-height: 20px;
    letter-spacing: 0.4px;
  }
}

@media (max-width: 480px) {
  .calendar-grid {
    gap: 2px;
    min-height: 160px;
  }

  .calendar-day {
    font-size: 10px;
    border-radius: 4px;
    min-height: 22px;
    padding: 1px;
  }

  .week-day {
    font-size: 8px;
    padding: 4px 0;
    min-height: 18px;
    letter-spacing: 0.2px;
  }

  .calendar-controls {
    gap: 2px;
  }

  .calendar-month {
    font-size: 13px;
    width: 100px;
  }

  .nav-button {
    width: 28px;
    height: 28px;
    font-size: 16px;
  }
}
</style>
