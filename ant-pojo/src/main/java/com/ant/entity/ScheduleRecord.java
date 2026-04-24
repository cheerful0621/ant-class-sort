package com.ant.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ScheduleRecord {
    private Integer id;
    private String name;
    private String classTime;
    private Long collegeId;
    private String collegeName;
    private Long majorId;
    private String majorName;
    private Long createdId;
    private LocalDateTime createdAt;
}
