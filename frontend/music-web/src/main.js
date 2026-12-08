import { createApp } from "vue";
import App from "./App.vue";
import ElementPlus from "element-plus";
import "element-plus/dist/index.css";

import axios from "axios";
import VUEAxios from "vue-axios";

import router from "./router";
import store from "./store";

import "./assets/index.css";
import "./assets/icon.css";

import "swiper/css/swiper.css";


const app = createApp(App);

app.use(router);
app.use(ElementPlus);
app.use(store);
app.use(VUEAxios, axios);
app.mount("#app");