package com.ant.service.impl;

import cn.hutool.extra.pinyin.PinyinUtil;
import com.ant.context.BaseContext;
import com.ant.dto.TeacherDTO;
import com.ant.dto.TeacherPageQueryDTO;
import com.ant.entity.Employee;
import com.ant.entity.Teacher;
import com.ant.mapper.EmployeeMapper;
import com.ant.mapper.TeacherMapper;
import com.ant.result.PageResult;
import com.ant.service.TeacherService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
public class TeacherServiceimpl implements TeacherService {

    @Autowired
    private TeacherMapper teacherMapper;
    @Autowired
    private EmployeeMapper employeeMapper;
    @Override
    public void add(TeacherDTO dto) {
        Employee employee = new Employee();
        Teacher teacher = new Teacher();
        BeanUtils.copyProperties(dto, teacher);
        BeanUtils.copyProperties(dto,employee);
        employee.setUsername("1111");
        employee.setPassword("123456");
        employee.setCollegeId(dto.getCollegeId().intValue());
        employee.setStatus(dto.getStatus());
        employee.setRealName(teacher.getName());
        String username = PinyinUtil.getPinyin(teacher.getName());
        log.info("添加员工信息：{}", username);
        //去掉username的空格
        username = username.replaceAll("\\s", "");
        employee.setUsername(username);
        employee.setCreatedAt(LocalDateTime.now());
        if(teacher.getIsInstructor()==1){
            employee.setUserType(2);
        }else{
            employee.setUserType(3);
        }
        log.info("添加员工信息：{}", employee);
        employeeMapper.insert(employee);
        log.info("添加员工信息成功，员工ID：{}", employee.getId());
        teacher.setUserId(employee.getId().longValue());
        teacherMapper.add(teacher);
    }

    @Override
    public PageResult PageQuery(TeacherPageQueryDTO dto) {
        PageHelper.startPage(dto.getPage(), dto.getPageSize());
        Page<Teacher> pageResult = teacherMapper.PageQuery(dto);
        return new PageResult(pageResult.getTotal(), pageResult.getResult());
    }

    @Override
    public Teacher getById(Long id) {
        return teacherMapper.getById(id);
    }

    /**
     * 根据user_id查找(维护表需要)
     * @param user_id
     * @return
     */
    public Teacher getByUserId(Long user_id){
        return teacherMapper.getByUserId(user_id);
    }

    @Override
    public void delete(Long id) {
        Integer idI = id.intValue();
        teacherMapper.delete(id);
        employeeMapper.deleteEmployee(idI);
    }

    @Override
    public void update(TeacherDTO dto) {
        teacherMapper.delete(dto.getId());
        Teacher teacher = new Teacher();
        BeanUtils.copyProperties(dto, teacher);
        teacher.setUserId(BaseContext.getCurrentId());
        teacherMapper.add(teacher);
    }

    @Override
    public void startOrStop(Integer status, Long id) {
        teacherMapper.startOrStop(status, id);
        teacherMapper.updateUserStatusByTeacherId(status,id.intValue());
    }

    @Override
    public Integer count() {
        return teacherMapper.count();
    }
}
