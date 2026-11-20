package com.zhiyu.match.service;

import com.zhiyu.match.dto.AuthDtos.LoginRequest;
import com.zhiyu.match.dto.AuthDtos.LoginVO;
import com.zhiyu.match.dto.AuthDtos.RegisterRequest;

public interface AuthService {

    String sendCode(String phone);

    LoginVO register(RegisterRequest request);

    LoginVO login(LoginRequest request);
}
