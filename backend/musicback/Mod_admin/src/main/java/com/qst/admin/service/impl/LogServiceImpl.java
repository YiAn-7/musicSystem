package com.qst.admin.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qst.admin.mapper.LogMapper;
import com.qst.admin.mapper.MusicMapper;
import com.qst.admin.mapper.UserMapper;
import com.qst.admin.service.LogService;
import com.qst.domain.entity.Log;
import com.qst.domain.entity.Mess;
import com.qst.domain.entity.Music;
import com.qst.domain.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author student
 * @since 2022-03-08
 */
@Service
public class LogServiceImpl extends ServiceImpl<LogMapper, Log> implements LogService {
    @Autowired
    UserMapper userMapper;
    @Autowired
    MusicMapper musicMapper;
    @Override
    public Mess getLog(Integer pn, Integer size) {
        Page<Log> page = new Page<>(pn, size);
        QueryWrapper<Log> logQueryWrapper = new QueryWrapper<>();
        logQueryWrapper.orderByDesc("create_date");
        QueryWrapper<User> userWrapper = new QueryWrapper<User>();
        userWrapper.eq("role",1);
        Integer singNumb=userMapper.selectCount(userWrapper);
        userWrapper=new QueryWrapper<>();
        userWrapper.eq("role",2);
        Integer userNumb=userMapper.selectCount(userWrapper);
        page(page,logQueryWrapper);
        singNumb=userMapper.selectCount(new QueryWrapper<User>().eq("role",1).eq("activation",0));
        userNumb=userMapper.selectCount(new QueryWrapper<User>().eq("role",2).eq("activation",0));
        return Mess.success().data("logs",page).data("regSinger",singNumb).data("regUser",userNumb).data("musicNumb",musicMapper.selectCount(new QueryWrapper<>()));
    }
}
