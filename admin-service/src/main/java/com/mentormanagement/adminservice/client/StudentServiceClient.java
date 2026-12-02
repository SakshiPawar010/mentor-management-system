package com.mentormanagement.adminservice.client;

import com.mentormanagement.adminservice.config.FeignClientConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@FeignClient(name = "student-service", configuration = FeignClientConfig.class, url = "http://localhost:8082")
public interface StudentServiceClient {

    @GetMapping("/api/students")
    List<Map<String, Object>> getAllStudents();

    @DeleteMapping("/api/students/{id}")
    void deleteStudent(@PathVariable("id") Long id);
}
