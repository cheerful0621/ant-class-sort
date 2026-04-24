package com.ant.antalgorithm.service;

import com.ant.antalgorithm.scheduler.AntColonyScheduler;
import com.ant.antalgorithm.model.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 智能排课服务实现类
 * 负责调用蚁群算法进行排课
 */
@Slf4j
@Service
public class AutoScheduleServiceImpl implements AutoScheduleService {
    
    @Autowired
    private AntColonyScheduler antColonyScheduler;
    
    /**
     * 自动排课
     */
    @Override
    public ScheduleResult autoSchedule(Long classId, Long collegeId) {
        log.info("开始为班级 {} 进行自动排课", classId);
        
        // 1. 获取待排课程
        List<CourseTask> tasks = fetchCourseTasks(classId);
        if (tasks.isEmpty()) {
            log.warn("班级 {} 没有需要排课的课程", classId);
            return ScheduleResult.createFail(null, "没有需要排课的课程");
        }
        
        // 2. 获取可用教室
        List<ClassroomInfo> classrooms = fetchAvailableClassrooms();
        if (classrooms.isEmpty()) {
            log.warn("没有可用的教室");
            return ScheduleResult.createFail(null, "没有可用的教室");
        }
        
        // 3. 生成时间槽
        List<TimeSlot> timeSlots = generateTimeSlots();
        
        // 4. 执行蚁群算法
        return antColonyScheduler.execute(tasks, classrooms, timeSlots);
    }
    
    /**
     * 批量排课
     */
    @Override
    public List<ScheduleResult> batchSchedule(Long collegeId) {
        log.info("开始为学院 {} 进行批量排课", collegeId);
        List<ScheduleResult> results = new ArrayList<>();
        
        // 获取学院下所有班级
        List<Long> classIds = fetchClassIdsByCollege(collegeId);
        for (Long classId : classIds) {
            ScheduleResult result = autoSchedule(classId, collegeId);
            results.add(result);
        }
        
        return results;
    }
    
    /**
     * 获取待排课程任务（演示数据）
     */
    private List<CourseTask> fetchCourseTasks(Long classId) {
        List<CourseTask> tasks = new ArrayList<>();
        
        // 演示数据：根据班级ID返回不同的课程配置
        if (classId == 2L) {
            // 行政班演示：两个教学班（2401、2402）联合排课
            addDemoClassTasks(tasks, 2001L, "计算机2401", 1000L, 36);
            addDemoClassTasks(tasks, 2002L, "计算机2402", 2000L, 34);
        } else {
            // 其他班级 - 生成通用演示数据
            for (int i = 1; i <= 8; i++) {
                String courseName = "课程" + i;
                Long courseId = (long) (100 + i);
                Long teacherId = (long) (100 + i);
                
                CourseTask task = new CourseTask();
                task.setTaskId((long) tasks.size());
                task.setCourseId(courseId);
                task.setCourseName(courseName);
                task.setClassId(classId);
                task.setClassName("班级" + classId);
                task.setTeacherId(teacherId);
                task.setTeacherName("教师" + i);
                task.setRequiredClassroomType(i % 3); // 轮流使用不同类型教室
                task.setStudentCount(30 + (i % 20));
                task.setCredit(2.0 + (i % 3));
                task.setCourseType(i % 3 + 1);
                task.setWeeklySessions(2);
                task.setPriority(100 - i * 5);
                task.setPreferMorning(i % 2 == 0);
                
                tasks.add(task);
            }
        }
        
        return tasks;
    }

    private void addDemoClassTasks(List<CourseTask> tasks, Long classId, String className,
                                   Long idOffset, Integer studentCount) {
        tasks.add(createTask(idOffset + 1, idOffset + 1, "综合英语Ⅲ", classId, className,
            idOffset + 101, "吴雷达", 0, studentCount, 2.0, 1, 32));
        tasks.add(createTask(idOffset + 2, idOffset + 2, "算法分析设计", classId, className,
            idOffset + 102, "魏树森", 1, studentCount, 3.0, 1, 48));
        tasks.add(createTask(idOffset + 3, idOffset + 3, "Java语言程序设计(A)", classId, className,
            idOffset + 103, "田晋坤", 1, studentCount, 5.0, 1, 96));
        tasks.add(createTask(idOffset + 4, idOffset + 4, "大学物理Ⅱ(B)", classId, className,
            idOffset + 104, "王晓玉", 0, studentCount, 2.0, 1, 32));
        tasks.add(createTask(idOffset + 5, idOffset + 5, "数字电路基础(B)", classId, className,
            idOffset + 105, "杜卫海", 4, studentCount, 3.0, 1, 48));
        tasks.add(createTask(idOffset + 6, idOffset + 6, "大学物理实验Ⅱ", classId, className,
            idOffset + 106, "丛红璐", 2, studentCount, 1.0, 3, 16));
        tasks.add(createTask(idOffset + 7, idOffset + 7, "体育Ⅲ", classId, className,
            idOffset + 107, "白迎秋", 0, studentCount, 2.0, 1, 32));
        tasks.add(createTask(idOffset + 8, idOffset + 8, "马克思主义基本原理", classId, className,
            idOffset + 108, "张程昊", 0, studentCount, 3.0, 1, 48));
    }
    
    /**
     * 创建课程任务
     */
    private CourseTask createTask(Long taskId, Long courseId, String courseName, 
                                  Long classId, String className,
                                  Long teacherId, String teacherName,
                                  Integer classroomType, Integer studentCount,
                                  Double credit, Integer courseType, Integer classHours) {
        CourseTask task = new CourseTask();
        task.setTaskId(taskId);
        task.setCourseId(courseId);
        task.setCourseName(courseName);
        task.setClassId(classId);
        task.setClassName(className);
        task.setTeacherId(teacherId);
        task.setTeacherName(teacherName);
        task.setRequiredClassroomType(classroomType);
        task.setStudentCount(studentCount);
        task.setCredit(credit);
        task.setCourseType(courseType);
        task.setWeeklySessions(calculateWeeklySessions(classHours));
        task.setPriority(calculatePriority(courseType));
        task.setPreferMorning(courseType == 1); // 必修课优先上午
        
        return task;
    }
    
    /**
     * 获取可用教室（演示数据）
     */
    private List<ClassroomInfo> fetchAvailableClassrooms() {
        List<ClassroomInfo> classrooms = new ArrayList<>();
        
        // 添加演示教室数据
        classrooms.add(new ClassroomInfo(1L, "知行楼-C202", 43, 0));
        classrooms.add(new ClassroomInfo(2L, "知行楼-C301", 42, 0));
        classrooms.add(new ClassroomInfo(3L, "知行楼-C302", 40, 0));
        classrooms.add(new ClassroomInfo(4L, "知行楼-C401", 40, 0));
        classrooms.add(new ClassroomInfo(5L, "知行楼-C402", 40, 0));
        classrooms.add(new ClassroomInfo(6L, "思源楼-323", 218, 0));
        classrooms.add(new ClassroomInfo(7L, "思源楼-324", 218, 0));
        classrooms.add(new ClassroomInfo(8L, "思源楼-332", 159, 0));
        classrooms.add(new ClassroomInfo(9L, "思源楼-334", 159, 0));
        classrooms.add(new ClassroomInfo(10L, "思源楼-129", 109, 0));
        classrooms.add(new ClassroomInfo(11L, "思源楼-130", 109, 0));
        classrooms.add(new ClassroomInfo(12L, "思源楼-201-智慧教室", 79, 3));
        classrooms.add(new ClassroomInfo(13L, "思源楼-204-智慧教室", 79, 3));
        classrooms.add(new ClassroomInfo(14L, "思源楼-211-智慧教室", 109, 3));
        classrooms.add(new ClassroomInfo(15L, "第一实验楼-A102物理实验", 40, 2));
        classrooms.add(new ClassroomInfo(16L, "第一实验楼-A103物理实验", 40, 2));
        classrooms.add(new ClassroomInfo(17L, "第一实验楼-B205物理实验", 40, 2));
        classrooms.add(new ClassroomInfo(18L, "第一实验楼-B206物理实验", 40, 2));
        classrooms.add(new ClassroomInfo(19L, "第一实验楼-C101电路实验", 40, 2));
        classrooms.add(new ClassroomInfo(20L, "第一实验楼-C202-203电路", 40, 2));
        classrooms.add(new ClassroomInfo(21L, "第一实验楼-C303-304数电", 40, 4));
        classrooms.add(new ClassroomInfo(22L, "第二实验楼-402-403计算机", 40, 1));
        classrooms.add(new ClassroomInfo(23L, "第二实验楼-404-405物联网", 40, 1));
        classrooms.add(new ClassroomInfo(24L, "第二实验楼-412-413WEB", 80, 1));
        classrooms.add(new ClassroomInfo(25L, "第二实验楼-414网络工程", 20, 1));
        
        return classrooms;
    }
    
    /**
     * 生成时间槽
     * 每周5天，每天5个时间段，共25个时间槽
     */
    private List<TimeSlot> generateTimeSlots() {
        List<TimeSlot> slots = new ArrayList<>();
        
        // 周一到周五，每天5个时间段
        for (int day = 1; day <= 5; day++) {
            for (int slot = 1; slot <= 5; slot++) {
                slots.add(new TimeSlot(day, slot));
            }
        }
        
        return slots;
    }
    
    /**
     * 计算每周上课次数
     */
    private int calculateWeeklySessions(Integer classHours) {
        return 2;
    }
    
    /**
     * 计算课程优先级
     */
    private int calculatePriority(Integer courseType) {
        if (courseType == null) return 50;
        switch (courseType) {
            case 1: return 100; // 必修课
            case 2: return 50;  // 选修课
            case 3: return 30; // 实践课
            default: return 50;
        }
    }
    
    /**
     * 根据学院获取班级ID列表
     */
    private List<Long> fetchClassIdsByCollege(Long collegeId) {
        // 返回演示数据
        return Arrays.asList(2L, 3L, 4L);
    }
    
    /**
     * 手动调整排课
     */
    @Override
    public boolean adjustSchedule(Long scheduleId, TimeSlot newTimeSlot, ClassroomInfo newClassroom) {
        log.info("调整排课记录 {} 到时间槽 {} 教室 {}", scheduleId, newTimeSlot, newClassroom);
        // 实现调整逻辑
        return true;
    }
    
    /**
     * 获取排课结果
     */
    @Override
    public ScheduleResult getScheduleResult(Long recordId) {
        return null;
    }
    
    /**
     * 清空排课结果
     */
    @Override
    public boolean clearSchedule(Long recordId) {
        log.info("清空排课记录 {}", recordId);
        return true;
    }
}
