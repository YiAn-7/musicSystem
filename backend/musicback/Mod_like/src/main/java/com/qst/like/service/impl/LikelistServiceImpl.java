package com.qst.like.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qst.domain.entity.Likelist;
import com.qst.domain.entity.Mess;
import com.qst.domain.entity.SongList;
import com.qst.domain.util.RedisUtils;
import com.qst.like.mapper.LikelistMapper;
import com.qst.like.mapper.SongListMapper;
import com.qst.like.service.LikelistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author student
 * @since 2022-03-08
 */
@Service
public class LikelistServiceImpl extends ServiceImpl<LikelistMapper, Likelist> implements LikelistService {

    @Autowired
    RedisUtils redisUtils;
    @Autowired
    SongListMapper songListMapper;
    @Override
    public Mess getList(Integer id) {
        List<SongList> list=null;
        try{
            list= (List<SongList>) redisUtils.get("likeListID_".concat(String.valueOf(id)));
            if(list==null||list.size()==0){
                list = songListMapper.getLikeSongList(id);
                redisUtils.set("likeListID_".concat(String.valueOf(id)),list,15L, TimeUnit.MINUTES);
            }
        }catch (Exception e){
            list = songListMapper.getLikeSongList(id);
            redisUtils.set("likeListID_".concat(String.valueOf(id)),list);
        }
        return Mess.success().data("list",list);
    }

    @Override
    public Mess addList(Integer listId, Integer id) {
        if(listId==null || songListMapper.selectById(listId)==null) return Mess.fail().mess("歌单不存在");
        QueryWrapper<Likelist> wrapper = new QueryWrapper<>();
        wrapper
                .eq("userId",id)
                .eq("listId",listId);
        if(count(wrapper)==0){
            Likelist likelist = new Likelist();
            likelist.setListId(listId);
            likelist.setUserId(id);
            save(likelist);
            refresh(id);
            return Mess.success().mess("收藏成功");
        }
        return Mess.fail().mess("您已收藏");
    }

    @Override
    public Mess removeList(Integer listId, Integer id) {
        QueryWrapper<Likelist> wrapper = new QueryWrapper<>();
        wrapper
                .eq("userId",id)
                .eq("listId",listId);
        if(remove(wrapper)){
            refresh(id);
            return Mess.success().mess("取消收藏");
        }else{
            return Mess.fail().mess("取消收藏失败");
        }
    }

    private void refresh(Integer userId) {
        redisUtils.remove("likeListID_"+userId);
        redisUtils.set("likeListID_"+userId,songListMapper.getLikeSongList(userId),15L,TimeUnit.MINUTES);
    }
}
