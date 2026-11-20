package com.zhiyu.match.security;

import com.zhiyu.match.common.BusinessException;
import com.zhiyu.match.common.ResultCode;

/**
 * 当前登录用户上下文（ThreadLocal，请求结束后由拦截器清理）
 */
public final class UserContext {

    private static final ThreadLocal<Long> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void setUserId(Long userId) {
        HOLDER.set(userId);
    }

    public static Long getUserId() {
        return HOLDER.get();
    }

    public static Long requireUserId() {
        Long userId = HOLDER.get();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return userId;
    }

    public static void clear() {
        HOLDER.remove();
    }
}
