package com.qst.like.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qst.domain.entity.Likelist;
import com.qst.domain.entity.Mess;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author student
 * @since 2022-03-08
 */
public interface LikelistService extends IService<Likelist> {

    Mess getList(Integer id);

    Mess addList(Integer listId, Integer id);

    Mess removeList(Integer listId, Integer id);
}
