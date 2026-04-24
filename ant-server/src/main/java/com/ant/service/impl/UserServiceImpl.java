package com.ant.service.impl;

import com.ant.mapper.UserMapper;
import com.ant.properties.JwtProperties;
import com.ant.result.Result;
import com.ant.service.UserService;
import com.ant.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtProperties jwtProperties;

    @Override
    public Result<String> login(String username, String password, HttpServletResponse response) {

        Integer userTypeByUsername = userMapper.getUserTypeByUsername(username);
        log.info("用户类型：{}", userTypeByUsername);
        if(!(userTypeByUsername ==3||userTypeByUsername==4)){
            return Result.error("用户不存在");
        }

        try {
            log.info("用户登录开始，username: {}", username);
            String dbPassword = userMapper.getPasswordByUsername(username);

            if (dbPassword == null || !dbPassword.equals(password)) {
                return Result.error("用户名或密码错误");
            }

            Long userId = userMapper.getUserIdByUsername(username);

            HashMap<String, Object> claims = new HashMap<>();
            claims.put("userId", userId);

            String token = JwtUtil.createJWT(
                jwtProperties.getUserSecretKey(),
                jwtProperties.getUserTtl(),
                claims
            );

            response.setHeader(jwtProperties.getUserTokenName(), token);

            log.info("用户登录成功，userId: {}, token: {}", userId, token);
            return Result.success();

        } catch (Exception e) {
            log.error("登录失败：{}", e.getMessage());
            return Result.error("登录失败");
        }
    }
}
