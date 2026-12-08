package com.qst.music.service;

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

    Mess RecommendSinger();

    Mess singerDetails(Integer id);
}
