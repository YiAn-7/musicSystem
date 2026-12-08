package com.qst.songList.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qst.domain.entity.SongList;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author student
 * @since 2022-03-08
 */
public interface SongListMapper extends BaseMapper<SongList> {

    @Select("SELECT\n" +
            "song_list.*,\n" +
            "`user`.username\n" +
            "FROM\n" +
            "song_list ,\n" +
            "`user`\n" +
            "WHERE\n" +
            "song_list.`user` = `user`.id AND\n" +
            "song_list.`name` LIKE CONCAT('%', COALESCE(#{keyword}, ''), '%')")
    public List<SongList> search(@Param(value = "keyword") String keyword);

    @Select("SELECT\n" +
            "song_list.*,\n" +
            "`user`.username\n" +
            "FROM\n" +
            "song_list ,\n" +
            "`user`\n" +
            "WHERE\n" +
            "song_list.`user` = `user`.id \n" +
            "ORDER BY RAND() " +
            "LIMIT 10")
    public List<SongList> recommendList();

    @Select("SELECT\n" +
            "song_list.*,\n" +
            "`user`.username\n" +
            "FROM\n" +
            "song_list ,\n" +
            "`user`\n" +
            "WHERE\n" +
            "song_list.`user` = `user`.id AND\n" +
            "song_list.id = ${listId}")
    SongList getListById(@Param(value = "listId") Integer listId);
    @Select("SELECT\n" +
            "song_list.*\n" +
            "FROM\n" +
            "song_list ,\n" +
            "likelist\n" +
            "WHERE\n" +
            "song_list.id = likelist.listId AND\n" +
            "likelist.userId = ${id}")
    public List<SongList> getLikeSongList(@Param(value = "id")Integer id);
}
