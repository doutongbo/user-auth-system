package com.example.userauth.vo;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户信息 VO（返回给前端，不含密码）
 */
public class UserVO implements Serializable {

    private Long id;              // 用户ID
    private String username;      // 登录名
    private String nickname;      // 昵称
    private String email;         // 邮箱
    private LocalDateTime createTime;  // 注册时间

    public UserVO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}