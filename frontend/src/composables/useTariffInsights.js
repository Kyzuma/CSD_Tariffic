import { ref } from "vue";
import { API_CONFIG } from "@/config/api";
import { http, parseHttpError } from "@/lib/http";

export function useTariffInsights() {
  const insights = ref(null);
  const loading = ref(false);
  const error = ref(null);

  const fetchInsights = async () => {
    loading.value = true;
    error.value = null;
    try {
      const { data } = await http.get(
        `${API_CONFIG.ENDPOINTS.TARIFFS}/public/insights`,
      );
      insights.value = data;
    } catch (err) {
      error.value = parseHttpError(err).message;
    } finally {
      loading.value = false;
    }
  };

  return {
    insights,
    loading,
    error,
    fetchInsights,
  };
}
