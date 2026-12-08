import { Message } from "element-ui";
import {
    getUserManageData,
    getMusicManageData,
    getSingerMusicManageData,
    freezeUser,
    unfreezeUser,
    freezeMusic,
    unfreezeMusic,
    deleteMusic,
    editMusic,
    addMusic
  } from "@/api/manage";
const state = {
    userManageData: [], // 用户管理表格数据
    userManageTotal: 0,
    adminMusicManageData: [], // 歌曲管理表格数据（管理员登录）
    adminMusicManageTotal: 0,
    singerMusicManageData: [], // 歌曲管理表格数据（歌手登录）
    singerMusicManageTotal: 0,
};
const mutations = {
    SET_USER_MANAGE_DATA(state, payload) {
        state.userManageData = payload;
    },
    SET_UTOTAL(state, payload) {
        state.userManageTotal = payload;
    },
    SET_MUSIC_MANAGE_DATA(state, payload) {
        state.adminMusicManageData = payload;
    },
    SET_MTOTAL(state, payload) {
        state.adminMusicManageTotal = payload;
    },
    SET_SINGER_MUSIC_MANAGE_DATA(state, payload) {
        state.singerMusicManageData = payload;
      },
      SET_SINGER_MTOTAL(state, payload) {
        state.singerMusicManageTotal = payload;
      },
};
const actions = {
    // 获取用户管理表格数据
    getUserManageData({ commit }, { pn, size, keyword }) {
        return getUserManageData(pn, size, keyword).then((res) => {
            commit("SET_USER_MANAGE_DATA", res.data.page.records);
            commit("SET_UTOTAL", res.data.page.total);
        });
    },
    // 冻结用户
    freezeUser({ _ }, id) {
        return freezeUser(id).then((res) => {
            if (res.code == "20") {
                Message({
                    type: "success",
                    message: res.message,
                });
            }
        });
    },
    // 解冻用户
    unfreezeUser({ _ }, id) {
        return unfreezeUser(id).then((res) => {
            if (res.code == "20") {
                Message({
                    type: "success",
                    message: res.message,
                });
            }
        });
    },
    // 获取歌曲管理表格数据（管理员登录）
    getMusicManageData({ commit }, { pn, size, keyword }) {
        return getMusicManageData(pn, size, keyword).then((res) => {
            commit("SET_MUSIC_MANAGE_DATA", res.data.page.records);
            commit("SET_MTOTAL", res.data.page.total);
        });
    },
    // 冻结歌曲
    freezeMusic({ _ }, id) {
        return freezeMusic(id).then((res) => {
            if (res.code == "20") {
                Message({
                    type: "success",
                    message: res.message,
                });
            }
        });
    },
    // 解冻歌曲
    unfreezeMusic({ _ }, id) {
        return unfreezeMusic(id).then((res) => {
            if (res.code == "20") {
                Message({
                    type: "success",
                    message: res.message,
                });
            }
        });
    },
      // 获取歌曲管理表格数据（歌手登录）
  getSingerMusicManageData({ commit }, { pn, size, keyword }) {
    getSingerMusicManageData(pn, size, keyword).then((res) => {
      commit("SET_SINGER_MUSIC_MANAGE_DATA", res.data.page.records);
      commit("SET_SINGER_MTOTAL", res.data.page.total);
    });
},
      // 修改歌曲信息
  editMusic({ _ }, payload) {
    return editMusic(payload).then((res) => {
      if (res.code == "20") {
        Message({
          type: "success",
          message: res.message,
        });
      }
      return res;
    });
  },
    // 删除歌曲
    deleteMusic({ _ }, musicId) {
        return deleteMusic(musicId).then((res) => {
          if (res.code == "20") {
            Message({
              type: "success",
              message: res.message,
            });
          }
        });
      },
  // 添加歌曲
  addMusic({ _ }, payload) {
    return addMusic(payload).then((res) => {
      if (res.code == "20") {
        Message({
          type: "success",
          message: res.message,
        });
      }
      return res;
    });
  },      
   
};
export default {
    namespaced: true,
    state,
    mutations,
    actions,
};
