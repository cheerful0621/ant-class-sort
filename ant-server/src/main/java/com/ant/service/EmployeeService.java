package com.ant.service;

import com.ant.dto.EmployeeDto;
import com.ant.dto.EmployeePageQueryDto;
import com.ant.entity.Employee;
import com.ant.entity.Major;
import com.ant.result.PageResult;
import com.ant.vo.EmployeeVo;
import io.swagger.models.auth.In;

public interface EmployeeService {
    /**
     * 添加可操作人员信息
     * @param employee
     * @return
     */
    void addEmployee(EmployeeDto employee);
    /**
     * @param employeePageQueryDto
     * @return
     */

    PageResult getEmployeeList(EmployeePageQueryDto employeePageQueryDto);

    Employee getById(Integer id);
    /**
     * 修改人员信息
     * @param employeeVo
     * @return
     */
    void updateEmployee(EmployeeVo employeeVo);

    void deleteEmployee(Integer id);
}
