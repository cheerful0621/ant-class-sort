package com.ant.dto;

import lombok.Data;

@Data
public class EmployeePageQueryDto {
    //真实姓名
    private String real_name;
    //学院id
    private Integer college_id;
    //专业ID
    private Integer major_id;
    //当前页码
    private Integer page;
    //每页数量
    private Integer pageSize;
    // 用户类型
    private Integer user_type;

}
