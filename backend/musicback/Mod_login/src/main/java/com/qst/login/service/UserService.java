package com.qst.login.service;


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

    Mess register(User user);

    Mess login(User user);

    Mess getInfo(Integer id);

    String activation(String token);
}
