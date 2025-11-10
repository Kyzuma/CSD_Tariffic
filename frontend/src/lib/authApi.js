import { API_CONFIG } from "@/config/api";
import { http } from "@/lib/http";

// GET /auth/me — returns JWT claims when authenticated
export async function fetchMe() {
  try {
    const { data } = await http.get(`${API_CONFIG.ENDPOINTS.AUTH}/me`); // cookies sent automatically
    return data;
  } catch (_error) {
    return null;
  }
}

// Try /auth/me; if 401, try /auth/refresh once, then re-check /auth/me.
export async function ensureAuth() {
  try {
    return await fetchMe();
  } catch (err) {
    if (err && err.response && err.response.status === 401) {
      try {
        await http.post(`${API_CONFIG.ENDPOINTS.AUTH}/refresh`, {}); // silent refresh via cookie
        return await fetchMe();
      } catch (_err) {
        return null;
      }
    }
    return null;
  }
}
