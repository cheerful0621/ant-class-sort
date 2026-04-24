package com.ant.service;

import com.ant.dto.CourseDto;

import com.ant.entity.CourseSchedule;
import com.ant.result.PageResult;
import com.ant.result.Result;

import java.util.List;

public interface CourseService {
    Result<List<CourseSchedule>> getCourse();
}
