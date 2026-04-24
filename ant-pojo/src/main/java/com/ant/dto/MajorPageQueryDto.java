package com.ant.dto;

import lombok.Data;

@Data
public class MajorPageQueryDto {
    private String major_name;// 专业名称


    private Integer college_id;// 所属学院id

    private Integer page;// 当前页码

    private Integer pageSize;// 每页显示记录数
}
