package com.zhiyu.match.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zhiyu.match.common.BusinessException;
import com.zhiyu.match.common.ResultCode;
import com.zhiyu.match.dto.AuthDtos;
import com.zhiyu.match.dto.AuthDtos.LoginRequest;
import com.zhiyu.match.dto.AuthDtos.RegisterRequest;
import com.zhiyu.match.entity.User;
import com.zhiyu.match.entity.UserProfile;
import com.zhiyu.match.mapper.UserMapper;
import com.zhiyu.match.mapper.UserProfileMapper;
import com.zhiyu.match.security.JwtUtil;
import com.zhiyu.match.service.AuthService;
import com.zhiyu.match.service.SmsCodeService;
import com.zhiyu.match.vo.LoginVO;
import com.zhiyu.match.vo.RegisterVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final UserProfileMapper profileMapper;
    private final SmsCodeService smsCodeService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public String sendCode(AuthDtos.SendCodeRequest request) {
        return smsCodeService.send(request.phone());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RegisterVO register(RegisterRequest request) {
        smsCodeService.verify(request.phone(), request.code());

        Long count = userMapper.selectCount(Wrappers.<User>lambdaQuery()
                .eq(User::getPhone, request.phone()));
        if (count != null && count > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "该手机号已注册");
        }

        LocalDateTime now = LocalDateTime.now();
        User user = new User();
        user.setPhone(request.phone());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setStatus(0);
        user.setVerifyStatus(0);
        user.setRole("USER");
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        userMapper.insert(user);

        String token = jwtUtil.createToken(user.getId(), user.getPhone());
        return new RegisterVO(token, user.getId(), null, 0);
    }

    @Override
    public LoginVO login(LoginRequest request) {
        User user = userMapper.selectOne(Wrappers.<User>lambdaQuery()
                .eq(User::getPhone, request.phone())
                .last("limit 1"));
        if (user == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "手机号或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 1) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已被封禁，请联系客服");
        }

        UserProfile profile = profileMapper.selectOne(Wrappers.<UserProfile>lambdaQuery()
                .eq(UserProfile::getUserId, user.getId())
                .last("limit 1"));

        String token = jwtUtil.createToken(user.getId(), user.getPhone());
        return new LoginVO(token, user.getId(),
                profile == null ? null : profile.getNickname(),
                user.getVerifyStatus(),
                profile == null ? 0 : profile.getCompleteness());
    }
}
