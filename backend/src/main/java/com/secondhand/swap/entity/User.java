package com.secondhand.swap.entity;

import com.secondhand.swap.enums.RoleType;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class User {
    private String id;
    private String username;
    private String name;
    private String password;
    private String department;
    private RoleType role;
    private Integer creditScore;
    private Boolean enabled;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public User() {
        this.creditScore = 100;
        this.enabled = true;
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }
}
