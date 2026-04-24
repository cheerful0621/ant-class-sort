package com.ant.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Employee {
    //用户ID
    private Integer id;
    // 用户名
    private String username;
    //密码
    private String password;
    //用户类型
    private Integer userType;
    //真名
    private String realName;
    //所属学院ID
    private Integer collegeId;
    //状态
    private Integer status; // 状态
    //创建时间
    private LocalDateTime createdAt; // 创建时间
}
