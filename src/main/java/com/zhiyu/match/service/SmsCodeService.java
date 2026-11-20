package com.zhiyu.match.service;

import com.zhiyu.match.common.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 短信验证码服务。
 * 单机内存实现，便于本地演示；生产环境应替换为 Redis + 短信服务商。
 */
@Service
public class SmsCodeService {

    private static final long EXPIRE_MILLIS = 5 * 60 * 1000L;
    private static final long RESEND_INTERVAL_MILLIS = 60 * 1000L;

    private record Entry(String code, long expireAt, long sendAt) {
    }

    private final Map<String, Entry> cache = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    @Value("${zhiyu.audit.auto-pass:true}")
    private boolean devMode;

    /**
     * 发送验证码。开发模式下直接把验证码返回给调用方，方便联调。
     */
    public String send(String phone) {
        long now = System.currentTimeMillis();
        Entry old = cache.get(phone);
        if (old != null && now - old.sendAt() < RESEND_INTERVAL_MILLIS) {
            throw new BusinessException("验证码发送过于频繁，请稍后再试");
        }
        String code = String.format("%06d", random.nextInt(1_000_000));
        cache.put(phone, new Entry(code, now + EXPIRE_MILLIS, now));
        return devMode ? code : null;
    }

    /**
     * 校验并消费验证码，失败抛业务异常。
     */
    public void verify(String phone, String code) {
        Entry entry = cache.get(phone);
        if (entry == null) {
            throw new BusinessException("请先获取验证码");
        }
        if (System.currentTimeMillis() > entry.expireAt()) {
            cache.remove(phone);
            throw new BusinessException("验证码已过期，请重新获取");
        }
        if (!entry.code().equals(code)) {
            throw new BusinessException("验证码不正确");
        }
        cache.remove(phone);
    }
}
