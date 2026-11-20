package com.zhiyu.match.controller;

import com.zhiyu.match.common.Result;
import com.zhiyu.match.dto.AuthDtos;
import com.zhiyu.match.service.AuthService;
import com.zhiyu.match.vo.LoginVO;
import com.zhiyu.match.vo.RegisterVO;
import com.zhiyu.match.vo.SendCodeVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/sms-code")
    public Result<SendCodeVO> sendCode(@RequestBody @Valid AuthDtos.SendCodeRequest request) {
        String code = authService.sendCode(request);
        return Result.success(new SendCodeVO(300, code));
    }

    @PostMapping("/register")
    public Result<RegisterVO> register(@RequestBody @Valid AuthDtos.RegisterRequest request) {
        return Result.success(authService.register(request));
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Valid AuthDtos.LoginRequest request) {
        return Result.success(authService.login(request));
    }
}
