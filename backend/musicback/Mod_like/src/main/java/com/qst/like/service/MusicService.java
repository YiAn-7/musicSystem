package com.qst.like.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qst.domain.entity.Mess;
import com.qst.domain.entity.Music;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author student
 * @since 2022-03-08
 */
public interface MusicService extends IService<Music> {

    List<Music> getLikeMusic(Integer id);
}
