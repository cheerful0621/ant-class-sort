package com.ant.antalgorithm.core;

import lombok.Data;

/**
 * 蚁群算法配置参数类
 * 
 * 这些参数直接影响算法的收敛速度和搜索质量
 * 需要根据具体问题特点进行调整
 */
@Data
public class AntColonyConfig {
    
    /**
     * 蚂蚁数量
     * 通常设置为问题规模的1-2倍
     * 蚂蚁越多，全局搜索能力越强，但计算时间越长
     */
    private int antCount = 20;
    
    /**
     * 最大迭代次数
     * 算法运行的最大轮数
     * 达到此值时无论是否找到最优解都停止
     */
    private int maxIterations = 100;
    
    /**
     * 信息素重要程度因子 (alpha)
     * 值越大，蚂蚁越倾向于选择信息素多的路径
     * 建议范围: 1.0 - 2.0
     */
    private double alpha = 1.0;
    
    /**
     * 启发式信息重要程度因子 (beta)
     * 值越大，蚂蚁越倾向于选择启发式信息（距离、质量）好的路径
     * 建议范围: 2.0 - 5.0
     */
    private double beta = 3.0;
    
    /**
     * 信息素挥发系数 (rho)
     * 值越大，信息素蒸发越快，搜索范围更广但收敛慢
     * 值越小，算法收敛快但容易陷入局部最优
     * 建议范围: 0.1 - 0.5
     */
    private double evaporationRate = 0.3;
    
    /**
     * 信息素增强系数 (Q)
     * 影响每次信息素更新的强度
     * 建议范围: 50 - 200
     */
    private double depositFactor = 100.0;
    
    /**
     * 信息素最大值
     * 防止某条路径信息素过高导致其他路径被忽视
     */
    private double maxPheromone = 100.0;
    
    /**
     * 信息素最小值
     * 防止某条路径信息素过低导致永远不会被选择
     */
    private double minPheromone = 1.0;
    
    /**
     * 早停阈值
     * 如果连续N次迭代最优解没有改善，则停止
     */
    private int earlyStopThreshold = 20;
    
    /**
     * 最小改善率
     * 当解质量改善小于此值时认为没有改善
     */
    private double minImprovementRate = 0.01;
    
    /**
     * 课程优先级权重
     * 必修课优先级
     */
    private int requiredCoursePriority = 100;
    
    /**
     * 选修课优先级
     */
    private int electiveCoursePriority = 50;
    
    /**
     * 实践课优先级
     */
    private int practiceCoursePriority = 30;
    
    /**
     * 构造函数 - 使用默认配置
     */
    public AntColonyConfig() {
    }
    
    /**
     * 构造函数 - 使用自定义配置
     */
    public AntColonyConfig(int antCount, int maxIterations, double alpha, double beta) {
        this.antCount = antCount;
        this.maxIterations = maxIterations;
        this.alpha = alpha;
        this.beta = beta;
    }
    
    /**
     * 创建快速配置（适合演示和小规模问题）
     */
    public static AntColonyConfig fastConfig() {
        AntColonyConfig config = new AntColonyConfig();
        config.setAntCount(10);
        config.setMaxIterations(50);
        config.setEarlyStopThreshold(10);
        return config;
    }
    
    /**
     * 创建平衡配置（适合一般规模问题）
     */
    public static AntColonyConfig balancedConfig() {
        AntColonyConfig config = new AntColonyConfig();
        config.setAntCount(20);
        config.setMaxIterations(100);
        config.setAlpha(1.0);
        config.setBeta(3.0);
        config.setEvaporationRate(0.3);
        return config;
    }
    
    /**
     * 创建高质量配置（适合大规模复杂问题）
     */
    public static AntColonyConfig highQualityConfig() {
        AntColonyConfig config = new AntColonyConfig();
        config.setAntCount(30);
        config.setMaxIterations(200);
        config.setAlpha(1.2);
        config.setBeta(4.0);
        config.setEvaporationRate(0.25);
        config.setEarlyStopThreshold(30);
        return config;
    }
}
