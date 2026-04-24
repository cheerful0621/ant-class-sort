package com.ant.service;

import com.ant.dto.AdminTimetableDTO;
import com.ant.dto.SortClassDTO;
import com.ant.dto.SortClassPageQueryDTO;
import com.ant.entity.CourseSchedule;
import com.ant.result.PageResult;
import com.ant.result.Result;

import java.util.List;

public interface SortClassService {

    void sort(SortClassDTO sortClassDTO);

    void delete(Long id);

    PageResult page(SortClassPageQueryDTO queryDTO);

    Result<List<CourseSchedule>> timetable(AdminTimetableDTO adminTimetableDTO);
}
