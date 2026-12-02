package com.mentormanagement.mentorservice.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import jakarta.servlet.http.HttpServletRequest;

@Configuration
public class FeignClientConfig {
    
    @Bean
    public RequestInterceptor requestInterceptor() {
        return new RequestInterceptor() {
            @Override
            public void apply(RequestTemplate template) {
                try {
                    ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                    if (attributes != null) {
                        HttpServletRequest request = attributes.getRequest();
                        String authHeader = request.getHeader("Authorization");
                        if (authHeader != null && !authHeader.isEmpty()) {
                            template.header("Authorization", authHeader);
                            System.out.println("Feign: Forwarding Authorization header: " + authHeader.substring(0, 20) + "...");
                        } else {
                            System.out.println("Feign: No Authorization header found in request");
                        }
                    } else {
                        System.out.println("Feign: RequestContextHolder attributes are null");
                    }
                } catch (Exception e) {
                    System.err.println("Feign: Error forwarding Authorization header: " + e.getMessage());
                }
            }
        };
    }
}
