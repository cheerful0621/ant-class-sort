package com.ant.antalgorithm.constraint;

import com.ant.antalgorithm.model.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 排课约束检查器
 * 
 * 约束是排课问题中必须满足的条件
 * 蚁群算法在构建解的过程中需要不断检查约束
 * 如果违反约束，则该解路径无效
 * 
 * 约束分类：
 * 1. 硬约束（必须满足）
 *    - 班级同一时间只能有一门课
 *    - 教师同一时间只能教一门课
 *    - 教室同一时间只能容纳一个班
 *    - 教室类型必须匹配
 *    - 教室容量必须满足
 * 
 * 2. 软约束（尽量满足）
 *    - 课程偏好时间（如体育课不排上午）
 *    - 教室利用率均衡
 *    - 课程分散安排
 */
@Slf4j
@Component
public class ScheduleConstraintChecker {
    
    /**
     * 硬约束检查
     * @param task 课程任务
     * @param slot 时间槽
     * @param classroom 教室
     * @param existingSchedules 已有的排课安排
     * @return 约束冲突描述，null表示无冲突
     */
    public String checkHardConstraints(CourseTask task, TimeSlot slot, 
                                        ClassroomInfo classroom,
                                        List<ScheduleResult> existingSchedules) {
        // 1. 检查班级时间冲突
        for (ScheduleResult existing : existingSchedules) {
            if (existing.getCourseTask().getClassId().equals(task.getClassId()) &&
                existing.getTimeSlot().getSlotId().equals(slot.getSlotId())) {
                return String.format("班级%s在%s已有课程%s", 
                    task.getClassName(), slot.getSlotName(), existing.getCourseTask().getCourseName());
            }
        }
        
        // 2. 检查教师时间冲突
        for (ScheduleResult existing : existingSchedules) {
            if (existing.getCourseTask().getTeacherId().equals(task.getTeacherId()) &&
                existing.getTimeSlot().getSlotId().equals(slot.getSlotId())) {
                return String.format("教师%s在%s已有课程%s", 
                    task.getTeacherName(), slot.getSlotName(), existing.getCourseTask().getCourseName());
            }
        }
        
        // 3. 检查教室时间冲突
        for (ScheduleResult existing : existingSchedules) {
            if (existing.getClassroom() != null &&
                existing.getClassroom().getId().equals(classroom.getId()) &&
                existing.getTimeSlot().getSlotId().equals(slot.getSlotId())) {
                return String.format("教室%s在%s已有课程%s", 
                    classroom.getClassroomName(), slot.getSlotName(), existing.getCourseTask().getCourseName());
            }
        }
        
        // 4. 检查教室类型匹配
        if (task.getRequiredClassroomType() != null && task.getRequiredClassroomType() > 0) {
            if (!classroom.getClassroomType().equals(task.getRequiredClassroomType())) {
                return String.format("课程需要%s，但教室为%s", 
                    getClassroomTypeName(task.getRequiredClassroomType()),
                    getClassroomTypeName(classroom.getClassroomType()));
            }
        }
        
        // 5. 检查教室容量
        if (task.getStudentCount() > classroom.getCapacity()) {
            return String.format("班级人数%d超过教室容量%d", 
                task.getStudentCount(), classroom.getCapacity());
        }
        
        return null;
    }
    
    /**
     * 软约束评分
     * @param task 课程任务
     * @param slot 时间槽
     * @param classroom 教室
     * @return 评分，越高越好
     */
    public double evaluateSoftConstraints(CourseTask task, TimeSlot slot, ClassroomInfo classroom) {
        double score = 1.0;
        
        // 1. 时间偏好评分
        if (task.getPreferMorning() != null && task.getPreferMorning()) {
            if (!slot.getIsMorning()) {
                score *= 0.8;
            }
        }
        
        // 2. 容量利用率评分（理想利用率为70%-100%）
        double utilization = (double) task.getStudentCount() / classroom.getCapacity();
        if (utilization >= 0.7 && utilization <= 1.0) {
            score *= 1.2;
        } else if (utilization >= 0.5 && utilization < 0.7) {
            score *= 1.0;
        } else if (utilization < 0.5) {
            score *= 0.8;
        }
        
        // 3. 周五下午降低评分
        if (slot.getWeekDay() == 5 && slot.getTimeSlot() >= 3) {
            score *= 0.9;
        }
        
        // 4. 晚上课程降低评分
        if (slot.getTimeSlot() >= 4) {
            score *= 0.95;
        }
        
        return score;
    }
    
    /**
     * 检查是否所有课程都已安排
     */
    public boolean isFullyScheduled(List<CourseTask> tasks, List<ScheduleResult> results) {
        return tasks.size() == results.size();
    }
    
    /**
     * 获取未安排的课程
     */
    public List<CourseTask> getUnscheduledTasks(List<CourseTask> tasks, 
                                                  List<ScheduleResult> results) {
        Set<Long> scheduledCourseIds = new HashSet<>();
        for (ScheduleResult result : results) {
            scheduledCourseIds.add(result.getCourseTask().getCourseId());
        }
        
        List<CourseTask> unscheduled = new ArrayList<>();
        for (CourseTask task : tasks) {
            if (!scheduledCourseIds.contains(task.getCourseId())) {
                unscheduled.add(task);
            }
        }
        return unscheduled;
    }
    
    /**
     * 计算课程分散度（同一课程的不同课时应该分散）
     */
    public double calculateDistributionScore(List<ScheduleResult> results, CourseTask task) {
        List<ScheduleResult> courseResults = new ArrayList<>();
        for (ScheduleResult r : results) {
            if (r.getCourseTask().getCourseId().equals(task.getCourseId())) {
                courseResults.add(r);
            }
        }
        
        if (courseResults.size() <= 1) {
            return 1.0;
        }
        
        // 计算时间槽间隔
        double totalGap = 0;
        for (int i = 0; i < courseResults.size() - 1; i++) {
            for (int j = i + 1; j < courseResults.size(); j++) {
                int gap = Math.abs(courseResults.get(i).getTimeSlot().getTimeSlot() 
                                 - courseResults.get(j).getTimeSlot().getTimeSlot());
                totalGap += gap;
            }
        }
        
        double avgGap = totalGap / (courseResults.size() * (courseResults.size() - 1) / 2);
        return Math.min(avgGap / 2.0, 1.0);
    }
    
    /**
     * 获取教室类型名称
     */
    private String getClassroomTypeName(Integer type) {
        if (type == null) return "普通教室";
        switch (type) {
            case 0: return "普通教室";
            case 1: return "机房";
            case 2: return "物理实验教室";
            case 3: return "智慧教室";
            case 4: return "数电教室";
            default: return "未知类型";
        }
    }
}
