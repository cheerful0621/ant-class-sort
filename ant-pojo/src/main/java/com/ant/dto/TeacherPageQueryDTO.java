package com.ant.dto;

import lombok.Data;

@Data
public class TeacherPageQueryDTO {
    private Integer page;
    private Integer pageSize;
    private String name;
    private String collegeId;
    private String majorId;
}
