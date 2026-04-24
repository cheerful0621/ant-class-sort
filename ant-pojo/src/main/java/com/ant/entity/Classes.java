package com.ant.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Classes {
    private Long id;
    private String className;
    private Integer teacherId;
    private Integer weeklySessions;
    private Integer startWeek;
    private Integer endWeek;
    private Integer classRoomType;
    private Boolean testType;
}
