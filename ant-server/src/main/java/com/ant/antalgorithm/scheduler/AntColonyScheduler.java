package com.ant.antalgorithm.scheduler;

import com.ant.antalgorithm.core.Ant;
import com.ant.antalgorithm.core.AntColonyConfig;
import com.ant.antalgorithm.core.PheromoneMatrix;
import com.ant.antalgorithm.constraint.ScheduleConstraintChecker;
import com.ant.antalgorithm.model.*;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 蚁群算法调度器 - 排课算法的核心控制器
 * 
 * 蚁群算法(Ant Colony Optimization, ACO)的工作原理：
 * 
 * 1. 初始化阶段：
 *    - 创建信息素矩阵（课程 × 时间槽）
 *    - 初始化所有路径的信息素浓度相同
 * 
 * 2. 迭代搜索阶段（重复maxIterations次）：
 *    a) 每只蚂蚁独立构建解：
 *       - 从待排课程中选择下一个要安排的课程
 *       - 根据信息素和启发式信息选择最优的时间槽-教室组合
 *       - 检查硬约束，如果不满足则选择次优方案
 *       - 重复直到所有课程都安排完成
 *    b) 评估所有蚂蚁的解质量（适应度）
 *    c) 信息素更新：
 *       - 挥发：所有路径的信息素减少
 *       - 增强：优秀解经过的路径获得额外信息素奖励
 *    d) 检查早停条件
 * 
 * 3. 输出阶段：
 *    - 返回最优蚂蚁的解作为最终排课方案
 */
@Slf4j
@Component
public class AntColonyScheduler {
    
    /**
     * 蚁群算法配置
     */
    private AntColonyConfig config;
    
    /**
     * 约束检查器
     */
    private ScheduleConstraintChecker constraintChecker;
    
    /**
     * 算法统计信息
     */
    private AlgorithmStatistics statistics;
    
    public AntColonyScheduler() {
        this.config = AntColonyConfig.balancedConfig();
        this.constraintChecker = new ScheduleConstraintChecker();
        this.statistics = new AlgorithmStatistics();
    }
    
    public AntColonyScheduler(AntColonyConfig config) {
        this.config = config;
        this.constraintChecker = new ScheduleConstraintChecker();
        this.statistics = new AlgorithmStatistics();
    }
    
    /**
     * 执行排课 - 主入口方法
     * 
     * @param tasks 待安排的课程任务列表
     * @param classrooms 可用的教室列表
     * @param timeSlots 可用时间槽列表
     * @return 排课结果
     */
    public ScheduleResult execute(List<CourseTask> tasks, 
                                   List<ClassroomInfo> classrooms,
                                   List<TimeSlot> timeSlots) {
        int totalRequiredSessions = calculateTotalRequiredSessions(tasks);
        log.info("========== 开始蚁群算法排课 ==========");
        log.info("待排课程数: {} (原始课程{}), 可用教室数: {}, 可用时间槽数: {}", 
                 totalRequiredSessions, tasks.size(), classrooms.size(), timeSlots.size());
        
        long startTime = System.currentTimeMillis();
        
        // 初始化统计信息
        initStatistics(totalRequiredSessions, classrooms, timeSlots);
        
        // 初始化信息素矩阵
        PheromoneMatrix pheromoneMatrix = new PheromoneMatrix(totalRequiredSessions, timeSlots);
        
        // 最优解记录
        Ant bestAnt = null;
        double bestFitness = Double.NEGATIVE_INFINITY;
        
        // 迭代搜索
        int consecutiveNoImprovement = 0;
        
        for (int iteration = 1; iteration <= config.getMaxIterations(); iteration++) {
            log.debug("=== 第 {} 次迭代 ===", iteration);
            
            // 创建并运行所有蚂蚁
            List<Ant> ants = createAndRunAnts(tasks, classrooms, timeSlots, pheromoneMatrix);
            
            // 找到本轮最优蚂蚁
            Ant iterationBestAnt = findBestAnt(ants);
            
            // 更新全局最优解
            if (iterationBestAnt.getFitness() > bestFitness) {
                bestFitness = iterationBestAnt.getFitness();
                bestAnt = iterationBestAnt;
                consecutiveNoImprovement = 0;
                log.info("迭代 {}: 发现更优解，适应度 = {}", iteration, bestFitness);
            } else {
                consecutiveNoImprovement++;
            }
            
            // 记录迭代统计
            recordIterationStatistics(iteration, ants, iterationBestAnt, bestAnt);
            
            // 更新信息素
            updatePheromones(ants, pheromoneMatrix);
            
            // 检查早停条件
            if (consecutiveNoImprovement >= config.getEarlyStopThreshold()) {
                log.info("连续 {} 次迭代无改善，提前停止", consecutiveNoImprovement);
                break;
            }
        }
        
        // 更新最终统计
        long endTime = System.currentTimeMillis();
        statistics.setTotalTime(endTime - startTime);
        statistics.setFinalBestFitness(bestFitness);
        statistics.setConverged(consecutiveNoImprovement < config.getEarlyStopThreshold());
        
        log.info("========== 蚁群算法排课完成 ==========");
        log.info("最优解适应度: {}, 成功安排课程: {}/{}", 
                 bestFitness, 
                 bestAnt != null ? bestAnt.getScheduledCount() : 0,
                 totalRequiredSessions);
        log.info("总耗时: {} ms", endTime - startTime);
        printClassTimetables(bestAnt);
        
        // 构建返回结果
        return buildResult(bestAnt, totalRequiredSessions);
    }
    
    /**
     * 创建并运行所有蚂蚁
     */
    private List<Ant> createAndRunAnts(List<CourseTask> tasks,
                                        List<ClassroomInfo> classrooms,
                                        List<TimeSlot> timeSlots,
                                        PheromoneMatrix pheromoneMatrix) {
        List<Ant> ants = new ArrayList<>();
        
        for (int i = 0; i < config.getAntCount(); i++) {
            Ant ant = new Ant(i, config, pheromoneMatrix);
            ant.constructSolution(tasks, classrooms, timeSlots);
            ants.add(ant);
        }
        
        return ants;
    }
    
    /**
     * 找到本轮最优蚂蚁
     */
    private Ant findBestAnt(List<Ant> ants) {
        return ants.stream()
            .max(Comparator
                .comparingInt(Ant::getScheduledCount)
                .thenComparingDouble(Ant::getFitness))
            .orElse(ants.get(0));
    }
    
    /**
     * 更新信息素矩阵
     */
    private void updatePheromones(List<Ant> ants, PheromoneMatrix pheromoneMatrix) {
        // 1. 挥发所有信息素
        pheromoneMatrix.evaporate();
        
        // 2. 按已排节数、适应度排序（高在前）
        ants.sort(Comparator
            .comparingInt(Ant::getScheduledCount)
            .thenComparingDouble(Ant::getFitness)
            .reversed());
        
        // 3. 对优秀蚂蚁的路径增强信息素
        int rewardCount = Math.min(config.getAntCount() / 3, ants.size());
        for (int i = 0; i < rewardCount; i++) {
            Ant ant = ants.get(i);
            for (ScheduleResult result : ant.getPath()) {
                pheromoneMatrix.reinforce(
                    result.getCourseTask().getTaskId(),
                    result.getTimeSlot(),
                    i + 1,
                    config.getAntCount()
                );
            }
        }
    }
    
    /**
     * 初始化统计信息
     */
    private void initStatistics(int totalRequiredSessions, 
                                 List<ClassroomInfo> classrooms,
                                 List<TimeSlot> timeSlots) {
        statistics = new AlgorithmStatistics();
        statistics.setAntCount(config.getAntCount());
        statistics.setMaxIterations(config.getMaxIterations());
        statistics.setTotalTasks(totalRequiredSessions);
        statistics.setTotalClassrooms(classrooms.size());
        statistics.setTotalTimeSlots(timeSlots.size());
    }

    private int calculateTotalRequiredSessions(List<CourseTask> tasks) {
        return tasks.stream()
            .mapToInt(task -> task.getWeeklySessions() == null || task.getWeeklySessions() <= 0
                ? 1
                : task.getWeeklySessions())
            .sum();
    }

    /**
     * 按班级分别打印课表（联合排课时可单独查看每个班结果）
     */
    private void printClassTimetables(Ant bestAnt) {
        if (bestAnt == null || bestAnt.getPath() == null || bestAnt.getPath().isEmpty()) {
            return;
        }

        Map<String, List<ScheduleResult>> byClass = new TreeMap<>();
        for (ScheduleResult result : bestAnt.getPath()) {
            if (!Boolean.TRUE.equals(result.getScheduled()) || result.getCourseTask() == null) {
                continue;
            }
            CourseTask task = result.getCourseTask();
            String classKey = task.getClassId() + "-" + task.getClassName();
            byClass.computeIfAbsent(classKey, k -> new ArrayList<>()).add(result);
        }

        for (Map.Entry<String, List<ScheduleResult>> entry : byClass.entrySet()) {
            List<ScheduleResult> classResults = entry.getValue();
            classResults.sort(Comparator
                .comparing((ScheduleResult r) -> r.getTimeSlot().getWeekDay())
                .thenComparing(r -> r.getTimeSlot().getTimeSlot()));

            log.info("-------- 班级课表: {} --------", entry.getKey());
            for (ScheduleResult r : classResults) {
                log.info("{} | {} | {} | {}",
                    r.getTimeSlot().getSlotName(),
                    r.getCourseTask().getCourseName(),
                    r.getCourseTask().getTeacherName(),
                    r.getClassroom().getClassroomName());
            }
        }
    }
    
    /**
     * 记录迭代统计信息
     */
    private void recordIterationStatistics(int iteration, List<Ant> ants, 
                                            Ant iterationBest, Ant globalBest) {
        IterationStatistics iterStats = new IterationStatistics();
        iterStats.setIteration(iteration);
        iterStats.setBestFitness(iterationBest.getFitness());
        iterStats.setAverageFitness(ants.stream()
            .mapToDouble(Ant::getFitness)
            .average().orElse(0));
        iterStats.setScheduledCount(iterationBest.getScheduledCount());
        iterStats.setGlobalBestFitness(globalBest.getFitness());
        
        statistics.getIterationHistory().add(iterStats);
    }
    
    /**
     * 构建排课结果
     */
    private ScheduleResult buildResult(Ant bestAnt, int totalTasks) {
        ScheduleResult result = new ScheduleResult();
        
        if (bestAnt != null) {
            result.setScheduled(true);
            result.setFitnessScore(bestAnt.getFitness());
            result.setScheduleItems(new ArrayList<>(bestAnt.getPath()));
            
            // 设置失败原因统计
            int unscheduledCount = bestAnt.getUnscheduledCount(totalTasks);
            if (unscheduledCount > 0) {
                result.setFailReason(String.format("有 %d 门课程无法安排（资源不足或冲突）", unscheduledCount));
            }
        } else {
            result.setScheduled(false);
            result.setFailReason("算法未找到有效解");
        }
        
        result.setStatistics(statistics);
        return result;
    }
    
    /**
     * 获取统计信息
     */
    public AlgorithmStatistics getStatistics() {
        return statistics;
    }
    
    /**
     * 设置算法配置
     */
    public void setConfig(AntColonyConfig config) {
        this.config = config;
    }
}

/**
 * 算法统计信息
 */
@Data
class AlgorithmStatistics {
    private int antCount;
    private int maxIterations;
    private int totalTasks;
    private int totalClassrooms;
    private int totalTimeSlots;
    private double finalBestFitness;
    private long totalTime;
    private boolean converged;
    private List<IterationStatistics> iterationHistory = new ArrayList<>();
}

/**
 * 迭代统计信息
 */
@Data
class IterationStatistics {
    private int iteration;
    private double bestFitness;
    private double averageFitness;
    private int scheduledCount;
    private double globalBestFitness;
}
