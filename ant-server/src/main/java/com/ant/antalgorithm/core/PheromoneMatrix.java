package com.ant.antalgorithm.core;

import com.ant.antalgorithm.model.TimeSlot;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

/**
 * 信息素矩阵 - 管理蚁群算法中的信息素
 * 
 * 信息素机制是蚁群算法的核心：
 * 1. 信息素代表"经验"：某条路径被越多蚂蚁走过，信息素越多
 * 2. 信息素会"挥发"：随着时间推移，信息素会逐渐减少
 * 3. 信息素会"增强"：找到优质解的路径会获得额外信息素奖励
 * 
 * 在排课问题中：
 * - 信息素矩阵维度：[课程任务数] x [时间槽数]
 * - 信息素值越高，表示该课程在该时间槽安排的"经验"越好
 */
@Slf4j
@Data
public class PheromoneMatrix {
    
    /**
     * 信息素矩阵
     * Key: "taskId_slotId"
     * Value: 信息素浓度
     */
    private Map<String, Double> pheromoneMatrix;
    
    /**
     * 信息素最大值
     */
    private double maxPheromone;
    
    /**
     * 信息素最小值
     */
    private double minPheromone;
    
    /**
     * 初始信息素浓度
     */
    private double initialPheromone;
    
    /**
     * 信息素挥发系数 (通常 0.5 左右)
     */
    private double evaporationRate;
    
    /**
     * 信息素增强系数
     */
    private double depositFactor;
    
    /**
     * 课程任务数
     */
    private int taskCount;
    
    /**
     * 时间槽列表
     */
    private List<TimeSlot> timeSlots;
    
    /**
     * 构造函数
     */
    public PheromoneMatrix(int taskCount, List<TimeSlot> timeSlots) {
        this.taskCount = taskCount;
        this.timeSlots = timeSlots;
        this.maxPheromone = 100.0;
        this.minPheromone = 1.0;
        this.initialPheromone = 50.0;
        this.evaporationRate = 0.5;
        this.depositFactor = 100.0;
        
        initializeMatrix();
    }
    
    /**
     * 初始化信息素矩阵
     * 所有路径初始信息素相同，表示"一无所知"
     */
    private void initializeMatrix() {
        pheromoneMatrix = new HashMap<>();
        
        for (int i = 0; i < taskCount; i++) {
            for (TimeSlot slot : timeSlots) {
                String key = generateKey((long) i, slot);
                pheromoneMatrix.put(key, initialPheromone);
            }
        }
        
        log.info("信息素矩阵初始化完成，维度: {} x {} = {} 个元素", 
                 taskCount, timeSlots.size(), pheromoneMatrix.size());
    }
    
    /**
     * 获取指定课程在指定时间槽的信息素浓度
     */
    public double getPheromone(Long taskId, TimeSlot slot) {
        String key = generateKey(taskId, slot);
        return pheromoneMatrix.getOrDefault(key, initialPheromone);
    }
    
    /**
     * 更新指定位置的信息素（增加）
     * 在蚂蚁找到优质解后调用
     */
    public void depositPheromone(Long taskId, TimeSlot slot, double quality) {
        String key = generateKey(taskId, slot);
        double current = pheromoneMatrix.getOrDefault(key, initialPheromone);
        double deposit = depositFactor * quality;
        double newValue = Math.min(current + deposit, maxPheromone);
        pheromoneMatrix.put(key, newValue);
    }
    
    /**
     * 挥发所有信息素
     * 在每次迭代结束后调用
     * 公式: pheromone = pheromone * (1 - evaporationRate)
     */
    public void evaporate() {
        for (Map.Entry<String, Double> entry : pheromoneMatrix.entrySet()) {
            double current = entry.getValue();
            double evaporated = current * (1 - evaporationRate);
            double newValue = Math.max(evaporated, minPheromone);
            entry.setValue(newValue);
        }
    }
    
    /**
     * 增强优秀路径的信息素
     * 根据适应度排名给予不同奖励
     * 
     * @param taskId 课程任务ID
     * @param slot 时间槽
     * @param fitnessRank 适应度排名 (1 = 最好)
     * @param totalAnts 总蚂蚁数
     */
    public void reinforce(Long taskId, TimeSlot slot, int fitnessRank, int totalAnts) {
        double reward;
        
        // 排名越靠前，奖励越高
        if (fitnessRank == 1) {
            reward = depositFactor * 2.0;  // 冠军奖励2倍
        } else if (fitnessRank <= totalAnts / 3) {
            reward = depositFactor * 1.5;  // 前1/3奖励1.5倍
        } else if (fitnessRank <= totalAnts / 2) {
            reward = depositFactor * 1.0;  // 前1/2奖励1倍
        } else {
            reward = depositFactor * 0.5;   // 其他奖励0.5倍
        }
        
        String key = generateKey(taskId, slot);
        double current = pheromoneMatrix.getOrDefault(key, initialPheromone);
        double newValue = Math.min(current + reward, maxPheromone);
        pheromoneMatrix.put(key, newValue);
    }
    
    /**
     * 重置信息素矩阵
     * 当算法陷入局部最优时调用
     */
    public void reset() {
        for (String key : pheromoneMatrix.keySet()) {
            pheromoneMatrix.put(key, initialPheromone);
        }
        log.info("信息素矩阵已重置");
    }
    
    /**
     * 生成矩阵键
     */
    private String generateKey(Long taskId, TimeSlot slot) {
        return taskId + "_" + slot.getSlotId();
    }
    
    /**
     * 获取最优时间槽（信息素浓度最高的）
     * 用于从最优解中提取结果
     */
    public TimeSlot getBestTimeSlot(Long taskId) {
        double maxPheromone = 0;
        TimeSlot bestSlot = null;
        
        for (TimeSlot slot : timeSlots) {
            double pheromone = getPheromone(taskId, slot);
            if (pheromone > maxPheromone) {
                maxPheromone = pheromone;
                bestSlot = slot;
            }
        }
        
        return bestSlot;
    }
    
    /**
     * 打印信息素矩阵统计信息
     */
    public void printStatistics() {
        double sum = pheromoneMatrix.values().stream().mapToDouble(v -> v).sum();
        double avg = sum / pheromoneMatrix.size();
        double max = pheromoneMatrix.values().stream().mapToDouble(v -> v).max().orElse(0);
        double min = pheromoneMatrix.values().stream().mapToDouble(v -> v).min().orElse(0);
        
        log.info("信息素矩阵统计 - 平均: {:.2f}, 最大: {:.2f}, 最小: {:.2f}, 差异: {:.2f}", 
                 avg, max, min, max - min);
    }
}
