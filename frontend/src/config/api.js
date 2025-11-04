export const API_CONFIG = {
  BASE_URL: import.meta.env.VITE_API_BASE_URL,

  // API endpoints
  ENDPOINTS: {
    TARIFFS: "/tariffs",
    COUNTRY: "/country",
    HSCHAPTER: "/hscategories",
    HSHEADINGS: "/hsheadings",
    HSCODES: "/hscodes",
    USER_SAVED_TARIFFS: "/usersavedtariffs",
    TRADE_TERM_TYPES: "/admin/trade-term-types",
    DESTINATION_CHARGE_TYPES: "/admin/destination-charge-types",
    DESTINATION_CHARGES: "/destinationCharges",
    CALCULATOR: "/calculator",
    NOTIFICATION_INTERVAL: "/setting/schedulerinterval",
  },
};
