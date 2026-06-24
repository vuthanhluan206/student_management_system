package com.example.quanlysinhvien.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(@NonNull StompEndpointRegistry registry) {
        // � ăng ký cổng kết nối /ws cho client, bật SockJS để fallback nếu trình duyệt không hỗ trợ
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }

    @Override
    public void configureMessageBroker(@NonNull MessageBrokerRegistry registry) {
        // Cấu hình broker để định tuyến các tin nhắn có ti� n tố /topic
        registry.enableSimpleBroker("/topic");
        // Các tin nhắn gửi từ client lên server sẽ bắt đầu bằng /app
        registry.setApplicationDestinationPrefixes("/app");
    }
}
