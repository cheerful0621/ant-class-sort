package com.ant.antalgorithm.test;

import com.ant.antalgorithm.core.Ant;
import com.ant.antalgorithm.core.AntColonyConfig;
import com.ant.antalgorithm.core.PheromoneMatrix;
import com.ant.antalgorithm.model.*;
import com.ant.antalgorithm.model.Class;

import java.util.*;

/**
 * 蚁群算法快速测试类
 */
public class AntAlgorithmTest {
    
    public static void main(String[] args) {
        System.out.println("========== 蚁群算法智能排课系统 测试 ==========\n");
        
        // 1. 准备测试数据
        System.out.println("【步骤1】准备测试数据...");
        List<Class> classes = createTestClasses();
        List<CourseTask> tasks = createTestTasks(classes);
        List<ClassroomInfo> classrooms = createTestClassrooms();
        List<TimeSlot> timeSlots = createTimeSlots();

        
        System.out.println("  - 待排课程数: " + tasks.size());
        System.out.println("  - 可用教室数: " + classrooms.size());
        System.out.println("  - 时间槽数量: " + timeSlots.size() + " (5天 x 5节次: 1-2, 3-4, 5-6, 7-8, 9-10)");
        System.out.println();
        
        // 2. 配置算法参数
        System.out.println("【步骤2】配置蚁群算法参数...");
        AntColonyConfig config = AntColonyConfig.balancedConfig();
        System.out.println("  - 蚂蚁数量: " + config.getAntCount());
        System.out.println("  - 最大迭代: " + config.getMaxIterations());
        System.out.println("  - Alpha(信息素权重): " + config.getAlpha());
        System.out.println("  - Beta(启发式权重): " + config.getBeta());
        System.out.println();
        
        // 3. 初始化信息素矩阵
        System.out.println("【步骤3】初始化信息素矩阵...");
        PheromoneMatrix pheromoneMatrix = new PheromoneMatrix(tasks.size(), timeSlots);
        System.out.println("  - 信息素矩阵维度: " + tasks.size() + " x " + timeSlots.size());
        System.out.println("  - 初始信息素浓度: " + pheromoneMatrix.getPheromone(1L, timeSlots.get(0)));
        System.out.println();
        
        // 4. 运行蚁群算法
        System.out.println("【步骤4】运行蚁群算法...");
        long startTime = System.currentTimeMillis();
        
        // 创建并运行所有蚂蚁
        List<Ant> allAnts = new ArrayList<>();
        for (int i = 0; i < config.getAntCount(); i++) {
            Ant ant = new Ant(i, config, pheromoneMatrix);
            ant.constructSolution(tasks, classrooms, timeSlots);
            allAnts.add(ant);
        }
        
        // 找到最优解
        Ant bestAnt = allAnts.stream()
            .max((a, b) -> Double.compare(a.getFitness(), b.getFitness()))
            .orElse(allAnts.get(0));
        
        long endTime = System.currentTimeMillis();
        System.out.println("  - 迭代完成!");
        System.out.println("  - 耗时: " + (endTime - startTime) + " ms");
        System.out.println();
        
        // 5. 显示结果
        System.out.println("【步骤5】排课结果:");
        System.out.println("  =============================================");
        System.out.printf("  成功安排: %d / %d 门课程%n", bestAnt.getScheduledCount(), tasks.size());
        System.out.printf("  最优适应度: %.2f%n", bestAnt.getFitness());
        System.out.println("  =============================================");
        System.out.println();
        
        // 6. 按班级打印课表（两个班共享同一上课班课表）
        printTimetablesByClass(bestAnt.getPath(), classes);
        
        // 7. 算法统计
        System.out.println("【步骤7】算法统计:");
        System.out.println("  =============================================");
        System.out.println("  各蚂蚁适应度分布:");
        allAnts.stream()
            .sorted((a, b) -> Double.compare(b.getFitness(), a.getFitness()))
            .forEach(ant -> System.out.printf("    蚂蚁%d: %.2f (安排%d门)%n", 
                ant.getAntId(), ant.getFitness(), ant.getScheduledCount()));
        System.out.println("  =============================================");
        
        System.out.println("\n========== 测试完成 ==========");
    }

    private static List<Class> createTestClasses() {
        List<Class> classes = new ArrayList<>();
        classes.add(new Class(1L, "计算机2401"));
        classes.add(new Class(2L, "计算机2402"));
        classes.add(new Class(3L, "计算机2403"));
        classes.add(new Class(4L, "计算机2404"));
        classes.add(new Class(5L, "计算机2405"));
        classes.add(new Class(6L, "计算机2406"));
        classes.add(new Class(7L, "计算机2407"));
        classes.add(new Class(8L, "计算机2408"));
        classes.add(new Class(9L, "计算机2409"));
        classes.add(new Class(10L, "计算机2410"));
        classes.add(new Class(11L, "计算机2411"));
        classes.add(new Class(12L, "计算机2412"));
        return classes;
    }

    private static List<CourseTask> createTestTasks(List<Class> classes) {
        List<CourseTask> tasks = new ArrayList<>();
        String[][] courses = {
            {"Java程序设计", "张三", "1"},
            {"数据结构", "李四", "1"},
            {"算法分析", "王五", "1"},
            {"数据库原理", "赵六", "1"},
            {"计算机网络", "钱七", "1"},
            {"体育", "孙八", "0"},
            {"英语", "周九", "0"},
            {"高等数学", "吴十", "4"}
        };
        
        long taskId = 1L;
        long courseId = 1L;

        // 两个行政班组成一个上课班，共享同一套课程任务
        List<List<Class>> teachingGroups = buildTeachingGroups(classes, 2);
        for (int groupIndex = 0; groupIndex < teachingGroups.size(); groupIndex++) {
            List<Class> group = teachingGroups.get(groupIndex);
            if (group.isEmpty()) {
                continue;
            }

            Long teachingClassId = 1000L + groupIndex;
            String teachingClassName = buildTeachingClassName(group);
            int totalStudents = group.size() * 40;

            for (int i = 0; i < courses.length; i++) {
                CourseTask task = new CourseTask();
                task.setTaskId(taskId++);
                task.setCourseId(courseId++);
                task.setCourseName(courses[i][0]);
                task.setClassId(teachingClassId);
                task.setClassName(teachingClassName);
                task.setTeacherId((long) (i + 1));
                task.setTeacherName(courses[i][1]);
                task.setRequiredClassroomType(Integer.parseInt(courses[i][2]));
                task.setStudentCount(totalStudents);
                task.setCredit(3.0);
                task.setCourseType(1);
                task.setWeeklySessions(2);
                task.setPriority(100 - i * 5);
                task.setPreferMorning(false);
                tasks.add(task);
            }
        }
        return tasks;
    }

    private static List<List<Class>> buildTeachingGroups(List<Class> classes, int groupSize) {
        List<List<Class>> groups = new ArrayList<>();
        for (int i = 0; i < classes.size(); i += groupSize) {
            int end = Math.min(i + groupSize, classes.size());
            groups.add(new ArrayList<>(classes.subList(i, end)));
        }
        return groups;
    }

    private static String buildTeachingClassName(List<Class> group) {
        StringBuilder name = new StringBuilder();
        for (int i = 0; i < group.size(); i++) {
            if (i > 0) {
                name.append("/");
            }
            name.append(group.get(i).getClassName());
        }
        return name.toString();
    }

    private static void printTimetablesByClass(List<ScheduleResult> scheduleResults, List<Class> classes) {
        Map<String, List<ScheduleResult>> schedulesByTeachingClass = new TreeMap<>();
        for (ScheduleResult result : scheduleResults) {
            String className = result.getCourseTask().getClassName();
            schedulesByTeachingClass.computeIfAbsent(className, k -> new ArrayList<>()).add(result);
        }

        List<List<Class>> teachingGroups = buildTeachingGroups(classes, 2);
        System.out.println("【步骤6】按班级输出课表（两班一个上课班）:");

        for (List<Class> group : teachingGroups) {
            String teachingClassName = buildTeachingClassName(group);
            List<ScheduleResult> groupSchedules = schedulesByTeachingClass.getOrDefault(teachingClassName, new ArrayList<>());
            groupSchedules.sort(Comparator
                .comparing((ScheduleResult r) -> r.getTimeSlot().getWeekDay())
                .thenComparing(r -> r.getTimeSlot().getTimeSlot()));

            for (Class clazz : group) {
                System.out.println("  ---------------------------------------------");
                System.out.println("  班级: " + clazz.getClassName() + "（上课班: " + teachingClassName + "）");
                System.out.printf("  %-20s %-10s %-15s %-5s%n", "课程名称", "时间", "教室", "教师");
                System.out.println("  ---------------------------------------------");

                for (ScheduleResult schedule : groupSchedules) {
                    CourseTask task = schedule.getCourseTask();
                    TimeSlot slot = schedule.getTimeSlot();
                    ClassroomInfo room = schedule.getClassroom();

                    String timeStr = TimeSlot.getWeekDayName(slot.getWeekDay()) + " " +
                        TimeSlot.getTimeSlotName(slot.getTimeSlot());

                    System.out.printf("  %-20s %-10s %-15s %-5s%n",
                        task.getCourseName(), timeStr, room.getClassroomName(), task.getTeacherName());
                }
                System.out.println();
            }
        }
    }
    
    private static List<ClassroomInfo> createTestClassrooms() {
        List<ClassroomInfo> classrooms = new ArrayList<>();

        // 普通教室（扩容）
        classrooms.add(new ClassroomInfo(1L, "知行楼-C101", 120, 0));
        classrooms.add(new ClassroomInfo(2L, "知行楼-C102", 120, 0));
        classrooms.add(new ClassroomInfo(3L, "知行楼-C103", 120, 0));
        classrooms.add(new ClassroomInfo(4L, "知行楼-C201", 120, 0));
        classrooms.add(new ClassroomInfo(5L, "知行楼-C202", 120, 0));
        classrooms.add(new ClassroomInfo(6L, "知行楼-C203", 120, 0));
        classrooms.add(new ClassroomInfo(7L, "知行楼-C301", 120, 0));
        classrooms.add(new ClassroomInfo(8L, "知行楼-C302", 120, 0));

        // 机房（扩容）
        classrooms.add(new ClassroomInfo(9L, "实验楼-201机房", 120, 1));
        classrooms.add(new ClassroomInfo(10L, "实验楼-202机房", 120, 1));
        classrooms.add(new ClassroomInfo(11L, "实验楼-203机房", 120, 1));
        classrooms.add(new ClassroomInfo(12L, "实验楼-204机房", 120, 1));
        classrooms.add(new ClassroomInfo(13L, "实验楼-301机房", 120, 1));
        classrooms.add(new ClassroomInfo(14L, "实验楼-302机房", 120, 1));

        // 物理实验教室
        classrooms.add(new ClassroomInfo(15L, "实验楼-A101物理实验", 120, 2));
        classrooms.add(new ClassroomInfo(16L, "实验楼-A102物理实验", 120, 2));

        // 数电教室
        classrooms.add(new ClassroomInfo(17L, "实验楼-B201数电", 120, 4));
        classrooms.add(new ClassroomInfo(18L, "实验楼-B202数电", 120, 4));
        return classrooms;
    }
    
    private static List<TimeSlot> createTimeSlots() {
        List<TimeSlot> slots = new ArrayList<>();
        for (int day = 1; day <= 5; day++) {
            for (int slot = 1; slot <= 5; slot++) {
                slots.add(new TimeSlot(day, slot));
            }
        }
        return slots;
    }
}
