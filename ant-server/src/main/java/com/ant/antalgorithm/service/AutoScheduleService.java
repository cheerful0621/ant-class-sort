package com.ant.antalgorithm.service;

import com.ant.antalgorithm.model.*;
import java.util.List;

/**
 * 智能排课服务接口
 * 定义排课系统与蚁群算法的交互
 */
public interface AutoScheduleService {
    
    /**
     * 执行自动排课
     * @param classId 班级ID
     * @param collegeId 学院ID
     * @return 排课结果
     */
    ScheduleResult autoSchedule(Long classId, Long collegeId);
    
    /**
     * 执行批量自动排课（按学院）
     * @param collegeId 学院ID
     * @return 各班级的排课结果
     */
    List<ScheduleResult> batchSchedule(Long collegeId);
    
    /**
     * 手动调整排课
     * @param scheduleId 排课记录ID
     * @param newTimeSlot 新的时间槽
     * @param newClassroom 新的教室
     * @return 调整结果
     */
    boolean adjustSchedule(Long scheduleId, TimeSlot newTimeSlot, ClassroomInfo newClassroom);
    
    /**
     * 获取排课结果
     * @param recordId 排课记录ID
     * @return 排课结果详情
     */
    ScheduleResult getScheduleResult(Long recordId);
    
    /**
     * 清空排课结果
     * @param recordId 排课记录ID
     * @return 是否成功
     */
    boolean clearSchedule(Long recordId);
}
