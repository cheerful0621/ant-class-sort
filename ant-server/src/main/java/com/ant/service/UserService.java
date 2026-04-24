package com.ant.service;

import com.ant.result.Result;

import javax.servlet.http.HttpServletResponse;

public interface UserService {
    Result<String> login(String username, String password, HttpServletResponse response);
}
