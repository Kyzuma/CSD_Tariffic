import axios from "axios";

// Your main backend client (uses cookies)
export const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "http://localhost:8080",
  withCredentials: true,
});
http.defaults.headers.common["Accept"] = "application/json";

// Your public client (no cookies, safe for external APIs)
export const httpPublic = axios.create({
  withCredentials: false,
});
httpPublic.defaults.headers.common["Accept"] = "application/json";

// Reuse your error parser
export function parseHttpError(err) {
  if (err.code === "ECONNABORTED")
    return { kind: "timeout", message: "The request took too long." };
  if (err.message === "Network Error")
    return { kind: "network", message: "Could not reach the server." };
  if (err.response) {
    const status = err.response.status;
    const body = err.response.data;
    const detail = typeof body === "string" ? body : body?.message;
    return {
      kind: "http",
      status,
      message: detail
        ? `HTTP ${status}: ${detail}`
        : `Server returned HTTP ${status}.`,
    };
  }
  return { kind: "unknown", message: err.message || "Unexpected error." };
}
