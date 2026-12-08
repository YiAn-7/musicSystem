package com.qst.singer.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qst.domain.entity.Log;
import com.qst.domain.entity.Mess;
import com.qst.domain.entity.Music;
import com.qst.domain.util.RedisUtils;
import com.qst.singer.mapper.LogMapper;
import com.qst.singer.mapper.MusicMapper;
import com.qst.singer.service.MusicService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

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
public class MusicServiceImpl extends ServiceImpl<MusicMapper, Music> implements MusicService {
    @Autowired
    LogMapper logMapper;

    @Autowired
    MusicMapper musicMapper;

    @Autowired
    RedisUtils redisUtils;

    @Override
    public Mess getMusic(String search,Integer id,Integer pn,Integer size) {
        Page<Music> page = new Page<>(pn,size);
        IPage<Music> musicIPage = musicMapper.searchMusic(page, search, id);
        return Mess.success().data("page",musicIPage);
    }

    @Override
    public Mess addMusic(Music music, Integer id) {
        if(music.getMusicName()==null || music.getMusicName().trim().isEmpty() || music.getMusicUrl()==null
                || music.getImageUrl()==null || music.getTimelength()==null || music.getTimelength()<=0) return Mess.fail().mess("请填写歌曲名称并上传有效音频和封面");
        music.setMusicId(null);
        if(music.getActivation()==null) music.setActivation(0);
        if(music.getActivation()!=0 && music.getActivation()!=1) return Mess.fail().mess("歌曲状态无效");
        music.setCreateTime(LocalDate.now());
        music.setFromSinger(id);
        List<String> tagList = music.getTagList();
        music.setTags(StringUtils.join(music.getTagList(),','));
        music.setListenNumb(0);
        save(music);
        redisUtils.invalidateMusic(music.getMusicId());
        Log log = new Log();
        log.setUserName("ID为 ".concat(id.toString().concat("的用户")));
        log.setDoSome("添加了歌曲");
        log.setMusicName("歌曲名为".concat(music.getMusicName()));
        log.setCreateDate(LocalDate.now());
        logMapper.insert(log);
        return Mess.success().mess("添加成功");
    }

    @Override
    public Mess updateMusic(Music music, Integer id) {
        Music existing=music.getMusicId()==null?null:getById(music.getMusicId());
        if(existing==null || !id.equals(existing.getFromSinger())) return Mess.fail().mess("只能编辑自己的歌曲");
        music.setFromSinger(id);
        music.setListenNumb(existing.getListenNumb());
        music.setCreateTime(existing.getCreateTime());
        if(existing.getActivation()==2) music.setActivation(2);
        else if(music.getActivation()!=null && music.getActivation()!=0 && music.getActivation()!=1) return Mess.fail().mess("歌曲状态无效");
        List<String> tagList = music.getTagList();
        music.setTags(StringUtils.join(music.getTagList(),','));
        updateById(music);
        Log log = new Log();
        log.setUserName("ID为 ".concat(id.toString().concat("的用户")));
        log.setDoSome("更新歌曲信息 歌曲名为：");
        log.setMusicName(music.getMusicName());
        log.setCreateDate(LocalDate.now());
        logMapper.insert(log);
        redisUtils.invalidateMusic(music.getMusicId());
        return Mess.success().mess("修改成功");
    }

    @Override
    public Mess deleteMusic(Integer musicId,Integer id) {
        Music existing=musicId==null?null:getById(musicId);
        if(existing==null || !id.equals(existing.getFromSinger())) return Mess.fail().mess("只能删除自己的歌曲");
        removeById(musicId);
        Log log = new Log();
        log.setDoSome("删除歌曲 歌曲ID为：");
        log.setUserName("ID为 ".concat(id.toString().concat("的用户")));
        log.setMusicName(id.toString());
        logMapper.insert(log);
        redisUtils.invalidateMusic(musicId);
        return Mess.success().mess("删除成功");
    }

    @Override
    public Mess getMessage(Integer id) {
        QueryWrapper<Music> wrapper = new QueryWrapper<>();
        wrapper.eq("from_singer",id);
        int count = count(wrapper);
        wrapper.orderByDesc("listen_numb").last("limit 5");
        List<Music> musicList = list(wrapper);
        return Mess.success().data("musicList",musicList).data("count",count).data("numb",musicMapper.getMusicNumb(id));
    }
}
