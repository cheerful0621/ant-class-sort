package com.ant.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Classroom {
    //主键id
    private int id;
    //教室名称
    private String classroomName;
    //可容纳人数
    private int capacity;
    //教室类型
    private int classroomType;
    //教室启用状态
    private int status;
    //创建时间
    private LocalDateTime createdAt;
    //修改时间
    private LocalDateTime updatedAt;
}