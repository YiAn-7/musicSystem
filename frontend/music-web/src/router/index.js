import { createRouter, createWebHashHistory } from "vue-router";
import Home from "../views/Home/index.vue";
import Login from "../views/Mine/Login.vue"

const routes = [
  {
    path: "/",
    name: "home",
    component: Home,
    meta: { title: "推荐" },
  },
  {
    path: "/rank",
    name: "rank",
    component: () => import("../views/Rank/index.vue"),
    meta: { title: "排行" },
  },
  {
    path: "/songlist",
    name: "songlist",
    component: () => import("../views/Songlist/index.vue"),
    meta: { title: "歌单" },
  },
  {
    path: "/songlist/:id",
    name: "songlistDetail",
    component: () => import("../views/Songlist/songlistDetail.vue"),
    meta: { title: "歌单详情" },
  },
  {
    path: "/mine",
    name: "mine",
    component: () => import("../views/Mine/index.vue"),
    meta: { title: "我的" },
  },
  {
    path: "/mine/list/:value/:title",
    name: "Like",
    component: () => import("../views/Mine/MineList.vue"),
  },
  {
    path: "/mine/set/:value",
    name: "Set",
    component: () => import("../views/Mine/Set/SetList.vue"),
    meta: { title: "设置" },
  },
  {
    path: "/rank/:value",
    name: "rankDetail",
    component: () => import("../views/Rank/rankDetail.vue"),
    meta: { title: "排行详情" },
  },
  {
    path: "/singer",
    name: "singer",
    component: () => import("../views/Singer/index.vue"),
    meta: { title: "歌手" },
  },
  {
    path: "/singer/songs/:singerId",
    name: "singerSongs",
    component: () => import("../views/Singer/singerSongs.vue"),
    meta: { title: "歌手歌曲列表" },
  },
  {
    path: "/login",
    name: "Login",
    component: Login,
    meta: { title: "登录" },
  },
  {
    path: "/register",
    name: "register",
    component: () => import("../views/Mine/Register.vue"),
    meta: { title: "注册" },
  },
  {
    path: "/search",
    name: "search",
    component: () => import("../views/Search/index.vue"),
    meta: { title: "搜索" },
  },
  {
    path: "/createSongList/:listId",
    name: "createSongList",
    component: () => import("../views/Mine/CreateSongList/CreateSongList.vue"),
    meta: { title: "创建歌单" },
  },
  // {
  //   path: "/activate",
  //   name: "Activate",
  //   component: () => import("../views/Activate.vue"),
  //   meta: { title: "激活账号成功提示" },
  // },
];

const router = createRouter({
  history: createWebHashHistory(),
  routes,
});

export default router;