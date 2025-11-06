export const API_CONFIG = {
  BASE_URL: import.meta.env.VITE_API_BASE_URL,
  RAG_BASE_URL: import.meta.env.VITE_RAG_BASE_URL ?? "http://localhost:5000",

  // API endpoints
  ENDPOINTS: {
    AUTH: "/auth",
    ADMIN_USERS: "/admin/users",
    CALCULATOR: "/calculator",
    COUNTRY: "/country",
    DESTINATION_CHARGE_TYPES: "/admin/destination-charge-types",
    DESTINATION_CHARGES: "/destinationCharges",
    HSCHAPTER: "/hscategories",
    HSCODES_FLAT: "/hscodesflat",
    HSHEADINGS: "/hsheadings",
    HSCODES: "/hscodes",
    NOTIFICATION_INTERVAL: "/setting/schedulerinterval",
    RAG_PREDICT: "/predict",
    TARIFFS: "/tariffs",
    TRADE_TERM_TYPES: "/admin/trade-term-types",
    USER_SAVED_TARIFFS: "/usersavedtariffs",
    USER_TARIFFS_SUBSCRIPTIONS: "/usertariffssubscriptions",
  },
};
