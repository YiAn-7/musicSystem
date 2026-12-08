import { Message } from "element-ui";
import {getUserInfo,settingUserInfo,editPassword,setHeadImage} from "../../api/setting"
const state = {};
const mutations = {};
const actions = {
  async setHeadImage(context, url) {
    const result=await setHeadImage(url);
    if(result.code!=20) throw new Error(result.message);
    return result;
  },
      // 设置用户信息
  setUserInfo({ commit }, userMessage) {
    return settingUserInfo(
      userMessage.username,
      userMessage.email,
      userMessage.phone,
      userMessage.about
    ).then((res) => {
      if (res.code == "20") {
        Message({
          type: "success",
          message: res.message,
        });
      } else if (res.code == "50") {
        Message({
          type: "error",
          message: res.message,
        });
      }
    });
  },
    // 获取用户信息
  gainUserInfo({ commit }) {
    return getUserInfo().then((res) => {
      localStorage.removeItem("userInfo");
      localStorage.setItem("userInfo", JSON.stringify(res.data.user));
    });
  },
    // 修改密码
  editPwd({ commit }, {oldPassword,newPassword}) {
    return editPassword({oldPassword,newPassword}).then((res) => {
      if (res.code == "20") {
        Message({
          type: "success",
          message: res.message,
        });
      } else if (res.code == "50") {
        Message({
          type: "error",
          message: "原密码错误",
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
