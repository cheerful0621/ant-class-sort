package com.ant.entity;

import io.swagger.models.auth.In;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Student {
    //学生ID
    private Integer id;
    //用户ID
    private Integer user_id;
    //学号
    private String student_no;
    //姓名
    private String name;
    //性别
    private Integer gender;
    //学院ID
    private Integer college_id;
    //专业ID
    private Integer major_id;
    //班级ID
    private Integer class_id;
    //手机号
    private String phone;
    //电子邮箱
    private String email;
    //状态
    private Integer status;
    //创建时间
    private LocalDateTime created_at;
    //更新时间
    private LocalDateTime updated_at;
}
