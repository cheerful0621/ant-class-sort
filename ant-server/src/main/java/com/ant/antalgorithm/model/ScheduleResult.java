package com.ant.antalgorithm.model;

import lombok.Data;

import java.util.List;

/**
 * 课程安排结果 - 表示一个课程任务在特定时间和教室的安排
 * 这是蚁群算法最终输出的解
 */
@Data
public class ScheduleResult {
    
    /**
     * 安排ID
     */
    private Long id;
    
    /**
     * 课程任务
     */
    private CourseTask courseTask;
    
    /**
     * 安排的时间槽
     */
    private TimeSlot timeSlot;
    
    /**
     * 安排的教室
     */
    private ClassroomInfo classroom;
    
    /**
     * 开始周
     */
    private Integer startWeek;
    
    /**
     * 结束周
     */
    private Integer endWeek;
    
    /**
     * 周数类型
     * 0: 每周, 1: 单周, 2: 双周
     */
    private Integer weeksType;
    
    /**
     * 考核形式
     * 1: 考试, 2: 考察
     */
    private Integer assessmentType;
    
    /**
     * 是否成功安排
     */
    private Boolean scheduled;
    
    /**
     * 失败原因（如果安排失败）
     */
    private String failReason;
    
    /**
     * 适应度得分（蚁群算法评估用）
     */
    private Double fitnessScore;
    
    /**
     * 算法统计信息
     */
    private Object statistics;

    /**
     * 具体排课明细（仅顶层结果使用）
     */
    private List<ScheduleResult> scheduleItems;
    
    public ScheduleResult() {
        this.scheduled = false;
        this.weeksType = 0;
        this.assessmentType = 1;
    }
    
    public ScheduleResult(CourseTask task, TimeSlot slot, ClassroomInfo classroom) {
        this();
        this.courseTask = task;
        this.timeSlot = slot;
        this.classroom = classroom;
    }
    
    /**
     * 创建成功安排
     */
    public static ScheduleResult createSuccess(CourseTask task, TimeSlot slot, 
                                                ClassroomInfo classroom, 
                                                Integer startWeek, Integer endWeek) {
        ScheduleResult result = new ScheduleResult(task, slot, classroom);
        result.setScheduled(true);
        result.setStartWeek(startWeek);
        result.setEndWeek(endWeek);
        result.setFailReason(null);
        return result;
    }
    
    /**
     * 创建失败安排
     */
    public static ScheduleResult createFail(CourseTask task, String reason) {
        ScheduleResult result = new ScheduleResult();
        result.setCourseTask(task);
        result.setScheduled(false);
        result.setFailReason(reason);
        return result;
    }
    
    /**
     * 获取安排的唯一键（用于冲突检测）
     */
    public String getConflictKey() {
        return courseTask.getClassId() + "_" + timeSlot.getSlotId();
    }
    
    /**
     * 获取教师冲突键
     */
    public String getTeacherConflictKey() {
        return courseTask.getTeacherId() + "_" + timeSlot.getSlotId();
    }
}
