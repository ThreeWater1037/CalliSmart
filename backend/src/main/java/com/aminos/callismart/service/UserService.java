package com.aminos.callismart.service;


import com.aminos.callismart.pojo.User;
import org.springframework.stereotype.Service;

@Service
public interface UserService {
    //注册
    User register(User user);
    //检查用户名是否重复
    User duplicateChecking(User user);
    //登录
    User login(User user);
}
