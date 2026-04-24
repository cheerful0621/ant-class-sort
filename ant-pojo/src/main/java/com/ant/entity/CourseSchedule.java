package com.ant.entity;

import lombok.Data;

@Data
public class CourseSchedule {
    private Long id;
    private String courseName;// 课程名称
    private Integer weekDay;
    private Integer timeSlot;
    private Long roomId;
    private String roomName;
    private Long teacherId;
    private String teacherName;
    private Integer assessmentType;
    private Integer startWeek;
    private Integer endWeek;
    private Integer weeksType=0;
    private Long ScheduleRecordId;

}
