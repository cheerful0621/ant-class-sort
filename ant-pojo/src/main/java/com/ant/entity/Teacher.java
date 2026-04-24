package com.ant.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Teacher {
    /**
     * 教师ID
     */
    private Long id;
    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 教师姓名
     */
    private String name;

    /**
     * 性别 (0-男 1-女)
     */
    private Integer gender;

    /**
     * 学院ID
     */
    private Long collegeId;

    /**
     * 专业ID
     */
    private Long majorId;

    /**
     * 职称
     */
    private String title;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 是否为导师 (0-否 1-是)
     */
    private Integer isInstructor;

    /**
     * 状态 (0-禁用 1-启用)
     */
    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
