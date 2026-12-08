package com.qst.songList.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qst.domain.entity.ListMusic;
import com.qst.domain.entity.Mess;
import com.qst.domain.entity.Music;
import com.qst.domain.entity.SongList;
import com.qst.domain.util.RedisUtils;
import com.qst.songList.mapper.LikelistMapper;
import com.qst.songList.mapper.ListMusicMapper;
import com.qst.songList.mapper.SongListMapper;
import com.qst.songList.service.SongListService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author student
 * @since 2022-03-08
 */
@Import(value = RedisUtils.class)
@Service
public class SongListServiceImpl extends ServiceImpl<SongListMapper, SongList> implements SongListService {
    @Autowired
    ListMusicMapper listMusicMapper;
    @Autowired
    SongListMapper songListMapper;
    @Autowired
    LikelistMapper likelistMapper;
    @Autowired
    RedisUtils redisUtils;
    // "likeListID_".concat("id")
    public List<SongList> getLikeList(Integer id) {
        List<SongList> list=null;
        try{
            list= (List<SongList>) redisUtils.get("likeListID_".concat(String.valueOf(id)));
            if(list==null||list.size()==0){
                list = songListMapper.getLikeSongList(id);
                redisUtils.set("likeListID_".concat(String.valueOf(id)),list,15L, TimeUnit.MINUTES);
            }
        }catch (Exception e){
            e.getMessage();
            list = songListMapper.getLikeSongList(id);
            redisUtils.set("likeListID_".concat(String.valueOf(id)),list,15L, TimeUnit.MINUTES);
        }
        return list;
    }
    @Override
    public Mess getSongList(Integer listId, Integer id) {
        SongList songList = songListMapper.getListById(listId);
        if (songList==null){
            return Mess.fail().mess("此歌单已被删除");
        }
        if(id!=null){
            List<SongList> list = getLikeList(id);
            for (SongList songList1 : list) {
                if(songList1.getId().equals(listId)){
                    songList.setIsLike(1);
                }
            }
        }
        List<Music> musicList=(List<Music>)redisUtils.get("musicListID_"+listId);
        if(musicList==null){
            musicList=listMusicMapper.getMusicListByListId(listId);
            redisUtils.set("musicListID_"+listId,musicList,15L,TimeUnit.MINUTES);
        }
        return Mess.success().data("listMessage",songList).data("musicList",musicList);
    }

    @Override
    public Mess createList(SongList songList,Integer id) {
        if(songList.getName()==null || songList.getName().trim().isEmpty()) return Mess.fail().mess("请输入歌单名称");
        songList.setId(null);
        if(songList.getImage()==null || songList.getImage().trim().isEmpty()) songList.setImage("http://localhost/file/image/pic1.png");
        try {
            songList.setCreateDate(LocalDate.now());
            songList.setUser(id);
            return save(songList)?Mess.success().mess("创建成功"):Mess.fail().mess("创建失败");
        }catch (Exception e){
            return Mess.fail().mess(e.getMessage());
        }
    }

    @Override
    public Mess search(String keyword) {
        List<SongList> search = songListMapper.search(keyword);

        return Mess.success().data("songList",search);
    }

    @Override
    public Mess recommendList() {
        List<SongList> lists = songListMapper.recommendList();
        return Mess.success().data("list",lists);
    }

    @Override
    public Mess getMySongList(Integer id) {
        QueryWrapper<SongList> wrapper = new QueryWrapper<>();
        wrapper.eq("user",id);
        List<SongList> lists = list(wrapper);
        return Mess.success().data("list",lists);
    }

    @Override
    public Mess removeSongList(Integer listId, Integer id) {
        SongList existing=getById(listId);
        if(existing==null || !id.equals(existing.getUser())) return Mess.fail().mess("只能删除自己的歌单");
        QueryWrapper<ListMusic> listMusicQueryWrapper = new QueryWrapper<>();
        listMusicQueryWrapper.eq("listid",listId);
        listMusicMapper.delete(listMusicQueryWrapper);
        QueryWrapper<SongList> wrapper = new QueryWrapper<>();
        wrapper
                .eq("user",id)
                .eq("id",listId);
        if(remove(wrapper)){
            com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.qst.domain.entity.Likelist> favorites = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
            favorites.eq("listId",listId);
            likelistMapper.delete(favorites);
            redisUtils.remove("likeListID_"+id);
            return Mess.success().mess("删除成功");
        }
        return Mess.fail().mess("删除失败");
    }
}
