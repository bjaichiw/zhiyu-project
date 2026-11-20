package com.zhiyu.match.config;

import com.zhiyu.match.security.JwtHandshakeInterceptor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * 注册实时消息通道 /ws/chat（API-04-14）。
 * 业务侧只需实现一个 WebSocketHandler（如 ChatWebSocketHandler）并交给 Spring 管理，
 * 这里会自动挂到 /ws/chat 上；未实现时不影响应用启动，便于先把其它模块跑起来。
 */
@Slf4j
@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

    private final ObjectProvider<WebSocketHandler> handlerProvider;
    private final JwtHandshakeInterceptor jwtHandshakeInterceptor;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        WebSocketHandler handler = handlerProvider.getIfUnique();
        if (handler == null) {
            log.warn("未找到唯一的 WebSocketHandler 实现，/ws/chat 暂未注册；实现后重启自动生效");
            return;
        }
        registry.addHandler(handler, "/ws/chat")
                .addInterceptors(jwtHandshakeInterceptor)
                .setAllowedOriginPatterns("*");
        log.info("已注册 WebSocket 端点 /ws/chat -> {}", handler.getClass().getName());
    }
}
