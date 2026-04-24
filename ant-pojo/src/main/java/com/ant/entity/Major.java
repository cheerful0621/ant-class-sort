package com.ant.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Major {
    // 主键id
    private Integer id;

    // 专业名称
    private String majorName;

    // 专业代码
    private String majorCode;

    // 所属学院id
    private Integer collegeId;

    // 学制
    private Integer studyDuration;

    // 描述
    private String description;

    // 创建时间
    private LocalDateTime createdAt;

    // 修改时间
    private LocalDateTime updatedAt;
}
