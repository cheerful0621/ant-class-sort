package com.ant.dto;

import lombok.Data;

@Data
public class EmployeeDto {
    //用户名
    private String username;
    //密码
    private String password;
    //用户类型
    private Integer user_type;
    //真实姓名
    private String real_name;
    //所属学院ID
    private Integer college_id;
    //状态
    private Integer status;
    //学号
    private String student_no;
    //电话号码
    private String phone;
    //邮箱
    private String email;
    //性别
    private Integer gender;
    //专业ID
    private Integer major_id;
    //班级ID
    private Integer class_id;
}
