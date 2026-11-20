package com.zhiyu.match.service;

import com.zhiyu.match.dto.AuthDtos;
import com.zhiyu.match.dto.AuthDtos.LoginRequest;
import com.zhiyu.match.dto.AuthDtos.RegisterRequest;
import com.zhiyu.match.vo.LoginVO;
import com.zhiyu.match.vo.RegisterVO;

public interface AuthService {

    String sendCode(AuthDtos.SendCodeRequest request);

    RegisterVO register(RegisterRequest request);

    LoginVO login(LoginRequest request);
}
