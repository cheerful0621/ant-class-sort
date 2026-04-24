package com.ant.mapper;

import com.ant.entity.CourseSchedule;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CourseScheduleMapper {
    @Select("select id from course_schedule where schedule_record_id = #{id}")
     List<Long> getbyScheduleRecordId(Long id);

    @Select("select " +
            "course_name as courseName, " +
            "week_day as weekDay, " +
            "time_slot as timeSlot, course_schedule." +
            "classroom_name as roomName, " +
            "teacher_name as teacherName, " +
            "assessment_type as assessmentType, " +
            "start_week as startWeek, " +
            "end_week as endWeek, " +
            "weeks_type as weeksType " +
            "from course_schedule where id = #{courseId}")
    CourseSchedule getCourse(Long courseId);

    @Select("select " +
            "course_name as courseName, " +
            "week_day as weekDay, " +
            "time_slot as timeSlot, course_schedule." +
            "classroom_name as roomName, " +
            "teacher_name as teacherName, " +
            "assessment_type as assessmentType, " +
            "start_week as startWeek, " +
            "end_week as endWeek, " +
            "weeks_type as weeksType " +
            "from course_schedule where teacher_id=${id}")
    List<CourseSchedule> getCourseByTeacherId(Long id);

    @Insert("INSERT INTO course_schedule (" +
            "course_name, week_day, time_slot, classroom_id, classroom_name, " +
            "teacher_id, teacher_name, assessment_type, start_week, end_week, " +
            "weeks_type, schedule_record_id" +
            ") VALUES (" +
            "#{courseName}, #{weekDay}, #{timeSlot}, #{roomId}, #{roomName}, " +
            "#{teacherId}, #{teacherName}, #{assessmentType}, #{startWeek}, #{endWeek}, " +
            "#{weeksType}, #{scheduleRecordId}" +
            ")")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    void insert(CourseSchedule courseSchedule);

    @Delete("DELETE FROM course_schedule WHERE id = #{csId}")
    void delete(Long csId);

    @Select("select " +
            "course_name as courseName, " +
            "week_day as weekDay, " +
            "time_slot as timeSlot, course_schedule." +
            "classroom_name as roomName, " +
            "teacher_name as teacherName, " +
            "assessment_type as assessmentType, " +
            "start_week as startWeek, " +
            "end_week as endWeek, " +
            "weeks_type as weeksType " +
            "from course_schedule where id = #{courseId} and schedule_record_id = #{scheduleRecordId}")
    CourseSchedule getCoursebyscheduleRecordId(Long courseId, Long scheduleRecordId);
}
