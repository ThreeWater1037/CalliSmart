package com.aminos.callismart.controller;

import com.aminos.callismart.pojo.Result;
import com.aminos.callismart.pojo.User;
import com.aminos.callismart.service.UserService;
import com.aminos.callismart.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;


//登录模块控制器
@Slf4j
@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class LoginController {
    //自动注入用户服务
    @Autowired
    private UserService userService;

    //登录接口
    @PostMapping("/login")
    public Result login(@RequestBody User user){
        //记录日志
        log.info("用户登录:{}",user);
        User u =userService.login(user);
        //判断是否有该账号
        if (u!=null){
            //有账号就生成JWT密钥返回给前端
            Map<String, Object> claims=new HashMap<>();
            //将用户的id和用户名包装到密钥里
            claims.put("id",u.getId());
            claims.put("username",u.getUsername());
            String jwt = JwtUtils.generateJwt(claims);
            //将密钥返回给前端
            u.setJwt(jwt);
            return Result.success(u);
        }
        //没有账号返回错误
        return Result.error("用户名或密码错误");
    }

}
