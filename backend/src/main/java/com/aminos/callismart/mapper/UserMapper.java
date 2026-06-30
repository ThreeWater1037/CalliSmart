package com.aminos.callismart.mapper;

import com.aminos.callismart.pojo.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {


    //插入新用户
    @Insert("insert into users (username, password) "+
    "values (#{username},#{password})")
    void insert(User user);

    //根据用户名查询用户
    @Select("select * from users where username=#{username}")
    User getByUsername(User user);

    //根据用户名和密码查询用户
    @Select("select * from users where username=#{username} and password=#{password}")
    User getByUsernameAndPassword(User user);
}
