package com.qst.songList.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qst.domain.entity.ListMusic;
import com.qst.domain.entity.Mess;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author student
 * @since 2022-03-08
 */
public interface ListMusicService extends IService<ListMusic> {

    Mess addSong(Integer songId, Integer listId);

    Mess removeSong(Integer songId, Integer listId);
}
