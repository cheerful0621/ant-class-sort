package com.ant.antalgorithm.core;

import com.ant.antalgorithm.model.*;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

/**
 * 蚂蚁类 - 蚁群算法的基本执行单元
 * 每只蚂蚁代表一个完整的排课方案
 * 
 * 蚂蚁的工作流程：
 * 1. 从待排课程列表中按优先级选择课程
 * 2. 为课程选择合适的时间槽和教室
 * 3. 评估当前选择的适应度
 * 4. 重复直到所有课程都安排完成或无法继续
 */
@Slf4j
public class Ant {
    
    /**
     * 蚂蚁唯一标识
     */
    private int antId;

    public int getAntId() {
        return antId;
    }

    /**
     * 蚂蚁走过的路径（已安排的课程）
     */
    private List<ScheduleResult> path;
    
    /**
     * 已安排的时间槽集合（用于检测冲突）
     * Key: "classId_weekDay_timeSlot"
     */
    private Set<String> occupiedClassSlots;
    
    /**
     * 已安排的教师时间集合（用于检测教师冲突）
     * Key: "teacherId_weekDay_timeSlot"
     */
    private Set<String> occupiedTeacherSlots;
    
    /**
     * 已安排的教室时间集合（用于检测教室冲突）
     * Key: "classroomId_weekDay_timeSlot"
     */
    private Set<String> occupiedClassroomSlots;
    
    /**
     * 未安排的课程列表
     */
    private List<CourseTask> remainingTasks;
    
    /**
     * 信息素矩阵引用
     */
    private PheromoneMatrix pheromoneMatrix;
    
    /**
     * 蚁群算法参数
     */
    private AntColonyConfig config;
    
    /**
     * 当前适应度（路径质量评估）
     */
    private double fitness;
    
    /**
     * 构造函数
     */
    public Ant(int antId, AntColonyConfig config, PheromoneMatrix pheromoneMatrix) {
        this.antId = antId;
        this.config = config;
        this.pheromoneMatrix = pheromoneMatrix;
        this.path = new ArrayList<>();
        this.occupiedClassSlots = new HashSet<>();
        this.occupiedTeacherSlots = new HashSet<>();
        this.occupiedClassroomSlots = new HashSet<>();
        this.remainingTasks = new ArrayList<>();
        this.fitness = 0;
    }
    
    /**
     * 初始化蚂蚁（克隆一份待排课程）
     */
    public void initialize(List<CourseTask> tasks) {
        this.remainingTasks = expandTasksByWeeklySessions(tasks);
        this.path.clear();
        this.occupiedClassSlots.clear();
        this.occupiedTeacherSlots.clear();
        this.occupiedClassroomSlots.clear();
        this.fitness = 0;
    }

    /**
     * 与 {@link #expandTasksByWeeklySessions} 一致，用于信息素矩阵行数等
     */
    public static int countExpandedTaskCount(List<CourseTask> tasks) {
        int n = 0;
        for (CourseTask t : tasks) {
            int sessions = t.getWeeklySessions() == null || t.getWeeklySessions() <= 0
                ? 1
                : t.getWeeklySessions();
            n += sessions;
        }
        return n;
    }
    
    /**
     * 构建解（核心方法：让蚂蚁走完所有课程）
     * 使用蚁群算法的核心思想：
     * 1. 选择下一个要安排的课程（基于优先级和未安排数量）
     * 2. 选择最优的时间槽-教室组合（基于信息素和启发式信息）
     * 3. 检查约束，如果冲突则选择次优方案
     */
    public void constructSolution(List<CourseTask> allTasks, 
                                   List<ClassroomInfo> classrooms,
                                   List<TimeSlot> timeSlots) {
        initialize(allTasks);
        log.info("蚂蚁{}任务展开: 原始{} -> 展开后{}", antId, allTasks.size(), remainingTasks.size());

        int maxIterations = Math.max(remainingTasks.size() * 50, 200);
        int iteration = 0;
        int noProgressRounds = 0;

        while (!remainingTasks.isEmpty() && iteration < maxIterations) {
            iteration++;

            CourseTask task = selectNextTask();
            if (task == null) {
                break;
            }

            ScheduleResult result = selectBestPosition(task, classrooms, timeSlots);
            if (!Boolean.TRUE.equals(result.getScheduled())) {
                result = selectRelaxedFeasiblePosition(task, classrooms, timeSlots);
            }
            if (!Boolean.TRUE.equals(result.getScheduled())) {
                result = selectEmergencyFeasiblePosition(task, classrooms, timeSlots);
            }

            if (Boolean.TRUE.equals(result.getScheduled())) {
                addToPath(result);
                remainingTasks.remove(task);
                noProgressRounds = 0;
            } else {
                // 不把未排上的课从队列删掉；挪到队尾避免死循环卡在同一门课上
                remainingTasks.remove(task);
                remainingTasks.add(task);
                noProgressRounds++;
                if (noProgressRounds >= remainingTasks.size()) {
                    log.warn("蚂蚁{} 仍无法为课程 {} 找到任何可用时间/教室（已尝试队列一轮）",
                        antId, task.getCourseName());
                    break;
                }
            }
        }

        if (!remainingTasks.isEmpty()) {
            log.warn("蚂蚁{} 排课结束仍有 {} 节课未排上", antId, remainingTasks.size());
        }
        
        // 计算最终适应度
        calculateFitness();
    }

    /**
     * 按每周课次展开任务，保证 weeklySessions=2 会排 2 次
     */
    private List<CourseTask> expandTasksByWeeklySessions(List<CourseTask> tasks) {
        List<CourseTask> expanded = new ArrayList<>();
        long generatedTaskId = 0L;
        for (CourseTask task : tasks) {
            int sessions = task.getWeeklySessions() == null || task.getWeeklySessions() <= 0
                ? 1
                : task.getWeeklySessions();
            for (int i = 0; i < sessions; i++) {
                CourseTask clone = new CourseTask();
                clone.setTaskId(generatedTaskId++);
                clone.setCourseId(task.getCourseId());
                clone.setCourseName(task.getCourseName());
                clone.setClassId(task.getClassId());
                clone.setClassName(task.getClassName());
                clone.setTeacherId(task.getTeacherId());
                clone.setTeacherName(task.getTeacherName());
                clone.setRequiredClassroomType(task.getRequiredClassroomType());
                clone.setStudentCount(task.getStudentCount());
                clone.setCredit(task.getCredit());
                clone.setCourseType(task.getCourseType());
                clone.setWeeklySessions(task.getWeeklySessions());
                clone.setPriority(task.getPriority());
                clone.setPreferMorning(task.getPreferMorning());
                clone.setPreferConsecutive(task.getPreferConsecutive());
                expanded.add(clone);
            }
        }
        return expanded;
    }
    
    /**
     * 选择下一个要安排的课程
     * 策略：优先安排优先级高、约束多的课程
     */
    private CourseTask selectNextTask() {
        if (remainingTasks.isEmpty()) {
            return null;
        }
        
        // 优先续排「已有节次」的同门课，便于在硬约束下拉开日期间隔
        remainingTasks.sort((a, b) -> {
            int sa = countSameCourseScheduledInPath(a);
            int sb = countSameCourseScheduledInPath(b);
            if (sa != sb) {
                return Integer.compare(sb, sa);
            }
            int priorityCompare = b.getPriority().compareTo(a.getPriority());
            if (priorityCompare != 0) {
                return priorityCompare;
            }
            return b.getRequiredClassroomType().compareTo(a.getRequiredClassroomType());
        });

        return remainingTasks.get(0);
    }

    private int countSameCourseScheduledInPath(CourseTask task) {
        if (task.getCourseId() == null) {
            return 0;
        }
        int n = 0;
        for (ScheduleResult r : path) {
            if (!Boolean.TRUE.equals(r.getScheduled()) || r.getCourseTask() == null) {
                continue;
            }
            CourseTask t = r.getCourseTask();
            if (Objects.equals(task.getClassId(), t.getClassId())
                && Objects.equals(task.getCourseId(), t.getCourseId())) {
                n++;
            }
        }
        return n;
    }
    
    /**
     * 选择最佳的时间槽和教室组合
     * 这是蚁群算法的核心选择机制
     */
    private ScheduleResult selectBestPosition(CourseTask task,
                                               List<ClassroomInfo> classrooms,
                                               List<TimeSlot> timeSlots) {
        
        double bestScore = Double.NEGATIVE_INFINITY;
        ScheduleResult bestResult = null;

        List<TimeSlot> exploreOrder = explorationOrder(timeSlots);

        for (TimeSlot slot : exploreOrder) {
            for (ClassroomInfo classroom : classrooms) {
                // 检查是否满足约束
                String conflictReason = checkConstraints(task, slot, classroom);
                
                if (conflictReason == null) {
                    // 计算该选择的评分
                    double score = evaluatePosition(task, slot, classroom);
                    
                    if (score > bestScore) {
                        bestScore = score;
                        bestResult = ScheduleResult.createSuccess(
                            task, slot, classroom, 
                            1, 16
                        );
                        bestResult.setFitnessScore(score);
                    }
                }
            }
        }
        
        if (bestResult == null) {
            return ScheduleResult.createFail(task, "没有找到合适的时间槽和教室");
        }

        return bestResult;
    }

    /**
     * 不同蚂蚁轮换时间槽遍历顺序，增加解的多样性、利于分散排布
     */
    private List<TimeSlot> explorationOrder(List<TimeSlot> timeSlots) {
        if (timeSlots.isEmpty()) {
            return timeSlots;
        }
        List<TimeSlot> copy = new ArrayList<>(timeSlots);
        int n = copy.size();
        int shift = antId % n;
        if (shift > 0) {
            Collections.rotate(copy, -shift);
        }
        return copy;
    }

    /**
     * 仍失败时：放宽教室类型；在可行解中取启发式得分最高，尽量保持分散
     */
    private ScheduleResult selectRelaxedFeasiblePosition(CourseTask task,
                                                       List<ClassroomInfo> classrooms,
                                                       List<TimeSlot> timeSlots) {
        double bestScore = Double.NEGATIVE_INFINITY;
        ScheduleResult best = null;
        for (TimeSlot slot : explorationOrder(timeSlots)) {
            for (ClassroomInfo classroom : classrooms) {
                if (checkConstraintsRelaxed(task, slot, classroom) == null) {
                    double score = evaluatePosition(task, slot, classroom) * 0.85;
                    if (score > bestScore) {
                        bestScore = score;
                        best = ScheduleResult.createSuccess(task, slot, classroom, 1, 16);
                        best.setFitnessScore(score);
                    }
                }
            }
        }
        if (best == null) {
            return ScheduleResult.createFail(task, "放宽教室类型后仍无法安排");
        }
        return best;
    }

    /**
     * 仍无解时：仍禁止「同班同课」同一天排两次；允许相邻日（同一门课周课时大于 3 时可能必须启用）
     */
    private ScheduleResult selectEmergencyFeasiblePosition(CourseTask task,
                                                         List<ClassroomInfo> classrooms,
                                                         List<TimeSlot> timeSlots) {
        double bestScore = Double.NEGATIVE_INFINITY;
        ScheduleResult best = null;
        for (TimeSlot slot : explorationOrder(timeSlots)) {
            for (ClassroomInfo classroom : classrooms) {
                if (checkConstraintsEmergency(task, slot, classroom) == null) {
                    double score = evaluatePosition(task, slot, classroom) * 0.75;
                    if (score > bestScore) {
                        bestScore = score;
                        best = ScheduleResult.createSuccess(task, slot, classroom, 1, 16);
                        best.setFitnessScore(score);
                    }
                }
            }
        }
        if (best == null) {
            return ScheduleResult.createFail(task, "应急策略仍无法安排");
        }
        return best;
    }

    private String checkConstraintsEmergency(CourseTask task, TimeSlot slot, ClassroomInfo classroom) {
        String classSlotKey = task.getClassId() + "_" + slot.getSlotId();
        String teacherSlotKey = task.getTeacherId() + "_" + slot.getSlotId();
        String classroomSlotKey = classroom.getId() + "_" + slot.getSlotId();

        if (occupiedClassSlots.contains(classSlotKey)) {
            return "班级时间冲突";
        }
        if (occupiedTeacherSlots.contains(teacherSlotKey)) {
            return "教师时间冲突";
        }
        if (occupiedClassroomSlots.contains(classroomSlotKey)) {
            return "教室时间冲突";
        }
        if (!classroom.hasEnoughCapacity(task.getStudentCount())) {
            return "教室容量不足";
        }
        if (violatesSameCourseSameWeekday(task, slot)) {
            return "同一课程同一天";
        }
        return null;
    }

    private String checkConstraintsRelaxed(CourseTask task, TimeSlot slot, ClassroomInfo classroom) {
        String classSlotKey = task.getClassId() + "_" + slot.getSlotId();
        String teacherSlotKey = task.getTeacherId() + "_" + slot.getSlotId();
        String classroomSlotKey = classroom.getId() + "_" + slot.getSlotId();

        if (occupiedClassSlots.contains(classSlotKey)) {
            return "班级时间冲突";
        }
        if (occupiedTeacherSlots.contains(teacherSlotKey)) {
            return "教师时间冲突";
        }
        if (occupiedClassroomSlots.contains(classroomSlotKey)) {
            return "教室时间冲突";
        }
        if (!classroom.hasEnoughCapacity(task.getStudentCount())) {
            return "教室容量不足";
        }
        if (violatesSameCourseDaySeparation(task, slot)) {
            return "同一课程日期过近";
        }
        return null;
    }

    /**
     * 检查约束条件
     * 返回null表示满足约束，返回具体原因表示冲突
     */
    private String checkConstraints(CourseTask task, TimeSlot slot, ClassroomInfo classroom) {
        String classSlotKey = task.getClassId() + "_" + slot.getSlotId();
        String teacherSlotKey = task.getTeacherId() + "_" + slot.getSlotId();
        String classroomSlotKey = classroom.getId() + "_" + slot.getSlotId();
        
        // 1. 检查班级时间冲突
        if (occupiedClassSlots.contains(classSlotKey)) {
            return "班级时间冲突";
        }
        
        // 2. 检查教师时间冲突
        if (occupiedTeacherSlots.contains(teacherSlotKey)) {
            return "教师时间冲突";
        }
        
        // 3. 检查教室时间冲突
        if (occupiedClassroomSlots.contains(classroomSlotKey)) {
            return "教室时间冲突";
        }
        
        // 4. 检查教室类型匹配
        if (!classroom.isTypeMatch(task.getRequiredClassroomType())) {
            return "教室类型不匹配";
        }
        
        // 5. 检查教室容量
        if (!classroom.hasEnoughCapacity(task.getStudentCount())) {
            return "教室容量不足";
        }

        // 6. 同一门课：不与已排节次落在同一天或相邻两天（周一至周五线性相邻）
        if (violatesSameCourseDaySeparation(task, slot)) {
            return "同一课程日期过近";
        }

        return null;
    }

    /**
     * 应急排课：仅禁止同一上课班、同一课程在同一天排两次（仍禁止相邻日的规则在 {@link #violatesSameCourseDaySeparation}）
     */
    private boolean violatesSameCourseSameWeekday(CourseTask task, TimeSlot candidateSlot) {
        if (task.getCourseId() == null) {
            return false;
        }
        int d = candidateSlot.getWeekDay();
        for (ScheduleResult r : path) {
            if (!Boolean.TRUE.equals(r.getScheduled()) || r.getCourseTask() == null) {
                continue;
            }
            CourseTask t = r.getCourseTask();
            if (!Objects.equals(task.getClassId(), t.getClassId())
                || !Objects.equals(task.getCourseId(), t.getCourseId())) {
                continue;
            }
            if (r.getTimeSlot().getWeekDay() == d) {
                return true;
            }
        }
        return false;
    }

    /**
     * 同一上课班、同一课程：已排节次与候选日期的星期间隔须 &gt;=2（不同天且不相邻）
     */
    private boolean violatesSameCourseDaySeparation(CourseTask task, TimeSlot candidateSlot) {
        if (task.getCourseId() == null) {
            return false;
        }
        int d = candidateSlot.getWeekDay();
        for (ScheduleResult r : path) {
            if (!Boolean.TRUE.equals(r.getScheduled()) || r.getCourseTask() == null) {
                continue;
            }
            CourseTask t = r.getCourseTask();
            if (!Objects.equals(task.getClassId(), t.getClassId())
                || !Objects.equals(task.getCourseId(), t.getCourseId())) {
                continue;
            }
            int sd = r.getTimeSlot().getWeekDay();
            if (Math.abs(d - sd) <= 1) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 评估位置的质量（启发式信息）
     * 结合信息素浓度和启发式信息计算综合评分
     */
    private double evaluatePosition(CourseTask task, TimeSlot slot, ClassroomInfo classroom) {
        double pheromone = pheromoneMatrix.getPheromone(task.getTaskId(), slot);
        double heuristic = calculateHeuristic(task, slot, classroom);
        
        // 综合评分 = 信息素^alpha * 启发式信息^beta
        return Math.pow(pheromone, config.getAlpha()) * Math.pow(heuristic, config.getBeta());
    }
    
    /**
     * 计算启发式信息
     * 考虑因素：
     * 1. 时间槽的空闲程度（优先选择空闲时间槽）
     * 2. 课程与时间槽的匹配度（上午课程优先上午）
     * 3. 教室利用率均衡
     */
    private double calculateHeuristic(CourseTask task, TimeSlot slot, ClassroomInfo classroom) {
        double heuristic = 1.0;
        
        // 1. 时间槽偏好因子
        if (task.getPreferMorning() != null && task.getPreferMorning()) {
            if (slot.getIsMorning()) {
                heuristic *= 1.5;
            } else {
                heuristic *= 0.5;
            }
        }
        
        // 2. 教室容量利用率（容量接近班级人数的教室更优）
        double utilization = (double) task.getStudentCount() / classroom.getCapacity();
        if (utilization >= 0.7 && utilization <= 1.0) {
            heuristic *= 1.2;
        } else if (utilization < 0.5) {
            heuristic *= 0.8;
        }
        
        // 3. 教室类型精确匹配加分
        if (task.getRequiredClassroomType() != null && 
            task.getRequiredClassroomType().equals(classroom.getClassroomType())) {
            heuristic *= 1.3;
        }
        
        // 4. 避免放学后安排（晚上课程效果较差）
        if (slot.getTimeSlot() == 5) {
            heuristic *= 0.9;
        }
        
        // 5. 周五下午权重降低
        if (slot.getWeekDay() == 5 && slot.getTimeSlot() >= 3) {
            heuristic *= 0.85;
        }

        // 6. 同一课程分散度：尽量避免同天或相邻两天
        heuristic *= calculateCourseDistributionFactor(task, slot);

        // 7. 天维度均衡：让每天课程数量尽量平均
        heuristic *= calculateDailyLoadBalanceFactor(task, slot);
        
        return heuristic;
    }

    /**
     * 同一课程分散度因子
     * 目标：同一门课尽量分散到非相邻日期，避免排在同一天或相邻两天
     */
    private double calculateCourseDistributionFactor(CourseTask task, TimeSlot candidateSlot) {
        if (task.getCourseId() == null) {
            return 1.0;
        }
        List<ScheduleResult> sameCourseResults = path.stream()
            .filter(r -> Boolean.TRUE.equals(r.getScheduled())
                && r.getCourseTask() != null
                && Objects.equals(r.getCourseTask().getClassId(), task.getClassId())
                && Objects.equals(r.getCourseTask().getCourseId(), task.getCourseId()))
            .toList();

        if (sameCourseResults.isEmpty()) {
            return 1.0;
        }

        int candidateDay = candidateSlot.getWeekDay();
        int minDayGap = Integer.MAX_VALUE;
        boolean sameDay = false;

        for (ScheduleResult result : sameCourseResults) {
            int scheduledDay = result.getTimeSlot().getWeekDay();
            int dayGap = Math.abs(candidateDay - scheduledDay);
            if (dayGap == 0) {
                sameDay = true;
            }
            minDayGap = Math.min(minDayGap, dayGap);
        }

        if (sameDay) {
            return 0.02;
        }
        if (minDayGap == 1) {
            return 0.08;
        }
        if (minDayGap >= 4) {
            return 1.45;
        }
        if (minDayGap == 3) {
            return 1.28;
        }
        if (minDayGap == 2) {
            return 1.12;
        }
        return 1.0;
    }

    /**
     * 每日课次均衡因子
     * 目标：同一班级在周一到周五的课次尽量均匀分布
     */
    private double calculateDailyLoadBalanceFactor(CourseTask task, TimeSlot candidateSlot) {
        Map<Integer, Integer> dayLoad = new HashMap<>();
        for (int day = 1; day <= 5; day++) {
            dayLoad.put(day, 0);
        }

        int classScheduledCount = 0;
        for (ScheduleResult result : path) {
            if (!Boolean.TRUE.equals(result.getScheduled()) || result.getCourseTask() == null) {
                continue;
            }
            if (!Objects.equals(result.getCourseTask().getClassId(), task.getClassId())) {
                continue;
            }
            int day = result.getTimeSlot().getWeekDay();
            dayLoad.put(day, dayLoad.getOrDefault(day, 0) + 1);
            classScheduledCount++;
        }

        int candidateDay = candidateSlot.getWeekDay();
        int currentDayLoad = dayLoad.getOrDefault(candidateDay, 0);
        double avgLoad = (classScheduledCount + 1.0) / 5.0;
        double projectedLoad = currentDayLoad + 1.0;

        if (projectedLoad > avgLoad + 0.9) {
            return 0.52;
        }
        if (projectedLoad > avgLoad + 0.45) {
            return 0.68;
        }
        if (projectedLoad > avgLoad + 0.2) {
            return 0.85;
        }
        if (projectedLoad < avgLoad - 0.45) {
            return 1.28;
        }
        if (projectedLoad < avgLoad - 0.2) {
            return 1.14;
        }
        return 1.0;
    }
    
    /**
     * 将安排添加到路径中
     */
    private void addToPath(ScheduleResult result) {
        path.add(result);
        
        // 标记占用的资源
        occupiedClassSlots.add(result.getConflictKey());
        occupiedTeacherSlots.add(result.getTeacherConflictKey());
        occupiedClassroomSlots.add(
            result.getClassroom().getId() + "_" + result.getTimeSlot().getSlotId()
        );
        
        // 更新信息素矩阵
        pheromoneMatrix.depositPheromone(
            result.getCourseTask().getTaskId(),
            result.getTimeSlot(),
            result.getFitnessScore()
        );
    }
    
    /**
     * 计算路径适应度
     * 适应度 = 成功安排的课程数 / 总课程数 * 平均质量得分
     */
    private void calculateFitness() {
        if (path.isEmpty()) {
            this.fitness = 0;
            return;
        }
        
        double qualitySum = path.stream()
            .mapToDouble(r -> r.getFitnessScore() != null ? r.getFitnessScore() : 1.0)
            .sum();
        
        this.fitness = path.size() + qualitySum / path.size();
    }
    
    /**
     * 获取适应度
     */
    public double getFitness() {
        return fitness;
    }
    
    /**
     * 获取路径
     */
    public List<ScheduleResult> getPath() {
        return path;
    }
    
    /**
     * 获取成功安排的课程数
     */
    public int getScheduledCount() {
        return (int) path.stream().filter(r -> r.getScheduled()).count();
    }
    
    /**
     * 获取未安排的课程数
     */
    public int getUnscheduledCount(int totalTasks) {
        return totalTasks - getScheduledCount();
    }
}
