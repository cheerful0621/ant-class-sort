package com.ant.mapper;

import com.ant.dto.EmployeePageQueryDto;
import com.ant.entity.Colleges;
import com.ant.entity.Employee;
import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface EmployeeMapper {
    /**
     *添加可操作人员
     * @param employee
     */
    @Insert("insert into users(" +
            "username,password,user_type," +
            "real_name,college_id,status,created_at)" +
            "values(" +
            "#{username},#{password},#{userType}," +
            "#{realName},#{collegeId},#{status},#{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    void insert(Employee employee);
    /**
     * 查询人员列表
     * @param employeePageQueryDto
     */
    Page<Employee> pageQuery(EmployeePageQueryDto employeePageQueryDto);

    @Select("select * from users where id = #{id}")
    Employee getById(Integer id);

    @Select("select * from users where username = #{username}")
    Employee getByUsername(String username);
    /**
     * 修改专业信息
     * @param employee
     */
    void update(Employee employee);
    /**
     * 删除人员信息
     * @param id
     */
    void deleteEmployee(Integer id);
}
