package com.ant.service;

import com.ant.dto.ClassroomAlterDto;
import com.ant.dto.ClassroomDto;
import com.ant.dto.ClassroomPageQueryDto;
import com.ant.entity.Classroom;
import com.ant.result.PageResult;

public interface ClassroomService {
    void addClassroom(ClassroomDto classroom);  // 修正：去掉包前缀
    void deleteClassroom(int classroomId);
    PageResult getClassroomList(ClassroomPageQueryDto classroomPageQueryDto);  // 修正
    Classroom getClassroom(int classroomId);
    void updateClassroom(ClassroomAlterDto classroom);  // 修正
    Integer count();
}