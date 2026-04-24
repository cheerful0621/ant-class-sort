package com.ant.mapper;

import com.ant.dto.CourseDto;
import com.ant.entity.Classroom;
import com.ant.entity.Course;
import com.ant.result.PageResult;
import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CourseMapper {
    // 根据用户id查询课程详情
    Page<Course> pageQuery(CourseDto courseDto);
}
