package com.ant.antalgorithm.model;

import lombok.Data;

/**
 * 课程任务实体类 - 表示需要排课的课程任务
 * 蚁群算法中的"城市"，每只蚂蚁需要遍历的目标
 */
@Data
public class CourseTask {
    
    /**
     * 任务唯一标识
     */
    private Long taskId;
    
    /**
     * 课程ID
     */
    private Long courseId;
    
    /**
     * 课程名称
     */
    private String courseName;
    
    /**
     * 班级ID
     */
    private Long classId;
    
    /**
     * 班级名称
     */
    private String className;
    
    /**
     * 授课教师ID
     */
    private Long teacherId;
    
    /**
     * 教师姓名
     */
    private String teacherName;
    
    /**
     * 所需教室类型
     * 0: 普通教室, 1: 机房, 2: 物理实验教室, 3: 智慧教室, 4: 数电教室
     */
    private Integer requiredClassroomType;
    
    /**
     * 班级人数（用于判断教室容量）
     */
    private Integer studentCount;
    
    /**
     * 课程学分
     */
    private Double credit;
    
    /**
     * 课程类型
     * 1: 必修课, 2: 选修课, 3: 实践课
     */
    private Integer courseType;
    
    /**
     * 该课程需要排的节次数（每周需要上几次课）
     */
    private Integer weeklySessions;
    
    /**
     * 课程优先级（数值越大优先级越高）
     * 必修课 > 选修课 > 实践课
     */
    private Integer priority;
    
    /**
     * 是否上午优先（某些课程适合上午上课）
     */
    private Boolean preferMorning;
    
    /**
     * 是否连排优先（某些课程需要连排上课）
     */
    private Boolean preferConsecutive;
    
    public CourseTask() {
    }
    
    public CourseTask(Long taskId, Long courseId, String courseName, Long classId, 
                       String className, Long teacherId, String teacherName,
                       Integer requiredClassroomType, Integer studentCount) {
        this.taskId = taskId;
        this.courseId = courseId;
        this.courseName = courseName;
        this.classId = classId;
        this.className = className;
        this.teacherId = teacherId;
        this.teacherName = teacherName;
        this.requiredClassroomType = requiredClassroomType;
        this.studentCount = studentCount;
        this.weeklySessions = 1;
        this.priority = 50;
        this.preferMorning = false;
        this.preferConsecutive = false;
    }
}
