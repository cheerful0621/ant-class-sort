package com.ant.controller.admin;

import com.ant.dto.AdminLoginDTO;
import com.ant.result.Result;
import com.ant.service.AdminLoginService;
import com.ant.vo.AdminLoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/admin")
@Api(tags = "管理员-登录接口")
@Slf4j
public class AdminLoginController {

    @Autowired
    private AdminLoginService adminLoginService;

    @PostMapping("/login")
    @ApiOperation("管理员登录")
    public Result<AdminLoginVO> login(@RequestBody AdminLoginDTO adminLoginDTO) {
        return adminLoginService.login(adminLoginDTO);
    }

    @PostMapping("/logout")
    @ApiOperation("管理员退出登录")
    public Result<Void> logout() {
        return Result.success();
    }

    @PutMapping("/password")
    @ApiOperation("修改当前管理员密码")
    public Result<Void> editPassword(@RequestBody Map<String, String> params) {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        if (oldPassword == null || oldPassword.isEmpty()) {
            return Result.error("原密码不能为空");
        }
        if (newPassword == null || newPassword.isEmpty()) {
            return Result.error("新密码不能为空");
        }
        return adminLoginService.editPassword(oldPassword, newPassword);
    }
}
