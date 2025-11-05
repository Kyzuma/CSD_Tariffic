import { ref } from "vue";
import { API_CONFIG } from "@/config/api";
import { http } from "@/lib/http";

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
      console.error("Failed to load tariff insights", err);
      error.value = err;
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
