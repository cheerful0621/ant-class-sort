package com.ant.service.impl;

import com.ant.dto.EmployeeDto;
import com.ant.dto.EmployeePageQueryDto;
import com.ant.entity.Employee;
import com.ant.entity.Student;
import com.ant.entity.Teacher;
import com.ant.mapper.EmployeeMapper;
import com.ant.mapper.StudentMapper;
import com.ant.mapper.TeacherMapper;
import com.ant.result.PageResult;
import com.ant.service.EmployeeService;
import com.ant.vo.EmployeeVo;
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
public class EmployeeServiceImpl implements EmployeeService {
    private static final Logger log = LoggerFactory.getLogger(EmployeeServiceImpl.class);
    @Autowired
    private EmployeeMapper employeeMapper;
    @Autowired
    private StudentMapper studentMapper;
    @Autowired
    private TeacherMapper teacherMapper;
    //新增可操作人员
    @Override
    public void addEmployee(EmployeeDto employeeDto) {
        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeDto, employee);
        employee.setUserType(employeeDto.getUser_type());
        employee.setRealName(employeeDto.getReal_name());
        employee.setCollegeId(employeeDto.getCollege_id());
        employee.setStatus(employeeDto.getStatus());
        employee.setCreatedAt(LocalDateTime.now());
        log.info("添加可操作人员信息:{}", employee);
        employeeMapper.insert(employee);
        //判断是否是学生类型,如果是的话插入学生表
        if (employeeDto.getUser_type() != null && employee.getUserType() == 4) {
            Student student = new Student();
            BeanUtils.copyProperties(employeeDto, student);

            student.setCollege_id(employeeDto.getCollege_id());
            student.setMajor_id(employeeDto.getMajor_id());
            student.setClass_id(employeeDto.getClass_id());
            student.setStudent_no(employeeDto.getStudent_no());
            student.setGender(employeeDto.getGender());

            student.setCreated_at(LocalDateTime.now());
            student.setUpdated_at(LocalDateTime.now());
            student.setName(employee.getRealName());
            student.setUser_id(employee.getId());
            log.info("学生类型用户，同步插入student表:{}", student);
            studentMapper.insert(student);
        }
    }

    @Override
    public PageResult getEmployeeList(EmployeePageQueryDto employeePageQueryDto) {
        log.info("查询参数 - real_name: {}, college_id: {}, major_id: {}",
                employeePageQueryDto.getReal_name(), employeePageQueryDto.getCollege_id(), employeePageQueryDto.getMajor_id());
        PageHelper.startPage(employeePageQueryDto.getPage(), employeePageQueryDto.getPageSize());
        Page<Employee> page = employeeMapper.pageQuery(employeePageQueryDto);
        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 根据id查询数据
     *
     * @param id
     * @return
     */
    @Override
    public Employee getById(Integer id) {
        Employee employee = employeeMapper.getById(id);
        log.info("查询人员成功");
        return employee;
    }

    /**
     * 修改人员信息
     *
     * @param employeeVo
     * @return
     */
    @Override
    public void updateEmployee(EmployeeVo employeeVo) {
        Employee originalemployee = employeeMapper.getById(employeeVo.getId());
        Long idL = employeeVo.getId().longValue();
        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeVo, employee);
        employeeMapper.update(employee);
        /*if (originalemployee.getUserType() != null && originalemployee.getUserType() == 4) {
            Student student = new Student();
            student.setUser_id(employeeVo.getId());
            student.setName(employeeVo.getReal_name());
            student.setUpdated_at(LocalDateTime.now());
            student.setCollege_id(employeeVo.getCollege_id());
            studentMapper.update(student);
            log.info("学生表更新成功,ID:{}", employeeVo.getId());
        }
        if (originalemployee.getUserType() != null && (originalemployee.getUserType() == 3 || originalemployee.getUserType() == 2)) {
            Teacher teacher = new Teacher();
            BeanUtils.copyProperties(employeeVo, teacher);
            teacher.setUserId(idL);
            teacher.setName(employeeVo.getReal_name());
            teacher.setCollegeId(employeeVo.getCollege_id().longValue());
            teacher.setUpdatedAt(LocalDateTime.now());
            teacherMapper.update(teacher);
            log.info("教师表更新成功,ID:{}", employeeVo.getId());
        }*/
    }

    @Override
    public void deleteEmployee(Integer id) {
        Employee employee = employeeMapper.getById(id);
        if (employee.getUserType() != null && employee.getUserType() == 4) {
            Student student = studentMapper.getById(id);
            if (student != null) {
                studentMapper.deleteByUserId(id);
                log.info("student表记录删除成功，ID: {}", id);
            }
        }
        if (employee.getUserType() != null &&( employee.getUserType() == 4 ||employee.getUserType() == 3)) { // Fixed method name here
            Long idL=id.longValue();
            Teacher teacher = teacherMapper.getById(idL);
            if (teacher != null) {
                teacherMapper.delete(idL);
                log.info("teacher表记录删除成功，ID: {}", id);
            }
        }
        employeeMapper.deleteEmployee(id);
    }

}