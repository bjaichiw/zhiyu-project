package com.zhiyu.match.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 账号模块出入参
 */
public class AuthDtos {

    public record SendCodeRequest(
            @NotBlank(message = "手机号不能为空")
            @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
            String phone) {
    }

    public record RegisterRequest(
            @NotBlank(message = "手机号不能为空")
            @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
            String phone,

            @NotBlank(message = "验证码不能为空")
            String code,

            @NotBlank(message = "密码不能为空")
            @Size(min = 8, max = 32, message = "密码长度需为 8-32 位")
            String password) {
    }

    public record LoginRequest(
            @NotBlank(message = "手机号不能为空")
            @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
            String phone,

            @NotBlank(message = "密码不能为空")
            String password) {
    }

    public record LoginVO(String token, Long userId, String nickname, Integer verifyStatus) {
    }
}
