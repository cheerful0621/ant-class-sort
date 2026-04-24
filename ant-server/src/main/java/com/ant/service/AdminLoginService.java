package com.ant.service;

import com.ant.dto.AdminLoginDTO;
import com.ant.result.Result;
import com.ant.vo.AdminLoginVO;

public interface AdminLoginService {

    Result<AdminLoginVO> login(AdminLoginDTO adminLoginDTO);

    Result<Void> editPassword(String oldPassword, String newPassword);
}
