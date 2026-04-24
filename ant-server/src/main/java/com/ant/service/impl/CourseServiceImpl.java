package com.ant.service.impl;

import com.ant.context.BaseContext;
import com.ant.dto.CourseDto;
import com.ant.entity.Classroom;
import com.ant.entity.CourseSchedule;
import com.ant.entity.Teacher;
import com.ant.mapper.*;
import com.ant.result.PageResult;
import com.ant.result.Result;
import com.ant.service.CourseService;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@Transactional
public class CourseServiceImpl implements CourseService {
    @Autowired
    private CourseScheduleMapper courseScheduleMapper;

    @Autowired
    private StudentsDeatilsMapper studentsDeatilsMapper;

    @Autowired
    private ClassCourseScheduleMapper classCourseScheduleMapper;

    @Autowired
    private TeacherMapper teacherMapper;

    @Override
    public Result<List<CourseSchedule>> getCourse() {
        Long userId = BaseContext.getCurrentId();
        log.info("查询用户id：{}", userId);
        Long classId = studentsDeatilsMapper.getClassId(userId);
        if(classId != null){
            log.info("查询班级id：{}", classId);
            List<Long> courseIds = classCourseScheduleMapper.getCourseIds(classId);
            log.info("查询课程id：{}", courseIds);
            List<CourseSchedule> courses =new ArrayList<>();
            for(Long courseId: courseIds){
                CourseSchedule course = courseScheduleMapper.getCourse(courseId);
                courses.add(course);
            }
            log.info("查询课程：{}", courses);
            return Result.success(courses);
        }else{
            Teacher teacher = teacherMapper.getByUserId(userId);
            log.info("查询教师：{}", teacher);
            List<CourseSchedule> courses=courseScheduleMapper.getCourseByTeacherId(teacher.getId());
            log.info("查询课程：{}", courses);
            return Result.success(courses);

        }

    }
}
