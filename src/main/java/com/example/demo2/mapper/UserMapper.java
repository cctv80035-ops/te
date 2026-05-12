package com.example.demo2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo2.entity.User;
import org.apache.ibatis.annotations.Mapper; // 必须导入这个

@Mapper // 告诉 Spring，这是一个 MyBatis 的 Mapper 零件
public interface UserMapper extends BaseMapper<User> {
}