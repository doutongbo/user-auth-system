package com.example.userauth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.userauth.dto.LoginDTO;
import com.example.userauth.dto.RegisterDTO;
import com.example.userauth.entity.User;
import com.example.userauth.exception.BusinessException;
import com.example.userauth.mapper.UserMapper;
import com.example.userauth.security.JwtUtil;
import com.example.userauth.service.UserService;
import com.example.userauth.vo.LoginVO;
import com.example.userauth.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * BCrypt 加密器 Bean
     */
    public static BCryptPasswordEncoder getEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    public void register(RegisterDTO dto) {
        // 1. 校验两次密码是否一致
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }

        // 2. 检查登录名是否已存在
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername())
        );
        if (count > 0) {
            throw new BusinessException("该登录名已被注册，请换一个");
        }

        // 3. 构造用户实体并加密密码
        User user = new User();
        user.setUsername(dto.getUsername());
        // BCrypt 自带随机盐，每次加密结果不同
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        // 4. 写入数据库
        userMapper.insert(user);
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        // 1. 根据登录名查询用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername())
        );

        // 2. 统一错误提示 - 不暴露"账号是否存在"的信息
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("登录名或密码错误");
        }

        // 3. 生成 JWT 令牌
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        // 4. 转换为 VO 返回（不含密码）
        UserVO userVO = convertToVO(user);

        return new LoginVO(token, jwtUtil.getExpirationSeconds(), userVO);
    }

    @Override
    public UserVO getUserById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return convertToVO(user);
    }

    /**
     * User 实体 → UserVO（敏感字段 password 不复制）
     */
    private UserVO convertToVO(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }
}