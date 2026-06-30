package com.aminos.callismart.controller;


import com.aminos.callismart.pojo.Result;
import com.aminos.callismart.pojo.User;
import com.aminos.callismart.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

//注册模块控制器
@Slf4j
@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class RegController {
    //自动注入用户服务
    @Autowired
    private UserService userService;
    //注册接口
    @PostMapping("/reg")
    public Result register(@RequestBody User user){
        //记录日志
        log.info("用户注册:{}",user);
        //先判断此用户名是否已存在
        User temp=userService.duplicateChecking(user);
        if(temp!=null){
            //存在报错
            return Result.error("用户名已存在");
        }
        //不存在注册此账号
        User u =userService.register(user);
        return Result.success(u);
    }

}
