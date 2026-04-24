package com.ant.antalgorithm.controller;

import com.ant.antalgorithm.model.*;
import com.ant.antalgorithm.service.AutoScheduleService;
import com.ant.result.Result;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 智能排课控制器
 * 提供蚁群算法排课的REST API接口
 */
@Slf4j
@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {
    
    @Autowired
    private AutoScheduleService autoScheduleService;
    
    /**
     * 执行自动排课
     * POST /api/schedule/auto
     */
    @PostMapping("/auto")
    public Result<ScheduleResult> autoSchedule(@RequestParam Long classId,
                                               @RequestParam(required = false) Long collegeId) {
        log.info("收到自动排课请求: classId={}, collegeId={}", classId, collegeId);
        
        ScheduleResult result = autoScheduleService.autoSchedule(classId, collegeId);
        
        if (result.getScheduled()) {
            return Result.success(result);
        } else {
            return Result.error(result.getFailReason());
        }
    }
    
    /**
     * 批量排课
     * POST /api/schedule/batch
     */
    @PostMapping("/batch")
    public Result<List<ScheduleResult>> batchSchedule(@RequestParam Long collegeId) {
        log.info("收到批量排课请求: collegeId={}", collegeId);
        
        List<ScheduleResult> results = autoScheduleService.batchSchedule(collegeId);
        
        return Result.success(results);
    }
    
    /**
     * 获取排课结果
     * GET /api/schedule/result/{recordId}
     */
    @GetMapping("/result/{recordId}")
    public Result<ScheduleResult> getScheduleResult(@PathVariable Long recordId) {
        ScheduleResult result = autoScheduleService.getScheduleResult(recordId);
        
        if (result != null) {
            return Result.success(result);
        } else {
            return Result.error("未找到排课记录");
        }
    }
    
    /**
     * 调整排课
     * PUT /api/schedule/adjust
     */
    @PutMapping("/adjust")
    public Result<Boolean> adjustSchedule(@RequestParam Long scheduleId,
                                           @RequestBody TimeSlot timeSlot,
                                           @RequestBody ClassroomInfo classroom) {
        boolean success = autoScheduleService.adjustSchedule(scheduleId, timeSlot, classroom);
        
        if (success) {
            return Result.success(true);
        } else {
            return Result.error("调整失败");
        }
    }
    
    /**
     * 清空排课
     * DELETE /api/schedule/clear/{recordId}
     */
    @DeleteMapping("/clear/{recordId}")
    public Result<Boolean> clearSchedule(@PathVariable Long recordId) {
        boolean success = autoScheduleService.clearSchedule(recordId);
        
        if (success) {
            return Result.success(true);
        } else {
            return Result.error("清空失败");
        }
    }
    
    /**
     * 测试蚁群算法
     * GET /api/schedule/test
     */
    @GetMapping("/test")
    public Result<Map<String, Object>> testAlgorithm() {
        log.info("运行蚁群算法测试");

        // 执行算法
        ScheduleResult result = autoScheduleService.autoSchedule(2L, 2L);

        Map<String, List<Map<String, Object>>> classTimetables = buildClassTimetables(result.getScheduleItems());
        int totalScheduled = result.getScheduleItems() == null ? 0 : result.getScheduleItems().size();

        Map<String, Object> response = new HashMap<>();
        response.put("scheduled", result.getScheduled());
        response.put("fitness", result.getFitnessScore());
        response.put("message", result.getFailReason());
        response.put("totalTasks", totalScheduled);
        response.put("successCount", totalScheduled);
        response.put("classTimetables", classTimetables);

        return Result.success(response);
    }

    private Map<String, List<Map<String, Object>>> buildClassTimetables(List<ScheduleResult> scheduleItems) {
        Map<String, List<ScheduleResult>> grouped = new TreeMap<>();
        if (scheduleItems != null) {
            for (ScheduleResult item : scheduleItems) {
                if (!Boolean.TRUE.equals(item.getScheduled()) || item.getCourseTask() == null || item.getTimeSlot() == null) {
                    continue;
                }
                String className = item.getCourseTask().getClassName();
                grouped.computeIfAbsent(className, k -> new ArrayList<>()).add(item);
            }
        }

        Map<String, List<Map<String, Object>>> classTimetables = new LinkedHashMap<>();
        for (Map.Entry<String, List<ScheduleResult>> entry : grouped.entrySet()) {
            List<ScheduleResult> classItems = entry.getValue();
            classItems.sort(Comparator
                .comparing((ScheduleResult r) -> r.getTimeSlot().getWeekDay())
                .thenComparing(r -> r.getTimeSlot().getTimeSlot()));

            List<Map<String, Object>> table = new ArrayList<>();
            for (ScheduleResult item : classItems) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("weekDay", item.getTimeSlot().getWeekDay());
                row.put("timeSlot", item.getTimeSlot().getTimeSlot());
                row.put("slotName", item.getTimeSlot().getSlotName());
                row.put("courseName", item.getCourseTask().getCourseName());
                row.put("teacherName", item.getCourseTask().getTeacherName());
                row.put("classroomName", item.getClassroom() != null ? item.getClassroom().getClassroomName() : null);
                table.add(row);
            }
            classTimetables.put(entry.getKey(), table);
        }

        return classTimetables;
    }
    
    /**
     * 创建测试课程任务
     */
    private List<CourseTask> createTestTasks() {
        List<CourseTask> tasks = new ArrayList<>();
        String[] courses = {"Java程序设计", "数据结构", "算法分析", "数据库原理", "计算机网络"};
        int[] studentCounts = {45, 45, 45, 45, 45};
        int[] classroomTypes = {1, 1, 1, 1, 1};
        
        for (int i = 0; i < courses.length; i++) {
            CourseTask task = new CourseTask();
            task.setTaskId((long) i);
            task.setCourseId((long) (i + 1));
            task.setCourseName(courses[i]);
            task.setClassId(2L);
            task.setClassName("计算机2402");
            task.setTeacherId((long) (i + 1));
            task.setTeacherName("教师" + (i + 1));
            task.setRequiredClassroomType(classroomTypes[i]);
            task.setStudentCount(studentCounts[i]);
            task.setCredit(3.0);
            task.setCourseType(1);
            task.setWeeklySessions(2);
            task.setPriority(100);
            tasks.add(task);
        }
        return tasks;
    }
    
    /**
     * 创建测试教室
     */
    private List<ClassroomInfo> createTestClassrooms() {
        List<ClassroomInfo> classrooms = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            classrooms.add(new ClassroomInfo((long) i, "机房" + i, 50, 1));
            classrooms.add(new ClassroomInfo((long) (i + 10), "普通教室" + i, 50, 0));
        }
        return classrooms;
    }
    
    /**
     * 创建测试时间槽
     */
    private List<TimeSlot> createTestTimeSlots() {
        List<TimeSlot> slots = new ArrayList<>();
        for (int day = 1; day <= 5; day++) {
            for (int slot = 1; slot <= 5; slot++) {
                slots.add(new TimeSlot(day, slot));
            }
        }
        return slots;
    }
}
