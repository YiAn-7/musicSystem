package com.qst.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qst.domain.entity.Music;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author student
 * @since 2022-03-08
 */
public interface MusicMapper extends BaseMapper<Music> {
    @Select("SELECT\n" +
            "music.*,\n" +
            "user.username\n" +
            "FROM\n" +
            "user ,\n" +
            "music\n" +
            "WHERE\n" +
            "user.id = music.from_singer AND\n" +
            "music.music_name LIKE CONCAT('%', COALESCE(#{Search}, ''), '%')")
    IPage<Music> SearchMusic(Page page, @Param(value ="Search" ) String Search);
}
