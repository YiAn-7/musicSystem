import request from "../utils/request";
export function setHeadImage(iconUrl) {
  return request({url:"/setting/setIcon",method:"post",params:{iconUrl}});
}

// 获取用户信息
export function getUserInfo() {
  return request({
    url: "/login/getInfo",
    method: "get",
  });
}

// 设置用户信息
export function settingUserInfo(username, email, phone, about) {
  return request({
    url: "/setting/setMessage",
    method: "post",
    data: { username, email, phone, about },
  });
}

// 修改密码
export function editPassword({ oldPassword, newPassword }) {
  return request({
    url: "/setting/setPassword",
    method: "POST",
    params: { oldPassword, newPassword },
  });
}
