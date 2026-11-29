package com.mirim.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// 프론트(정적 HTML 5500, 8000 / 5173, 3000)에서 백엔드 API를 호출할 수 있도록 허용한다
@Configuration
public class cors_config implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(
                        "http://localhost:5500", "http://127.0.0.1:5500",
                        "http://localhost:5173", "http://127.0.0.1:5173",
                        "http://localhost:3000","http://localhost:8000")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS");
    }
}
