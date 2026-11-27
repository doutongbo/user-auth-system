package com.example.userauth.dto;

import jakarta.validation.constraints.NotBlank;

import java.io.Serializable;

/**
 * 登录请求 DTO
 */
public class LoginDTO implements Serializable {

    /** 登录名 */
    @NotBlank(message = "登录名不能为空")
    private String username;

    /** 密码 */
    @NotBlank(message = "密码不能为空")
    private String password;

    public LoginDTO() {}

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}