package com.example.demo2.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo2.entity.User;
import com.example.demo2.mapper.UserMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private BCryptPasswordEncoder encoder;

    // 注册接口
    @PostMapping("/register")
    public String register(@RequestBody User user) {
        user.setPassword(encoder.encode(user.getPassword())); // 加密密文
        userMapper.insert(user);
        return "注册成功";
    }

    // 登录接口
    // UserController.java 登录逻辑建议修改为返回整个用户对象
    // UserController.java 核心代码
    // UserController.java 核心代码
    @PostMapping("/login")
    public Object login(@RequestBody User loginUser, HttpSession session) {
        User dbUser = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, loginUser.getUsername()));
        if (dbUser != null && encoder.matches(loginUser.getPassword(), dbUser.getPassword())) {
            if(dbUser.getStatus() == 0) return "您的账号已被禁用";
            session.setAttribute("user", dbUser);
            return dbUser; // 🚀 必须返回整个对象（包含id, username, role, status）
        }
        return "用户名或密码错误";
    }
}