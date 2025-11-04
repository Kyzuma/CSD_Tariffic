import { createApp } from "vue";
import "./style.css";
import App from "./App.vue";
import router from "./router.js";
import { createPinia } from "pinia";
import { $toast } from "./components/ToastTariff.vue";

const app = createApp(App);
const pinia = createPinia();

app.config.globalProperties.$toast = $toast;
app.use(pinia);
app.use(router);
app.mount("#app");
