package com.qst.setting.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qst.domain.entity.Mess;
import com.qst.domain.entity.User;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author gxh
 * @since 2022-03-08
 */
public interface UserService extends IService<User> {

    Mess setMessage(User user, Integer id);

    Mess setPassword(String oldPassword, String newPassword, Integer id);

    Mess setIcon(String iconUrl, Integer id);
}
