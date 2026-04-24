package com.ant.antalgorithm.model;

import lombok.Data;

/**
 * 教室实体类 - 表示可用的教室资源
 * 蚁群算法中用于评估路径优劣的资源约束
 */
@Data
public class ClassroomInfo {
    
    /**
     * 教室ID
     */
    private Long id;
    
    /**
     * 教室名称
     */
    private String classroomName;
    
    /**
     * 教室容量
     */
    private Integer capacity;
    
    /**
     * 教室类型
     * 0: 普通教室, 1: 机房, 2: 物理实验教室, 3: 智慧教室, 4: 数电教室
     */
    private Integer classroomType;
    
    /**
     * 教室状态
     * 0: 禁用, 1: 启用
     */
    private Integer status;
    
    public ClassroomInfo() {
    }
    
    public ClassroomInfo(Long id, String classroomName, Integer capacity, Integer classroomType) {
        this.id = id;
        this.classroomName = classroomName;
        this.capacity = capacity;
        this.classroomType = classroomType;
        this.status = 1;
    }
    
    /**
     * 判断教室类型是否匹配
     */
    public boolean isTypeMatch(Integer requiredType) {
        if (requiredType == null || requiredType == 0) {
            return true;
        }
        return this.classroomType.equals(requiredType);
    }
    
    /**
     * 判断容量是否满足
     */
    public boolean hasEnoughCapacity(Integer requiredCapacity) {
        if (requiredCapacity == null) {
            return true;
        }
        return this.capacity >= requiredCapacity;
    }
}
