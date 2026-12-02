package com.mentormanagement.adminservice.client;

import com.mentormanagement.adminservice.config.FeignClientConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@FeignClient(name = "user-service", configuration = FeignClientConfig.class, url = "http://localhost:8081")
public interface UserServiceClient {

    @GetMapping("/api/users/{id}")
    Map<String, Object> getUserById(@PathVariable("id") Long id);

    @DeleteMapping("/api/users/{id}")
    Map<String, Object> deleteUser(@PathVariable("id") Long id);
}