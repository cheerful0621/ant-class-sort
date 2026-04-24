package com.ant.dto;

import lombok.Data;

@Data
public class CollegesPageQueryDTO {
    private Integer page;
    private Integer pageSize;
    private String college_name;
}
