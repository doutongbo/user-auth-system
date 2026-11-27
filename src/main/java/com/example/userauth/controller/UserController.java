package com.example.userauth.controller;

import com.example.userauth.common.Result;
import com.example.userauth.dto.LoginDTO;
import com.example.userauth.dto.RegisterDTO;
import com.example.userauth.service.UserService;
import com.example.userauth.vo.LoginVO;
import com.example.userauth.vo.UserVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户接口控制器
 * 提供注册、登录、获取个人信息三个核心接口
 */
@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户注册
     * POST /api/register
     */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return Result.success("注册成功", null);
    }

    /**
     * 用户登录
     * POST /api/login
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        LoginVO loginVO = userService.login(dto);
        return Result.success("登录成功", loginVO);
    }

    /**
     * 获取当前登录用户信息
     * GET /api/user/info
     * 需要 JWT 认证（由 JwtAuthenticationFilter 拦截校验）
     */
    @GetMapping("/user/info")
    public Result<UserVO> getCurrentUser(HttpServletRequest request) {
        // 从 request 属性中获取过滤器解析后的用户ID
        Long userId = (Long) request.getAttribute("userId");
        UserVO userVO = userService.getUserById(userId);
        return Result.success(userVO);
    }

    /**
     * 用户退出登录（前端清除 token 即可，JWT 无状态）
     * POST /api/logout
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        // JWT 是无状态的，退出登录由前端清除 token 完成
        // 这里返回成功即可，实际可配合黑名单实现服务端失效
        return Result.success("已退出登录", null);
    }
}