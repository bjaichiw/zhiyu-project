package com.zhiyu.match.vo;

public record LoginVO(String token, Long userId, String nickname, Integer verifyStatus, Integer completeness) {
    }