package com.example.userauth.service;

import com.example.userauth.dto.LoginDTO;
import com.example.userauth.dto.RegisterDTO;
import com.example.userauth.vo.LoginVO;
import com.example.userauth.vo.UserVO;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 用户注册
     * @param dto 注册请求参数
     */
    void register(RegisterDTO dto);

    /**
     * 用户登录
     * @param dto 登录请求参数
     * @return 登录成功返回令牌和用户信息
     */
    LoginVO login(LoginDTO dto);

    /**
     * 根据 ID 获取用户信息（不含密码）
     * @param userId 用户ID
     * @return 用户信息 VO
     */
    UserVO getUserById(Long userId);
}