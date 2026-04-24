package com.ant.controller.admin;

import com.ant.dto.*;
import com.ant.entity.Employee;
import com.ant.result.PageResult;
import com.ant.result.Result;
import com.ant.service.EmployeeService;
import com.ant.vo.CollegesVO;
import com.ant.vo.EmployeeVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/admin/employ")
@Api(tags = "管理员-可操作人员接口")
@Slf4j
public class EmployeeController {
    @Autowired
    private EmployeeService employeeService;
    /*
     *新增可操作人员
     * @param employee
     * @return
     */
    @PostMapping("/add")
    @ApiOperation("新增可操作人员")
    public Result addEmployee(@RequestBody EmployeeDto employee){
        log.info("新增可操作人员:{}",employee);
        employeeService.addEmployee(employee);
        return Result.success();
    }
    /**
     * 分页查询可操作人员
     * @param dto
     * @return
     */
    @GetMapping("/page")
    public Result<PageResult> page(EmployeePageQueryDto dto) {
        log.info("分页查询专业:{}",dto);
        PageResult pageResult = employeeService.getEmployeeList(dto);
        return Result.success(pageResult);
    }
    /**
     * 根据人员id查询users列表
     * @param
     * @return
     */
    @GetMapping("/{id}")
    public Result<Employee> getById(@PathVariable Integer id) {
        Employee employee = employeeService.getById(id);
        return Result.success(employee);
    }
    /**
     * 修改人员信息
     * @param employeeVo
     * @return
     */
    @PutMapping("/update")
    @ApiOperation("修改人员信息")
    public Result updateEmployee(@RequestBody EmployeeVo employeeVo){
        log.info("修改专业信息");
        employeeService.updateEmployee(employeeVo);
        return Result.success();
    }
    /**
     * 删除人员信息
     * @param employeeDeleteDto
     * @return
     */
    @PostMapping("/delete")
    @ApiOperation("删除人员信息")
    public Result deleteEmployee(@RequestBody EmployeeDeleteDto employeeDeleteDto){
        log.info("删除人员信息：{}",employeeDeleteDto.getId());
        employeeService.deleteEmployee(employeeDeleteDto.getId());
        return Result.success();
    }
}
