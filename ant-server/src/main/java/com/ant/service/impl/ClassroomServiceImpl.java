package com.ant.service.impl;

import com.ant.dto.ClassroomAlterDto;
import com.ant.dto.ClassroomDto;
import com.ant.dto.ClassroomPageQueryDto;
import com.ant.entity.Classroom;
import com.ant.mapper.ClassroomMapper;
import com.ant.result.PageResult;
import com.ant.service.ClassroomService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class ClassroomServiceImpl implements ClassroomService {

    private static final Logger log = LoggerFactory.getLogger(ClassroomServiceImpl.class);

    @Autowired
    private ClassroomMapper classroomMapper;

    // 添加教室信息
    @Override
    @Transactional
    public void addClassroom(ClassroomDto classroomDto) {
        Classroom classroom = new Classroom();

        classroom.setClassroomName(classroomDto.getClassroom_name());
        classroom.setCapacity(classroomDto.getCapacity());
        classroom.setClassroomType(classroomDto.getClassroom_type());
        classroom.setStatus(classroomDto.getStatus());

        classroom.setCreatedAt(LocalDateTime.now());
        classroom.setUpdatedAt(LocalDateTime.now());
        log.info("添加教室信息: {}", classroom);
        classroomMapper.insert(classroom);
    }

    // 删除教室
    @Override
    @Transactional
    public void deleteClassroom(int classroomId) {
        classroomMapper.delete(classroomId);
    }

    // 查询教室列表
    @Override
    public PageResult getClassroomList(ClassroomPageQueryDto classroomPageQueryDto) {
        PageHelper.startPage(classroomPageQueryDto.getPage(), classroomPageQueryDto.getPageSize());
        Page<Classroom> page = classroomMapper.pageQuery(classroomPageQueryDto);
        return new PageResult(page.getTotal(), page.getResult());
    }

    // 根据教室id查询教室详情
    @Override
    public Classroom getClassroom(int classroomId) {
        Classroom classroom = classroomMapper.getClassroom(classroomId);
        return classroom;
    }

    // 修改教室
    @Override
    @Transactional
    public void updateClassroom(ClassroomAlterDto classroom) {
        classroomMapper.update(classroom);
    }

    @Override
    public Integer count() {
        return classroomMapper.count();
    }
}