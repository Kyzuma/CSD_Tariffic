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
  if (err?.code === "ECONNABORTED")
    return {
      kind: "timeout",
      message: "The request took too long. Please try again.",
    };
  if (err?.message === "Network Error")
    return {
      kind: "network",
      message:
        "Unable to reach the server. Check your connection and try again.",
    };
  if (err?.response) {
    const status = err.response.status;
    const body = err.response.data;
    const detailCandidate =
      typeof body === "string"
        ? body
        : body?.message || body?.error || body?.detail || "";
    const detail =
      typeof detailCandidate === "string" ? detailCandidate.trim() : "";

    const fallbackMessage = (() => {
      if (status >= 500)
        return "The server encountered a problem. Please try again later.";
      if (status === 404) return "The requested resource could not be found.";
      if (status === 401)
        return "You are not authorised to perform this action.";
      if (status === 400)
        return "The request could not be processed. Please verify the details and try again.";
      return "The request could not be completed. Please try again.";
    })();

    return {
      kind: "http",
      status,
      message: detail || fallbackMessage,
    };
  }
  return {
    kind: "unknown",
    message: err?.message?.trim() || "Unexpected error. Please try again.",
  };
}

export function buildHttpErrorMessage(err) {
  const parsed = parseHttpError(err);
  const statusPrefix = parsed.status ? `[${parsed.status}] ` : "";
  return { parsed, message: `${statusPrefix}${parsed.message}` };
}
