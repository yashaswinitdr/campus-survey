/**
 * Student Survey Application - Main Entry Point
 * Course: SWE 642 - Software Engineering for the World Wide Web
 * @author Yashaswini Tarigonda, Praharshitha Gatta
 * @date December 2024
 */

import { createApp } from "vue";
import App from "./App.vue";
import router from "./router";
import store from "./store";
import "./index.css";
import "./assets/custom.css";

createApp(App).use(router).use(store).mount("#app");
