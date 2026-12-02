package com.mentormanagement.adminservice.client;

import com.mentormanagement.adminservice.config.FeignClientConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
import java.util.Map;

@FeignClient(name = "rating-service", configuration = FeignClientConfig.class, url = "http://localhost:8086")
public interface RatingServiceClient {

    @GetMapping("/api/ratings")
    List<Map<String, Object>> getAllRatings();
}
