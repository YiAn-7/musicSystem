package com.qst.admin.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qst.admin.mapper.MusicMapper;
import com.qst.admin.mapper.UserMapper;
import com.qst.admin.service.UserService;
import com.qst.domain.entity.Mess;
import com.qst.domain.entity.Music;
import com.qst.domain.entity.User;
import com.qst.domain.util.RedisUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author gxh
 * @since 2022-03-08
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Autowired
    MusicMapper musicMapper;
    @Autowired
    RedisUtils redisUtils;

    @Override
    public Mess searchUser(Integer pn, Integer size, String keyword) {
        Page<User> userPage = new Page<>(pn, size);
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper
                .and(e->{
                    e
                            .like("username",keyword)
                            .or()
                            .like("id",keyword)
                            .or()
                            .like("phone",keyword)
                            .or()
                            .like("email",keyword);

                })
                .and(e->{
                    e.ne("role",0);
                });
        Page<User> page = page(userPage, wrapper);
        page.getRecords().forEach(user -> user.setPassword(null));
        return Mess.success().data("page",page);
    }

    @Override
    public Mess freezeUser(Integer userId) {
        User target=getById(userId);
        if(target==null || target.getRole()==0) return Mess.fail().mess("用户不存在或不能冻结管理员");
        UpdateWrapper<User> userWrapper=new UpdateWrapper<>();
        UpdateWrapper<Music> musicWrapper=new UpdateWrapper<>();
        userWrapper.eq("id",userId).setSql("activation = 1");
        update(userWrapper);
        musicMapper.selectList(new QueryWrapper<Music>().eq("from_singer",userId)).forEach(m -> redisUtils.invalidateMusic(m.getMusicId()));
        musicWrapper.eq("from_singer",userId).eq("activation",0).set("activation",3);
        musicMapper.update(null,musicWrapper);
        return Mess.success().mess("冻结成功");
    }
    @Override
    public Mess unFreezeUser(Integer userId) {
        User target=getById(userId);
        if(target==null || target.getRole()==0) return Mess.fail().mess("用户不存在或不能解冻管理员");
        UpdateWrapper<User> userWrapper=new UpdateWrapper<>();
        UpdateWrapper<Music> musicWrapper=new UpdateWrapper<>();
        userWrapper.eq("id",userId).setSql("activation = 0");
        update(userWrapper);
        musicMapper.selectList(new QueryWrapper<Music>().eq("from_singer",userId)).forEach(m -> redisUtils.invalidateMusic(m.getMusicId()));
        musicWrapper.eq("from_singer",userId).eq("activation",3).set("activation",0);
        musicMapper.update(null,musicWrapper);
        return Mess.success().mess("解冻成功");
    }

}
