package com.ant.antalgorithm.model;

import lombok.Data;

/**
 * 时间槽实体类 - 表示一周中的具体时间位置
 * 时间槽 = (星期几, 第几节课)
 * 蚁群算法中的"路径"终点
 */
@Data
public class TimeSlot {
    
    /**
     * 时间槽唯一标识 (格式: weekDay_timeSlot 如 1_1 表示周一第1-2节)
     */
    private String slotId;
    
    /**
     * 星期几 (1-7, 周一到周日)
     */
    private Integer weekDay;
    
    /**
     * 时间段 (1-5, 1:1-2节, 2:3-4节, 3:5-6节, 4:7-8节, 5:9-10节)
     */
    private Integer timeSlot;
    
    /**
     * 时间段名称
     */
    private String slotName;
    
    /**
     * 是否上午 (1-2节为上午, 3-5节为下午)
     */
    private Boolean isMorning;
    
    /**
     * 起始周
     */
    private Integer startWeek;
    
    /**
     * 结束周
     */
    private Integer endWeek;
    
    public TimeSlot() {
    }
    
    public TimeSlot(Integer weekDay, Integer timeSlot) {
        this.weekDay = weekDay;
        this.timeSlot = timeSlot;
        this.slotId = weekDay + "_" + timeSlot;
        this.slotName = getWeekDayName(weekDay) + " " + getTimeSlotName(timeSlot);
        this.isMorning = timeSlot <= 2;
    }
    
    public TimeSlot(Integer weekDay, Integer timeSlot, Integer startWeek, Integer endWeek) {
        this(weekDay, timeSlot);
        this.startWeek = startWeek;
        this.endWeek = endWeek;
    }
    
    /**
     * 获取星期名称
     */
    public static String getWeekDayName(Integer weekDay) {
        switch (weekDay) {
            case 1: return "周一";
            case 2: return "周二";
            case 3: return "周三";
            case 4: return "周四";
            case 5: return "周五";
            case 6: return "周六";
            case 7: return "周日";
            default: return "未知";
        }
    }
    
    /**
     * 获取时间段名称
     */
    public static String getTimeSlotName(Integer timeSlot) {
        switch (timeSlot) {
            case 1: return "1-2节";
            case 2: return "3-4节";
            case 3: return "5-6节";
            case 4: return "7-8节";
            case 5: return "9-10节";
            default: return "未知";
        }
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TimeSlot timeSlot = (TimeSlot) o;
        return slotId != null && slotId.equals(timeSlot.slotId);
    }
    
    @Override
    public int hashCode() {
        return slotId != null ? slotId.hashCode() : 0;
    }
}
