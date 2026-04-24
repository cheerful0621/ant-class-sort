package com.ant.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClassCourseSchedule {
    private Long id;
    private Long classId;
    private Long courseScheduleId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
