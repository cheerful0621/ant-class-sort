package com.ant.service;


import com.ant.dto.TeacherDTO;
import com.ant.dto.TeacherPageQueryDTO;
import com.ant.entity.Teacher;
import com.ant.result.PageResult;
import com.github.pagehelper.Page;

public interface TeacherService {
    void add(TeacherDTO dto);

    PageResult PageQuery(TeacherPageQueryDTO dto);

    Teacher getById(Long id);

    void delete(Long id);

    void update(TeacherDTO dto);

    void startOrStop(Integer status, Long id);

    Integer count();
}
