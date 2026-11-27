package com.example.userauth.vo;

import java.io.Serializable;

/**
 * 登录成功响应 VO
 */
public class LoginVO implements Serializable {

    private String token;   // JWT 令牌
    private Long expiresIn; // 过期时间（秒）
    private UserVO user;    // 用户基本信息

    public LoginVO() {}

    public LoginVO(String token, Long expiresIn, UserVO user) {
        this.token = token;
        this.expiresIn = expiresIn;
        this.user = user;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public Long getExpiresIn() { return expiresIn; }
    public void setExpiresIn(Long expiresIn) { this.expiresIn = expiresIn; }

    public UserVO getUser() { return user; }
    public void setUser(UserVO user) { this.user = user; }
}