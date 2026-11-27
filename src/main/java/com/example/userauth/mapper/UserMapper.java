package com.example.userauth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.userauth.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户数据访问接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    // MyBatis Plus 已提供基础 CRUD 方法，无需额外定义
}