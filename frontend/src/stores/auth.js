import { defineStore } from "pinia";
import { ref } from "vue";
import { fetchMe as apiFetchMe } from "@/lib/authApi";
import { connectWebSocket, disconnectWebSocket } from "@/lib/websocketService";

const STORAGE_KEY = "me";

export const useAuthStore = defineStore("auth", () => {
  const me = ref(null);

  function loadFromStorage() {
    const raw = sessionStorage.getItem(STORAGE_KEY);
    if (!raw) {
      me.value = null;
      return null;
    }
    try {
      me.value = JSON.parse(raw);
      return me.value;
    } catch (e) {
      sessionStorage.removeItem(STORAGE_KEY);
      me.value = null;
      return null;
    }
  }

  function setMe(v) {
    // console.log("[AuthStore] setMe called with:", v);
    if (v == null) {
      sessionStorage.removeItem(STORAGE_KEY);
      me.value = null;
      // Disconnect WebSocket on logout
      disconnectWebSocket();
      return;
    }
    me.value = v;
    try {
      sessionStorage.setItem(STORAGE_KEY, JSON.stringify(v));
      
      // Connect WebSocket on successful login
      const userId = v.sub || v.userId || v.id;
      if (userId) {
        try {

          connectWebSocket(userId);
        } catch (error) {
          console.warn("[AuthStore] WebSocket connection failed, continuing without notifications:", error.message);
        }
      }
    } catch (e) {
      console.error("Failed to write me to sessionStorage", e);
    }
  }

  async function fetchAndSetMe() {
    try {
      const data = await apiFetchMe();
      if (data) {
        setMe(data);
        return data;
      }
      setMe(null);
      return null;
    } catch (err) {
      setMe(null);
      return null;
    }
  }

  // init
  loadFromStorage();

  if (typeof window !== "undefined") {
    window.addEventListener("storage", (e) => {
      if (e.storageArea === sessionStorage && e.key === STORAGE_KEY) {
        loadFromStorage();
      }
    });
  }

  return { me, setMe, fetchAndSetMe };
});
