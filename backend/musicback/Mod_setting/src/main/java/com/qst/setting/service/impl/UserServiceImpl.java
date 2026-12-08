package com.qst.setting.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qst.domain.entity.Mess;
import com.qst.domain.entity.User;
import com.qst.domain.util.MD5Utils;
import com.qst.domain.util.CheckUtil;
import com.qst.setting.mapper.UserMapper;
import com.qst.setting.service.UserService;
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
    @Override
    public Mess setMessage(User user, Integer id) {
        if(user.getUsername()==null || user.getUsername().trim().isEmpty()
                || user.getEmail()==null || !CheckUtil.isEmail(user.getEmail())
                || user.getPhone()==null || !CheckUtil.checkPhone(user.getPhone())) {
            return Mess.fail().mess("请填写有效的用户名、邮箱和手机号");
        }
        try {
            QueryWrapper<User> wrapper = new QueryWrapper<>();
            wrapper
                    .eq("username",user.getUsername())
                    .or().eq("email",user.getEmail())
                    .or().eq("phone",user.getPhone());
            User user1 = getOne(wrapper);
            if(user1==null||user1.getId().equals(id)){
                User safe = new User();
                safe.setId(id);
                safe.setUsername(user.getUsername().trim());
                safe.setEmail(user.getEmail());
                safe.setPhone(user.getPhone());
                safe.setAbout(user.getAbout());
                updateById(safe);
                return Mess.success().mess("更新成功");
            }else if(user1.getUsername().equals(user.getUsername())){
                return Mess.fail().mess("用户名已存在");
            }else if(user1.getEmail().equals(user.getEmail())){
                return Mess.fail().mess("邮箱已存在");
            }else if(user1.getPhone().equals(user.getPhone())){
                return Mess.fail().mess("手机号已存在");
            }else {
                return Mess.fail().mess("其他错误");
            }
        }catch (Exception e){
            System.out.println(e.getMessage());
            return Mess.fail().mess("用户信息已存在");
        }
    }

    @Override
    public Mess setPassword(String oldPassword, String newPassword, Integer id) {
        if(oldPassword==null || newPassword==null || newPassword.length()<6 || newPassword.length()>64) {
            return Mess.fail().mess("新密码长度应为6至64位");
        }
        User user = getById(id);
        if(user==null) return Mess.fail().mess("用户不存在");
        String odpassword=MD5Utils.stringToMD5(oldPassword);
        if(user.getPassword().equals(odpassword)){
            user.setPassword(MD5Utils.stringToMD5(newPassword));
            updateById(user);
            return Mess.success().mess("修改成功");
        }
        return Mess.fail().mess("密码错误");
    }

    @Override
    public Mess setIcon(String iconUrl, Integer id) {
        UpdateWrapper<User> wrapper = new UpdateWrapper<>();
        wrapper.eq("id",id).set("image_url",iconUrl);
        return update(wrapper)?Mess.success().mess("更新成功"):Mess.fail().mess("更新失败");
    }
}
