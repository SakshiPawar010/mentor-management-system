package com.mentormanagement.mentorservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@FeignClient(name = "user-service", url = "http://localhost:8081")
public interface UserServiceClient {
    @PostMapping("/api/users/register")
    Map<String, Object> registerUser(@RequestBody Map<String, String> request);
}