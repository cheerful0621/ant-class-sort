package com.ant.mapper;

import com.ant.dto.AdminTimetableDTO;
import com.ant.entity.ClassCourseSchedule;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ClassCourseScheduleMapper {

    @Select("SELECT course_schedule_id FROM class_course_schedule WHERE class_id = #{classId}")
    List<Long> getCourseIds(Long classId);

    @Insert("INSERT INTO class_course_schedule (class_id, course_schedule_id, created_at, updated_at) VALUES (#{classId}, #{courseScheduleId}, #{createdAt}, #{updatedAt})")
    void insert(ClassCourseSchedule classCourseSchedule);

    @Delete("DELETE FROM class_course_schedule WHERE course_schedule_id = #{csId}")
    void delete(Long csId);

}
