package com.ant.service.impl;

import com.ant.constant.JwtClaimsConstant;
import com.ant.dto.AdminLoginDTO;
import com.ant.entity.Employee;
import com.ant.exception.BaseException;
import com.ant.context.BaseContext;
import com.ant.mapper.EmployeeMapper;
import com.ant.properties.JwtProperties;
import com.ant.result.Result;
import com.ant.service.AdminLoginService;
import com.ant.utils.JwtUtil;
import com.ant.vo.AdminLoginVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class AdminLoginServiceImpl implements AdminLoginService {

    private static final Map<Integer, String> USER_TYPE_MAP = Map.of(
            1, "管理员",
            2, "院系管理员",
            3, "教师",
            4, "学生"
    );

    @Autowired
    private EmployeeMapper employeeMapper;

    @Autowired
    private JwtProperties jwtProperties;

    @Override
    public Result<AdminLoginVO> login(AdminLoginDTO adminLoginDTO) {
        String username = adminLoginDTO.getUsername();
        String password = adminLoginDTO.getPassword();

        if (username == null || username.trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            return Result.error("密码不能为空");
        }

        Employee employee = employeeMapper.getByUsername(username);
        if (employee == null) {
            return Result.error("账号不存在");
        }

        if (!password.equals(employee.getPassword())) {
            return Result.error("用户名或密码错误");
        }

        Integer userType = employee.getUserType();
        if (userType == null || (userType != 1 && userType != 2)) {
            return Result.error("无管理端访问权限");
        }

        Integer status = employee.getStatus();
        if (status != null && status == 0) {
            return Result.error("账号已被禁用，请联系管理员");
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.EMP_ID, employee.getId());

        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims
        );

        AdminLoginVO vo = AdminLoginVO.builder()
                .empId(employee.getId())
                .realName(employee.getRealName())
                .username(employee.getUsername())
                .userType(userType)
                .roleName(USER_TYPE_MAP.getOrDefault(userType, "未知角色"))
                .token(token)
                .build();

        log.info("管理端登录成功，empId: {}, username: {}, role: {}",
                employee.getId(), username, vo.getRoleName());

        return Result.success(vo);
    }

    @Override
    public Result<Void> editPassword(String oldPassword, String newPassword) {
        Long empId = BaseContext.getCurrentId();
        if (empId == null) {
            return Result.error("无法获取当前登录信息，请重新登录");
        }

        Employee employee = employeeMapper.getById(empId.intValue());
        if (employee == null) {
            return Result.error("账号不存在");
        }

        if (!oldPassword.equals(employee.getPassword())) {
            return Result.error("原密码错误");
        }

        employee.setPassword(newPassword);
        employeeMapper.update(employee);

        log.info("管理员密码修改成功，empId: {}", empId);
        return Result.success();
    }
}
