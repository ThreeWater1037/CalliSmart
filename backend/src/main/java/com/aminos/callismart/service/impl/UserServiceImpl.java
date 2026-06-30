package com.aminos.callismart.service.impl;


import com.aminos.callismart.mapper.UserMapper;
import com.aminos.callismart.pojo.User;
import com.aminos.callismart.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    //自动注入用户映射器
    @Autowired
    private UserMapper userMapper;

    //注册
    @Override
    public User register(User user) {
        //插入新用户
        User u;
        userMapper.insert(user);
        u=userMapper.getByUsername(user);
        return u;
    }

    //检查用户名是否重复
    @Override
    public User duplicateChecking(User user) {
        //根据用户名查询用户
        User u=userMapper.getByUsername(user);
        return u;
    }

    //登录
    @Override
    public User login(User user) {
        //根据用户名和密码查询用户
        User u=userMapper.getByUsernameAndPassword(user);
        return u;
    }
}
