package com.ant.dto;

import lombok.Data;

@Data
public class ClassroomPageQueryDto {
    private String classroom_name;  // 教室名称模糊查询
    private Integer capacity;       // 容纳人数
    private Integer classroom_type;  // 教室类型: 0-普通, 1-机房, 2-物理实验, 3-智慧教室, 4-数电教室
    private Integer status;         // 状态: 0-禁用, 1-启用
    private Integer page;           // 当前页码
    private Integer pageSize;       // 每页数量
}
