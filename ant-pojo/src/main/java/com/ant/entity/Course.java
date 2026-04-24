package com.ant.entity;

import lombok.Data;

@Data
public class Course {
    private String courseName;// 课程名称
    private Integer index;// 教师姓名
    private String className;
    private String teacherName;
    private Integer section_end;
    private Integer startWeek;
    private Integer endWeek;
    private Integer weekType;
}
